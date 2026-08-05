package vswe.stevescarts.screen.widget;

import java.util.List;
import java.util.function.IntSupplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Simple filled horizontal bar showing a tool's remaining durability. The fill fraction is
 * {@code value / max} and the fill colour interpolates red&rarr;green as the fraction grows. Rendered with
 * flat {@code fill} rectangles (no texture) &mdash; the old {@code gui/tool.png} durability strip is replaced
 * by this lightweight widget. The value/max are supplied lazily so the module can feed live server-side
 * state each frame.
 */
public class DurabilityBar extends Widget {

	private static final int BORDER = 0xFF000000;
	private static final int BACKGROUND = 0xFF202020;

	private final IntSupplier value;
	private final IntSupplier max;

	public DurabilityBar(IntSupplier value, IntSupplier max) {
		this.value = value;
		this.max = max;
		this.width = 40;
		this.height = 6;
	}

	private float fraction() {
		int m = this.max.getAsInt();
		if (m <= 0) {
			return 0.0F;
		}
		return Mth.clamp(this.value.getAsInt() / (float) m, 0.0F, 1.0F);
	}

	private static int colorFor(float fraction) {
		int r = (int) (Mth.clamp((1.0F - fraction) * 2.0F, 0.0F, 1.0F) * 255.0F);
		int g = (int) (Mth.clamp(fraction * 2.0F, 0.0F, 1.0F) * 255.0F);
		return 0xFF000000 | (r << 16) | (g << 8);
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		g.fill(lx - 1, ly - 1, lx + width + 1, ly + height + 1, BORDER);
		g.fill(lx, ly, lx + width, ly + height, BACKGROUND);
		float f = fraction();
		int fill = (int) (width * f);
		if (fill > 0) {
			g.fill(lx, ly, lx + fill, ly + height, colorFor(f));
		}
	}

	@Override
	public List<Component> getTooltip(int mx, int my) {
		if (mx < 0 || my < 0 || mx >= width || my >= height) {
			return List.of();
		}
		return List.of(Component.translatable("screen.stevescarts.tool.durability", this.value.getAsInt(), this.max.getAsInt()));
	}
}
