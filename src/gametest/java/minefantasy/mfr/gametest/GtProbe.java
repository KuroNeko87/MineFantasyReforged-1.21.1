/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port) - GameTests (development only, never in the release jar)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.gametest;

import minefantasy.mfr.MineFantasyReforged;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.HandlerThread;

/**
 * Calibration for the thread tests: a test-only payload whose handler records the thread it runs on, without
 * queueing (it runs on the network thread). Gt.receiveOffThread is only trusted when this payload, delivered the same
 * way, is handled on the delivering thread. Optional, so it never blocks a connection.
 */
@EventBusSubscriber(modid = MineFantasyReforged.MOD_ID)
public final class GtProbe {

	static volatile boolean registered;
	static volatile String lastThread;

	private GtProbe() {}

	@SubscribeEvent
	public static void register(RegisterPayloadHandlersEvent event)
	{
		event.registrar("1").optional().executesOn(HandlerThread.NETWORK).playToServer(Probe.TYPE, Probe.STREAM_CODEC, Probe::handle);
		registered = true;
	}

	public record Probe() implements CustomPacketPayload {

		public static final Type<Probe> TYPE = new Type<>(MineFantasyReforged.id("gt_probe"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Probe> STREAM_CODEC = StreamCodec.unit(new Probe());

		@Override
		public Type<Probe> type()
		{
			return TYPE;
		}

		/** Runs where NeoForge dispatches it: never queued */
		void handle(IPayloadContext context)
		{
			lastThread = Thread.currentThread().getName();
		}
	}
}
