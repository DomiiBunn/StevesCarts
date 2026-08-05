package vswe.stevescarts.screen;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.StevesCartsMenus;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.Configurable;

/**
 * Modular-cart menu (ports Cotton's {@code CartHandler}). Aggregates every {@link Configurable} module into a
 * {@link ModulePanel}, flows the panels into two horizontal rows (400&nbsp;px budget, spacing&nbsp;5, row&nbsp;1
 * centred &mdash; the original two-{@code WBox} algorithm), then appends the player inventory below.
 *
 * <p>Because a panel's origin can only be fixed <i>after</i> every panel has been measured, layout runs in
 * three phases: (1) a measuring pass that {@code configure()}s each panel and reads its size; (2) origin
 * assignment; (3) {@link ModulePanel#commit(int, int)} which bakes origins and contributes the vanilla slots.</p>
 */
public class CartMenu extends StevesCartsMenu {

	/** Virtual layout width budget from the original (row break threshold + centring reference). */
	public static final int IMAGE_WIDTH = 400;
	private static final int PLAYER_INV_WIDTH = 162;

	private final CartEntity cart;
	private final List<ModulePanel> panels = new ObjectArrayList<>();
	private ServerPlayer opener;

	private int moduleSlotCount;
	private int invX;
	private int invLabelY;
	private int imageHeight;

	/** CLIENT: resolve the entity from the spawn buffer. */
	public CartMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
		this(id, inv, (CartEntity) inv.player.level().getEntity(buf.readInt()));
	}

	/** SERVER + shared. */
	public CartMenu(int id, Inventory inv, CartEntity cart) {
		super(StevesCartsMenus.CART.get(), id);
		this.cart = cart;
		this.clientSide = inv.player.level().isClientSide;
		if (inv.player instanceof ServerPlayer sp) {
			this.opener = sp;
		}
		layoutModules(inv, cart);
		this.moduleSlotCount = this.slots.size();
		addPlayerInventory(inv);
		cart.onScreenOpen();
	}

	// ------------------------------------------------------------------ layout

	private void layoutModules(Inventory inv, CartEntity cart) {
		List<Configurable> configurables = cart.getModules().stream()
				.filter(Configurable.class::isInstance)
				.map(Configurable.class::cast)
				.filter(c -> !c.shouldSkip())
				.toList();

		List<ModulePanel> row1 = new ObjectArrayList<>();
		List<ModulePanel> row2 = new ObjectArrayList<>();
		int totalWidth = 0;
		boolean useRow2 = false;
		for (Configurable configurable : configurables) {
			int moduleId = ((vswe.stevescarts.module.CartModule) configurable).getId();
			ModulePanel panel = new ModulePanel(this, moduleId);
			configurable.configure(panel, this, inv.player);
			if (panel.getWidth() + totalWidth > IMAGE_WIDTH) {
				useRow2 = true;
			}
			totalWidth += panel.getWidth() + 5;
			(useRow2 ? row2 : row1).add(panel);
		}

		int row1W = rowWidth(row1, 5);
		int row2W = rowWidth(row2, 4);
		int vbWidth = Math.max(row1W, row2W);
		int row1H = rowHeight(row1);
		int row2H = rowHeight(row2);
		int row1StartX = (vbWidth - row1W) / 2;
		int row2Y = row1H + (row2.isEmpty() ? 0 : 4);

		// verticalBox is added at (20, 30) inside the root panel (== GUI coords).
		int cx = row1StartX;
		for (ModulePanel panel : row1) {
			panel.commit(20 + cx, 30);
			cx += panel.getWidth() + 5;
			panels.add(panel);
		}
		cx = 0;
		for (ModulePanel panel : row2) {
			panel.commit(20 + cx, 30 + row2Y);
			cx += panel.getWidth() + 4;
			panels.add(panel);
		}

		int moduleBottom = 30 + (row2.isEmpty() ? row1H : row2Y + row2H);
		this.invLabelY = Math.max(100, moduleBottom + 6);
	}

	private static int rowWidth(List<ModulePanel> row, int spacing) {
		if (row.isEmpty()) {
			return 0;
		}
		int w = 0;
		for (ModulePanel p : row) {
			w += p.getWidth();
		}
		return w + spacing * (row.size() - 1);
	}

	private static int rowHeight(List<ModulePanel> row) {
		int h = 0;
		for (ModulePanel p : row) {
			h = Math.max(h, p.getHeight());
		}
		return h;
	}

	private void addPlayerInventory(Inventory inv) {
		this.invX = (IMAGE_WIDTH - PLAYER_INV_WIDTH) / 2;
		int gridTop = invLabelY + 12;
		// main inventory 3x9
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(inv, 9 + row * 9 + col, invX + 1 + col * 18, gridTop + 1 + row * 18));
			}
		}
		// hotbar
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(inv, col, invX + 1 + col * 18, gridTop + 1 + 58));
		}
		this.imageHeight = gridTop + 76 + 4;
	}

	// ------------------------------------------------------------------ menu API

	public Slot addModuleSlot(Slot s) {
		return this.addSlot(s);
	}

	/**
	 * Move a stack from the player inventory into the module slots, preferring slots that <em>specifically</em>
	 * accept it (a farmer's seed slot, an engine's fuel slot) over generic slots (chests), so shift-clicked
	 * seeds go to the farmer rather than the first chest.
	 */
	private boolean moveIntoModuleSlots(ItemStack stack) {
		boolean moved = false;
		for (int i = 0; i < moduleSlotCount; i++) {
			if (this.slots.get(i) instanceof vswe.stevescarts.screen.widget.FilteredSlot fs && fs.specificallyAccepts(stack)) {
				if (moveItemStackTo(stack, i, i + 1, false)) {
					moved = true;
				}
				if (stack.isEmpty()) {
					return true;
				}
			}
		}
		return moveItemStackTo(stack, 0, moduleSlotCount, false) || moved;
	}

	public List<ModulePanel> getPanels() {
		return panels;
	}

	public CartEntity getCart() {
		return cart;
	}

	public int getInvX() {
		return invX;
	}

	public int getInvLabelY() {
		return invLabelY;
	}

	public int getImageHeight() {
		return imageHeight;
	}

	@Override
	public ServerPlayer viewer() {
		return opener;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide && cart != null) {
			cart.onScreenClose();
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return cart != null && cart.isAlive();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			int invStart = moduleSlotCount;
			int invEnd = this.slots.size();
			if (index < moduleSlotCount) {
				// module slot -> player inventory
				if (!moveItemStackTo(stack, invStart, invEnd, true)) {
					return ItemStack.EMPTY;
				}
			} else {
				// player inventory -> module slots
				if (!moveIntoModuleSlots(stack)) {
					return ItemStack.EMPTY;
				}
			}
			if (stack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if (stack.getCount() == result.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(player, stack);
		}
		return result;
	}
}
