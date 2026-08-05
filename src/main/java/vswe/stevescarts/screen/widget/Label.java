package vswe.stevescarts.screen.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Replaces Cotton {@code WLabel}: a static, left-aligned text label with no shadow. Default colour is
 * Cotton's {@code 0x404040}. Height is a single font line (9 px).
 *
 * <p>The text width is measured lazily inside {@link #render} (client-only) rather than in the constructor,
 * so building a label during the server-side {@code configure()} pass never classloads {@code Minecraft}.</p>
 */
public class Label extends Widget {

	public static final int DEFAULT_TEXT_COLOR = 0x404040;

	protected Component text;
	protected int color;
	/** If > 0, long text is scaled down horizontally to fit this width so module-name labels don't overlap the next panel. */
	protected int maxWidth = 0;

	public Label(Component text) {
		this(text, DEFAULT_TEXT_COLOR);
	}

	public Label(Component text, int color) {
		this.text = text;
		this.color = color;
		this.height = 9;
	}

	public void setText(Component text) {
		this.text = text;
	}

	public void setColor(int color) {
		this.color = color;
	}

	public void setMaxWidth(int maxWidth) {
		this.maxWidth = maxWidth;
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		if (text == null) {
			return;
		}
		Font font = Minecraft.getInstance().font;
		int textWidth = font.width(text);
		this.width = textWidth;
		if (maxWidth > 0 && textWidth > maxWidth) {
			// Scale the text down to fit the panel so long module names don't bleed into the next panel.
			float scale = (float) maxWidth / textWidth;
			g.pose().pushPose();
			g.pose().translate(leftPos + x, topPos + y, 0);
			g.pose().scale(scale, scale, 1.0f);
			g.drawString(font, text, 0, 0, color, false);
			g.pose().popPose();
			this.width = maxWidth;
		} else {
			g.drawString(font, text, leftPos + x, topPos + y, color, false);
		}
	}
}
