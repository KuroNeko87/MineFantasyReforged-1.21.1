/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.blockentity;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.items.IItemHandler;

import javax.annotation.Nullable;

/**
 * A block entity that hands its inventory to hoppers and pipes. 1.20.1 answered Forge's ITEM_HANDLER capability in
 * getCapability; NeoForge 1.21.1 registers block capabilities once per type (MFRBlockEntities.registerCapabilities).
 */
public interface ItemHandlerHost {

	@Nullable
	IItemHandler getItemHandler(@Nullable Direction side);
}
