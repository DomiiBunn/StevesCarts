package vswe.stevescarts.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.block.entity.CartAssemblerBlockEntity;
import vswe.stevescarts.module.ModuleItem;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.widget.AnimatableSlot;
import vswe.stevescarts.screen.widget.AssembleButton;
import vswe.stevescarts.screen.widget.InformationPanel;
import vswe.stevescarts.screen.widget.WCart;
import vswe.stevescarts.screen.widget.Widget;

/**
 * Client screen for {@link CartAssemblerMenu} (ports Cotton's {@code CartAssemblerHandler} render + the
 * {@code WModuleSlot} painter). Fixed 436&times;220 layout: a light panel background, per-group module-slot
 * grids with the animated shutter overlay, the hull/output/fuel slot backgrounds, the player inventory, plus
 * the cart preview, information panel and assemble button. Validation runs client-side each tick to drive the
 * info text, button state and cart preview; the assemble action is a server-authoritative bus message.
 */
public class CartAssemblerScreen extends AbstractContainerScreen<CartAssemblerMenu> {

	private static final Widget.TexRegion OPEN_TEXTURE =
			new Widget.TexRegion(StevesCarts.id("textures/gui/module_slot.png"), 0F, 0F, 0.28125F, 0.5625F);
	private static final Widget.TexRegion TEXT_BG =
			new Widget.TexRegion(StevesCarts.id("textures/gui/assemble_button.png"), 0F, 0F, 1F, 1F / 3F);
	private static final ResourceLocation MODULE_SLOT = StevesCarts.id("textures/gui/module_slot.png");

	private final WCart cart;
	private final InformationPanel info;
	private final AssembleButton assembleButton;

	private boolean valid;
	private List<Item> lastModuleSignature = List.of();

	public CartAssemblerScreen(CartAssemblerMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
		this.imageWidth = CartAssemblerMenu.IMAGE_WIDTH;
		this.imageHeight = CartAssemblerMenu.IMAGE_HEIGHT;

		this.info = new InformationPanel();
		this.info.setBounds(315, 17, 105, 80);

		this.assembleButton = new AssembleButton(Component.translatable("screen.stevescarts.cart_assembler.assemble"));
		this.assembleButton.setBounds(328, 147, 79, 9);
		this.assembleButton.enabled(() -> this.valid)
				.onPress(() -> menu.sendToServer(-1, CartAssemblerMenu.ASSEMBLE, b -> {}));

		CartAssemblerBlockEntity be = menu.getBlockEntity();
		this.cart = new WCart(this::currentModuleTypes, 187, 120,
				be::getLevel, be::getRoll, be::getYaw);
		this.cart.setBounds(117, 4, 187, 120);
	}

	private List<ModuleType<?>> currentModuleTypes() {
		List<ModuleType<?>> types = new ArrayList<>();
		if (this.valid) {
			CartAssemblerBlockEntity be = this.menu.getBlockEntity();
			for (int i = 0; i <= CartAssemblerBlockEntity.ADDON_SLOT_END; i++) {
				ItemStack stack = be.getItem(i);
				if (ModuleType.isModule(stack)) {
					types.add(((ModuleItem) stack.getItem()).getType());
				}
			}
		}
		return types;
	}

	// ------------------------------------------------------------------ tick

	@Override
	protected void containerTick() {
		super.containerTick();
		this.menu.updateStates();
		this.menu.stepAnimators();

		CartAssemblerMenu.ValidationResult result = CartAssemblerMenu.validate(this.menu.getBlockEntity());
		this.valid = result.valid();
		this.info.setInfoText(result.infoText());
		this.info.setStatusText(result.statusText());

		List<Item> signature = moduleSignature();
		if (!signature.equals(this.lastModuleSignature)) {
			this.lastModuleSignature = signature;
			this.cart.refresh();
		}
	}

	private List<Item> moduleSignature() {
		List<Item> sig = new ArrayList<>();
		CartAssemblerBlockEntity be = this.menu.getBlockEntity();
		for (int i = 0; i <= CartAssemblerBlockEntity.ADDON_SLOT_END; i++) {
			sig.add(be.getItem(i).getItem());
		}
		return sig;
	}

	// ------------------------------------------------------------------ background

	@Override
	protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
		int left = this.leftPos;
		int top = this.topPos;
		Font font = this.font;

		drawLightPanel(g, left, top, imageWidth, imageHeight);

