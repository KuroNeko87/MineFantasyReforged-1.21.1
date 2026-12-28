/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.item;

import minefantasy.mfr.material.MFRRarity;
import net.minecraft.world.item.ItemStack;

/**
 * An item whose rarity depends on the stack (its material, enchantment or contents). 1.21 keeps rarity in a fixed
 * component, so these items colour their name with {@link MFRRarity#styleName} instead.
 */
public interface RarityItem {

	MFRRarity getMfrRarity(ItemStack stack);
}
