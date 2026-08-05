package vswe.stevescarts.util;

import net.minecraft.world.level.block.entity.ChestLidController;

public class DualAnimator {
	private final ChestLidController first = new ChestLidController();
	private final ChestLidController next = new ChestLidController();
	private boolean open = false;

	public void setOpen(boolean open) {
		this.open = open;
		this.first.shouldBeOpen(open);
		this.next.shouldBeOpen(open);
	}

	public void step() {
		if (this.open) {
			this.first.tickLid();
			if (this.first.getOpenness(1.0F) >= 1.0F) {
				this.next.tickLid();
			}
		} else {
			this.next.tickLid();
			if (this.next.getOpenness(1.0F) <= 0.0F) {
				this.first.tickLid();
			}
		}
	}

	public float getFirstProgress(float tickDelta) {
		return this.first.getOpenness(tickDelta);
	}

	public float getNextProgress(float tickDelta) {
		return this.next.getOpenness(tickDelta);
	}
}
