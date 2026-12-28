/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.util;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * MFR's damage pipeline (parries, power attacks, armour, the cogwork suit) works on a hit that has got past the hurt
 * cooldown and shields, before vanilla armour. NeoForge 1.21 has no event there; the armour reduction step is that
 * point, so listeners registered from {@link LivingIncomingDamageEvent} run from it, in the order they were added
 * (their event priority), each on the previous one's amount. Vanilla armour then applies to the result.
 */
public final class HurtStage {

	@FunctionalInterface
	public interface Listener {

		/** @return the damage to go on with */
		float onHurt(LivingEntity target, DamageSource source, float amount);
	}

	private static final Map<DamageContainer, List<Listener>> LISTENERS = new WeakHashMap<>();

	private HurtStage() {}

	public static void add(LivingIncomingDamageEvent event, Listener listener)
	{
		DamageContainer container = event.getContainer();
		List<Listener> listeners = LISTENERS.get(container);
		if (listeners == null)
		{
			List<Listener> list = new ArrayList<>();
			LISTENERS.put(container, list);
			LivingEntity target = event.getEntity();
			container.addModifier(DamageContainer.Reduction.ARMOR, (c, reduction) -> apply(target, c, reduction, list));
			listeners = list;
		}
		listeners.add(listener);
	}

	private static float apply(LivingEntity target, DamageContainer container, float reduction, List<Listener> listeners)
	{
		float before = container.getNewDamage();
		float amount = before;
		for (Listener listener : listeners)
			amount = listener.onHurt(target, container.getSource(), amount);
		if (amount == before)
			return reduction;
		if (amount <= 0F)
			return before;
		DamageSource source = container.getSource();
		float after = source.is(DamageTypeTags.BYPASSES_ARMOR) ? amount
				: CombatRules.getDamageAfterAbsorb(target, amount, source, target.getArmorValue(), (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
		return before - after;
	}
}
