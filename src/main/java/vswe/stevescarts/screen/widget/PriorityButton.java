package vswe.stevescarts.screen.widget;

import java.util.function.IntSupplier;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;

import vswe.stevescarts.StevesCarts;

/**
 * Replaces Cotton {@code WPriorityButton}: a 16&times;16 button showing one of four priority icons,
 * indexed by an {@link IntSupplier}. {@code priority.png} (64&times;32) is a 4&times;2 grid — four
 * priority columns, normal row on top ({@code v 0..0.5}) and hovered row below ({@code v 0.5..1}).
 */
public class PriorityButton extends Widget {

	public static final Widget.TexRegion[] NORMAL_TEXTURES = Util.make(new Widget.TexRegion[4], arr -> {
		for (int i = 0; i < 4; ++i) {
			float uStart = i / 4.0f;
			float uEnd = (i + 1) / 4.0f;
			arr[i] = new Widget.TexRegion(StevesCarts.id("textures/gui/priority.png"), uStart, 0.0f, uEnd, 0.5f);
		}
	});
	public static final Widget.TexRegion[] HOVERED_TEXTURES = Util.make(new Widget.TexRegion[4], arr -> {
		for (int i = 0; i < 4; ++i) {
			Widget.TexRegion n = NORMAL_TEXTURES[i];
			arr[i] = n.withUv(n.u1(), 0.5f, n.u2(), 1.0f);
		}
	});

	private final IntSupplier prioritySupplier;
	private Runnable onPress;

	public PriorityButton(IntSupplier supplier) {
		this.prioritySupplier = supplier;
		this.width = 16;
		this.height = 16;
	}

	public PriorityButton onPress(Runnable r) {
		this.onPress = r;
		return this;
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		boolean hovered = isHovered(mouseX, mouseY, leftPos, topPos);
		int p = prioritySupplier.getAsInt();
		Widget.TexRegion region = hovered ? HOVERED_TEXTURES[p] : NORMAL_TEXTURES[p];
		blit(g, region, leftPos + x, topPos + y, 16, 16);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button, int leftPos, int topPos) {
		if (withinBounds(mx, my, leftPos, topPos)) {
			if (onPress != null) {
				onPress.run();
			}
			return true;
		}
		return false;
	}
}
