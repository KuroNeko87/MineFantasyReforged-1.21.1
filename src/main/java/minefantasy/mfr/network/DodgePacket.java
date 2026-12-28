/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.stamina.StaminaEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

/** Client -> server: the player dodged; 0 back, 1 left, -1 right (1.12.2 DodgeCommandPacket) */
public record DodgePacket(int direction) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {

	public static final Type<DodgePacket> TYPE = new Type<>(minefantasy.mfr.MineFantasyReforged.id("dodge"));

	@Override
	public Type<DodgePacket> type()
	{
		return TYPE;
	}


	public void encode(FriendlyByteBuf buf)
	{
		buf.writeByte(direction);
	}

	public static DodgePacket decode(FriendlyByteBuf buf)
	{
		return new DodgePacket(Math.max(-1, Math.min(1, buf.readByte())));
	}

	public void handle(net.neoforged.neoforge.network.handling.IPayloadContext context)
	{
		ServerPlayer player = context.player() instanceof ServerPlayer sp ? sp : null;
		if (player != null && !player.hasDisconnected())   // R4-03: never change a disconnected player
			StaminaEvents.onDodge(player, direction);
	}
}
