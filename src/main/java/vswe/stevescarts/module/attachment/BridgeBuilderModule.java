package vswe.stevescarts.module.attachment;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SupportType;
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
 * Places solid, non-falling blocks below-and-ahead of a moving cart to bridge gaps, from a 3-slot inventory.
 * Runs at {@link Worker#HIGHER_PRIORITY} so the bridge exists before other workers act on the new position.
 */
public class BridgeBuilderModule extends CartModule implements Worker, Configurable {
	private final SimpleContainer inventory = new SimpleContainer(3);

	public BridgeBuilderModule(@Nullable CartEntity entity, ModuleType<?> type) {
		super(entity, type);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Inventory", this.inventory.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.inventory.fromTag(nbt.getList("Inventory", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);
		for (int i = 0; i < this.inventory.getContainerSize(); i++) {
			panel.addSlot(this.inventory, i, i * 18 + 1, 15 + 1, stack -> {
				if (stack.getItem() instanceof BlockItem bi) {
					Block block = bi.getBlock();
					if (block instanceof FallingBlock) {
						return false;
					}
					return block.defaultBlockState().isFaceSturdy(this.getEntity().level(), BlockPos.ZERO, Direction.UP, SupportType.RIGID);
				}
				return false;
			}, true);
		}
		panel.setSize(54, 33);
	}

	@Override
	public int getPriority() {
		return HIGHER_PRIORITY;
	}

	@Override
	public void work() {
		if (!this.checkMovement() || this.getEntity().level().isClientSide) {
			return;
		}
		ItemStack first = this.getFirst();
		if (first.isEmpty()) {
			return;
		}
		BlockPos railPos = this.getRailPos();
		Vec3 velocityVector = this.getEntity().getDeltaMovement().normalize();
		Direction moveDirection = Direction.fromDelta((int) velocityVector.x, (int) velocityVector.y, (int) velocityVector.z);
		if (moveDirection == null) {
			return;
		}
		Level level = this.getEntity().level();
		BlockPos blockPos = railPos.below().relative(moveDirection);
		BlockState state = ((BlockItem) first.getItem()).getBlock().defaultBlockState();
		if (level.getBlockState(blockPos).isAir()) {
			level.setBlock(blockPos, state, Block.UPDATE_ALL);
			first.shrink(1);
		}
	}

	private ItemStack getFirst() {
		ItemStack stack = this.inventory.getItem(0);
		for (int i = 1; i < this.inventory.getContainerSize() && stack.isEmpty(); i++) {
			stack = this.inventory.getItem(i);
		}
		return stack;
	}
}
