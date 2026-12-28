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

import minefantasy.mfr.init.MFRItems;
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
 * Stove and oven recipe (1.12.2 RoastRecipe):
 * <pre>
 * {"type": "minefantasyreforged:roast", "ingredient": {...}, "result": {...}, "burnt": {...}, "oven": true,
 *  "min_temperature": 150, "max_temperature": 300, "cook_time": 25, "burn_time": 75, "can_burn": true,
 *  "research": "berry_pie", "skill": "provisioning", "skill_xp": 1, "vanilla_xp": 0.2}
 * </pre>
 * Every second the item cooks by heat / 100; it's done at {@code cook_time}, once hotter than the minimum. With
 * {@code can_burn} it burns when the heat goes over the maximum, or when left in past {@code burn_time}.
 */
public class RoastRecipe implements Recipe<SingleRecipeInput> {

	private final Ingredient ingredient;
	private final ItemStack result;
	private final ItemStack burnt;
	private final boolean oven;
	private final int minTemperature;
	private final int maxTemperature;
	private final int cookTime;
	private final int burnTime;
	private final boolean canBurn;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;

	public RoastRecipe(Ingredient ingredient, ItemStack result, ItemStack burnt, boolean oven, int minTemperature,
			int maxTemperature, int cookTime, int burnTime, boolean canBurn, String research, @Nullable Skill skill, int skillXp, float vanillaXp)
	{
		this.ingredient = ingredient;
		this.result = result;
		this.burnt = burnt;
		this.oven = oven;
		this.minTemperature = minTemperature;
		this.maxTemperature = maxTemperature;
		this.cookTime = cookTime;
		this.burnTime = burnTime;
		this.canBurn = canBurn;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
	}

	/** What a stove makes of food a furnace cooks (1.12.2 canCookBasics): 100-300 degrees, 20 to cook, 80 to burn */
	public static RoastRecipe basic(ItemStack input, ItemStack output)
	{
		return new RoastRecipe(Ingredient.of(input.getItem()), output.copy(), new ItemStack(MFRItems.BURNT_FOOD.get()), false, 100, 300, 20, 80, true, "",
				Skill.PROVISIONING, 1, 0.3F);
	}

	public boolean matches(ItemStack input, boolean inOven)
	{
		return oven == inOven && ingredient.test(input);
	}

	@Override
	public boolean matches(SingleRecipeInput container, Level level)
	{
		return ingredient.test(container.item());
	}

	public ItemStack getResult()
	{
		return result;
	}

	public ItemStack getBurnt()
	{
		return burnt;
	}

	public boolean isOven()
	{
		return oven;
	}

	public int getMinTemperature()
	{
		return minTemperature;
	}

	public int getMaxTemperature()
	{
		return maxTemperature;
	}

	public int getCookTime()
	{
		return cookTime;
	}

	public int getBurnTime()
	{
		return burnTime;
	}

	public boolean canBurn()
	{
		return canBurn && !burnt.isEmpty();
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

	public Ingredient getIngredient()
	{
		return ingredient;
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
		return MFRRecipes.ROAST_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.ROAST.get();
	}

	public static class Serializer implements RecipeSerializer<RoastRecipe> {

		private static final MapCodec<RoastRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RoastRecipe::getIngredient),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(RoastRecipe::getResult),
				ItemStack.STRICT_CODEC.optionalFieldOf("burnt", ItemStack.EMPTY).forGetter(RoastRecipe::getBurnt),
				Codec.BOOL.optionalFieldOf("oven", false).forGetter(RoastRecipe::isOven),
				Codec.INT.optionalFieldOf("min_temperature", 0).forGetter(RoastRecipe::getMinTemperature),
				Codec.INT.optionalFieldOf("max_temperature", 10000).forGetter(RoastRecipe::getMaxTemperature),
				Codec.INT.optionalFieldOf("cook_time", 20).forGetter(RoastRecipe::getCookTime),
				Codec.INT.optionalFieldOf("burn_time", 0).forGetter(RoastRecipe::getBurnTime),
				Codec.BOOL.optionalFieldOf("can_burn", false).forGetter(RoastRecipe::canBurn),
				Codec.STRING.optionalFieldOf("research", "").forGetter(RoastRecipe::getResearch),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(RoastRecipe::getSkillName),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(RoastRecipe::getSkillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(RoastRecipe::getVanillaXp)
		).apply(instance, (ingredient, result, burnt, oven, min, max, cook, burn, canBurn, research, skill, skillXp, vanillaXp) ->
				new RoastRecipe(ingredient, result, burnt, oven, min, max, cook, burn, canBurn, research, Skill.byName(skill), skillXp, vanillaXp)));
		private static final StreamCodec<RegistryFriendlyByteBuf, RoastRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<RoastRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, RoastRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, RoastRecipe recipe)
		{
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.result);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.burnt);
			buffer.writeBoolean(recipe.oven);
			buffer.writeVarInt(recipe.minTemperature);
			buffer.writeVarInt(recipe.maxTemperature);
			buffer.writeVarInt(recipe.cookTime);
			buffer.writeVarInt(recipe.burnTime);
			buffer.writeBoolean(recipe.canBurn);
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
		}

		private static RoastRecipe read(RegistryFriendlyByteBuf buffer)
		{
			return new RoastRecipe(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), buffer.readBoolean(), buffer.readVarInt(),
					buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean(), buffer.readUtf(),
					Skill.byName(buffer.readUtf()), buffer.readVarInt(), buffer.readFloat());
		}
	}
}
