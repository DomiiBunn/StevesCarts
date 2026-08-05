package vswe.stevescarts.module.storage;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.FluidWidget;
import vswe.stevescarts.screen.widget.Label;

public class TankModule extends StorageModule {
	/** S2C channel; routed per open menu + module id, so no per-path discriminator is needed. */
	public static final ResourceLocation TANK_UPDATE = StevesCarts.id("tank_update");

	protected final SimpleContainer bucketInventory = new SimpleContainer(2);
	protected final FluidTank tank;

	public TankModule(CartEntity entity, ModuleType<?> type, int capacityMb) {
		super(entity, type);
		this.tank = new FluidTank(capacityMb);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.tank.writeToNBT(provider, nbt);
		nbt.put("Buckets", this.bucketInventory.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.tank.readFromNBT(provider, nbt);
		this.bucketInventory.fromTag(nbt.getList("Buckets", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);
		// Filled-bucket in-slot (index 0) and empty-bucket out-slot (index 1, inserting disallowed).
		panel.addSlot(this.bucketInventory, 0, 1, 16, null, true);
		panel.addSlot(this.bucketInventory, 1, 1, 49, null, false);
		panel.add(new FluidWidget(this.tank), 20, 15, 36, 51);
		panel.setSize(56, 66);

		// Client receives the authoritative tank contents each tick.
		panel.receiveOnClient(TANK_UPDATE, buf -> this.tank.setFluid(FluidStack.OPTIONAL_STREAM_CODEC.decode(buf)));
		// Server ticker: auto drain/fill the bucket, then push tank contents to the viewer.
		panel.addTicker(() -> {
			this.processBuckets();
			panel.sendToClient(TANK_UPDATE, buf -> FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, this.tank.getFluid()));
		});
	}

	/**
	 * Mirrors the original {@code FluidUtils.drainContainers} / {@code fillContainers}: given a container in
	 * slot 0, try to empty it into the tank first, otherwise fill it from the tank, stowing the result in
	 * slot 1. Runs server-side only (invoked from the menu ticker).
	 */
	private void processBuckets() {
		if (this.getEntity().level().isClientSide) {
			return;
		}
		if (this.bucketInventory.getItem(0).isEmpty()) {
			return;
		}
		if (this.tryDrainIntoTank()) {
			return;
		}
		this.tryFillFromTank();
	}

	private boolean tryDrainIntoTank() {
		ItemStack container = this.bucketInventory.getItem(0).copyWithCount(1);
		FluidActionResult simulated = FluidUtil.tryEmptyContainer(container, this.tank, Integer.MAX_VALUE, null, false);
		if (!simulated.isSuccess() || !this.canStow(simulated.getResult())) {
			return false;
		}
		FluidActionResult executed = FluidUtil.tryEmptyContainer(container, this.tank, Integer.MAX_VALUE, null, true);
		this.consumeAndStow(executed.getResult());
		return true;
	}

	private boolean tryFillFromTank() {
		ItemStack container = this.bucketInventory.getItem(0).copyWithCount(1);
		FluidActionResult simulated = FluidUtil.tryFillContainer(container, this.tank, Integer.MAX_VALUE, null, false);
		if (!simulated.isSuccess() || !this.canStow(simulated.getResult())) {
			return false;
		}
		FluidActionResult executed = FluidUtil.tryFillContainer(container, this.tank, Integer.MAX_VALUE, null, true);
		this.consumeAndStow(executed.getResult());
		return true;
	}

	private boolean canStow(ItemStack result) {
		if (result.isEmpty()) {
			return true;
		}
		ItemStack out = this.bucketInventory.getItem(1);
		if (out.isEmpty()) {
			return true;
		}
		return ItemStack.isSameItemSameComponents(out, result)
			&& out.getCount() + result.getCount() <= out.getMaxStackSize();
	}

	private void consumeAndStow(ItemStack result) {
		ItemStack input = this.bucketInventory.getItem(0);
		input.shrink(1);
		this.bucketInventory.setItem(0, input);
		if (!result.isEmpty()) {
			ItemStack out = this.bucketInventory.getItem(1);
			if (out.isEmpty()) {
				this.bucketInventory.setItem(1, result);
			} else {
				out.grow(result.getCount());
			}
		}
		this.bucketInventory.setChanged();
	}

	public FluidTank getTank() {
		return this.tank;
	}
}
