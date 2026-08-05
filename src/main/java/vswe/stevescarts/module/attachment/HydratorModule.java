package vswe.stevescarts.module.attachment;

import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;

/**
 * Hydrates adjacent farmland by draining water from the cart's aggregated fluid handler.
 *
 * <p>Unit reconciliation (§D): the original Fabric cost {@code (MAX_MOISTURE - moisture) * 81} was in
 * droplets (81 000 droplets/bucket). NeoForge uses 1000 mB/bucket, so 81 droplets &asymp; 1 mB and the cost
 * becomes {@code (MAX_MOISTURE - moisture)} mB — using {@code 81} here would drain 81&times; too much.</p>
 */
public class HydratorModule extends CartModule implements Worker {

	public HydratorModule(@Nullable CartEntity entity, ModuleType<?> type) {
		super(entity, type);
	}

	@Override
	public void work() {
		Level level = this.getEntity().level();
		BlockPos on = this.getRailPos().below();
		Stream.of(Direction.EAST, Direction.WEST, Direction.SOUTH, Direction.NORTH).forEach(dir -> {
			BlockPos next = on.immutable().relative(dir);
			BlockState state = level.getBlockState(next);
			if (!state.is(Blocks.FARMLAND)) {
				return;
			}
			int currentMoisture = state.getValue(FarmBlock.MOISTURE);
			if (currentMoisture == FarmBlock.MAX_MOISTURE) {
				return;
			}
			int waterCost = FarmBlock.MAX_MOISTURE - currentMoisture;
			IFluidHandler fluidHandler = this.getEntity().getFluidHandler();
			FluidStack request = new FluidStack(Fluids.WATER, waterCost);
			FluidStack simulated = fluidHandler.drain(request, IFluidHandler.FluidAction.SIMULATE);
			if (simulated.getAmount() == waterCost) {
				fluidHandler.drain(request, IFluidHandler.FluidAction.EXECUTE);
				level.setBlock(next, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
			}
		});
	}
}
