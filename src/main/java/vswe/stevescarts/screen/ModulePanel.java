package vswe.stevescarts.screen;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.screen.widget.FilteredSlot;
import vswe.stevescarts.screen.widget.Widget;

/**
 * Module-scoped builder replacing Cotton's {@code WPlainPanel}. Each {@code Configurable} module receives a
 * fresh panel, writes widgets/slots in <b>panel-local</b> coordinates exactly as it did with Cotton, and
 * reports its measured size via {@link #setSize}. Because the two-row flow layout can only fix a panel's
 * origin <i>after</i> measuring every panel, slot creation is <b>buffered</b>: {@link #commit(int, int)}
 * (called by {@link CartMenu} once the origin is known) bakes the origin into widget coordinates and
 * contributes the real vanilla {@link Slot}s to the menu.
 *
 * <p>{@code configure()} runs on both dists: slots are buffered identically (vanilla requires matching slot
 * lists), receivers register into both side maps (only the matching side fires), and widgets are built on
 * both sides though their {@code render} is only ever invoked client-side.</p>
 */
public final class ModulePanel {

	private final CartMenu menu;
	private final int moduleId;

	private int originX;
	private int originY;
	private int width;
	private int height;

	private final List<Widget> widgets = new ObjectArrayList<>();
	private final List<SlotSpec> slotSpecs = new ObjectArrayList<>();

	private record SlotSpec(Container inv, int index, int x, int y, @Nullable Predicate<ItemStack> filter, boolean allowInsert) {
	}

	public ModulePanel(CartMenu menu, int moduleId) {
		this.menu = menu;
		this.moduleId = moduleId;
	}

	// ------------------------------------------------------------------ layout (mirrors panel.add / setSize)

	public <W extends Widget> W add(W w, int x, int y) {
		w.setBounds(x, y, w.getWidth(), w.getHeight());
		widgets.add(w);
		return w;
	}

	public <W extends Widget> W add(W w, int x, int y, int cw, int ch) {
		w.setBounds(x, y, cw, ch);
		widgets.add(w);
		return w;
	}

	public void setSize(int w, int h) {
		this.width = w;
		this.height = h;
		// Constrain labels to the panel width (from each label's x) so long module names scale to fit
		// instead of overlapping the neighbouring panel. Pure arithmetic — safe on the server too.
		for (Widget widget : widgets) {
			if (widget instanceof vswe.stevescarts.screen.widget.Label label) {
				label.setMaxWidth(Math.max(0, w - widget.getX()));
			}
		}
	}

	// ------------------------------------------------------------------ slots (buffered until origin fixed)

	/**
	 * Buffers a module slot at panel-relative {@code (x,y)}. The returned slot is a lightweight accessor
	 * sharing the backing container + index (its coordinates are only finalized on the menu's committed
	 * copy); modules use it for content queries, never for positioning.
	 */
	public Slot addSlot(Container inv, int index, int x, int y, @Nullable Predicate<ItemStack> filter, boolean allowInsert) {
		slotSpecs.add(new SlotSpec(inv, index, x, y, filter, allowInsert));
		return new FilteredSlot(inv, index, x, y, filter, allowInsert);
	}

	// ------------------------------------------------------------------ networking (module-scoped)

	public void sendToServer(ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> w) {
		menu.sendToServer(moduleId, ch, w);
	}

	public void receiveOnServer(ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> h) {
		menu.receiveServer(moduleId, ch, h);
	}

	public void receiveOnClient(ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> h) {
		menu.receiveClient(moduleId, ch, h);
	}

	/** Server-initiated push to the viewing player (e.g. {@code seat_update}). No-op unless server-side. */
	public void sendToClient(ResourceLocation ch, Consumer<RegistryFriendlyByteBuf> w) {
		menu.sendToClient(menu.viewer(), moduleId, ch, w);
	}

	public void addTicker(Runnable r) {
		menu.addTicker(r);
	}

	// ------------------------------------------------------------------ accessors

	public CartMenu getMenu() {
		return menu;
	}

	public int getModuleId() {
		return moduleId;
	}

	public boolean isServer() {
		return !menu.viewerLevelIsClient();
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public int getOriginX() {
		return originX;
	}

	public int getOriginY() {
		return originY;
	}

	public List<Widget> getWidgets() {
		return widgets;
	}

	// ------------------------------------------------------------------ commit

	/**
	 * Called by {@link CartMenu} once the flow layout has fixed this panel's origin. Bakes the origin into
	 * every widget's coordinates and contributes the real vanilla slots to the menu at their final position.
	 */
	public void commit(int originX, int originY) {
		this.originX = originX;
		this.originY = originY;
		for (Widget w : widgets) {
			w.offset(originX, originY);
		}
		for (SlotSpec s : slotSpecs) {
			menu.addModuleSlot(new FilteredSlot(s.inv(), s.index(), s.x() + originX, s.y() + originY, s.filter(), s.allowInsert()));
		}
	}
}
