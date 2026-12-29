/*=============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port) - GameTests (development only, never in the release jar)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import minefantasy.mfr.MineFantasyReforged;
import minefantasy.mfr.network.MFRNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.CommonListenerCookie;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.UUID;

/**
 * Shared GameTest helpers. Every result is also logged with the marker "[mfr-gt]" so tools/verify/verify-mfr.ps1 can
 * list passes and failures (docs/TEST_MATRIX.md, GameTests). {@link #check} reports a test: any problem fails it. Every
 * test is required; there are no expected failures (since R5).
 * Expected values come from the 1.12.2 source (cited per test), never from the port's own code or data.
 */
public final class Gt {

	public static final Logger LOG = LoggerFactory.getLogger("MFR-GameTest");

	private Gt() {}

	public static void check(GameTestHelper helper, String test, List<String> problems, String summary)
	{
		if (problems.isEmpty())
		{
			LOG.info("[mfr-gt] PASS {} ({})", test, summary);
			helper.succeed();
			return;
		}
		for (String problem : problems)
			LOG.warn("[mfr-gt] FAIL {}: {}", test, problem);
		helper.fail(test + ": " + problems.size() + " problem(s), first: " + problems.get(0));
	}

	/**
	 * A server player that is really in the world, with a connection backed by an embedded channel and NeoForge's
	 * payload setup for game tests, so mod payloads can be sent to it and received from it. Remove it with
	 * {@link #remove} when the test is done.
	 */
	public static ServerPlayer serverPlayer(GameTestHelper helper)
	{
		ServerLevel level = helper.getLevel();
		ServerPlayer player = join(level, "mfr-gt-player");
		// The GameTest world's default game mode is creative, which the stamina system and item handouts skip
		player.setGameMode(GameType.SURVIVAL);
		// whatever the login handed out (the research book) is not part of any test
		player.getInventory().clearContent();
		Vec3 pos = helper.absoluteVec(new Vec3(2.5, 1, 2.5));
		player.teleportTo(level, pos.x, pos.y, pos.z, 0F, 0F);
		drainOutbound(player);
		return player;
	}

	/** A player joining through an embedded channel; what the server sends stays in the channel's outbound queue */
	public static ServerPlayer join(ServerLevel level, String name)
	{
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
		ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		NetworkRegistry.configureMockConnection(connection);
		level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
		return player;
	}

	public static boolean connected(ServerPlayer player)
	{
		return player.connection.getConnection().isConnected();
	}

	/** A real disconnect, as when the client's connection closes (saves and removes the player) */
	public static void disconnect(ServerPlayer player)
	{
		player.connection.onDisconnect(new net.minecraft.network.DisconnectionDetails(Component.literal("mfr-gt disconnect")));
	}

	public static EmbeddedChannel channel(ServerPlayer player)
	{
		return (EmbeddedChannel) player.connection.getConnection().channel();
	}

	/**
	 * Delivers a client-to-server mod payload the way Netty does: through the player's connection, from a thread that
	 * is not the server thread, while the server thread waits here. NeoForge then dispatches it exactly as for a real
	 * client (after decoding, which the embedded channel leaves out). A handler that runs on the main thread cannot
	 * have changed anything when this returns; one that works directly has already done it.
	 *
	 * @return what the delivering thread threw, or null
	 */
	public static Throwable receiveOffThread(ServerPlayer player, CustomPacketPayload message)
	{
		return receiveRawOffThread(player, new ServerboundCustomPayloadPacket(message));
	}

