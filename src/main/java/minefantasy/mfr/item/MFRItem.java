/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.item;

import net.minecraft.network.chat.Component;
import minefantasy.mfr.material.MFRRarity;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** 1.12.2 ItemBaseMFR: a plain item with an MFR rarity (POOR and UNIQUE included) */
public class MFRItem extends Item implements RarityItem {

	protected final MFRRarity mfrRarity;

	public MFRItem(Properties properties)
	{
		this(properties, MFRRarity.COMMON);
	}

	public MFRItem(Properties properties, MFRRarity rarity)
	{
		super(properties);
		this.mfrRarity = rarity;
	}

	@Override
	public MFRRarity getMfrRarity(ItemStack stack)
	{
		return MaterialHelper.getRarity(stack, mfrRarity);
	}

	@Override
	public Component getName(ItemStack stack)
	{
		return MFRRarity.styleName(stack, super.getName(stack));
	}
}
