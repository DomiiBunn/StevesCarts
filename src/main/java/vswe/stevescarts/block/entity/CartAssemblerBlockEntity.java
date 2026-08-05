package vswe.stevescarts.block.entity;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.screen.CartAssemblerMenu;

/**
 * The cart-assembler block entity: a 31-slot sided container feeding the assembler menu, plus a
 * client-only yaw/roll spin animation for the block model.
 *
 * <p>Ported from Fabric with two source bugs fixed per the port spec:
 * <ul>
 *     <li>{@code readNbt} previously loaded item data into a throwaway list and discarded it — now
 *     loaded directly into the backing list.</li>
 *     <li>{@code removeStack} on the singleton-list-backed slots (hull/tool/output/fuel) lost the
 *     shrink — fixed by backing every slot with a single {@link NonNullList} indexed directly.</li>
 * </ul>
 * The inverted {@link #isEmpty()} (returns {@code true} when <em>any</em> slot is empty) is preserved
 * verbatim, as menu logic may depend on it.</p>
 */
public class CartAssemblerBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider, Nameable {

	public static final Component NAME = Component.translatable("screen.stevescarts.cart_assembler");
	public static final int SIZE;
	public static final int HULL_SLOT = 0;
	public static final int ENGINE_SLOT_START = 1;
	public static final int ENGINE_SLOT_END = 5;
	public static final int TOOL_SLOT = 6;
	public static final int ATTACHMENT_SLOT_START = 7;
	public static final int ATTACHMENT_SLOT_END = 12;
	public static final int STORAGE_SLOT_START = 13;
	public static final int STORAGE_SLOT_END = 16;
	public static final int ADDON_SLOT_START = 17;
	public static final int ADDON_SLOT_END = 28;
	public static final int OUTPUT_SLOT = 29;
	public static final int FUEL_SLOT = 30;

	private static final int[] NO_SLOTS = new int[0];

	private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

	private float yaw;
	private float roll;
	private boolean rolldown;
	private boolean shouldSpin;

	public CartAssemblerBlockEntity(BlockPos pos, BlockState state) {
		super(StevesCartsBlockEntities.CART_ASSEMBLER.get(), pos, state);
		this.yaw = 0.0f;
		this.roll = 0.0f;
		this.rolldown = false;
		this.shouldSpin = true;
	}

	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		for (int i = 0; i < this.items.size(); ++i) {
			this.items.set(i, ItemStack.EMPTY);
		}
		ContainerHelper.loadAllItems(nbt, this.items, registries);
	}

	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		ContainerHelper.saveAllItems(nbt, this.items, registries);
	}

	// ---- WorldlyContainer (sided access is inert today, but wired for future modules) ----

	@Override
	public int[] getSlotsForFace(Direction side) {
		return NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
		return false;
	}

	// ---- Container ----

	@Override
	public int getContainerSize() {
		return SIZE;
	}

	@Override
	public boolean isEmpty() {
		// Preserved source quirk: reports empty when ANY slot is empty.
		for (int i = 0; i < this.getContainerSize(); ++i) {
			if (this.getItem(i).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return ContainerHelper.removeItem(this.items, slot, amount);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(this.items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.items.set(slot, stack);
	}

	@Override
	public boolean stillValid(Player player) {
		return player.distanceToSqr(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D) <= 64;
	}

	@Override
	public void clearContent() {
		this.items.clear();
	}

	public void scatter(Level level, BlockPos pos) {
		Containers.dropContents(level, pos, this);
	}

	// ---- MenuProvider / Nameable ----

	@Override
	public Component getName() {
		return NAME;
	}

	@Override
	public Component getDisplayName() {
		return NAME;
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
		return new CartAssemblerMenu(syncId, inv, ContainerLevelAccess.create(this.level, this.worldPosition), this);
	}

	// ---- Client-only spin animation ----

	public float getYaw() {
		return yaw;
	}

	public void setYaw(float yaw) {
		this.yaw = yaw;
	}

	public float getRoll() {
		return roll;
	}

	public void setRoll(float roll) {
		this.roll = roll;
	}

	public void setShouldSpin(boolean shouldSpin) {
		this.shouldSpin = shouldSpin;
	}

	public void updateTransform() {
		if (this.level != null && this.level.isClientSide) {
			final int minRoll = -5;
			final int maxRoll = 25;
			if (shouldSpin) {
				yaw += 2.0f;
				roll %= 360.0f;
				if (!rolldown) {
					if (roll < minRoll - 3) {
						roll += 5.0f;
					} else {
						roll += 0.2f;
					}
					if (roll > maxRoll) {
						rolldown = true;
					}
				} else {
					if (roll > maxRoll + 3) {
						roll -= 5.0f;
					} else {
						roll -= 0.2f;
					}
					if (roll < minRoll) {
						rolldown = false;
					}
				}
			}
		}
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, CartAssemblerBlockEntity blockEntity) {
		blockEntity.updateTransform();
	}

	static {
		SIZE = 1 + 5 + 1 + 6 + 4 + 12 + 1 + 1;
	}
}
