/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import com.google.gson.JsonElement;
import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.knowledge.Skill;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Salvage recipe (1.12.2 SalvageRecipeStandard/Shared): what an item breaks back down into on the salvage bench.
 * <pre>
 * {"type": "minefantasyreforged:salvage", "ingredient": {...},
 *  "outputs": [{"item": "minefantasyreforged:bar", "count": 3, "material_type": "metal_material"}, {"item": "minecraft:stick"}]}
 * </pre>
 * An output with a "material_type" takes the salvaged item's material of that type (its main one first, else its haft).
 */
public class SalvageRecipe implements Recipe<SingleRecipeInput> {

	public record Output(ItemStack stack, CustomMaterialType materialType) {

		/** An item stack with an optional "material_type" next to its fields */
		public static final Codec<Output> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(output -> output.stack().getItemHolder()),
				com.mojang.serialization.Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(output -> output.stack().getCount()),
				net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("components", net.minecraft.core.component.DataComponentPatch.EMPTY)
						.forGetter(output -> output.stack().getComponentsPatch()),
				Codec.STRING.optionalFieldOf("material_type", "").forGetter(output -> output.materialType().getName())
		).apply(instance, (item, count, components, type) -> new Output(new ItemStack(item, count, components), CustomMaterialType.byName(type))));
	}

	private final Ingredient ingredient;
	private final List<Output> outputs;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;

	public SalvageRecipe(Ingredient ingredient, List<Output> outputs, String research, @Nullable Skill skill, int skillXp,
			float vanillaXp)
	{
		this.ingredient = ingredient;
		this.outputs = outputs;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
	}

	public boolean matches(ItemStack input)
	{
		return ingredient.test(input);
	}

	@Override
	public boolean matches(SingleRecipeInput container, Level level)
	{
		return matches(container.item());
	}

	public List<Output> getOutputs()
	{
		return outputs;
	}

	/** One piece of an output, with the salvaged item's material where it takes one (1.12.2 tryDeconstruct) */
	public static ItemStack makePiece(Output output, ItemStack salvaged)
	{
		ItemStack piece = output.stack().copyWithCount(1);
		if (output.materialType() != CustomMaterialType.NONE)
		{
			for (CustomMaterial material : new CustomMaterial[] {MaterialHelper.getMain(salvaged), MaterialHelper.getHaft(salvaged)})
				if (material != CustomMaterialRegistry.NONE && material.getType() == output.materialType())
				{
					MaterialHelper.setMaterial(piece, MaterialHelper.SLOT_MAIN, material);
					break;
				}
		}
		return piece;
	}

	public String getResearch()
	{
		return research;
	}

	@Nullable
	public Skill getSkill()
	{
		return skill;
	}

	public String getSkillName()
	{
		return skill != null ? skill.getName() : "none";
	}

	public int getSkillXp()
	{
		return skillXp;
	}

	public float getVanillaXp()
	{
		return vanillaXp;
	}

	@Override
	public ItemStack assemble(SingleRecipeInput container, HolderLookup.Provider access)
	{
		return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).stack().copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access)
	{
		return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).stack();
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, ingredient);
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.SALVAGE_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.SALVAGE.get();
	}

	public static class Serializer implements RecipeSerializer<SalvageRecipe> {

		private static final MapCodec<SalvageRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
				Output.CODEC.listOf().fieldOf("outputs").forGetter(SalvageRecipe::getOutputs),
				Codec.STRING.optionalFieldOf("research", "").forGetter(recipe -> recipe.research),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(SalvageRecipe::getSkillName),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(recipe -> recipe.skillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(recipe -> recipe.vanillaXp)
		).apply(instance, (ingredient, outputs, research, skill, skillXp, vanillaXp) ->
				new SalvageRecipe(ingredient, outputs, research, Skill.byName(skill), skillXp, vanillaXp)));
		private static final StreamCodec<RegistryFriendlyByteBuf, SalvageRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<SalvageRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SalvageRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, SalvageRecipe recipe)
		{
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
			buffer.writeVarInt(recipe.outputs.size());
			for (Output output : recipe.outputs)
			{
				ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, output.stack());
				buffer.writeUtf(output.materialType().getName());
			}
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
		}

		private static SalvageRecipe read(RegistryFriendlyByteBuf buffer)
		{
			Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
			int count = buffer.readVarInt();
			List<Output> outputs = new ArrayList<>();
			for (int i = 0; i < count; i++)
				outputs.add(new Output(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), CustomMaterialType.byName(buffer.readUtf())));
			return new SalvageRecipe(ingredient, outputs, buffer.readUtf(), Skill.byName(buffer.readUtf()), buffer.readVarInt(),
					buffer.readFloat());
		}
	}
}
