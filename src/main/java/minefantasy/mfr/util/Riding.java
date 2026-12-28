/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 1.21 seats riders by attachment points. MFR's vehicles kept their 1.20.1 heights (a riding offset above the
 * vehicle, and a player sat 0.35 below that): this gives the attachment point that puts a rider at the same height.
 */
public final class Riding {

	/** 1.20.1 Player.getMyRidingOffset */
	private static final double PLAYER_RIDING_OFFSET = -0.35D;

	private Riding() {}

	public static Vec3 attachment(Entity vehicle, Entity passenger, double ridingOffset)
	{
		double own = passenger instanceof Player ? PLAYER_RIDING_OFFSET + passenger.getVehicleAttachmentPoint(vehicle).y : 0D;
		return new Vec3(0D, ridingOffset + own, 0D);
	}
}
