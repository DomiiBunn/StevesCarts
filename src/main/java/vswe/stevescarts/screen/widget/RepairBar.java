package vswe.stevescarts.screen.widget;

import java.util.List;
import java.util.function.IntSupplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Simple filled horizontal bar showing a tool's in-progress repair charge. The fill fraction is
 * {@code remaining / max} (of the repair units bought from the current repair item); it empties as the
 * charge is consumed back into durability. Rendered with flat {@code fill} rectangles, mirroring
 * {@link DurabilityBar}. When {@code max <= 0} (no repair item consumed yet) the bar reads empty.
 */
public class RepairBar extends Widget {

	private static final int BORDER = 0xFF000000;
	private static final int BACKGROUND = 0xFF202020;
	private static final int FILL = 0xFF3C7CE0;

	private final IntSupplier value;
	private final IntSupplier max;

	public RepairBar(IntSupplier value, IntSupplier max) {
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

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		g.fill(lx - 1, ly - 1, lx + width + 1, ly + height + 1, BORDER);
		g.fill(lx, ly, lx + width, ly + height, BACKGROUND);
		int fill = (int) (width * fraction());
		if (fill > 0) {
			g.fill(lx, ly, lx + fill, ly + height, FILL);
		}
	}

	@Override
	public List<Component> getTooltip(int mx, int my) {
		if (mx < 0 || my < 0 || mx >= width || my >= height) {
			return List.of();
		}
		return List.of(Component.translatable("screen.stevescarts.tool.repair", this.value.getAsInt(), this.max.getAsInt()));
	}
}
