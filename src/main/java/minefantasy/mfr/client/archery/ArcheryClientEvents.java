/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.client.archery;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.archery.CrossbowItem;
import minefantasy.mfr.archery.MFRBowItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.LayeredDraw;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

/**
 * Bow and scope zoom, and the scope overlay (1.12.2 HudHandler onBowFOV, MineFantasyHUD renderScope). Vanilla only
 * zooms for its own bow.
 */
@EventBusSubscriber(modid = MineFantasyReforged.MOD_ID, value = Dist.CLIENT)
public final class ArcheryClientEvents implements LayeredDraw.Layer {

	private static final ResourceLocation SCOPE = MineFantasyReforged.id("textures/gui/scopes/scope_basic.png");

	private ArcheryClientEvents() {}

	@SubscribeEvent
	public static void register(RegisterGuiLayersEvent event)
	{
		event.registerBelow(VanillaGuiLayers.HOTBAR, minefantasy.mfr.MineFantasyReforged.id("crossbow_scope"), new ArcheryClientEvents());
		NeoForge.EVENT_BUS.addListener(ArcheryClientEvents::onFov);
	}

	private static void onFov(ComputeFovModifierEvent event)
	{
		Player player = event.getPlayer();
		ItemStack used = player.getUseItem();
		if (!player.isUsingItem() || used.isEmpty())
			return;
		if (used.getItem() instanceof MFRBowItem bow)
		{
			float pull = Math.min(1F, bow.getPull(used, player));
			event.setNewFovModifier(event.getFovModifier() * (1F - pull * pull * 0.15F));
		}
		else if (used.getItem() instanceof CrossbowItem crossbow && crossbow.isAiming(used, player) && crossbow.getZoom(used) > 0F)
			event.setNewFovModifier(1F - crossbow.getZoom(used));
		else if (used.getItem() instanceof minefantasy.mfr.gadget.SpyglassItem spyglass)
			// 1.12.2 zoomed to a field of view of 1 - zoom, which at full length was nothing at all
			event.setNewFovModifier(Math.max(0.1F, 1F - spyglass.getZoom(used)));
	}

	private static float scopeZoom(LocalPlayer player)
	{
		ItemStack used = player.getUseItem();
		return used.getItem() instanceof CrossbowItem crossbow && crossbow.isAiming(used, player) ? crossbow.getZoom(used) : 0F;
	}

	/** The scope's crosshairs */
	@Override
	public void render(GuiGraphics graphics, DeltaTracker delta)
	{
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		float partialTick = delta.getGameTimeDeltaPartialTick(false);
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.options.hideGui || !minecraft.options.getCameraType().isFirstPerson() || scopeZoom(player) <= 0.1F)
			return;
		int x = width / 2 - 128;
		int y = height / 2 - 128;
		RenderSystem.enableBlend();
		graphics.blit(SCOPE, x, y, 0, 0, 256, 256);
		RenderSystem.disableBlend();
	}
}
