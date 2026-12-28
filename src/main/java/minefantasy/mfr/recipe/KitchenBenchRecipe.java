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

import minefantasy.mfr.init.MFRRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Kitchen bench recipe (1.12.2 KitchenBenchShapedRecipe): a carpenter recipe that also makes the bench dirty.
 * <pre>
 * {"type": "minefantasyreforged:kitchen_bench", "pattern": [...], "key": {...}, "result": {...}, "tool": "knife",
 *  "tool_tier": -1, "kitchen_tier": -1, "time": 60, "sound": "minecraft:block.wood.step", "dirt": 4,
 *  "research": "cake", "skill": "provisioning", "skill_xp": 1, "vanilla_xp": 0.3}
 * </pre>
 */
public class KitchenBenchRecipe extends CarpenterRecipe {

	private final float dirt;

	public KitchenBenchRecipe(Common common, ResourceLocation sound, float dirt)
	{
		super(common, sound, false);
		this.dirt = dirt;
	}

	/** How much dirtier the bench gets with each craft, before the cook's skill */
	public float getDirt()
	{
		return dirt;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.KITCHEN_BENCH_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.KITCHEN_BENCH.get();
	}

	public static class Serializer implements RecipeSerializer<KitchenBenchRecipe> {

		private static final MapCodec<KitchenBenchRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Common.mapCodec("kitchen_tier").forGetter(GridRecipe::common),
				ResourceLocation.CODEC.optionalFieldOf("sound", ResourceLocation.withDefaultNamespace("block.wood.step")).forGetter(CarpenterRecipe::getSoundId),
				Codec.FLOAT.optionalFieldOf("dirt", 0F).forGetter(KitchenBenchRecipe::getDirt)
		).apply(instance, KitchenBenchRecipe::new));
		private static final StreamCodec<RegistryFriendlyByteBuf, KitchenBenchRecipe> STREAM_CODEC = StreamCodec.composite(
				Common.STREAM_CODEC, GridRecipe::common,
				ResourceLocation.STREAM_CODEC, CarpenterRecipe::getSoundId,
				ByteBufCodecs.FLOAT, KitchenBenchRecipe::getDirt,
				KitchenBenchRecipe::new);

		@Override
		public MapCodec<KitchenBenchRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, KitchenBenchRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}
	}
}
