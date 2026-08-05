package vswe.stevescarts.screen;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.PacketDistributor;

import vswe.stevescarts.entity.network.ModuleMessageC2SPayload;
import vswe.stevescarts.entity.network.ModuleMessageS2CPayload;

/**
 * Base menu replacing Cotton's {@code SyncedGuiDescription}. Provides three cross-cutting facilities the
 * concrete cart/assembler menus rely on:
 *
 * <ul>
 *   <li>a per-tick <b>ticker</b> list stepped from {@link #broadcastChanges()} (server-only push hook,
 *       replacing Cotton's {@code sendContentUpdates});</li>
 *   <li>a per-side <b>message bus</b> (replacing Cotton {@code ScreenNetworking}) keyed by
 *       {@code (moduleId, channel)}; {@code moduleId == -1} denotes a menu-level channel (assembler);</li>
 *   <li>the client/server dispatch glue invoked by {@code StevesCartsPayloads} once it has resolved the
 *       open menu by {@code containerId}.</li>
 * </ul>
 */
public abstract class StevesCartsMenu extends AbstractContainerMenu {

	private final java.util.List<Runnable> tickers = new ObjectArrayList<>();
	private final Map<Long, Consumer<RegistryFriendlyByteBuf>> serverReceivers = new HashMap<>();
	private final Map<Long, Consumer<RegistryFriendlyByteBuf>> clientReceivers = new HashMap<>();

	/** Set by the concrete subclass from {@code inv.player.level().isClientSide}; consulted by {@code ModulePanel}. */
	protected boolean clientSide;

	protected StevesCartsMenu(MenuType<?> type, int id) {
		super(type, id);
	}

	// ------------------------------------------------------------------ tickers

	public void addTicker(Runnable r) {
		tickers.add(r);
	}

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		// server-only: ServerPlayer pumps this each tick while the menu is open.
		for (Runnable r : tickers) {
			r.run();
		}
	}

	// ------------------------------------------------------------------ routing key

	static long key(int moduleId, ResourceLocation ch) {
		return ((long) moduleId << 32) ^ (ch.hashCode() & 0xFFFFFFFFL);
	}

	// ------------------------------------------------------------------ receiver registration (both sides)

	public void receiveServer(int moduleId, ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> h) {
		serverReceivers.put(key(moduleId, ch), h);
	}

	public void receiveClient(int moduleId, ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> h) {
		clientReceivers.put(key(moduleId, ch), h);
	}

	// ------------------------------------------------------------------ sends

	/** CLIENT &rarr; SERVER (widget click); invoked on the client. */
	public void sendToServer(int moduleId, ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> w) {
		PacketDistributor.sendToServer(ModuleMessageC2SPayload.of(containerId, moduleId, ch, w));
	}

	/** SERVER &rarr; CLIENT (ticker / seat update); invoked on the server, targets the viewing player. */
	public void sendToClient(ServerPlayer viewer, int moduleId, ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> w) {
		if (viewer != null) {
			PacketDistributor.sendToPlayer(viewer, ModuleMessageS2CPayload.of(containerId, moduleId, ch, w));
		}
	}

	// ------------------------------------------------------------------ handlers (invoked by the payload handlers)

	public void handleServer(int moduleId, ResourceLocation ch, RegistryFriendlyByteBuf b) {
		Consumer<RegistryFriendlyByteBuf> h = serverReceivers.get(key(moduleId, ch));
		if (h != null) {
			h.accept(b);
		}
	}

	public void handleClient(int moduleId, ResourceLocation ch, RegistryFriendlyByteBuf b) {
		Consumer<RegistryFriendlyByteBuf> h = clientReceivers.get(key(moduleId, ch));
		if (h != null) {
			h.accept(b);
		}
	}

	// ------------------------------------------------------------------ side helper

	/** {@code true} on the client dist (the menu was built against a client-side level). */
	public boolean viewerLevelIsClient() {
		return clientSide;
	}

	/** The player who opened this menu server-side, for server&rarr;client ticker sends; {@code null} on the client. */
	public abstract ServerPlayer viewer();

	@Override
	public abstract net.minecraft.world.item.ItemStack quickMoveStack(Player player, int index);
}
