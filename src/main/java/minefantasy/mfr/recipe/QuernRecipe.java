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

import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.knowledge.Skill;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Quern recipe (1.12.2 QuernRecipe): grinds the input into a pot.
 * <pre>
 * {"type": "minefantasyreforged:quern", "ingredient": {...}, "pot": {...}, "consume_pot": true, "result": {...},
 *  "research": "", "skill": "provisioning", "skill_xp": 1, "vanilla_xp": 0.2}
 * </pre>
 */
public class QuernRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {

	private final Ingredient ingredient;
	private final Ingredient pot;
	private final boolean consumePot;
	private final ItemStack result;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;

	public QuernRecipe(Ingredient ingredient, Ingredient pot, boolean consumePot, ItemStack result, String research,
			@Nullable Skill skill, int skillXp, float vanillaXp)
	{
		this.ingredient = ingredient;
		this.pot = pot;
		this.consumePot = consumePot;
		this.result = result;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
	}

	public boolean matches(ItemStack input, ItemStack potInput)
	{
		return ingredient.test(input) && (pot.isEmpty() || pot.test(potInput));
	}

	@Override
	public boolean matches(net.minecraft.world.item.crafting.RecipeInput container, Level level)
	{
		return matches(container.getItem(0), container.getItem(1));
	}

	public Ingredient getIngredient()
	{
		return ingredient;
	}

	public Ingredient getPot()
	{
		return pot;
	}

	public boolean consumesPot()
	{
		return consumePot;
	}

	public ItemStack getResult()
	{
		return result;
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
	public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput container, HolderLookup.Provider access)
	{
		return result.copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access)
	{
		return result;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, ingredient, pot);
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.QUERN_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.QUERN.get();
	}

	public static class Serializer implements RecipeSerializer<QuernRecipe> {

		private static final MapCodec<QuernRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(QuernRecipe::getIngredient),
				Ingredient.CODEC.optionalFieldOf("pot", Ingredient.EMPTY).forGetter(QuernRecipe::getPot),
				Codec.BOOL.optionalFieldOf("consume_pot", true).forGetter(QuernRecipe::consumesPot),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(QuernRecipe::getResult),
				Codec.STRING.optionalFieldOf("research", "").forGetter(QuernRecipe::getResearch),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(QuernRecipe::getSkillName),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(QuernRecipe::getSkillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(QuernRecipe::getVanillaXp)
		).apply(instance, (ingredient, pot, consumePot, result, research, skill, skillXp, vanillaXp) ->
				new QuernRecipe(ingredient, pot, consumePot, result, research, Skill.byName(skill), skillXp, vanillaXp)));
		private static final StreamCodec<RegistryFriendlyByteBuf, QuernRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<QuernRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, QuernRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, QuernRecipe recipe)
		{
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.pot);
			buffer.writeBoolean(recipe.consumePot);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.result);
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
		}

		private static QuernRecipe read(RegistryFriendlyByteBuf buffer)
		{
			return new QuernRecipe(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), buffer.readBoolean(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer),
					buffer.readUtf(), Skill.byName(buffer.readUtf()), buffer.readVarInt(), buffer.readFloat());
		}
	}
}
