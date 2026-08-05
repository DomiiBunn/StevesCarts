package vswe.stevescarts.screen.widget;

import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Replaces Cotton {@code WPropertyLabel} / {@code WLongPropertyLabel}. Re-renders
 * {@code Component.translatable(key, supplier.get())} every frame. The value is <b>not</b> carried by a
 * vanilla {@code DataSlot} (which is int-only and cannot express the solar long); instead the module feeds
 * a locally-held value that is refreshed by an S2C bus message (see the per-module networking spec).
 */
public class DynamicLabel extends Label {

	private final String translationKey;
	private final Supplier<Object> value;

	public DynamicLabel(String translationKey, IntSupplier supplier) {
		this(translationKey, () -> (Object) supplier.getAsInt());
	}

	public DynamicLabel(String translationKey, LongSupplier supplier) {
		this(translationKey, () -> (Object) supplier.getAsLong());
	}

	private DynamicLabel(String translationKey, Supplier<Object> value) {
		super(Component.translatable(translationKey, value.get()));
		this.translationKey = translationKey;
		this.value = value;
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		setText(Component.translatable(translationKey, value.get()));
		super.render(g, leftPos, topPos, mouseX, mouseY, partial);
	}
}
