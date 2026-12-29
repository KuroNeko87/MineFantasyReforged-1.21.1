/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.knowledge.PlayerData;
import net.minecraft.server.level.ServerPlayer;

/** The mod's packet channel (1.12.2 NetworkHandler) */
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class MFRNetwork {

	/** The payload protocol version: both sides must match (1.20.1's channel version 4) */
	private static final String VERSION = "4";

	/** The payload types in registration order (diagnostics and the GameTests) */
	public static final java.util.List<CustomPacketPayload.Type<?>> TYPES = new java.util.ArrayList<>();

	private MFRNetwork() {}

	/** Mod bus: RegisterPayloadHandlersEvent. Handlers run on the main thread (1.20.1 consumerMainThread). */
	public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event)
	{
		net.neoforged.neoforge.network.registration.PayloadRegistrar registrar = event.registrar(VERSION);
		TYPES.clear();
		TYPES.addAll(java.util.List.of(SyncPlayerDataPacket.TYPE, LevelUpPacket.TYPE, ResearchPurchasePacket.TYPE, StaminaSyncPacket.TYPE,
				BalancePacket.TYPE, DodgePacket.TYPE, RemoveOffhandPacket.TYPE, minefantasy.mfr.heating.SmithingData.SyncPacket.TYPE,
				minefantasy.mfr.armour.ArmourWeights.SyncPacket.TYPE, minefantasy.mfr.tool.ExternalTools.SyncPacket.TYPE,
				minefantasy.mfr.material.CustomMaterialRegistry.SyncPacket.TYPE));
		registrar.playToClient(SyncPlayerDataPacket.TYPE, codec(SyncPlayerDataPacket::encode, SyncPlayerDataPacket::decode), SyncPlayerDataPacket::handle);
		registrar.playToClient(LevelUpPacket.TYPE, codec(LevelUpPacket::encode, LevelUpPacket::decode), LevelUpPacket::handle);
		registrar.playToServer(ResearchPurchasePacket.TYPE, codec(ResearchPurchasePacket::encode, ResearchPurchasePacket::decode), ResearchPurchasePacket::handle);
		registrar.playToClient(StaminaSyncPacket.TYPE, codec(StaminaSyncPacket::encode, StaminaSyncPacket::decode), StaminaSyncPacket::handle);
		registrar.playToClient(BalancePacket.TYPE, codec(BalancePacket::encode, BalancePacket::decode), BalancePacket::handle);
		registrar.playToServer(DodgePacket.TYPE, codec(DodgePacket::encode, DodgePacket::decode), DodgePacket::handle);
		registrar.playToServer(RemoveOffhandPacket.TYPE, codec(RemoveOffhandPacket::encode, RemoveOffhandPacket::decode), RemoveOffhandPacket::handle);
		registrar.playToClient(minefantasy.mfr.heating.SmithingData.SyncPacket.TYPE,
				codec(minefantasy.mfr.heating.SmithingData.SyncPacket::encode, minefantasy.mfr.heating.SmithingData.SyncPacket::decode),
				minefantasy.mfr.heating.SmithingData.SyncPacket::handle);
		registrar.playToClient(minefantasy.mfr.armour.ArmourWeights.SyncPacket.TYPE,
				codec(minefantasy.mfr.armour.ArmourWeights.SyncPacket::encode, minefantasy.mfr.armour.ArmourWeights.SyncPacket::decode),
				minefantasy.mfr.armour.ArmourWeights.SyncPacket::handle);
		registrar.playToClient(minefantasy.mfr.tool.ExternalTools.SyncPacket.TYPE,
				codec(minefantasy.mfr.tool.ExternalTools.SyncPacket::encode, minefantasy.mfr.tool.ExternalTools.SyncPacket::decode),
				minefantasy.mfr.tool.ExternalTools.SyncPacket::handle);
		registrar.playToClient(minefantasy.mfr.material.CustomMaterialRegistry.SyncPacket.TYPE,
				codec(minefantasy.mfr.material.CustomMaterialRegistry.SyncPacket::encode, minefantasy.mfr.material.CustomMaterialRegistry.SyncPacket::decode),
				minefantasy.mfr.material.CustomMaterialRegistry.SyncPacket::handle);
	}

	/** The packets keep their 1.20.1 encode/decode methods; the stream codec calls them */
	public static <T extends CustomPacketPayload> StreamCodec<RegistryFriendlyByteBuf, T> codec(
			java.util.function.BiConsumer<T, RegistryFriendlyByteBuf> encoder, java.util.function.Function<RegistryFriendlyByteBuf, T> decoder)
	{
		return StreamCodec.of((buf, packet) -> encoder.accept(packet, buf), decoder::apply);
	}

	public static void sendTo(ServerPlayer player, CustomPacketPayload packet)
	{
		net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, packet);
	}

	public static void sendToServer(CustomPacketPayload packet)
	{
		net.neoforged.neoforge.network.PacketDistributor.sendToServer(packet);
	}

	/** Sends the player's skills and research to their client (1.12.2 PlayerData.sync) */
	public static void syncPlayerData(ServerPlayer player)
	{
		sendTo(player, new SyncPlayerDataPacket(PlayerData.get(player).save()));
	}
}
