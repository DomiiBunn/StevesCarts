package vswe.stevescarts.screen.widget;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

import vswe.stevescarts.StevesCarts;

/**
 * Assembler-only information panel replacing Cotton's {@code WInformation} (a {@code WPlainPanel} with a
 * header painter plus two {@code WText} children). Plain render state: a header bar
 * ({@code information.png}, 100&times;9) with a squished centred title, a multi-line {@code infoText} at
 * panel-local {@code (5,15)} width 100, and a coloured multi-line {@code statusText} at {@code (0,65)}
 * width 105. All values are pushed in each frame by the screen's validation pass.
 */
public class InformationPanel extends Widget {

	private static final TexRegion HEADER = new TexRegion(StevesCarts.id("textures/gui/information.png"), 0F, 0F, 1F, 1F);
	private static final Component TITLE = Component.translatable("screen.stevescarts.cart_assembler.information");
	public static final Component READY = Component.translatable("screen.stevescarts.cart_assembler.ready").withStyle(ChatFormatting.DARK_GREEN);

	private static final int TEXT_COLOR = 0x404040;

	private Component infoText = Component.empty();
	private Component statusText = Component.empty();

	public InformationPanel() {
		this.width = 105;
		this.height = 80;
	}

	public void setInfoText(Component info) {
		this.infoText = info;
	}

	public void setStatusText(Component status) {
		this.statusText = status;
	}

	public void setErrText(MutableComponent err) {
		this.statusText = err.withStyle(ChatFormatting.DARK_RED);
	}

	public void successStatus() {
		this.statusText = READY;
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		Font font = Minecraft.getInstance().font;

		// header bar + squished centred title (title centred within [left+12, left+12+85])
		blit(g, HEADER, lx, ly, 100, 9);
		g.pose().pushPose();
		g.pose().scale(1F, 0.8F, 1F);
		g.pose().translate(0F, ly / 0.8F - ly + 1, 0F);
		g.drawCenteredString(font, TITLE, lx + 12 + 85 / 2, ly + 1, 0xDDDDDD);
		g.pose().popPose();

		drawMultiline(g, font, infoText, lx + 5, ly + 15, 100);
		drawMultiline(g, font, statusText, lx, ly + 65, 105);
	}

	private static void drawMultiline(GuiGraphics g, Font font, Component text, int x, int y, int width) {
		if (text == null) {
			return;
		}
		int line = 0;
		for (FormattedCharSequence seq : font.split(text, width)) {
			g.drawString(font, seq, x, y + line * 9, TEXT_COLOR, false);
			line++;
		}
	}
}
