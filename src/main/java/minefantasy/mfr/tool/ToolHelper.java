/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.tool;

import minefantasy.mfr.init.MFRComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Crafting tool queries and the craft quality NBT (1.12.2 util.ToolHelper). NBT keys are unchanged from 1.12.2:
 * {@code MFCraftQuality} (0-200, 100 normal), {@code MF_Inferior} (true inferior, false superior) and
 * {@code mfr_crafted_by_name}.
 */
public final class ToolHelper {

	private static final DecimalFormat FORMAT = new DecimalFormat("#.##");

	private ToolHelper() {}

	/** Empty hand is HANDS, anything that isn't an MFR tool is OTHER */
	public static Tool getToolType(ItemStack stack)
	{
		if (stack.isEmpty())
			return Tool.HANDS;
		if (stack.getItem() instanceof IToolMFR tool)
			return tool.getToolType(stack);
		ExternalTools.ToolEntry external = ExternalTools.tool(stack);   // other mods' items mapped by datapacks (R3-01)
		return external != null ? external.tool() : Tool.OTHER;
	}

	public static int getCrafterTier(ItemStack stack)
	{
		if (stack.getItem() instanceof IToolMFR tool)
			return tool.getCrafterTier(stack);
		ExternalTools.ToolEntry external = ExternalTools.tool(stack);
		return external != null ? external.tier() : 0;
	}

	public static float getCrafterEfficiency(ItemStack stack)
	{
		if (stack.getItem() instanceof IToolMFR tool)
			return tool.getCrafterEfficiency(stack);
		ExternalTools.ToolEntry external = ExternalTools.tool(stack);
		return external != null ? external.efficiency() : 1F;
	}

	public static boolean isToolSufficient(ItemStack held, Tool needed, int tier)
	{
		return getToolType(held) == needed && getCrafterTier(held) >= tier;
	}

	// ------------------------------------------------------------------ quality

	/** 100 is normal, 0-200 */
	public static float getQuality(ItemStack stack)
	{
		Float quality = stack.get(MFRComponents.QUALITY.get());
		if (stack.getMaxStackSize() == 1 && quality != null)
			return quality;
		return 100F;
	}

	public static void setQuality(ItemStack stack, float quality)
	{
		if (stack.getMaxStackSize() == 1)
			stack.set(MFRComponents.QUALITY.get(), quality);
	}

	/** Durability after the inferior/superior trait and the craft quality (1.12.2 setDuraOnQuality) */
	public static int applyQuality(ItemStack stack, int durability)
	{
		Boolean inferior = stack.get(MFRComponents.INFERIOR.get());
		if (inferior != null)
			durability = inferior ? durability / 2 : durability * 2;
		float quality = getQuality(stack);
		if (quality > 100)
			durability += (int) (durability / 100F * (quality - 100));
		if (quality < 100)
			durability -= (int) (durability * 0.75F / 100F * (100F - quality));
		return Math.max(1, durability);
	}

	/** Dig/craft speed after the trait and quality (1.12.2 modifyDigOnQuality) */
	public static float applyQuality(ItemStack stack, float speed)
	{
		Boolean inferior = stack.get(MFRComponents.INFERIOR.get());
		if (inferior != null)
			speed = inferior ? speed / 1.25F : speed * 1.25F;
		float quality = getQuality(stack);
		if (quality > 100)
			speed += speed * 0.5F / 100F * (quality - 100);
		if (quality < 100)
			speed -= speed * 0.5F / 100F * (100F - quality);
		return speed;
	}

	// ------------------------------------------------------------------ tooltips

	/** Crafting tool, tier and efficiency lines (1.12.2 showCrafterTooltip) */
	public static void addCrafterLines(ItemStack stack, List<Component> tooltip)
	{
		Tool tool = getToolType(stack);
		if (tool == Tool.HANDS || tool == Tool.OTHER)
			return;
		tooltip.add(Component.translatable("attribute.mfcrafttool.name").append(": ").append(tool.getDisplayName())
				.withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("attribute.mfcrafttier.name").append(": " + getCrafterTier(stack))
				.withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("attribute.mfcrafteff.name").append(": " + FORMAT.format(getCrafterEfficiency(stack)))
				.withStyle(ChatFormatting.GRAY));
	}

	/** Inferior/superior and "crafted by" lines (1.12.2 MFREventHandler tooltip event) */
	public static void addCraftLines(ItemStack stack, List<Component> tooltip)
	{
		Boolean inferior = stack.get(MFRComponents.INFERIOR.get());
		if (inferior != null)
			tooltip.add(inferior
					? Component.translatable("attribute.inferior.name").withStyle(ChatFormatting.RED)
					: Component.translatable("attribute.superior.name").withStyle(ChatFormatting.GREEN));
		String craftedBy = stack.get(MFRComponents.CRAFTED_BY.get());
		if (craftedBy != null)
			tooltip.add(Component.translatable("attribute.mfcraftedbyname.name").append(": " + craftedBy)
					.withStyle(ChatFormatting.GRAY));
	}
}
