package vswe.stevescarts.module.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;

/**
 * Lays rail ahead of a moving cart from a filtered rail inventory ({@code height} rows of 3). Places a rail
 * in the direction of travel, then halts the cart briefly ({@code stopFor(20)}).
 */
public class RailerModule extends CartModule implements Configurable, Worker {
	private final SimpleContainer railInventory;
	private final int height;

	public RailerModule(CartEntity minecart, ModuleType<?> type, int height) {
		super(minecart, type);
		this.railInventory = new SimpleContainer(height * 3);
		this.height = height;
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Inventory", this.railInventory.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.railInventory.fromTag(nbt.getList("Inventory", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void work() {
		if (this.checkMovement() && !this.getEntity().level().isClientSide) {
			this.tryPlaceRail();
		}
	}

	private void tryPlaceRail() {
		ItemStack first = this.getFirst();
		BlockPos railPos = this.getRailPos();
		Vec3 velocityVector = this.getEntity().getDeltaMovement().normalize();
		Direction moveDirection = Direction.fromDelta((int) velocityVector.x, (int) velocityVector.y, (int) velocityVector.z);
		if (moveDirection != null) {
			Level level = this.getEntity().level();
			BlockPos newRailPos = railPos.relative(moveDirection);
			if (level.getBlockState(newRailPos).isAir()) {
				DirectionalPlaceContext ctx = new DirectionalPlaceContext(level, newRailPos, moveDirection, first, moveDirection);
				Item firstItem = first.getItem();
				if (firstItem instanceof BlockItem blockItem) {
					BlockState placementState = blockItem.getBlock().getStateForPlacement(ctx);
					if (placementState != null) {
						level.setBlock(newRailPos, placementState, Block.UPDATE_ALL);
						this.getEntity().stopFor(20);
						first.shrink(1);
					}
				}
			}
		}
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);
		for (int i = 0; i < this.railInventory.getContainerSize(); i++) {
			int col = i % 3;
			int row = i / 3;
			panel.addSlot(this.railInventory, i, col * 18 + 1, 15 + row * 18 + 1, stack -> stack.is(ItemTags.RAILS), true);
		}
		panel.setSize(54, 15 + this.height * 18);
	}

	public ItemStack getFirst() {
		ItemStack stack = this.railInventory.getItem(0);
		for (int i = 1; i < this.railInventory.getContainerSize() && stack.isEmpty(); i++) {
			stack = this.railInventory.getItem(i);
		}
		return stack;
	}
}
