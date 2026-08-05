package vswe.stevescarts.module.tool;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.Vec3;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.DurabilityBar;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.screen.widget.RepairBar;

/**
 * Shared base for every worker tool (drills, farmers, woodcutters). Carries durability + repair state and the
 * self-scheduling cooldown that replaces the old cart-level work scheduler (each tool decrements its own
 * {@code cooldown} in {@link #work()}, acts at 0, and calls {@link CartEntity#stopFor(int)} to freeze
 * propulsion during the wind-up). Tiers differ only by the abstract tier hooks; unbreakable tiers (all
 * Galgadorian) branch on {@link ModuleType#asTool()}'s {@code isUnbreakable()} and skip all durability plumbing.
 *
 * <p>Subclasses implement {@link Worker#work()} and override {@link #configure} as
 * {@code super.configure(...)} then add their own slots/widgets below {@link #getBaseContentBottom()} and call
 * {@code panel.setSize(...)}.</p>
 */
public abstract class AbstractToolModule extends CartModule implements Worker, Configurable {

	/** Panel-local Y at which the base repair slot + bars begin (below the module label). */
	protected static final int BASE_SLOT_Y = 11;

	protected int cooldown;
	protected int durability;
	protected int remainingRepairUnits;
	protected int maxRepairUnits;
	protected final SimpleContainer repairSlot = new SimpleContainer(1);

	/**
	 * Durability is initialized lazily (on first access), never in this constructor: the tier hooks
	 * ({@link #getMaxDurability()} etc.) typically read subclass fields that are only assigned <i>after</i>
	 * {@code super(...)} returns, so reading them here would see 0. First access happens on the server tick /
	 * GUI render, well after the subclass constructor has fully run.
	 */
	private boolean durabilityInitialized;

	public AbstractToolModule(@Nullable CartEntity entity, ModuleType<?> type) {
		super(entity, type);
	}

	/** Lazily seeds {@link #durability} to full on first read; returns the current value. */
	private int currentDurability() {
		if (!durabilityInitialized) {
			this.durability = getMaxDurability();
			this.durabilityInitialized = true;
		}
		return this.durability;
	}

	// ------------------------------------------------------------------ tier hooks

	/** Full durability (ignored while {@link #usesDurability()} is false). */
	public abstract int getMaxDurability();

	/** The stack accepted in the repair slot (e.g. diamond, iron ingot, reinforced metal). */
	public abstract Ingredient getRepairIngredient();

	/** Durability units bought by consuming one repair item. */
	public abstract int getRepairUnitsPerItem();

	/** Durability restored per tick while a repair charge is active. */
	public abstract int getRepairSpeed();

	/** Unbreakable tiers (Galgadorian) skip all durability/repair state. */
	protected final boolean usesDurability() {
		return !getType().asTool().isUnbreakable();
	}

	// ------------------------------------------------------------------ NBT

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putInt("Cooldown", this.cooldown);
		if (usesDurability()) {
			nbt.putInt("Durability", currentDurability());
			nbt.putInt("Repair", this.remainingRepairUnits);
			nbt.putInt("MaxRepair", this.maxRepairUnits);
			nbt.put("RepairSlot", this.repairSlot.createTag(provider));
		}
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.cooldown = nbt.getInt("Cooldown");
		if (usesDurability()) {
			this.durability = nbt.contains("Durability") ? nbt.getInt("Durability") : getMaxDurability();
			this.durabilityInitialized = true;
			this.remainingRepairUnits = nbt.getInt("Repair");
			this.maxRepairUnits = nbt.getInt("MaxRepair");
			this.repairSlot.fromTag(nbt.getList("RepairSlot", Tag.TAG_COMPOUND), provider);
		}
		super.readFromNbt(nbt, provider);
	}

	// ------------------------------------------------------------------ repair loop (separate from work())

	@Override
	public void tick() {
		if (getEntity().level().isClientSide || !usesDurability()) {
			return;
		}
		if (this.remainingRepairUnits > 0) {
			this.remainingRepairUnits--;
			this.durability = Math.min(getMaxDurability(), currentDurability() + getRepairSpeed());
		} else {
			ItemStack stack = this.repairSlot.getItem(0);
			if (currentDurability() < getMaxDurability() && !stack.isEmpty() && getRepairIngredient().test(stack)) {
				stack.shrink(1);
				int speed = Math.max(1, getRepairSpeed());
				this.maxRepairUnits = this.remainingRepairUnits = getRepairUnitsPerItem() / speed;
			}
		}
	}

	protected void damageTool(int amount) {
		if (usesDurability()) {
			this.durability = Math.max(0, currentDurability() - amount);
		}
	}

	protected boolean isBroken() {
		return usesDurability() && currentDurability() == 0;
	}

	// ------------------------------------------------------------------ shared area / drop plumbing

	/** Routes a broken-block drop into the cart's chests, spilling any remainder (see {@link ToolWorkHelper}). */
	protected void deposit(ItemStack stack) {
		ToolWorkHelper.deposit(getEntity(), stack);
	}

	/** The cart's current travel direction, or {@code null} if it is not moving along an axis. */
	@Nullable
	protected Direction travelDirection() {
		Vec3 velocity = getEntity().getDeltaMovement().normalize();
		return Direction.fromDelta((int) velocity.x, (int) velocity.y, (int) velocity.z);
	}

	/** The block position directly ahead of the rail in the direction of travel (Railer pattern). */
	protected BlockPos frontCenter() {
		BlockPos railPos = getRailPos();
		Direction dir = travelDirection();
		return dir == null ? railPos : railPos.relative(dir);
	}

	// ------------------------------------------------------------------ base GUI (repair slot + bars)

	/** Panel-local Y at which a subclass should begin laying out its own slots/widgets. */
	protected final int getBaseContentBottom() {
		return usesDurability() ? BASE_SLOT_Y + 18 + 2 : BASE_SLOT_Y;
	}

	/** Minimum panel width the base content occupies (repair slot + bars), for {@code setSize} combination. */
	protected final int getBaseWidth() {
		return usesDurability() ? 64 : 0;
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(getType().getTranslationText()), 0, 0);
		if (usesDurability()) {
			panel.addSlot(this.repairSlot, 0, 1, BASE_SLOT_Y, stack -> getRepairIngredient().test(stack), true);
			panel.add(new DurabilityBar(this::currentDurability, this::getMaxDurability), 22, BASE_SLOT_Y + 2, 40, 6);
			panel.add(new RepairBar(() -> this.remainingRepairUnits, () -> this.maxRepairUnits), 22, BASE_SLOT_Y + 11, 40, 6);
		}
		// subclasses call super.configure(...), then add their own slots below getBaseContentBottom() and setSize
	}

	// ------------------------------------------------------------------ accessors (for renderers / subclasses)

	public int getDurability() {
		return currentDurability();
	}

	/** Durability as a 0..1 fraction (1 for unbreakable tools). */
	public float getDurabilityFraction() {
		if (!usesDurability()) {
			return 1.0F;
		}
		int max = getMaxDurability();
		return max <= 0 ? 0.0F : Mth.clamp(currentDurability() / (float) max, 0.0F, 1.0F);
	}
}
