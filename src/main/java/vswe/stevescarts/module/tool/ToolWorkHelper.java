package vswe.stevescarts.module.tool;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.storage.ChestModule;

/**
 * Shared inventory-insertion and drop-collection plumbing for the worker tools (drills, farmers,
 * woodcutters, track remover). {@link #deposit} streams the cart's {@link ChestModule}s (each
 * {@code implements Container}), hopper-merges the stack into the first that accepts it, and spawns an
 * {@link ItemEntity} for any remainder. There is no fuel-slot exclusion in the new arch (fuel slots live in
 * engines, never in {@code ChestModule}), so the old {@code SlotFuel} carve-out is dropped.
 */
public final class ToolWorkHelper {

	private ToolWorkHelper() {
	}

	/**
	 * Inserts {@code stack} into the cart's chests, spilling the remainder as a dropped item. The passed
	 * stack should be considered consumed by the caller after this returns.
	 */
	public static void deposit(CartEntity cart, ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return;
		}
		for (CartModule module : cart.getModules()) {
			if (module instanceof ChestModule chest) {
				stack = HopperBlockEntity.addItem(null, chest, stack, null);
				if (stack.isEmpty()) {
					return;
				}
			}
		}
		if (!stack.isEmpty()) {
			cart.level().addFreshEntity(new ItemEntity(cart.level(), cart.getX(), cart.getY() + 0.3, cart.getZ(), stack));
		}
	}

	/** Vanilla loot-table drops for a block being broken (no silk/fortune &mdash; enchant addon not ported). */
	public static List<ItemStack> drops(BlockState state, ServerLevel level, BlockPos pos) {
		return Block.getDrops(state, level, pos, level.getBlockEntity(pos));
	}
}
