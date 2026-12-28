/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.client.ClientPacketHandlers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;

import java.util.function.Supplier;

/** Server -> client: the whole {@link minefantasy.mfr.knowledge.PlayerData} of the receiving player */
public record SyncPlayerDataPacket(CompoundTag data) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {

	public static final Type<SyncPlayerDataPacket> TYPE = new Type<>(minefantasy.mfr.MineFantasyReforged.id("sync_player_data"));

	@Override
	public Type<SyncPlayerDataPacket> type()
	{
		return TYPE;
	}


	public void encode(FriendlyByteBuf buf)
	{
		buf.writeNbt(data);
	}

	public static SyncPlayerDataPacket decode(FriendlyByteBuf buf)
	{
		CompoundTag tag = buf.readNbt();
		return new SyncPlayerDataPacket(tag != null ? tag : new CompoundTag());
	}

	public void handle(net.neoforged.neoforge.network.handling.IPayloadContext context)
	{
		if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
			ClientPacketHandlers.syncPlayerData(data);
	}
}
