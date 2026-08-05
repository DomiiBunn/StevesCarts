package vswe.stevescarts.screen;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import vswe.stevescarts.screen.widget.Widget;

/**
 * Client screen for {@link CartMenu} (ports Cotton's cart GUI render). The menu did all layout; the screen
 * only paints: a light panel background, beveled slot backgrounds for every module + player-inventory slot,
 * and each module panel's widgets. Hit-testing and tooltips are dispatched to the panel widgets.
 */
public class CartScreen extends AbstractContainerScreen<CartMenu> {

	public CartScreen(CartMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
		this.imageWidth = CartMenu.IMAGE_WIDTH;
		this.imageHeight = menu.getImageHeight();
	}

	@Override
	protected void init() {
		super.init();
		// no title bar in the original cart GUI; keep the inventory label only (drawn in renderLabels).
	}

	// ------------------------------------------------------------------ background

	@Override
	protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
		int left = this.leftPos;
		int top = this.topPos;

		drawLightPanel(g, left, top, imageWidth, imageHeight);

		// module slot backgrounds (indices 0..moduleSlotCount-1 are the committed module slots)
		int moduleSlots = this.menu.slots.size() - 36;
		for (int i = 0; i < moduleSlots; i++) {
			var slot = this.menu.slots.get(i);
			drawSlotBevel(g, left + slot.x - 1, top + slot.y - 1);
		}

		// player inventory slot backgrounds
		int invX = this.menu.getInvX();
		int gridTop = this.menu.getInvLabelY() + 12;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				drawSlotBevel(g, left + invX + col * 18, top + gridTop + row * 18);
			}
		}
		for (int col = 0; col < 9; col++) {
			drawSlotBevel(g, left + invX + col * 18, top + gridTop + 58);
		}

		// module widgets
		for (ModulePanel panel : this.menu.getPanels()) {
			for (Widget w : panel.getWidgets()) {
				w.render(g, left, top, mouseX, mouseY, partialTick);
			}
		}
	}

	@Override
	protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
		// pose is translated by (leftPos, topPos); draw inventory label at its GUI-local origin.
		g.drawString(this.font, this.playerInventoryTitle, this.menu.getInvX() + 1, this.menu.getInvLabelY() + 2, 0x404040, false);
	}

	// ------------------------------------------------------------------ interaction + tooltips

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		for (ModulePanel panel : this.menu.getPanels()) {
			for (Widget w : panel.getWidgets()) {
				if (w.mouseClicked(mouseX, mouseY, button, this.leftPos, this.topPos)) {
					return true;
				}
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		// widget tooltips (widget-local coordinates per the Widget contract)
		for (ModulePanel panel : this.menu.getPanels()) {
			for (Widget w : panel.getWidgets()) {
				int localX = mouseX - (this.leftPos + w.getX());
				int localY = mouseY - (this.topPos + w.getY());
				List<Component> tooltip = w.getTooltip(localX, localY);
				if (!tooltip.isEmpty()) {
					g.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
				}
			}
		}
	}

	// ------------------------------------------------------------------ beveled-panel helpers

	static void drawLightPanel(GuiGraphics g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, 0xFFC6C6C6);
		g.fill(x, y, x + w - 1, y + 1, 0xFFFFFFFF);
		g.fill(x, y + 1, x + 1, y + h - 1, 0xFFFFFFFF);
		g.fill(x + w - 1, y + 1, x + w, y + h, 0xFF555555);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, 0xFF555555);
	}

	static void drawSlotBevel(GuiGraphics g, int x, int y) {
		drawBeveledPanel(g, x, y, 18, 18, 0xB8000000, 0x4C000000, 0xB8FFFFFF);
	}

	static void drawBeveledPanel(GuiGraphics g, int x, int y, int w, int h, int topleft, int panel, int bottomright) {
		g.fill(x, y, x + w, y + h, panel);
		g.fill(x, y, x + w - 1, y + 1, topleft);
		g.fill(x, y + 1, x + 1, y + h - 1, topleft);
		g.fill(x + w - 1, y + 1, x + w, y + h, bottomright);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, bottomright);
	}
}
