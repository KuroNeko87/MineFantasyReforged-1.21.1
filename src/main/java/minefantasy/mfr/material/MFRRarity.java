/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.material;

import net.minecraft.ChatFormatting;
import minefantasy.mfr.item.RarityItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * MineFantasy rarity ladder (1.12.2 constants.Rarity), with its name colours. POOR and UNIQUE are not vanilla rarities;
 * MFR items colour their names themselves ({@link #styleName}).
 */
public enum MFRRarity {
	POOR(-1, ChatFormatting.DARK_GRAY),
	COMMON(0, ChatFormatting.WHITE),
	UNCOMMON(1, ChatFormatting.YELLOW),
	RARE(2, ChatFormatting.AQUA),
	EPIC(3, ChatFormatting.LIGHT_PURPLE),
	UNIQUE(4, ChatFormatting.DARK_GREEN);

	private final int value;
	private final ChatFormatting colour;

	MFRRarity(int value, ChatFormatting colour)
	{
		this.value = value;
		this.colour = colour;
	}

	public int getValue()
	{
		return value;
	}

	public static MFRRarity byValue(int value)
	{
		for (MFRRarity rarity : values())
			if (rarity.value == value)
				return rarity;
		return value > UNIQUE.value ? UNIQUE : POOR;
	}

	public static MFRRarity byName(String name)
	{
		try
		{
			return valueOf(name.toUpperCase());
		}
		catch (IllegalArgumentException e)
		{
			return COMMON;
		}
	}

	public ChatFormatting getColour()
	{
		return colour;
	}

	/** A stack's rarity: MFR's own for MFR items, else the vanilla one */
	public static MFRRarity of(ItemStack stack)
	{
		if (stack.getItem() instanceof RarityItem item)
			return item.getMfrRarity(stack);
		Rarity rarity = stack.getRarity();
		return rarity == Rarity.UNCOMMON ? UNCOMMON : rarity == Rarity.RARE ? RARE : rarity == Rarity.EPIC ? EPIC : COMMON;
	}

	/** An MFR item's name in its rarity's colour (which, set on the name, wins over the vanilla rarity colour) */
	public static Component styleName(ItemStack stack, Component name)
	{
		return stack.getItem() instanceof RarityItem item ? name.copy().withStyle(item.getMfrRarity(stack).colour) : name;
	}

	/** One step up the ladder (1.12.2 bumped the rarity of enchanted items), capped at UNIQUE */
	public MFRRarity next()
	{
		return byValue(Math.min(UNIQUE.value, value + 1));
	}
}
