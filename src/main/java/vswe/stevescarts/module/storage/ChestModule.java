package vswe.stevescarts.module.storage;

import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestLidController;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;

public class ChestModule extends StorageModule implements Container {
	protected final int slotsWidth;
	protected final int slotsHeight;
	protected final Component label;
	protected final int size;
	protected final NonNullList<ItemStack> inventory;
	protected final ChestLidController chestLidAnimator = new ChestLidController();

	public ChestModule(CartEntity minecart, ModuleType<?> type, int slotsWidth, int slotsHeight) {
		super(minecart, type);
		this.slotsWidth = slotsWidth;
		this.slotsHeight = slotsHeight;
		this.label = type.getTranslationText();
		this.size = slotsWidth * slotsHeight;
		this.inventory = NonNullList.withSize(this.size, ItemStack.EMPTY);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		CompoundTag inventoryTag = new CompoundTag();
		ContainerHelper.saveAllItems(inventoryTag, this.inventory, provider);
		nbt.put("Inventory", inventoryTag);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		ContainerHelper.loadAllItems(nbt.getCompound("Inventory"), this.inventory, provider);
		super.readFromNbt(nbt, provider);
	}

	public int getSlotsWidth() {
		return slotsWidth;
	}

	public int getSlotsHeight() {
		return slotsHeight;
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.label), 0, 0);
		for (int row = 0; row < this.slotsHeight; ++row) {
			for (int col = 0; col < this.slotsWidth; ++col) {
				panel.addSlot(this, row * this.slotsWidth + col, col * 18 + 1, 15 + row * 18 + 1, null, true);
			}
		}
		panel.setSize(this.slotsWidth * 18, 15 + this.slotsHeight * 18);
	}

	@Override
	public int getContainerSize() {
		return this.size;
	}

	@Override
	public boolean isEmpty() {
		// Preserved verbatim from the original (SHARED-DESIGN known-bugs): returns true if ANY slot is
		// empty, not only when all slots are empty. Menu logic may depend on this quirk.
		for (int i = 0; i < this.getContainerSize(); ++i) {
			if (this.getItem(i).isEmpty()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.inventory.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack itemStack = ContainerHelper.removeItem(this.inventory, slot, amount);
		if (!itemStack.isEmpty()) {
			this.setChanged();
		}
		return itemStack;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(this.inventory, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.inventory.set(slot, stack);
		if (stack.getCount() > this.getMaxStackSize()) {
			stack.setCount(this.getMaxStackSize());
		}
		this.setChanged();
	}

	@Override
	public void setChanged() {
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		this.inventory.clear();
	}

	@Override
	public void tick() {
		if (this.getEntity().level().isClientSide && this.shouldAnimate()) {
			this.chestLidAnimator.tickLid();
		}
	}

	@Override
	public void onScreenOpen() {
		if (this.getEntity().level().isClientSide && this.shouldAnimate()) {
			this.chestLidAnimator.shouldBeOpen(true);
		}
		if (!this.getEntity().level().isClientSide) {
			this.getEntity().level().playSound(null, this.getEntity().getX(), this.getEntity().getY(), this.getEntity().getZ(), SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5f, ThreadLocalRandom.current().nextFloat() * 0.1f + 0.9f);
		}
	}

	@Override
	public void onScreenClose() {
		if (this.getEntity().level().isClientSide && this.shouldAnimate()) {
			this.chestLidAnimator.shouldBeOpen(false);
		}
		if (!this.getEntity().level().isClientSide) {
			this.getEntity().level().playSound(null, this.getEntity().getX(), this.getEntity().getY(), this.getEntity().getZ(), SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5f, ThreadLocalRandom.current().nextFloat() * 0.1f + 0.9f);
		}
	}

	public boolean shouldAnimate() {
		return true;
	}

	public float getOpenProgress(float delta) {
		return -this.chestLidAnimator.getOpenness(delta);
	}
}
