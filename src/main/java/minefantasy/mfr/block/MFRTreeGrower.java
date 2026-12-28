/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.block;

import minefantasy.mfr.MineFantasyReforged;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

/** Grows the data driven {@code minefantasyreforged:<wood>_tree} configured feature */
public final class MFRTreeGrower {

	private MFRTreeGrower() {}

	public static TreeGrower of(String wood)
	{
		return new TreeGrower(MineFantasyReforged.MOD_ID + ":" + wood, Optional.empty(),
				Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, MineFantasyReforged.id(wood + "_tree"))), Optional.empty());
	}
}
