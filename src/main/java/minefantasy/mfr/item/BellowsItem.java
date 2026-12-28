/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.item;

import minefantasy.mfr.client.bench.BellowsRenderer;
import minefantasy.mfr.material.MFRRarity;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Bellows item, drawn with the animated block model */
public class BellowsItem extends MFRBlockItem {

	public BellowsItem(Block block, Properties properties)
	{
		super(block, properties, MFRRarity.COMMON);
	}

}
