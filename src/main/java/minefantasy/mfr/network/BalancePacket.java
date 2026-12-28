/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.stamina.Balance;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

/** Server -> client: the player's swing threw their aim off by this much */
public record BalancePacket(float balance) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {

	public static final Type<BalancePacket> TYPE = new Type<>(minefantasy.mfr.MineFantasyReforged.id("balance"));

	@Override
	public Type<BalancePacket> type()
	{
		return TYPE;
	}


	public void encode(FriendlyByteBuf buf)
	{
		buf.writeFloat(balance);
	}

	public static BalancePacket decode(FriendlyByteBuf buf)
	{
		return new BalancePacket(buf.readFloat());
	}

	public void handle(net.neoforged.neoforge.network.handling.IPayloadContext context)
	{
		Balance.receive(balance);
	}
}
