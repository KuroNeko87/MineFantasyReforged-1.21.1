/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.init;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.item.IMaterialItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Creative tabs (1.12.2 MineFantasyTabs). One tab per {@link MFRTab} that has items; material items list one stack per
 * material, like 1.12.2 getSubItems.
 */
public final class MFRTabs {

	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MineFantasyReforged.MOD_ID);

	private static final Map<MFRTab, DeferredHolder<CreativeModeTab, CreativeModeTab>> CREATED = new EnumMap<>(MFRTab.class);

	static
	{
		// Touch the registries so every item knows its tab before the tabs are created
		MFRBlocks.BLOCKS.getEntries();
		MFRItems.ITEMS.getEntries();
		for (MFRTab tab : MFRTab.values())
			if (MFRItems.hasTab(tab))
				CREATED.put(tab, create(tab));
	}

	private MFRTabs() {}

	private static DeferredHolder<CreativeModeTab, CreativeModeTab> create(MFRTab tab)
	{
		List<DeferredHolder<Item, ? extends Item>> items = MFRItems.inTab(tab);
		return TABS.register(tab.getId(), () -> CreativeModeTab.builder()
				.title(Component.translatable("itemGroup." + MineFantasyReforged.MOD_ID + "." + tab.getId()))
				.icon(() -> icon(items.get(0).get()))
				.displayItems((params, output) -> {
					for (DeferredHolder<Item, ? extends Item> object : items)
					{
						Item item = object.get();
						if (item instanceof IMaterialItem materialItem)
							materialItem.fillVariants(output::accept);
						else
							output.accept(item);
					}
				})
				.build());
	}

	private static ItemStack icon(Item item)
	{
		ItemStack[] first = {new ItemStack(item)};
		if (item instanceof IMaterialItem materialItem)
			materialItem.fillVariants(stack -> {
				if (first[0].getComponentsPatch().isEmpty())
					first[0] = stack;
			});
		return first[0];
	}
}
