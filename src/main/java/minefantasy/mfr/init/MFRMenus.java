/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.init;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.menu.AnvilMenu;
import minefantasy.mfr.menu.BigFurnaceMenu;
import minefantasy.mfr.menu.BlastFurnaceMenu;
import minefantasy.mfr.menu.BloomeryMenu;
import minefantasy.mfr.menu.CarpenterMenu;
import minefantasy.mfr.menu.KitchenBenchMenu;
import minefantasy.mfr.menu.CrucibleMenu;
import minefantasy.mfr.menu.QuernMenu;
import minefantasy.mfr.menu.ForgeMenu;
import minefantasy.mfr.menu.ResearchBenchMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Menu types (1.12.2 containers) */
public final class MFRMenus {

	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, MineFantasyReforged.MOD_ID);

	public static final DeferredHolder<MenuType<?>, MenuType<ResearchBenchMenu>> RESEARCH_BENCH = MENUS.register("research_bench",
			() -> IMenuTypeExtension.create(ResearchBenchMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<ForgeMenu>> FORGE = MENUS.register("forge",
			() -> IMenuTypeExtension.create(ForgeMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<AnvilMenu>> ANVIL = MENUS.register("anvil",
			() -> IMenuTypeExtension.create(AnvilMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CarpenterMenu>> CARPENTER = MENUS.register("carpenter_bench",
			() -> IMenuTypeExtension.create(CarpenterMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BloomeryMenu>> BLOOMERY = MENUS.register("bloomery",
			() -> IMenuTypeExtension.create(BloomeryMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> CRUCIBLE = MENUS.register("crucible",
			() -> IMenuTypeExtension.create(CrucibleMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BigFurnaceMenu>> BIG_FURNACE = MENUS.register("big_furnace",
			() -> IMenuTypeExtension.create(BigFurnaceMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BlastFurnaceMenu>> BLAST_FURNACE = MENUS.register("blast_furnace",
			() -> IMenuTypeExtension.create(BlastFurnaceMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<QuernMenu>> QUERN = MENUS.register("quern",
			() -> IMenuTypeExtension.create(QuernMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<KitchenBenchMenu>> KITCHEN_BENCH = MENUS.register("kitchen_bench",
			() -> IMenuTypeExtension.create(KitchenBenchMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<minefantasy.mfr.menu.CrossbowBenchMenu>> CROSSBOW_BENCH = MENUS.register("crossbow_bench",
			() -> IMenuTypeExtension.create(minefantasy.mfr.menu.CrossbowBenchMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<minefantasy.mfr.menu.BombBenchMenu>> BOMB_BENCH = MENUS.register("bomb_bench",
			() -> IMenuTypeExtension.create(minefantasy.mfr.menu.BombBenchMenu::new));

	private MFRMenus() {}
}
