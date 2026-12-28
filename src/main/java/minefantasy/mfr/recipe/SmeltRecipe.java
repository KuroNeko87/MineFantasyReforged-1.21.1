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

import minefantasy.mfr.knowledge.Skill;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * One item in, one result out, with research and XP: the bloomery, big furnace and blast furnace recipes.
 * <pre>
 * {"type": "minefantasyreforged:bloomery", "ingredient": {...}, "result": {...}, "research": "smelt_iron",
 *  "skill": "artisanry", "skill_xp": 1, "vanilla_xp": 0.3, "tier": 0}
 * </pre>
 * "tier" is only used by the big furnace (the furnace's tier must be at least that).
 */
public abstract class SmeltRecipe implements Recipe<SingleRecipeInput> {

	private final Ingredient ingredient;
	private final ItemStack result;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;
	private final int tier;

	protected SmeltRecipe(Ingredient ingredient, ItemStack result, String research, @Nullable Skill skill, int skillXp,
			float vanillaXp, int tier)
	{
		this.ingredient = ingredient;
		this.result = result;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
		this.tier = tier;
	}

	public boolean matches(ItemStack input)
	{
		return ingredient.test(input);
	}

	@Override
	public boolean matches(SingleRecipeInput input, Level level)
	{
		return matches(input.item());
	}

	public Ingredient getIngredient()
	{
		return ingredient;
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

	public int getTier()
	{
		return tier;
	}

	public ItemStack getResult()
	{
		return result;
	}

	@Override
	public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider access)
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

	public interface Factory<T extends SmeltRecipe> {
		T create(Ingredient ingredient, ItemStack result, String research, @Nullable Skill skill, int skillXp,
				float vanillaXp, int tier);
	}

	public static class Serializer<T extends SmeltRecipe> implements RecipeSerializer<T> {

		private final Factory<T> factory;

		public Serializer(Factory<T> factory)
		{
			this.factory = factory;
		}

		private final MapCodec<T> codec = buildCodec();
		private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = buildStreamCodec();

		@Override
		public MapCodec<T> codec()
		{
			return codec;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec()
		{
			return streamCodec;
		}

		private MapCodec<T> buildCodec()
		{
			return RecordCodecBuilder.mapCodec(instance -> instance.group(
					Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SmeltRecipe::getIngredient),
					ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SmeltRecipe::getResult),
					Codec.STRING.optionalFieldOf("research", "").forGetter(SmeltRecipe::getResearch),
					RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(SmeltRecipe::getSkillName),
					Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(SmeltRecipe::getSkillXp),
					Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(SmeltRecipe::getVanillaXp),
					Codec.INT.optionalFieldOf("tier", 0).forGetter(SmeltRecipe::getTier)
			).apply(instance, (ingredient, result, research, skill, skillXp, vanillaXp, tier) ->
					factory.create(ingredient, result, research, Skill.byName(skill), skillXp, vanillaXp, tier)));
		}

		private StreamCodec<RegistryFriendlyByteBuf, T> buildStreamCodec()
		{
			return StreamCodec.of((buffer, recipe) -> {
				Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.getIngredient());
				ItemStack.STREAM_CODEC.encode(buffer, recipe.getResult());
				buffer.writeUtf(recipe.getResearch());
				buffer.writeUtf(recipe.getSkillName());
				buffer.writeVarInt(recipe.getSkillXp());
				buffer.writeFloat(recipe.getVanillaXp());
				buffer.writeVarInt(recipe.getTier());
			}, buffer -> factory.create(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), ItemStack.STREAM_CODEC.decode(buffer),
					buffer.readUtf(), Skill.byName(buffer.readUtf()), buffer.readVarInt(), buffer.readFloat(), buffer.readVarInt()));
		}
	}
}
