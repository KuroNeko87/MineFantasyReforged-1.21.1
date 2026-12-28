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
import minefantasy.mfr.tool.Tool;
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
 * Tanning rack recipe (1.12.2 TannerRecipe): work the hung item with a tool until the craft time is reached; the
 * result is multiplied by the hung stack's size.
 * <pre>
 * {"type": "minefantasyreforged:tanner", "ingredient": {...}, "result": {...}, "tool": "knife", "tool_tier": -1,
 *  "time": 24, "research": "tanning", "skill": "artisanry", "skill_xp": 1, "vanilla_xp": 0.3}
 * </pre>
 */
public class TannerRecipe implements Recipe<SingleRecipeInput> {

	private final Ingredient ingredient;
	private final ItemStack result;
	private final Tool tool;
	private final int toolTier;
	private final int time;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;

	public TannerRecipe(Ingredient ingredient, ItemStack result, Tool tool, int toolTier, int time, String research,
			@Nullable Skill skill, int skillXp, float vanillaXp)
	{
		this.ingredient = ingredient;
		this.result = result;
		this.tool = tool;
		this.toolTier = toolTier;
		this.time = time;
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

	public ItemStack getResult()
	{
		return result;
	}

	public Tool getTool()
	{
		return tool;
	}

	public int getToolTier()
	{
		return toolTier;
	}

	public int getTime()
	{
		return time;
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
		return MFRRecipes.TANNER_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.TANNER.get();
	}

	public static class Serializer implements RecipeSerializer<TannerRecipe> {

		private static final MapCodec<TannerRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(TannerRecipe::getResult),
				RecipeCodecs.TOOL.optionalFieldOf("tool", minefantasy.mfr.tool.Tool.KNIFE).forGetter(TannerRecipe::getTool),
				Codec.INT.optionalFieldOf("tool_tier", -1).forGetter(TannerRecipe::getToolTier),
				Codec.INT.optionalFieldOf("time", 10).forGetter(TannerRecipe::getTime),
				Codec.STRING.optionalFieldOf("research", "").forGetter(TannerRecipe::getResearch),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(TannerRecipe::getSkillName),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(TannerRecipe::getSkillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(TannerRecipe::getVanillaXp)
		).apply(instance, (ingredient, result, tool, toolTier, time, research, skill, skillXp, vanillaXp) ->
				new TannerRecipe(ingredient, result, tool, toolTier, time, research, Skill.byName(skill), skillXp, vanillaXp)));
		private static final StreamCodec<RegistryFriendlyByteBuf, TannerRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<TannerRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, TannerRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, TannerRecipe recipe)
		{
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.result);
			buffer.writeUtf(recipe.tool.getName());
			buffer.writeVarInt(recipe.toolTier);
			buffer.writeVarInt(recipe.time);
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
		}

		private static TannerRecipe read(RegistryFriendlyByteBuf buffer)
		{
			return new TannerRecipe(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), Tool.byName(buffer.readUtf()), buffer.readVarInt(),
					buffer.readVarInt(), buffer.readUtf(), Skill.byName(buffer.readUtf()), buffer.readVarInt(), buffer.readFloat());
		}
	}
}
