/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.bomb;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * What a bomb, mine or exploding arrow is made of (1.12.2 EnumCasingType, EnumFillingType, EnumFuseType,
 * EnumPowderType and the item NBT): the casing scales damage, range and weight, the filling sets the base blast,
 * the fuse its delay and the powder adds punch. Stored on the item under the 1.12.2 NBT keys.
 */
public record Explosive(Casing casing, Filling filling, Fuse fuse, Powder powder, boolean sticky) {

	public static final String CASING = "casing_type";
	public static final String FILLING = "filling_type";
	public static final String FUSE = "fuse_type";
	public static final String POWDER = "powder_type";
	public static final String STICKY = "stickyBomb";

	public enum Casing {
		CRUDE("crude", 0.5F, 3F, 1F),
		CERAMIC("ceramic", 1F, 5F, 1F),
		IRON("iron", 1.5F, 4F, 2F),
		OBSIDIAN("obsidian", 2F, 4F, 1.5F),
		CRYSTAL("crystal", 1.5F, 5F, 0.75F);

		public final String name;
		public final float damage;
		public final float range;
		public final float weight;

		Casing(String name, float damage, float range, float weight)
		{
			this.name = name;
			this.damage = damage;
			this.range = range;
			this.weight = weight;
		}

		public static Casing of(String name)
		{
			for (Casing value : values())
				if (value.name.equals(name))
					return value;
			return CERAMIC;
		}
	}

	public enum Filling {
		BASIC("basic", 24F, 1F),
		SHRAPNEL("shrapnel", 32F, 1F),
		FIRE("fire", 40F, 1F);

		public final String name;
		public final float damage;
		public final float range;

		Filling(String name, float damage, float range)
		{
			this.name = name;
			this.damage = damage;
			this.range = range;
		}

		public static Filling of(String name)
		{
			for (Filling value : values())
				if (value.name.equals(name))
					return value;
			return BASIC;
		}
	}

	public enum Fuse {
		BASIC("basic", 30),
		LONG("long", 60);

		public final String name;
		/** Ticks */
		public final int time;

		Fuse(String name, int time)
		{
			this.name = name;
			this.time = time;
		}

		/** 1.12.2 looked for "long_fuse" while the long fuse wrote "long", so long fuses never worked: both count */
		public static Fuse of(String name)
		{
			return "long".equals(name) || "long_fuse".equals(name) ? LONG : BASIC;
		}
	}

	public enum Powder {
		BLACK("black_powder", 1F, 1F),
		ADVANCED("advanced_black_powder", 1.5F, 1F);

		public final String name;
		public final float damage;
		public final float range;

		Powder(String name, float damage, float range)
		{
			this.name = name;
			this.damage = damage;
			this.range = range;
		}

		public static Powder of(String name)
		{
			return ADVANCED.name.equals(name) ? ADVANCED : BLACK;
		}
	}

	public static Explosive of(ItemStack stack)
	{
		minefantasy.mfr.init.MFRComponents.ExplosiveParts parts = stack.get(minefantasy.mfr.init.MFRComponents.EXPLOSIVE.get());
		if (parts == null)
			return new Explosive(Casing.CERAMIC, Filling.BASIC, Fuse.BASIC, Powder.BLACK, false);
		return new Explosive(Casing.of(parts.casing()), Filling.of(parts.filling()), Fuse.of(parts.fuse()),
				Powder.of(parts.powder()), parts.sticky());
	}

	public ItemStack write(ItemStack stack)
	{
		stack.set(minefantasy.mfr.init.MFRComponents.EXPLOSIVE.get(), new minefantasy.mfr.init.MFRComponents.ExplosiveParts(casing.name, filling.name, fuse.name, powder.name, sticky));
		return stack;
	}

	/** Blast damage at the centre */
	public float getDamage()
	{
		return (int) (filling.damage * casing.damage * powder.damage);
	}

	/** Blast radius in blocks */
	public float getRange()
	{
		return filling.range * casing.range * powder.range;
	}

	public int getFuseTime()
	{
		return fuse.time + (sticky ? 20 : 0);
	}

	/** Exploding arrows and bolts carry half a charge and no casing (1.12.2 EntityArrowMFR) */
	public float getArrowDamage()
	{
		return (int) (filling.damage * powder.damage * 0.5F);
	}

	public float getArrowRange()
	{
		return filling.range * powder.range * 0.5F;
	}

	public boolean isUncommon()
	{
		return filling == Filling.FIRE || casing == Casing.OBSIDIAN || casing == Casing.CRYSTAL;
	}
}
