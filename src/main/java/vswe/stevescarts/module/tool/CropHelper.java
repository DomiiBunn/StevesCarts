package vswe.stevescarts.module.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Static crop logic folded in from the deleted {@code DefaultCropModule}. Covers "is this crop grown",
 * "what block does this seed plant", and "is this a plantable seed" for the farmer's seed-slot filter.
 * The vanilla whitelist (wheat/carrot/potato/beetroot) is extended by a generic {@link CropBlock} fallback so
 * modded seeds backed by a {@code CropBlock} plant too.
 */
public final class CropHelper {

	private CropHelper() {
	}

	/** A crop is harvestable at max age; a generic bonemealable block is harvestable once it can't grow further. */
	public static boolean isReadyToHarvest(LevelReader level, BlockPos pos, BlockState state) {
		if (state.getBlock() instanceof CropBlock crop) {
			return crop.isMaxAge(state);
		}
		if (state.getBlock() instanceof BonemealableBlock bonemealable) {
			return !bonemealable.isValidBonemealTarget(level, pos, state);
		}
		return false;
	}

	/** The freshly-planted block state for a seed item, or {@code null} if the item is not plantable. */
	public static BlockState plantStateFor(ItemStack seed, Level level, BlockPos pos) {
		Item item = seed.getItem();
		if (item == Items.WHEAT_SEEDS) {
			return Blocks.WHEAT.defaultBlockState();
		}
		if (item == Items.CARROT) {
			return Blocks.CARROTS.defaultBlockState();
		}
		if (item == Items.POTATO) {
			return Blocks.POTATOES.defaultBlockState();
		}
		if (item == Items.BEETROOT_SEEDS) {
			return Blocks.BEETROOTS.defaultBlockState();
		}
		if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof CropBlock) {
			return blockItem.getBlock().defaultBlockState();
		}
		return null;
	}

	/** Seed-slot filter: true for a stack the farmer can plant. */
	public static boolean isSeed(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		if (item == Items.WHEAT_SEEDS || item == Items.CARROT || item == Items.POTATO || item == Items.BEETROOT_SEEDS) {
			return true;
		}
		return item instanceof BlockItem blockItem && blockItem.getBlock() instanceof CropBlock;
	}
}
