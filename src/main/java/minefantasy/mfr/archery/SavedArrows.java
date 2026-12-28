/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package minefantasy.mfr.archery;

import minefantasy.mfr.util.HurtStage;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.config.MFRConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;


/**
 * 1.12.2 ConfigSpecials "Save Arrows": an arrow or bolt that hits a creature stays in it and drops with its loot.
 * (1.12.2 stored them but its drop code never ran; this does both.) Only arrows that could be picked up count, so
 * creative and Infinity shots don't multiply.
 */
@EventBusSubscriber(modid = MineFantasyReforged.MOD_ID)
public final class SavedArrows {

	private static final String TAG = "MF_StuckArrows";
	private static final int MAX = 32;
	private SavedArrows() {}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onHurt(LivingIncomingDamageEvent event)
	{
		if (!event.getEntity().level().isClientSide)
			HurtStage.add(event, SavedArrows::hurt);
	}

	private static float hurt(LivingEntity target, net.minecraft.world.damagesource.DamageSource source, float amount)
	{
		if (!(source.getDirectEntity() instanceof AbstractArrow arrow) || arrow.pickup != AbstractArrow.Pickup.ALLOWED
				|| !MFRConfig.get(MFRConfig.SAVE_ARROWS))
			return amount;
		ItemStack stack = arrow.getPickupItemStackOrigin().copy();
		if (stack.isEmpty())
			return amount;
		CompoundTag data = target.getPersistentData();
		ListTag list = data.getList(TAG, Tag.TAG_COMPOUND);
		if (list.size() < MAX)
			list.add(stack.save(target.registryAccess()));
		data.put(TAG, list);
		return amount;
	}

	@SubscribeEvent
	public static void onDrops(LivingDropsEvent event)
	{
		LivingEntity dead = event.getEntity();
		CompoundTag data = dead.getPersistentData();
		if (!data.contains(TAG))
			return;
		for (Tag tag : data.getList(TAG, Tag.TAG_COMPOUND))
		{
			ItemStack stack = ItemStack.parseOptional(dead.registryAccess(), (CompoundTag) tag);
			if (!stack.isEmpty())
				event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5D, dead.getZ(), stack));
		}
		data.remove(TAG);
	}
}
