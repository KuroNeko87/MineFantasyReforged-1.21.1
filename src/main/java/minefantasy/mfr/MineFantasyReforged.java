/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr;

import minefantasy.mfr.config.MFRConfig;
import minefantasy.mfr.init.MFRBlockEntities;
import minefantasy.mfr.init.MFRBlocks;
import minefantasy.mfr.init.MFREntities;
import minefantasy.mfr.init.MFRItems;
import minefantasy.mfr.init.MFRMenus;
import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.init.MFRSounds;
import minefantasy.mfr.init.MFRTabs;
import minefantasy.mfr.init.MFRWorldgen;
import minefantasy.mfr.knowledge.KnowledgeRegistry;
import minefantasy.mfr.knowledge.PlayerDataEvents;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.network.MFRNetwork;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MineFantasyReforged.MOD_ID)
public class MineFantasyReforged {

	public static final String MOD_ID = "minefantasyreforged";
	public static final Logger LOG = LoggerFactory.getLogger("MineFantasyReforged");

	public MineFantasyReforged(IEventBus modBus, net.neoforged.fml.ModContainer container)
	{
		MFRConfig.register(container);
		// Custom materials are data (JSON) but have to be known before items exist: same as 1.12.2 preInit
		CustomMaterialRegistry.load();
		KnowledgeRegistry.load();

		minefantasy.mfr.init.MFRComponents.COMPONENTS.register(modBus);
		minefantasy.mfr.armour.MFRArmourMaterials.ARMOR_MATERIALS.register(modBus);
		MFRBlocks.BLOCKS.register(modBus);
		MFRItems.ITEMS.register(modBus);
		MFRTabs.TABS.register(modBus);
		MFRRecipes.register(modBus);
		MFRWorldgen.register(modBus);
		MFRSounds.SOUNDS.register(modBus);
		MFRBlockEntities.BLOCK_ENTITIES.register(modBus);
		MFRMenus.MENUS.register(modBus);
		MFREntities.ENTITIES.register(modBus);
		minefantasy.mfr.knowledge.PlayerData.ATTACHMENTS.register(modBus);
		minefantasy.mfr.advancement.MFRTriggers.TRIGGERS.register(modBus);
		modBus.addListener(MFRBlockEntities::registerCapabilities);
		modBus.addListener(MFRNetwork::register);
		modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) ->
				event.enqueueWork(() -> {
					minefantasy.mfr.archery.ArcheryDispensers.register();
					minefantasy.mfr.bomb.BombDispensers.register();
				}));
		modBus.addListener((net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) -> {
			if (minefantasy.mfr.config.MFRConfig.get(minefantasy.mfr.config.MFRConfig.WEAK_VANILLA_ITEMS))
				minefantasy.mfr.item.WeakVanillaItems.apply(event);
		});

	}

	public static ResourceLocation id(String path)
	{
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
