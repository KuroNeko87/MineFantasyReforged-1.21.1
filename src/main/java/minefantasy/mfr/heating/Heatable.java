/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.heating;

import minefantasy.mfr.config.MFRConfig;
import minefantasy.mfr.init.MFRComponents;
import minefantasy.mfr.init.MFRItems;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Heating rules and the hot item NBT (1.12.2 api.heating.Heatable). The NBT keys are the 1.12.2 ones.
 * <p>
 * What can be heated: anything a metal material is made from (ingots), items listed in the
 * {@code minefantasyreforged/heatables} data (bars and hunks take their material's temperatures, rivets have fixed
 * ones). The workable temperature is the material's melting point, unstable is 1.5x that.
 */
public final class Heatable {

	public static final int FORGE_MAXIMUM_METAL_HEAT = 5000;
	/** 1.12.2 Heatable.requiresHeating: heatable items must be hot to be worked on the anvil */
	public static final boolean REQUIRES_HEATING = true;

	/** Workable and unstable temperatures */
	public record Stats(int workable, int unstable) {}

	private Heatable() {}

	@Nullable
	public static Stats getStats(ItemStack stack)
	{
		if (stack.isEmpty() || stack.is(MFRItems.HOT_ITEM.get()))
			return null;
		SmithingData.HeatableEntry entry = SmithingData.getHeatable(stack);
		if (entry != null)
		{
			if (!entry.fromMaterial())
				return new Stats(entry.workable(), entry.unstable());
			return statsFor(MaterialHelper.getMain(stack));
		}
		for (CustomMaterial material : CustomMaterialRegistry.getList(CustomMaterialType.METAL_MATERIAL))
			if (material.isHeatable() && material.isMadeFrom(stack))
				return statsFor(material);
		return null;
	}

	@Nullable
	private static Stats statsFor(CustomMaterial material)
	{
		if (!material.isHeatable())
			return null;
		int[] stats = material.getHeatableStats();
		return new Stats(stats[0], stats[1]);
	}

	public static boolean canHeat(ItemStack stack)
	{
		return getStats(stack) != null;
	}

	// ------------------------------------------------------------------ hot items

	public static boolean isHot(ItemStack stack)
	{
		return !stack.isEmpty() && stack.is(MFRItems.HOT_ITEM.get());
	}

	/**
	 * Wraps a heatable item in a hot item (temperature 0, the forge raises it). Items that can't be heated are
	 * returned unchanged unless {@code ignoreStats}, which anvil outputs use: they show no temperature.
	 */
	public static ItemStack createHot(ItemStack item, boolean ignoreStats)
	{
		Stats stats = getStats(item);
		if (stats == null && !ignoreStats)
			return item;
		ItemStack hot = new ItemStack(MFRItems.HOT_ITEM.get(), item.getCount());
		ItemStack saved = item.copy();
		saved.setCount(1);
		hot.set(MFRComponents.HEAT.get(), new MFRComponents.Heat(saved, 0, stats != null ? stats.workable() : 0,
				stats != null ? stats.unstable() : 0, stats != null, false));
		return hot;
	}

	public static ItemStack createHot(ItemStack item, int temperature)
	{
		ItemStack hot = createHot(item, true);
		setTemperature(hot, temperature);
		return hot;
	}

	/** The item inside a hot item (count 1), or EMPTY */
	public static ItemStack getContents(ItemStack hot)
	{
		MFRComponents.Heat heat = hot.get(MFRComponents.HEAT.get());
		if (!isHot(hot) || heat == null)
			return ItemStack.EMPTY;
		return heat.contents().copy();
	}

	/** The cold item with the hot stack's count */
	public static ItemStack cool(ItemStack hot)
	{
		ItemStack cold = getContents(hot);
		if (!cold.isEmpty())
			cold.setCount(hot.getCount());
		return cold;
	}

	/** Unwraps a hot item, leaves anything else as it is */
	public static ItemStack unwrap(ItemStack stack)
	{
		if (!isHot(stack))
			return stack;
		ItemStack contents = getContents(stack);
		return contents.isEmpty() ? stack : contents;
	}

	public static int getTemperature(ItemStack stack)
	{
		MFRComponents.Heat heat = stack.get(MFRComponents.HEAT.get());
		return isHot(stack) && heat != null ? heat.temperature() : 0;
	}

	public static void setTemperature(ItemStack stack, int temperature)
	{
		MFRComponents.Heat heat = stack.get(MFRComponents.HEAT.get());
		stack.set(MFRComponents.HEAT.get(), heat != null ? heat.withTemperature(temperature)
				: new MFRComponents.Heat(ItemStack.EMPTY, temperature, 0, 0, false, false));
	}

	public static int getWorkable(ItemStack stack)
	{
		MFRComponents.Heat heat = stack.get(MFRComponents.HEAT.get());
		return isHot(stack) && heat != null ? heat.workable() : 0;
	}

	public static int getUnstable(ItemStack stack)
	{
		MFRComponents.Heat heat = stack.get(MFRComponents.HEAT.get());
		return isHot(stack) && heat != null ? heat.unstable() : 0;
	}

	public static boolean showsTemperature(ItemStack stack)
	{
		MFRComponents.Heat heat = stack.get(MFRComponents.HEAT.get());
		return heat != null && heat.display();
	}

	/** 0 nothing, 1 workable, 2 unstable */
	public static int getStage(ItemStack stack)
	{
		if (!isHot(stack))
			return 0;
		int temperature = getTemperature(stack);
		if (temperature > getUnstable(stack))
			return 2;
		if (temperature > getWorkable(stack))
			return 1;
		return 0;
	}

	/** Cold items are always "workable"; hot ones only between their workable and unstable temperatures */
	public static boolean isWorkable(ItemStack stack)
	{
		return !isHot(stack) || getStage(stack) == 1;
	}

	/**
	 * The cold item after quenching.
	 *
	 * @param hazard 0 for a trough, percent durability lost otherwise (hardcore quench)
	 */
	public static ItemStack quench(ItemStack hot, float hazard)
	{
		ItemStack cold = cool(hot);
		if (MFRConfig.get(MFRConfig.HARDCORE_QUENCH) && hazard > 0 && cold.isDamageableItem())
			cold.setDamageValue((int) (cold.getMaxDamage() * Math.min(99F, hazard) / 100F));
		return cold;
	}

	/** Heat colour of a hot item: white when cold, through yellow and red as it heats (1.12.2 getColorIntFromItemStack) */
	public static int getHeatColour(ItemStack stack)
	{
		double percent = getTemperature(stack) / (double) FORGE_MAXIMUM_METAL_HEAT * 100D;
		int red = 255;
		int green = greenOnHeat(percent);
		int blue = blueOnHeat(percent);
		if (getTemperature(stack) > 0 && blue <= 80)
			blue = 80;
		return (red << 16) | (green << 8) | blue;
	}

	private static int greenOnHeat(double percent)
	{
		if (percent <= 0)
			return 255;
		percent = Math.min(100, percent);
		if (percent <= 55)
			return (int) (255 - ((255 / 55) * percent));
		return (int) ((255 / 55) * (percent - 55));
	}

	private static int blueOnHeat(double percent)
	{
		if (percent <= 0)
			return 255;
		percent = Math.min(100, percent);
		if (percent <= 55)
			return (int) (255 - ((255 / 55) * percent));
		return 0;
	}
}
