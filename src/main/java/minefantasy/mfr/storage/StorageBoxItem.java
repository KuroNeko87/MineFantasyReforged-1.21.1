/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.storage;

import net.minecraft.world.item.Item;
import minefantasy.mfr.client.storage.StorageBoxRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/** A storage box's item, drawn with its model and keeping what it held (1.12.2 ItemBlockAmmoBox) */
public class StorageBoxItem extends WoodDecorItem {

	public StorageBoxItem(Block block, Properties properties)
	{
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag)
	{
		super.appendHoverText(stack, context, tooltip, flag);
		CompoundTag blockEntity = stack.getOrDefault(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
		if (context.registries() != null && blockEntity.contains("storage") && blockEntity.getInt("stock") > 0)
			tooltip.add(ItemStack.parseOptional(context.registries(), blockEntity.getCompound("storage")).getHoverName().copy()
					.append(" x" + blockEntity.getInt("stock")).withStyle(ChatFormatting.GRAY));
	}

}
