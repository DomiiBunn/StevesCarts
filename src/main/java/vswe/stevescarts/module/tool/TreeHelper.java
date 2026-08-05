package vswe.stevescarts.module.tool;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Static tree logic folded in from the deleted {@code DefaultTreeModule}. Log/leaf detection routes through
 * the vanilla block tags ({@link BlockTags#LOGS} / {@link BlockTags#LEAVES}) and sapling detection through
 * {@link ItemTags#SAPLINGS}, so every modded tree tagged into vanilla is handled automatically.
 */
public final class TreeHelper {

	private TreeHelper() {
	}

	public static boolean isLog(BlockState state) {
		return state.is(BlockTags.LOGS);
	}

	public static boolean isLeaves(BlockState state) {
		return state.is(BlockTags.LEAVES);
	}

	public static boolean isSapling(ItemStack stack) {
		return stack.is(ItemTags.SAPLINGS);
	}
}
