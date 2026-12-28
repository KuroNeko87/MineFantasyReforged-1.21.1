/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package minefantasy.mfr.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * 1.12.2 ConfigHardcore "Weaken Basic items" (MineFantasyItems.weakenItems): vanilla tools and armour keep their
 * recipes but wear out almost at once, so MineFantasy's own gear is the way forward. 1.21 keeps durability in the
 * items' default components, changed here at startup (the config option needs a restart).
 */
public final class WeakVanillaItems {

	private WeakVanillaItems() {}

	public static void apply(ModifyDefaultComponentsEvent event)
	{
		set(event, 5, Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_SWORD, Items.WOODEN_HOE);
		set(event, 10, Items.STONE_PICKAXE, Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_SWORD, Items.STONE_HOE);
		set(event, 25, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_SWORD, Items.IRON_HOE);
		set(event, 1, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_SWORD, Items.GOLDEN_HOE);
		set(event, 100, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_SWORD, Items.DIAMOND_HOE);
		tenth(event, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS,
				Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
				Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
				Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
	}

	private static void set(ModifyDefaultComponentsEvent event, int durability, Item... items)
	{
		for (Item item : items)
			setMaxDamage(event, item, durability);
	}

	private static void tenth(ModifyDefaultComponentsEvent event, Item... items)
	{
		for (Item item : items)
			setMaxDamage(event, item, maxDamage(item) / 10 + 1);
	}

	private static int maxDamage(Item item)
	{
		return item.components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
	}

	private static void setMaxDamage(ModifyDefaultComponentsEvent event, Item item, int durability)
	{
		if (maxDamage(item) > 0)
			event.modify(item, patch -> patch.set(DataComponents.MAX_DAMAGE, durability));
	}
}
