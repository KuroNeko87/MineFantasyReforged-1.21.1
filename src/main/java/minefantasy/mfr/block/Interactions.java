/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.block;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;

/**
 * 1.21 splits a block's right click into useItemOn (called for each hand, with whatever it holds) and useWithoutItem.
 * MineFantasy's blocks keep their one handler per hand in useItemOn; a result that doesn't use the click lets the held
 * item act, as in 1.20.1, without the empty-hand block interaction.
 */
public final class Interactions {

	private Interactions() {}

	public static ItemInteractionResult item(InteractionResult result)
	{
		return switch (result)
		{
			case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
			case CONSUME -> ItemInteractionResult.CONSUME;
			case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
			case FAIL -> ItemInteractionResult.FAIL;
			case PASS -> ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		};
	}
}
