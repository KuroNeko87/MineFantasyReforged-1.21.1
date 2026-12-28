/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import minefantasy.mfr.heating.Heatable;
import minefantasy.mfr.init.MFRItems;
import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;

/**
 * Anvil recipe (1.12.2 AnvilShapedRecipe, AnvilShapedCustomMaterialRecipe, AnvilDynamicRecipe):
 * <pre>
 * {"type": "minefantasyreforged:anvil", "pattern": [...], "key": {...}, "result": {...},
 *  "tool": "hammer", "tool_tier": -1, "anvil_tier": -1, "time": 15, "hot_output": true,
 *  "research": "tier", "skill": "artisanry", "skill_xp": 0, "vanilla_xp": 0.3,
 *  "custom_material": true, "tier_modify_output_count": false, "dynamic": "to_bar"}
 * </pre>
 * Heatable inputs (bars, ingots, hunks) must be hot and workable. {@code dynamic} recipes turn a hot ingot into a bar
 * of its metal ("to_bar") or a bar back into its ingot ("to_ingot").
 */
public class AnvilRecipe extends GridRecipe {

	public enum Dynamic {
		NONE, TO_BAR, TO_INGOT;

		static final Codec<Dynamic> CODEC = Codec.STRING.comapFlatMap(name -> {
			for (Dynamic dynamic : values())
				if (dynamic.name().equalsIgnoreCase(name))
					return DataResult.success(dynamic);
			return DataResult.error(() -> "Unknown anvil dynamic recipe '" + name + "'");
		}, dynamic -> dynamic.name().toLowerCase(java.util.Locale.ROOT));
	}

	private final boolean hotOutput;
	private final Dynamic dynamic;

	public AnvilRecipe(Common common, boolean hotOutput, Dynamic dynamic)
	{
		super(common);
		this.hotOutput = hotOutput;
		this.dynamic = dynamic;
	}

	public boolean isHotOutput()
	{
		return hotOutput;
	}

	@Nullable
	@Override
	public Craft match(CraftingGrid grid)
	{
		Found found = findMatch(grid);
		if (found == null)
			return null;
		Craft craft = makeCraft(found);
		if (dynamic == Dynamic.NONE)
			return craft;
		CustomMaterial metal = CustomMaterialRegistry.getMaterial(found.metal != null ? found.metal : "");
		if (metal == CustomMaterialRegistry.NONE)
			return null;
		ItemStack output;
		if (dynamic == Dynamic.TO_BAR)
			output = MFRItems.BAR.get().create(metal.getName(), result.getCount());
		else
		{
			ItemStack[] ingots = metal.getIngredient().getItems();
			if (ingots.length == 0)
				return null;
			output = ingots[0].copy();
			output.setCount(result.getCount());
		}
		return new Craft(this, output, craft.toolTier(), craft.benchTier(), craft.time(), craft.research());
	}

	/** Heated items must be workable; cold heatable items are refused (1.12.2 checkMatch HEATING part) */
	@Override
	protected boolean cellMatches(Ingredient ingredient, ItemStack input, Found found)
	{
		if (input.isEmpty() || ingredient.isEmpty())
			return false;
		if ((customMaterial || dynamic != Dynamic.NONE) && !found.add(input))
			return false;
		if (Heatable.REQUIRES_HEATING && Heatable.canHeat(input))
			return false;
		if (!Heatable.isWorkable(input))
			return false;
		ItemStack item = Heatable.unwrap(input);
		if (dynamic == Dynamic.TO_BAR)
			for (CustomMaterial material : CustomMaterialRegistry.getList(CustomMaterialType.METAL_MATERIAL))
				if (material.isMadeFrom(item))
					found.metal = material.getName();
		return ingredient.test(item);
	}

	@Override
	protected void applyOutputMaterials(ItemStack output, Found found)
	{
		if (found.metal != null)
			MaterialHelper.setMaterial(output, MaterialHelper.SLOT_MAIN, found.metal);
		if (found.wood != null)
			MaterialHelper.setMaterial(output, MaterialHelper.SLOT_HAFT, found.wood);
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.ANVIL_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.ANVIL.get();
	}

	public static class Serializer implements RecipeSerializer<AnvilRecipe> {

		private static final MapCodec<AnvilRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Common.mapCodec("anvil_tier").forGetter(GridRecipe::common),
				Codec.BOOL.optionalFieldOf("hot_output", false).forGetter(AnvilRecipe::isHotOutput),
				Dynamic.CODEC.optionalFieldOf("dynamic", Dynamic.NONE).forGetter(recipe -> recipe.dynamic)
		).apply(instance, AnvilRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, AnvilRecipe> STREAM_CODEC = StreamCodec.composite(
				Common.STREAM_CODEC, GridRecipe::common,
				ByteBufCodecs.BOOL, AnvilRecipe::isHotOutput,
				NeoForgeStreamCodecs.enumCodec(Dynamic.class), recipe -> recipe.dynamic,
				AnvilRecipe::new);

		@Override
		public MapCodec<AnvilRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, AnvilRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}
	}
}
