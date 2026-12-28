/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.archery;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * Dispensers shoot MFR arrows and bolts like vanilla arrows (1.12.2 registered the same behaviour); the arrow comes
 * from {@link MFRArrowItem#asProjectile}
 */
public final class ArcheryDispensers {

	private ArcheryDispensers() {}

	public static void register()
	{
		for (Item item : BuiltInRegistries.ITEM)
			if (item instanceof MFRArrowItem)
				DispenserBlock.registerProjectileBehavior(item);
	}
}
