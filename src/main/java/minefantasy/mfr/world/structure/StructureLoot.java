/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/


package minefantasy.mfr.world.structure;

import minefantasy.mfr.MineFantasyReforged;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** Chest loot of the dwarven strongholds (1.12.2 loot_tables/dwarven_tables, here data/minefantasyreforged/loot_table/chests) */
public final class StructureLoot {

	public static final ResourceKey<LootTable> DWARVEN_ARMOURY = table("chests/dwarven_armoury");
	public static final ResourceKey<LootTable> DWARVEN_FORGE = table("chests/dwarven_forge");
	public static final ResourceKey<LootTable> DWARVEN_HOME = table("chests/dwarven_home");
	public static final ResourceKey<LootTable> DWARVEN_HOME_RICH = table("chests/dwarven_home_rich");
	public static final ResourceKey<LootTable> DWARVEN_STUDY = table("chests/dwarven_study");
	public static final ResourceKey<LootTable> DWARVEN_AMMO_BOX = table("chests/dwarven_ammo_box");

	private StructureLoot() {}

	private static ResourceKey<LootTable> table(String path)
	{
		return ResourceKey.create(Registries.LOOT_TABLE, MineFantasyReforged.id(path));
	}
}
