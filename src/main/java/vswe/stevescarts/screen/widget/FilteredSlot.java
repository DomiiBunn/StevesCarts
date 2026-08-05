package vswe.stevescarts.screen.widget;

import javax.annotation.Nullable;
import java.util.function.Predicate;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Vanilla {@link Slot} replacing Cotton's {@code WItemSlot} / {@code ValidatedSlot}: an optional insertion
 * filter plus an {@code allowInsert} flag. Used for every module slot (via {@code ModulePanel.addSlot}) and
 * for the assembler's output/fuel slots (insertion disallowed / filtered).
 */
public class FilteredSlot extends Slot {

	@Nullable
	private final Predicate<ItemStack> filter;
	private final boolean allowInsert;

	public FilteredSlot(Container container, int index, int x, int y,
			@Nullable Predicate<ItemStack> filter, boolean allowInsert) {
		super(container, index, x, y);
		this.filter = filter;
		this.allowInsert = allowInsert;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (!allowInsert) {
			return false;
		}
		return filter == null || filter.test(stack);
	}

	/**
	 * {@code true} when this slot has a specific insertion filter that this stack matches (e.g. a farmer's
	 * seed slot). Used by quick-move to prefer purpose-built slots over generic ones (chests) so shift-clicked
	 * seeds land in the farmer, not the first chest.
	 */
	public boolean specificallyAccepts(ItemStack stack) {
		return allowInsert && filter != null && filter.test(stack);
	}
}