		// hull / output / fuel single-slot backgrounds (widget pos = slot.x-1)
		drawSlotBevel(g, left + 12, top + 18);
		drawSlotBevel(g, left + 330, top + 182);
		drawSlotBevel(g, left + 384, top + 182);

		// module-slot grids (ports the WModuleSlot painter)
		for (CartAssemblerMenu.ModuleSlotGroup gs : this.menu.getGroups()) {
			renderModuleGroup(g, font, left, top, gs, partialTick);
		}

		// player inventory slot backgrounds (addCentered 130,144)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				drawSlotBevel(g, left + 130 + col * 18, top + 144 + row * 18);
			}
		}
		for (int col = 0; col < 9; col++) {
			drawSlotBevel(g, left + 130 + col * 18, top + 144 + 58);
		}

		// widgets
		this.cart.render(g, left, top, mouseX, mouseY, partialTick);
		this.info.render(g, left, top, mouseX, mouseY, partialTick);
		this.assembleButton.render(g, left, top, mouseX, mouseY, partialTick);
	}

	private void renderModuleGroup(GuiGraphics g, Font font, int left, int top,
			CartAssemblerMenu.ModuleSlotGroup gs, float partialTick) {
		int gx = left + gs.gridX;
		int gy = top + gs.gridY;

		// label bar + squished group name
		Widget.blit(g, TEXT_BG, gx, gy - 10, 79, 11);
		g.pose().pushPose();
		g.pose().scale(1F, 0.8F, 1F);
		g.pose().translate(0F, (gy - 10) / 0.8F - (gy - 10) + 1, 0F);
		g.drawString(font, gs.group.getTranslation(), gx + 5, gy - 8, gs.group.getTextColor(), false);
		g.pose().popPose();

		for (int y = 0; y < gs.high; y++) {
			for (int x = 0; x < gs.wide; x++) {
				int cell = x + y * gs.wide;
				AnimatableSlot peer = gs.peers[cell];
				int cx = gx + x * 18;
				int cy = gy + y * 18;
				Widget.blit(g, OPEN_TEXTURE, cx, cy, 18, 18);
				drawBeveledPanel(g, cx, cy, 18, 18, 0xB8000000, 0x4C000000, 0xB8FFFFFF);

				float progress = peer.getAnimationProgress(partialTick);
				int xPos = cx + 1;
				int yPos = cy + 1;
				float u1 = 0.28125F;
				float u2 = 0.53125F;
				float v1 = (progress * 8) / 32.0F;
				float v2 = 0.25F;
				int height = (int) ((1 - progress) * 8);
				Widget.blit(g, MODULE_SLOT, xPos, yPos, 16, height, u1, v1, u2, v2, 0xFFFFFFFF);
				Widget.blit(g, MODULE_SLOT, xPos, yPos + 8 + (8 - height), 16, height,
						u1, v2, u2, v2 + ((1 - progress) * 8) / 32.0F, 0xFFFFFFFF);
			}
		}
	}

	@Override
	protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
		// original uses createPlayerInventoryPanel(false): no inventory label, no window title.
	}

	// ------------------------------------------------------------------ interaction

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (this.assembleButton.mouseClicked(mouseX, mouseY, button, this.leftPos, this.topPos)) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	// ------------------------------------------------------------------ beveled-panel helpers

	private static void drawLightPanel(GuiGraphics g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, 0xFFC6C6C6);
		g.fill(x, y, x + w - 1, y + 1, 0xFFFFFFFF);
		g.fill(x, y + 1, x + 1, y + h - 1, 0xFFFFFFFF);
		g.fill(x + w - 1, y + 1, x + w, y + h, 0xFF555555);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, 0xFF555555);
	}

	private static void drawSlotBevel(GuiGraphics g, int x, int y) {
		drawBeveledPanel(g, x, y, 18, 18, 0xB8000000, 0x4C000000, 0xB8FFFFFF);
	}

	private static void drawBeveledPanel(GuiGraphics g, int x, int y, int w, int h, int topleft, int panel, int bottomright) {
		g.fill(x, y, x + w, y + h, panel);
		g.fill(x, y, x + w - 1, y + 1, topleft);
		g.fill(x, y + 1, x + 1, y + h - 1, topleft);
		g.fill(x + w - 1, y + 1, x + w, y + h, bottomright);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, bottomright);
	}
}
