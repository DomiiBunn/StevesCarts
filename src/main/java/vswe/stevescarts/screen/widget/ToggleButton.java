package vswe.stevescarts.screen.widget;

import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import vswe.stevescarts.StevesCarts;

/**
 * Replaces Cotton {@code WCustomButton} (brake / invisibility) and {@code WSeatButton}. A 24&times;12
 * background with a 24&times;10 foreground overlay drawn at {@code y+1}. The foreground is chosen from an
 * ordered option list; {@link #changeTexture()} toggles the first two (the {@code WCustomButton} contract),
 * while {@link #setFgIndex(int)} + {@link #setEnabled(boolean)} drive the richer seat states.
 *
 * <p>UV fractions are ported verbatim from the originals (brake.png 24&times;64, invisibility_core.png
 * 24&times;20, seat_button.png 24&times;100).</p>
 */
public class ToggleButton extends Widget {

	// ---- brake.png (24x64) ------------------------------------------------
	public static final TexRegion BG_NORMAL = new TexRegion(StevesCarts.id("textures/gui/brake.png"), 0F, 0F, 1F, 0.1875F);
	public static final TexRegion BG_HOVERED = new TexRegion(StevesCarts.id("textures/gui/brake.png"), 0F, 0.1875F, 1F, 0.375F);
	public static final TexRegion FG_REVERSE = new TexRegion(StevesCarts.id("textures/gui/brake.png"), 0F, 0.375F, 1F, 0.53125F);
	public static final TexRegion FG_STOP = new TexRegion(StevesCarts.id("textures/gui/brake.png"), 0F, 0.53125F, 1F, 0.6875F);
	public static final TexRegion FG_CONTINUE = new TexRegion(StevesCarts.id("textures/gui/brake.png"), 0F, 0.6875F, 1F, 0.84375F);

	// ---- invisibility_core.png (24x20) ------------------------------------
	public static final TexRegion FG_INVISIBLE = new TexRegion(StevesCarts.id("textures/gui/invisibility_core.png"), 0F, 0F, 1F, 0.5F);
	public static final TexRegion FG_UNINVISIBLE = new TexRegion(StevesCarts.id("textures/gui/invisibility_core.png"), 0F, 0.5F, 1F, 1F);

	// ---- seat_button.png (24x100) -----------------------------------------
	public static final TexRegion SEAT_BG_NORMAL = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0F, 1F, 0.12F);
	public static final TexRegion SEAT_BG_HOVERED = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0.12F, 1F, 0.24F);
	public static final TexRegion SEAT_BG_CANT_RIDE = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0.24F, 1F, 0.36F);
	public static final TexRegion SEAT_FG_CANT_RIDE = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0.36F, 1F, 0.46F);
	public static final TexRegion SEAT_FG_MOUNT = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0.46F, 1F, 0.56F);
	public static final TexRegion SEAT_FG_DISMOUNT = new TexRegion(StevesCarts.id("textures/gui/seat_button.png"), 0F, 0.56F, 1F, 0.66F);

	private TexRegion bgNormal;
	private TexRegion bgHovered;
	private TexRegion bgDisabled;
	private final TexRegion[] fgOptions;
	private int fgIndex;
	private boolean enabled = true;
	private Component tooltip;
	private Runnable onPress;

	/** {@code WCustomButton}-style two-foreground toggle (brake / invisibility). */
	public ToggleButton(TexRegion bgNormal, TexRegion bgHovered, TexRegion first, TexRegion second, Component tooltip) {
		this(bgNormal, bgHovered, null, new TexRegion[] { first, second }, tooltip);
	}

	/** Single-foreground button. */
	public ToggleButton(TexRegion bgNormal, TexRegion bgHovered, TexRegion only, Component tooltip) {
		this(bgNormal, bgHovered, null, new TexRegion[] { only }, tooltip);
	}

	/** General form (seat: pass {@code bgDisabled} and a 3-entry {@code fgOptions}). */
	public ToggleButton(TexRegion bgNormal, TexRegion bgHovered, TexRegion bgDisabled, TexRegion[] fgOptions, Component tooltip) {
		this.bgNormal = bgNormal;
		this.bgHovered = bgHovered;
		this.bgDisabled = bgDisabled;
		this.fgOptions = fgOptions;
		this.tooltip = tooltip;
		this.width = 24;
		this.height = 12;
	}

	public ToggleButton onPress(Runnable r) {
		this.onPress = r;
		return this;
	}

	/** Toggles between the first two foreground textures (the {@code WCustomButton} contract). */
	public void changeTexture() {
		this.fgIndex = this.fgIndex == 0 ? 1 : 0;
	}

	/** {@code true} when the second foreground texture is showing. */
	public boolean hasSecondTexture() {
		return this.fgIndex == 1;
	}

	public void setFgIndex(int i) {
		this.fgIndex = i;
	}

	public int getFgIndex() {
		return fgIndex;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setTooltip(Component tooltip) {
		this.tooltip = tooltip;
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		boolean hovered = isHovered(mouseX, mouseY, leftPos, topPos);
		TexRegion bg = (!enabled && bgDisabled != null) ? bgDisabled : (hovered ? bgHovered : bgNormal);
		TexRegion fg = fgOptions[fgIndex];
		blit(g, bg, lx, ly, 24, 12);
		blit(g, fg, lx, ly + 1, 24, 10);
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

	@Override
	public List<Component> getTooltip(int mx, int my) {
		if (tooltip != null && mx >= 0 && my >= 0 && mx < width && my < height) {
			return List.of(tooltip);
		}
		return List.of();
	}
}
