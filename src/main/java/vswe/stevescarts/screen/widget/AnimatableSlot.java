package vswe.stevescarts.screen.widget;

import javax.annotation.Nullable;
import java.util.function.Predicate;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestLidController;

/**
 * The assembler's animated module slot (ports Cotton's {@code AnimatableSlot extends ValidatedSlot}). A
 * validity flag gates interaction and rendering ({@link #isActive()}), and a {@link ChestLidController}
 * (1.21.1 rename of {@code ChestLidAnimator}) drives the open/close shutter animation, stepped per tick
 * with a per-slot {@code tickOffset} for the staggered reveal.
 */
public class AnimatableSlot extends FilteredSlot {

	private final ChestLidController animator = new ChestLidController();
	private boolean valid = true;
	private int tickOffset;

	public AnimatableSlot(Container container, int index, int x, int y) {
		this(container, index, x, y, null, true);
	}

	public AnimatableSlot(Container container, int index, int x, int y,
			@Nullable Predicate<ItemStack> filter, boolean allowInsert) {
		super(container, index, x, y, filter, allowInsert);
	}

	public void validate() {
		this.valid = true;
		this.animator.shouldBeOpen(true);
	}

	public void validate(int tickOffset) {
		this.validate();
		this.tickOffset = tickOffset;
	}

	public boolean isValid() {
		return valid;
	}

	public void invalidate() {
		this.valid = false;
		this.animator.shouldBeOpen(false);
		this.tickOffset = 0;
	}

	@Override
	public boolean isActive() {
		return this.valid;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return this.valid && super.mayPlace(stack);
	}

	@Override
	public boolean mayPickup(net.minecraft.world.entity.player.Player player) {
		return this.valid;
	}

	/** Animation progress 0..1 for the shutter, matching the original {@code getAnimationProgress}. */
	public float getAnimationProgress(float tickDelta) {
		return this.animator.getOpenness(tickDelta);
	}

	/** Advances the animation one tick, honouring the stagger offset. */
	public void step() {
		if (tickOffset > 0) {
			tickOffset--;
		} else {
			this.animator.tickLid();
		}
	}
}
