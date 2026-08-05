package vswe.stevescarts.screen.widget;

import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import vswe.stevescarts.StevesCarts;

/**
 * Assembler-only button replacing Cotton's {@code WAssembleButton}. Three vertical thirds of
 * {@code assemble_button.png} (ENABLED / HOVERED / DISABLED); the label is drawn vertically squished to
 * {@code 0.8} and centred, coloured by state ({@code 0x222222} / {@code 0xFFFFFF} / {@code 0xDDDDDD}).
 *
 * <p>The button is drawn one pixel up and to the left of its declared bounds (the original blit at
 * {@code x-1, y-1} into a {@code 79x11} region), matching the {@code 79x9} widget slot it occupies.</p>
 */
public class AssembleButton extends Widget {

	public static final TexRegion ENABLED = new TexRegion(StevesCarts.id("textures/gui/assemble_button.png"), 0F, 0F, 1F, 1F / 3F);
	private static final TexRegion HOVERED = new TexRegion(StevesCarts.id("textures/gui/assemble_button.png"), 0F, 1F / 3F, 1F, 2F / 3F);
	private static final TexRegion DISABLED = new TexRegion(StevesCarts.id("textures/gui/assemble_button.png"), 0F, 2F / 3F, 1F, 1F);

	private final Component label;
	private BooleanSupplier enabled = () -> false;
	private Runnable onPress;

	public AssembleButton(Component label) {
		this.label = label;
		this.width = 79;
		this.height = 9;
	}

	public AssembleButton enabled(BooleanSupplier enabled) {
		this.enabled = enabled;
		return this;
	}

	public AssembleButton onPress(Runnable r) {
		this.onPress = r;
		return this;
	}

	public boolean isEnabled() {
		return enabled.getAsBoolean();
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		boolean on = enabled.getAsBoolean();
		boolean hovered = isHovered(mouseX, mouseY, leftPos, topPos);
		int color;
		if (!on) {
			blit(g, DISABLED, lx - 1, ly - 1, 79, 11);
			color = 0xDDDDDD;
		} else if (hovered) {
			blit(g, HOVERED, lx - 1, ly - 1, 79, 11);
			color = 0xFFFFFF;
		} else {
			blit(g, ENABLED, lx - 1, ly - 1, 79, 11);
			color = 0x222222;
		}
		Font font = Minecraft.getInstance().font;
		g.pose().pushPose();
		g.pose().scale(1F, 0.8F, 1F);
		g.pose().translate(0F, (ly + 1) / 0.8F - (ly + 1), 0F);
		g.drawCenteredString(font, label, lx + width / 2, ly + 1, color);
		g.pose().popPose();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button, int leftPos, int topPos) {
		if (button == 0 && enabled.getAsBoolean() && withinBounds(mx, my, leftPos, topPos)) {
			if (onPress != null) {
				onPress.run();
			}
			return true;
		}
		return false;
	}
}
