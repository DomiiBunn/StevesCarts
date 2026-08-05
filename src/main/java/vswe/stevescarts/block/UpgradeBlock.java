package vswe.stevescarts.block;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Metal upgrade block that snaps a {@code FACING + CONNECTED} state toward an adjacent cart assembler.
 * Ported verbatim from the Fabric original (renamed API only).
 */
public class UpgradeBlock extends Block {

	public static final MapCodec<UpgradeBlock> CODEC = simpleCodec(UpgradeBlock::new);

	public static final BooleanProperty CONNECTED = BooleanProperty.create("connected");
	private static final VoxelShape DISCONNECTED_SHAPE;
	private static final VoxelShape[] DIRECTIONAL_SHAPES;

	public UpgradeBlock(Properties settings) {
		super(settings.noOcclusion());
		this.registerDefaultState(this.getStateDefinition().any().setValue(CONNECTED, false).setValue(BlockStateProperties.FACING, Direction.UP));
	}

	@Override
	protected MapCodec<? extends UpgradeBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(CONNECTED, BlockStateProperties.FACING);
	}

	@Override
	protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (direction == state.getValue(BlockStateProperties.FACING).getOpposite()) {
			return this.defaultBlockState();
		}
		if (neighborState.is(StevesCartsBlocks.CART_ASSEMBLER.get())) {
			if (state.getValue(CONNECTED)) {
				return state;
			} else {
				return this.defaultBlockState().setValue(CONNECTED, true).setValue(BlockStateProperties.FACING, direction.getOpposite());
			}
		} else if (state.getValue(CONNECTED) && level.getBlockState(pos.relative(state.getValue(BlockStateProperties.FACING).getOpposite())).is(StevesCartsBlocks.CART_ASSEMBLER.get())) {
			return this.defaultBlockState().setValue(CONNECTED, false).setValue(BlockStateProperties.FACING, Direction.UP);
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		if (ctx.getLevel().getBlockState(ctx.getClickedPos()).is(StevesCartsBlocks.CART_ASSEMBLER.get())
				|| ctx.getLevel().getBlockState(ctx.getClickedPos().relative(ctx.getNearestLookingDirection())).is(StevesCartsBlocks.CART_ASSEMBLER.get())) {
			return this.defaultBlockState().setValue(CONNECTED, true).setValue(BlockStateProperties.FACING, ctx.getNearestLookingDirection().getOpposite());
		}
		return super.getStateForPlacement(ctx);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (state.getValue(CONNECTED)) {
			return DIRECTIONAL_SHAPES[state.getValue(BlockStateProperties.FACING).get3DDataValue()];
		}
		return DISCONNECTED_SHAPE;
	}

	static {
		double margin = 0.1875;
		double thickness = 0.125;
		DIRECTIONAL_SHAPES = new VoxelShape[6];
		DISCONNECTED_SHAPE = Shapes.box(margin, thickness, margin, 1 - margin, 1 - thickness, 1 - margin);
		DIRECTIONAL_SHAPES[Direction.DOWN.get3DDataValue()] = Shapes.box(margin, 1 - thickness, margin, 1 - margin, 1, 1 - margin);
		DIRECTIONAL_SHAPES[Direction.UP.get3DDataValue()] = Shapes.box(margin, 0, margin, 1 - margin, thickness, 1 - margin);
		DIRECTIONAL_SHAPES[Direction.NORTH.get3DDataValue()] = Shapes.box(margin, margin, 1 - thickness, 1 - margin, 1 - margin, 1);
		DIRECTIONAL_SHAPES[Direction.SOUTH.get3DDataValue()] = Shapes.box(margin, margin, 0, 1 - margin, 1 - margin, thickness);
		DIRECTIONAL_SHAPES[Direction.WEST.get3DDataValue()] = Shapes.box(1 - thickness, margin, margin, 1, 1 - margin, 1 - margin);
		DIRECTIONAL_SHAPES[Direction.EAST.get3DDataValue()] = Shapes.box(0, margin, margin, thickness, 1 - margin, 1 - margin);
	}
}
