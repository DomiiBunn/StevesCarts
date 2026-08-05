package vswe.stevescarts.module.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;

/**
 * Drains source fluid blocks in a 3&times;3&times;2 volume around the cart's rail position into the cart's
 * aggregated fluid handler (its tanks). A block is only removed when its full 1000&nbsp;mB fit into storage
 * (simulate-then-execute), after which the cart is briefly halted ({@code stopFor(5)}). Lowest worker priority
 * so it runs after mining/tree-clearing tools have exposed any liquids.
 */
public class LiquidCleanerModule extends CartModule implements Worker {

	public LiquidCleanerModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public int getPriority() {
		return LOW_PRIORITY;
	}

	@Override
	public void work() {
		Level level = this.getEntity().level();
		if (level.isClientSide || !this.checkMovement()) {
			return;
		}
		IFluidHandler handler = this.getEntity().getFluidHandler();
		BlockPos center = this.getRailPos();
		for (int y = 0; y >= -1; y--) {
			for (int x = -1; x <= 1; x++) {
				for (int z = -1; z <= 1; z++) {
					BlockPos pos = center.offset(x, y, z);
					FluidState fluidState = level.getFluidState(pos);
					if (!fluidState.isSource()) {
						continue;
					}
					FluidStack request = new FluidStack(fluidState.getType(), 1000);
					if (handler.fill(request, IFluidHandler.FluidAction.SIMULATE) == 1000) {
						handler.fill(request, IFluidHandler.FluidAction.EXECUTE);
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
						this.getEntity().stopFor(5);
						return;
					}
				}
			}
		}
	}
}
