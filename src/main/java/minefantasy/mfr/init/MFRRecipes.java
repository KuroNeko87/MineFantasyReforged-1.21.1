/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.init;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.recipe.AlloyRecipe;
import minefantasy.mfr.recipe.AnvilRecipe;
import minefantasy.mfr.recipe.BigFurnaceRecipe;
import minefantasy.mfr.recipe.BlastFurnaceRecipe;
import minefantasy.mfr.recipe.BloomeryRecipe;
import minefantasy.mfr.recipe.CarpenterRecipe;
import minefantasy.mfr.recipe.ConfigCondition;
import minefantasy.mfr.recipe.MaterialIngredient;
import minefantasy.mfr.recipe.KitchenBenchRecipe;
import minefantasy.mfr.recipe.QuernRecipe;
import minefantasy.mfr.recipe.RoastRecipe;
import minefantasy.mfr.recipe.SalvageRecipe;
import minefantasy.mfr.recipe.SmeltRecipe;
import minefantasy.mfr.recipe.TannerRecipe;
import minefantasy.mfr.recipe.TimberRecipe;
import minefantasy.mfr.recipe.TransformationRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Recipe types and serializers. The 1.12.2 crafting managers become recipe types milestone by milestone. */
public final class MFRRecipes {

	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, MineFantasyReforged.MOD_ID);

	public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE, MineFantasyReforged.MOD_ID);

	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TimberRecipe>> TIMBER =
			SERIALIZERS.register("timber", () -> new SimpleCraftingRecipeSerializer<>(TimberRecipe::new));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<minefantasy.mfr.recipe.SyringeRecipe>> SYRINGE =
			SERIALIZERS.register("syringe", () -> new SimpleCraftingRecipeSerializer<>(minefantasy.mfr.recipe.SyringeRecipe::new));

	// ------------------------------------------------------------------ benches (M3)
	public static final DeferredHolder<RecipeType<?>, RecipeType<AnvilRecipe>> ANVIL = TYPES.register("anvil",
			() -> RecipeType.simple(MineFantasyReforged.id("anvil")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AnvilRecipe>> ANVIL_SERIALIZER = SERIALIZERS.register("anvil",
			AnvilRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<CarpenterRecipe>> CARPENTER = TYPES.register("carpenter",
			() -> RecipeType.simple(MineFantasyReforged.id("carpenter")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CarpenterRecipe>> CARPENTER_SERIALIZER = SERIALIZERS.register("carpenter",
			CarpenterRecipe.Serializer::new);

	// ------------------------------------------------------------------ metallurgy (M4)
	public static final DeferredHolder<RecipeType<?>, RecipeType<BloomeryRecipe>> BLOOMERY = TYPES.register("bloomery",
			() -> RecipeType.simple(MineFantasyReforged.id("bloomery")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BloomeryRecipe>> BLOOMERY_SERIALIZER = SERIALIZERS.register("bloomery",
			() -> new SmeltRecipe.Serializer<>(BloomeryRecipe::new));
	public static final DeferredHolder<RecipeType<?>, RecipeType<AlloyRecipe>> ALLOY = TYPES.register("alloy",
			() -> RecipeType.simple(MineFantasyReforged.id("alloy")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlloyRecipe>> ALLOY_SERIALIZER = SERIALIZERS.register("alloy",
			AlloyRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<BigFurnaceRecipe>> BIG_FURNACE = TYPES.register("big_furnace",
			() -> RecipeType.simple(MineFantasyReforged.id("big_furnace")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BigFurnaceRecipe>> BIG_FURNACE_SERIALIZER = SERIALIZERS.register("big_furnace",
			() -> new SmeltRecipe.Serializer<>(BigFurnaceRecipe::new));
	public static final DeferredHolder<RecipeType<?>, RecipeType<BlastFurnaceRecipe>> BLAST_FURNACE = TYPES.register("blast_furnace",
			() -> RecipeType.simple(MineFantasyReforged.id("blast_furnace")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BlastFurnaceRecipe>> BLAST_FURNACE_SERIALIZER = SERIALIZERS.register("blast_furnace",
			() -> new SmeltRecipe.Serializer<>(BlastFurnaceRecipe::new));

	// ------------------------------------------------------------------ cooking (M6b)
	public static final DeferredHolder<RecipeType<?>, RecipeType<KitchenBenchRecipe>> KITCHEN_BENCH = TYPES.register("kitchen_bench",
			() -> RecipeType.simple(MineFantasyReforged.id("kitchen_bench")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<KitchenBenchRecipe>> KITCHEN_BENCH_SERIALIZER = SERIALIZERS.register("kitchen_bench",
			KitchenBenchRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<RoastRecipe>> ROAST = TYPES.register("roast",
			() -> RecipeType.simple(MineFantasyReforged.id("roast")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RoastRecipe>> ROAST_SERIALIZER = SERIALIZERS.register("roast",
			RoastRecipe.Serializer::new);

	public static final DeferredHolder<RecipeType<?>, RecipeType<QuernRecipe>> QUERN = TYPES.register("quern",
			() -> RecipeType.simple(MineFantasyReforged.id("quern")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<QuernRecipe>> QUERN_SERIALIZER = SERIALIZERS.register("quern",
			QuernRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<TannerRecipe>> TANNER = TYPES.register("tanner",
			() -> RecipeType.simple(MineFantasyReforged.id("tanner")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TannerRecipe>> TANNER_SERIALIZER = SERIALIZERS.register("tanner",
			TannerRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<SalvageRecipe>> SALVAGE = TYPES.register("salvage",
			() -> RecipeType.simple(MineFantasyReforged.id("salvage")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SalvageRecipe>> SALVAGE_SERIALIZER = SERIALIZERS.register("salvage",
			SalvageRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<minefantasy.mfr.recipe.SpecialRecipe>> SPECIAL = TYPES.register("special",
			() -> RecipeType.simple(MineFantasyReforged.id("special")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<minefantasy.mfr.recipe.SpecialRecipe>> SPECIAL_SERIALIZER = SERIALIZERS.register("special",
			minefantasy.mfr.recipe.SpecialRecipe.Serializer::new);
	public static final DeferredHolder<RecipeType<?>, RecipeType<TransformationRecipe>> TRANSFORMATION = TYPES.register("transformation",
			() -> RecipeType.simple(MineFantasyReforged.id("transformation")));
	public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TransformationRecipe>> TRANSFORMATION_SERIALIZER = SERIALIZERS.register("transformation",
			TransformationRecipe.Serializer::new);

	public static final DeferredRegister<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>> CONDITIONS =
			DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.CONDITION_CODECS, MineFantasyReforged.MOD_ID);
	/** {"type": "minefantasyreforged:config", "option": ...} */
	public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>,
			com.mojang.serialization.MapCodec<ConfigCondition>> CONFIG_CONDITION = CONDITIONS.register("config", () -> ConfigCondition.CODEC);
	public static final DeferredRegister<net.neoforged.neoforge.common.crafting.IngredientType<?>> INGREDIENTS =
			DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES, MineFantasyReforged.MOD_ID);
	/** {"type": "minefantasyreforged:material", ...} */
	public static final DeferredHolder<net.neoforged.neoforge.common.crafting.IngredientType<?>,
			net.neoforged.neoforge.common.crafting.IngredientType<MaterialIngredient>> MATERIAL_INGREDIENT = INGREDIENTS.register("material",
			() -> new net.neoforged.neoforge.common.crafting.IngredientType<>(MaterialIngredient.CODEC, MaterialIngredient.STREAM_CODEC));

	private MFRRecipes() {}

	/** Every loaded recipe of a type, without its holder (where the id isn't needed) */
	public static <I extends net.minecraft.world.item.crafting.RecipeInput, T extends net.minecraft.world.item.crafting.Recipe<I>> java.util.List<T> all(
			net.minecraft.world.item.crafting.RecipeManager manager, RecipeType<T> type)
	{
		return manager.getAllRecipesFor(type).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList();
	}

	public static void register(IEventBus bus)
	{
		SERIALIZERS.register(bus);
		TYPES.register(bus);
		CONDITIONS.register(bus);
		INGREDIENTS.register(bus);
	}
}
