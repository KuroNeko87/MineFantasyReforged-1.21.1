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
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * An ornate or dragonforged anvil design (1.12.2 SpecialRecipe): when the anvil makes something matching the
 * ingredient while its output slot holds the catalyst (ornate items, a dragon heart), it makes the result instead,
 * keeping the crafted item's materials and quality.
 * <pre>
 * {"type": "minefantasyreforged:special", "design": "ornate", "ingredient": {...}, "catalyst": {...},
 *  "result": {...}, "research": "craft_ornate"}
 * </pre>
 */
public class SpecialRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {

	public static final String ORNATE = "ornate";
	public static final String DRAGONFORGED = "dragonforged";

	private final String design;
	private final Ingredient ingredient;
	private final Ingredient catalyst;
	private final ItemStack result;
	private final String research;

	public SpecialRecipe(String design, Ingredient ingredient, Ingredient catalyst, ItemStack result, String research)
	{
		this.design = design;
		this.ingredient = ingredient;
		this.catalyst = catalyst;
		this.result = result;
		this.research = research;
	}

	/** The catalyst has to be alone in the slot: the design replaces it (1.12.2 canFitResult) */
	public boolean matches(ItemStack crafted, ItemStack catalystSlot)
	{
		return !crafted.isEmpty() && catalystSlot.getCount() == 1 && ingredient.test(crafted) && catalyst.test(catalystSlot);
	}

	@Override
	public boolean matches(net.minecraft.world.item.crafting.RecipeInput container, Level level)
	{
		return matches(container.getItem(0), container.getItem(1));
	}

	/** The design item, with the crafted item's count and NBT (materials, quality, maker) */
	public ItemStack apply(ItemStack crafted)
	{
		return crafted.transmuteCopy(result.getItem(), crafted.getCount());
	}

	public String getDesign()
	{
		return design;
	}

	public boolean isDragonforged()
	{
		return DRAGONFORGED.equals(design);
	}

	public Ingredient getIngredient()
	{
		return ingredient;
	}

	public Ingredient getCatalyst()
	{
		return catalyst;
	}

	public ItemStack getResult()
	{
		return result;
	}

	public String getResearch()
	{
		return research;
	}

	@Override
	public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput container, HolderLookup.Provider access)
	{
		return apply(container.getItem(0));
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
		return NonNullList.of(Ingredient.EMPTY, ingredient, catalyst);
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.SPECIAL_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.SPECIAL.get();
	}

	public static class Serializer implements RecipeSerializer<SpecialRecipe> {

		private static final MapCodec<SpecialRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Codec.STRING.optionalFieldOf("design", ORNATE).forGetter(recipe -> recipe.design),
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.ingredient),
				Ingredient.CODEC_NONEMPTY.fieldOf("catalyst").forGetter(recipe -> recipe.catalyst),
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
				Codec.STRING.optionalFieldOf("research", "").forGetter(recipe -> recipe.research)
		).apply(instance, SpecialRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, SpecialRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<SpecialRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SpecialRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, SpecialRecipe recipe)
		{
			buffer.writeUtf(recipe.design);
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.ingredient);
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.catalyst);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.result);
			buffer.writeUtf(recipe.research);
		}

		private static SpecialRecipe read(RegistryFriendlyByteBuf buffer)
		{
			return new SpecialRecipe(buffer.readUtf(), Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer),
					buffer.readUtf());
		}
	}
}
