/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.stamina.ClientStamina;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

/** Server -> client: the receiving player's stamina bar, fat and eat delay */
public record StaminaSyncPacket(float value, float max, float bonus, float flash, float fat, float eatDelay) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {

	public static final Type<StaminaSyncPacket> TYPE = new Type<>(minefantasy.mfr.MineFantasyReforged.id("stamina_sync"));

	@Override
	public Type<StaminaSyncPacket> type()
	{
		return TYPE;
	}


	public void encode(FriendlyByteBuf buf)
	{
		buf.writeFloat(value);
		buf.writeFloat(max);
		buf.writeFloat(bonus);
		buf.writeFloat(flash);
		buf.writeFloat(fat);
		buf.writeFloat(eatDelay);
	}

	public static StaminaSyncPacket decode(FriendlyByteBuf buf)
	{
		return new StaminaSyncPacket(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat());
	}

	/** Close enough not to bother resending (flashing restarts always resend) */
	public boolean similar(StaminaSyncPacket other)
	{
		return Math.abs(value - other.value) < 0.05F && max == other.max && bonus == other.bonus && (flash > 0) == (other.flash > 0)
				&& flash <= other.flash && Math.abs(fat - other.fat) < 1F && (eatDelay > 0) == (other.eatDelay > 0) && eatDelay <= other.eatDelay;
	}

	public void handle(net.neoforged.neoforge.network.handling.IPayloadContext context)
	{
		ClientStamina.value = value;
		ClientStamina.max = max;
		ClientStamina.bonus = bonus;
		ClientStamina.flash = flash;
		ClientStamina.fat = fat;
		ClientStamina.eatDelay = eatDelay;
	}
}
