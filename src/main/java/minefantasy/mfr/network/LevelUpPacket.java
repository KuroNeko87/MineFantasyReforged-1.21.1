/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.network;

import minefantasy.mfr.client.ClientPacketHandlers;
import minefantasy.mfr.knowledge.Skill;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;

import java.util.function.Supplier;

/** Server -> client: play the level up chime and print "Your artisanry skill has increased to 5" */
public record LevelUpPacket(Skill skill, int level) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {

	public static final Type<LevelUpPacket> TYPE = new Type<>(minefantasy.mfr.MineFantasyReforged.id("level_up"));

	@Override
	public Type<LevelUpPacket> type()
	{
		return TYPE;
	}


	public void encode(FriendlyByteBuf buf)
	{
		buf.writeEnum(skill);
		buf.writeVarInt(level);
	}

	public static LevelUpPacket decode(FriendlyByteBuf buf)
	{
		return new LevelUpPacket(buf.readEnum(Skill.class), buf.readVarInt());
	}

	public void handle(net.neoforged.neoforge.network.handling.IPayloadContext context)
	{
		if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
			ClientPacketHandlers.levelUp(skill, level);
	}
}
