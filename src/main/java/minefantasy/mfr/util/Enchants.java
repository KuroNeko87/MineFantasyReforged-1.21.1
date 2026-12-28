/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Enchantment levels by key: 1.21 enchantments are datapack entries, read off the stack's enchantments component */
public final class Enchants {

	private Enchants() {}

	/** The highest level on the entity's equipment that the enchantment applies from */
	public static int level(LivingEntity entity, ResourceKey<Enchantment> key)
	{
		return entity.level().registryAccess().lookup(Registries.ENCHANTMENT).flatMap(registry -> registry.get(key))
				.map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity)).orElse(0);
	}

	/** Looting of whoever dealt the killing blow */
	public static int looting(DamageSource source)
	{
		return source.getEntity() instanceof LivingEntity killer ? level(killer, Enchantments.LOOTING) : 0;
	}

	public static int level(ItemStack stack, ResourceKey<Enchantment> key)
	{
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet())
			if (entry.getKey().is(key))
				return entry.getIntValue();
		return 0;
	}
}
