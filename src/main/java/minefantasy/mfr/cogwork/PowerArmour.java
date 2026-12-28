/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.cogwork;

import minefantasy.mfr.util.HurtStage;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.init.MFREntities;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

/**
 * Wearing a cogwork suit (1.12.2 PowerArmour and its hooks in CombatMechanics): the suit takes blows for its
 * wearer, and a powered suit adds 3 to its wearer's punches.
 */
@EventBusSubscriber(modid = MineFantasyReforged.MOD_ID)
public final class PowerArmour {

	private PowerArmour() {}

	public static CogworkEntity getSuit(Entity user)
	{
		return user.getVehicle() instanceof CogworkEntity suit ? suit : null;
	}

	public static boolean isWearing(Entity user)
	{
		return getSuit(user) != null;
	}

	public static boolean isPowered(Entity user)
	{
		CogworkEntity suit = getSuit(user);
		return suit != null && suit.isPowered();
	}

	/** Before worn armour: the suit's plating comes first */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onHurt(LivingIncomingDamageEvent event)
	{
		HurtStage.add(event, PowerArmour::hurt);
	}

	private static float hurt(LivingEntity victim, DamageSource source, float amount)
	{
		CogworkEntity suit = getSuit(victim);
		if (suit != null && !victim.level().isClientSide)
			amount = suit.absorb(victim, source, amount);
		if (source.getEntity() instanceof Player attacker && source.getDirectEntity() == attacker && isPowered(attacker))
			amount += 3F;
		return amount;
	}

	@EventBusSubscriber(modid = MineFantasyReforged.MOD_ID)
	public static final class Attributes {

		private Attributes() {}

		@SubscribeEvent
		public static void register(EntityAttributeCreationEvent event)
		{
			event.put(MFREntities.COGWORK.get(), CogworkEntity.createAttributes().build());
		}
	}
}
