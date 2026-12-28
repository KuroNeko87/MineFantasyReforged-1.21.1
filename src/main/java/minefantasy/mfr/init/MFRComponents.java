/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.init;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import minefantasy.mfr.MineFantasyReforged;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * MineFantasy's item data (1.20.1: item NBT; the legacy key of each is named for the datapack result converter,
 * {@link minefantasy.mfr.recipe.ItemResults}). Every component is saved and synced; values are immutable, so an
 * item's data is changed by setting a new value.
 */
public final class MFRComponents {

	public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(net.minecraft.core.registries.Registries.DATA_COMPONENT_TYPE, MineFantasyReforged.MOD_ID);

	/** The item's materials (1.20.1 "mf_custom_materials": {"main_material", "haft_material"}) */
	public record Materials(Optional<String> main, Optional<String> haft) {

		public static final Materials NONE = new Materials(Optional.empty(), Optional.empty());
		public static final Codec<Materials> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.optionalFieldOf("main_material").forGetter(Materials::main),
				Codec.STRING.optionalFieldOf("haft_material").forGetter(Materials::haft)
		).apply(instance, Materials::new));
		public static final StreamCodec<ByteBuf, Materials> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), Materials::main,
				ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), Materials::haft,
				Materials::new);
	}

	/**
	 * A hot item (1.20.1 "mf_heatable_*"): the item inside, its temperature, the workable and unstable temperatures,
	 * whether the temperature is shown, and whether it came out of a bloomery ("bloomery").
	 */
	public record Heat(ItemStack contents, int temperature, int workable, int unstable, boolean display, boolean bloomery) {

		public static final Codec<Heat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				ItemStack.OPTIONAL_CODEC.optionalFieldOf("item", ItemStack.EMPTY).forGetter(Heat::contents),
				Codec.INT.optionalFieldOf("temperature", 0).forGetter(Heat::temperature),
				Codec.INT.optionalFieldOf("workable", 0).forGetter(Heat::workable),
				Codec.INT.optionalFieldOf("unstable", 0).forGetter(Heat::unstable),
				Codec.BOOL.optionalFieldOf("display", false).forGetter(Heat::display),
				Codec.BOOL.optionalFieldOf("bloomery", false).forGetter(Heat::bloomery)
		).apply(instance, Heat::new));
		public static final StreamCodec<RegistryFriendlyByteBuf, Heat> STREAM_CODEC = StreamCodec.composite(
				ItemStack.OPTIONAL_STREAM_CODEC, Heat::contents,
				ByteBufCodecs.VAR_INT, Heat::temperature,
				ByteBufCodecs.VAR_INT, Heat::workable,
				ByteBufCodecs.VAR_INT, Heat::unstable,
				ByteBufCodecs.BOOL, Heat::display,
				ByteBufCodecs.BOOL, Heat::bloomery,
				Heat::new);

		public Heat withTemperature(int value)
		{
			return new Heat(contents, value, workable, unstable, display, bloomery);
		}

		public Heat withBloomery(boolean value)
		{
			return new Heat(contents, temperature, workable, unstable, display, value);
		}
	}

	/** Bomb, mine and exploding arrow make-up (1.20.1 "casing_type", "filling_type", "fuse_type", "powder_type", "stickyBomb") */
	public record ExplosiveParts(String casing, String filling, String fuse, String powder, boolean sticky) {

		public static final Codec<ExplosiveParts> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Codec.STRING.optionalFieldOf("casing", "").forGetter(ExplosiveParts::casing),
				Codec.STRING.optionalFieldOf("filling", "").forGetter(ExplosiveParts::filling),
				Codec.STRING.optionalFieldOf("fuse", "").forGetter(ExplosiveParts::fuse),
				Codec.STRING.optionalFieldOf("powder", "").forGetter(ExplosiveParts::powder),
				Codec.BOOL.optionalFieldOf("sticky", false).forGetter(ExplosiveParts::sticky)
		).apply(instance, ExplosiveParts::new));
		public static final StreamCodec<ByteBuf, ExplosiveParts> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.STRING_UTF8, ExplosiveParts::casing,
				ByteBufCodecs.STRING_UTF8, ExplosiveParts::filling,
				ByteBufCodecs.STRING_UTF8, ExplosiveParts::fuse,
				ByteBufCodecs.STRING_UTF8, ExplosiveParts::powder,
				ByteBufCodecs.BOOL, ExplosiveParts::sticky,
				ExplosiveParts::new);
	}

	/** Crafting quality, 1.20.1 "MFCraftQuality" */
	public static final Supplier<DataComponentType<Float>> QUALITY = COMPONENTS.registerComponentType("quality",
			builder -> builder.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
	/** Inferior (true) or superior (false) forging, 1.20.1 "MF_Inferior"; absent = neither */
	public static final Supplier<DataComponentType<Boolean>> INFERIOR = COMPONENTS.registerComponentType("inferior",
			builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
	/** Who crafted it, 1.20.1 "mfr_crafted_by_name" */
	public static final Supplier<DataComponentType<String>> CRAFTED_BY = COMPONENTS.registerComponentType("crafted_by",
			builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
	public static final Supplier<DataComponentType<Materials>> MATERIALS = COMPONENTS.registerComponentType("materials",
			builder -> builder.persistent(Materials.CODEC).networkSynchronized(Materials.STREAM_CODEC));
	public static final Supplier<DataComponentType<Heat>> HEAT = COMPONENTS.registerComponentType("heat",
			builder -> builder.persistent(Heat.CODEC).networkSynchronized(Heat.STREAM_CODEC));
	public static final Supplier<DataComponentType<ExplosiveParts>> EXPLOSIVE = COMPONENTS.registerComponentType("explosive",
			builder -> builder.persistent(ExplosiveParts.CODEC).networkSynchronized(ExplosiveParts.STREAM_CODEC));
	/** An item held inside: tongs (1.20.1 "Held"/"Saved"), filled moulds ("MF_HeldItem"), loaded crossbow ammo ("MF_LoadedAmmo") */
	public static final Supplier<DataComponentType<ItemStack>> HELD_ITEM = COMPONENTS.registerComponentType("held_item",
			builder -> builder.persistent(ItemStack.CODEC).networkSynchronized(ItemStack.STREAM_CODEC));
	/** Crossbow parts by slot name, 1.20.1 "MF_CrossbowParts" */
	public static final Supplier<DataComponentType<java.util.Map<String, String>>> CROSSBOW_PARTS = COMPONENTS.registerComponentType("crossbow_parts",
			builder -> builder.persistent(Codec.unboundedMap(Codec.STRING, Codec.STRING))
					.networkSynchronized(ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8)));
	/** The crossbow action in progress ("reload"/"fire"), 1.20.1 "MF_ActionInUse" */
	public static final Supplier<DataComponentType<String>> CROSSBOW_ACTION = COMPONENTS.registerComponentType("crossbow_action",
			builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
	/** The wall a climbing pick holds on to, 1.20.1 "MF_HeldPos" */
	public static final Supplier<DataComponentType<BlockPos>> CLIMB_POS = COMPONENTS.registerComponentType("climb_pos",
			builder -> builder.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
	/** Spyglass zoom mode 0-2, 1.20.1 "mode" */
	public static final Supplier<DataComponentType<Integer>> SPYGLASS_MODE = COMPONENTS.registerComponentType("spyglass_mode",
			builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
	/** Bites taken from a multi-bite food, 1.20.1 "bites" */
	public static final Supplier<DataComponentType<Integer>> BITES = COMPONENTS.registerComponentType("bites",
			builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

	private MFRComponents() {}

	/** Sets or (null) removes a component */
	public static <T> void set(ItemStack stack, Supplier<DataComponentType<T>> type, T value)
	{
		if (value == null)
			stack.remove(type.get());
		else
			stack.set(type.get(), value);
	}

	public static <T> void update(ItemStack stack, Supplier<DataComponentType<T>> type, T fallback, UnaryOperator<T> change)
	{
		stack.set(type.get(), change.apply(stack.getOrDefault(type.get(), fallback)));
	}
}
