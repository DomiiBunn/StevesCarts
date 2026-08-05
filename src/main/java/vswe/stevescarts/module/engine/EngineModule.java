package vswe.stevescarts.module.engine;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.PriorityButton;

/**
 * Abstract base for every engine module. Owns the propel-priority state (HIGH/MEDIUM/LOW/DISABLED), the
 * {@code propelling} flag, priority NBT, the {@link Comparable} ordering the cart uses to pick a propeller,
 * and {@link #addPriorityButton} which wires the shared {@link PriorityButton} to a bidirectional priority
 * message on the menu-scoped bus (replacing Cotton's {@code ScreenNetworking}).
 */
public abstract class EngineModule extends CartModule implements Configurable, Comparable<EngineModule> {
	public static final int HIGH_PRIORITY = 0;
	public static final int MEDIUM_PRIORITY = 1;
	public static final int LOW_PRIORITY = 2;
	public static final int DISABLED = 3;

	// Standalone change-tracked holder (Yarn's net.minecraft.screen.Property was never added to the menu for
	// vanilla sync — nothing reads hasChanged() on it — so a plain int reproduces its behaviour exactly).
	private int priority = HIGH_PRIORITY;
	protected boolean propelling = false;

	protected EngineModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putInt("Priority", this.getPriority());
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		// Gotcha preserved: written via putInt, read via getByte (truncates identically to the original).
		this.setPriority(nbt.getByte("Priority"));
		super.readFromNbt(nbt, provider);
	}

	@Override
	public abstract boolean canPropel();

	@Override
	public abstract void onPropel();

	public boolean isPropelling() {
		return propelling;
	}

	public void setPropelling(boolean propelling) {
		this.propelling = propelling;
	}

	public int getPriority() {
		return this.priority;
	}

	public void setPriority(int priority) {
		this.priority = priority;
	}

	protected void cyclePriority() {
		int priority = this.getPriority();
		if (priority == DISABLED) {
			this.setPriority(HIGH_PRIORITY);
		} else {
			this.setPriority((byte) (priority + 1));
		}
	}

	public void addPriorityButton(ModulePanel panel, int x, int y) {
		PriorityButton priorityButton = new PriorityButton(this::getPriority).onPress(() -> {
			panel.sendToServer(priorityPacketId(this.getDiscriminator()), buf -> {
			});
			this.cyclePriority();
		});
		panel.add(priorityButton, x, y, 16, 16);
		panel.receiveOnServer(priorityPacketId(this.getDiscriminator()), buf -> this.cyclePriority());
	}

	// Used to disambiguate priority packets
	protected abstract String getDiscriminator();

	@Override
	public int compareTo(@NotNull EngineModule o) {
		return -Integer.compare(o.getPriority(), this.getPriority());
	}

	protected static ResourceLocation priorityPacketId(String discriminator) {
		return StevesCarts.id("priority_" + discriminator);
	}
}