	public static Throwable receiveRawOffThread(ServerPlayer player, Packet<?> packet)
	{
		EmbeddedChannel channel = channel(player);
		AtomicReference<Throwable> thrown = new AtomicReference<>();
		Thread thread = new Thread(() -> {
			try
			{
				// the embedded event loop may only queue the read: run it here, on this thread, as Netty would
				channel.writeInbound(packet);
				channel.runPendingTasks();
			}
			catch (Throwable t)
			{
				thrown.set(t);
			}
		}, "mfr-gt-netty");
		thread.start();
		try
		{
			thread.join(10_000L);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
		if (thread.isAlive())
			return new IllegalStateException("delivering thread still running after 10 s");
		return thrown.get();
	}

	/**
	 * A client-to-server payload whose bytes the decoder refuses: decodes them on a thread that is not the server
	 * thread, as Netty does, and hands the failure to the connection the way Netty's pipeline does (which disconnects
	 * the sender). The embedded channel has no decoder of its own, so the payload's decoder is called directly.
	 *
	 * @return what the decoder threw, or null if it accepted the bytes
	 */
	public static Throwable receiveUndecodableOffThread(ServerPlayer player, java.util.function.Supplier<?> decode)
	{
		EmbeddedChannel channel = channel(player);
		Connection connection = player.connection.getConnection();
		AtomicReference<Throwable> thrown = new AtomicReference<>();
		Thread thread = new Thread(() -> {
			try
			{
				decode.get();
			}
			catch (Throwable t)
			{
				thrown.set(t);
				connection.exceptionCaught(channel.pipeline().context(connection), new io.netty.handler.codec.DecoderException(t));
				channel.runPendingTasks();
			}
		}, "mfr-gt-netty");
		thread.start();
		try
		{
			thread.join(10_000L);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
		return thrown.get();
	}

	/**
	 * Harness self-check for the thread tests: delivers the test-only probe packet the same way and confirms Forge
	 * handled it on the delivering thread. If not, a thread test would prove nothing, so it must fail as a harness
	 * problem instead of reporting a result.
	 *
	 * @return null when off-thread delivery works, otherwise what went wrong
	 */
	public static String offThreadDeliveryProblem(ServerPlayer player)
	{
		if (!GtProbe.registered)
			return "probe payload not registered";
		GtProbe.lastThread = null;
		Throwable thrown = receiveRawOffThread(player, new ServerboundCustomPayloadPacket(new GtProbe.Probe()));
		if (thrown != null)
			return "probe delivery threw " + thrown;
		if (!"mfr-gt-netty".equals(GtProbe.lastThread))
			return "probe handled on thread " + GtProbe.lastThread + ", not on the delivering thread";
		return null;
	}

	/** Everything the server sent this player since the last call */
	public static List<Object> drainOutbound(ServerPlayer player)
	{
		EmbeddedChannel channel = channel(player);
		channel.runPendingTasks();
		List<Object> out = new ArrayList<>();
		Object message;
		while ((message = channel.readOutbound()) != null)
			out.add(message);
		return out;
	}

	/** Index of a mod payload's type in {@link MFRNetwork#TYPES}, or -1 for any other packet */
	public static int mfrIndex(Object packet)
	{
		CustomPacketPayload payload = packet instanceof ClientboundCustomPayloadPacket out ? out.payload()
				: packet instanceof ServerboundCustomPayloadPacket in ? in.payload() : null;
		return payload == null ? -1 : MFRNetwork.TYPES.indexOf(payload.type());
	}

	/** Index of this payload's type in {@link MFRNetwork#TYPES}; -1 if it isn't registered */
	public static int indexOf(CustomPacketPayload message)
	{
		return MFRNetwork.TYPES.indexOf(message.type());
	}

	/** A loaded recipe's id (1.21 recipes don't hold it themselves) */
	public static net.minecraft.resources.ResourceLocation recipeId(GameTestHelper helper, net.minecraft.world.item.crafting.Recipe<?> recipe)
	{
		for (net.minecraft.world.item.crafting.RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes())
			if (holder.value() == recipe)
				return holder.id();
		return null;
	}

	public static void remove(ServerPlayer player)
	{
		player.getServer().getPlayerList().remove(player);
	}

	public static boolean near(float actual, float expected)
	{
		return Math.abs(actual - expected) <= 1.0E-4F * Math.max(1F, Math.abs(expected));
	}
}
