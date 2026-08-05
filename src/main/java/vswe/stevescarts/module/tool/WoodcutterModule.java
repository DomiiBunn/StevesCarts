package vswe.stevescarts.module.tool;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;

/**
 * Fells trees ahead of the rail and replants saplings. Each tick (server only) it, in order:
 * <ol>
 *   <li>clears any leaves sitting on the rail (front &amp; front+1),</li>
 *   <li>replants saplings in a checkerboard over the perpendicular columns {@code [-plantSize..plantSize]},</li>
 *   <li>otherwise runs one step of a bounded DFS tree removal ({@code checked.size() < 125} and horizontal
 *       distance&sup2; to the cart {@code < 175}) starting from any log in the 3&times;3 ahead.</li>
 * </ol>
 * Leaves break on a 2-tick cooldown for 1 durability; logs on 25 ticks for 5. Drops are rolled through the
 * tier drop-chance multiplier before being deposited, and oak leaves have a {@code 1/200} apple chance
 * (parity with the 1.12 {@code ModuleWoodcutter}, enchant/fortune bonuses dropped per D5).
 */
public class WoodcutterModule extends AbstractToolModule {

	private static final double MAX_HORIZONTAL_DIST_SQR = 175.0;
	private static final int MAX_CHECKED = 125;

	private final float dropChance;
	private final int maxDurability;
	private final Ingredient repairIngredient;
	private final int repairUnitsPerItem;
	private final int repairSpeed;

	/** Fixed at 1 in scope: the PlantSize addon (D8) that would widen this is not ported. */
	protected int plantSize = 1;

	private final SimpleContainer saplings = new SimpleContainer(3);

	public WoodcutterModule(@Nullable CartEntity entity, ModuleType<?> type, float dropChance,
			int maxDurability, Ingredient repairIngredient, int repairUnitsPerItem, int repairSpeed) {
		super(entity, type);
		this.dropChance = dropChance;
		this.maxDurability = maxDurability;
		this.repairIngredient = repairIngredient;
		this.repairUnitsPerItem = repairUnitsPerItem;
		this.repairSpeed = repairSpeed;
	}

	// ------------------------------------------------------------------ tier hooks

	@Override
	public int getMaxDurability() {
		return this.maxDurability;
	}

	@Override
	public Ingredient getRepairIngredient() {
		return this.repairIngredient;
	}

	@Override
	public int getRepairUnitsPerItem() {
		return this.repairUnitsPerItem;
	}

	@Override
	public int getRepairSpeed() {
		return this.repairSpeed;
	}

	@Override
	public int getPriority() {
		return NORMAL_PRIORITY;
	}

	// ------------------------------------------------------------------ NBT

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Saplings", this.saplings.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.saplings.fromTag(nbt.getList("Saplings", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	// ------------------------------------------------------------------ work loop

	@Override
	public void work() {
		Level level = getEntity().level();
		if (level.isClientSide || isBroken()) {
			return;
		}
		if (this.cooldown > 0) {
			this.cooldown--;
			return;
		}
		BlockPos next = frontCenter();

		// 1) leaves sitting on the rail
		if (clearLeaf(level, next) || clearLeaf(level, next.above())) {
			getEntity().stopFor(Math.max(this.cooldown, 1));
			return;
		}

		// 2) replant saplings over the perpendicular columns
		Direction dir = travelDirection();
		if (dir != null) {
			Direction perp = dir.getClockWise();
			for (int k = -this.plantSize; k <= this.plantSize; k++) {
				if (k == 0) {
					continue;
				}
				if (plant(level, next.relative(perp, k))) {
					getEntity().stopFor(Math.max(this.cooldown, 1));
					return;
				}
			}
		}

		// 3) fell a tree: DFS starting from a log in the 3x3 ahead (at rail level)
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				BlockPos base = next.offset(i, 0, j);
				if (TreeHelper.isLog(level.getBlockState(base))) {
					removeAt(level, base, new ArrayList<>());
					getEntity().stopFor(Math.max(this.cooldown, 1));
					return;
				}
			}
		}
	}

	// ------------------------------------------------------------------ sub-actions

	private boolean clearLeaf(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (TreeHelper.isLeaves(state)) {
			breakBlock(level, pos, state);
			return true;
		}
		return false;
	}

	/**
	 * One DFS step: descends into the first unchecked connected leaf/log (bounded by {@link #MAX_CHECKED} and
	 * {@link #MAX_HORIZONTAL_DIST_SQR}) until a tip with no unchecked neighbours is reached, then breaks that
	 * one block. Wood nodes consume attached leaves before attached wood (parity with the 1.12 two-pass loop).
	 */
	private boolean removeAt(Level level, BlockPos here, List<BlockPos> checked) {
		checked.add(here);
		BlockState state = level.getBlockState(here);
		if (checked.size() < MAX_CHECKED && horizontalDistSqrToCart(here) < MAX_HORIZONTAL_DIST_SQR) {
			for (int type = 0; type < 2; type++) {
				boolean hitWood = false;
				if (TreeHelper.isLeaves(state)) {
					type = 1;
				} else if (type == 1) {
					hitWood = true;
				}
				for (int x = -1; x <= 1; x++) {
					for (int y = 1; y >= 0; y--) {
						for (int z = -1; z <= 1; z++) {
							BlockPos pos = here.offset(x, y, z);
							BlockState current = level.getBlockState(pos);
							if (hitWood) {
								if (!TreeHelper.isLog(current)) {
									continue;
								}
							} else if (!TreeHelper.isLeaves(current)) {
								continue;
							}
							if (!checked.contains(pos)) {
								return removeAt(level, pos, checked);
							}
						}
					}
				}
			}
		}
		breakBlock(level, here, state);
		return true;
	}

	/** Breaks a leaf/log block: routes drops (tier multiplier + oak-apple chance) and applies cooldown/damage. */
	private void breakBlock(Level level, BlockPos pos, BlockState state) {
		boolean leaves = TreeHelper.isLeaves(state);
		List<ItemStack> collected = new ArrayList<>(ToolWorkHelper.drops(state, (ServerLevel) level, pos));
		if (state.is(Blocks.OAK_LEAVES) && getEntity().getRandom().nextInt(200) == 0) {
			collected.add(new ItemStack(Items.APPLE));
		}
		for (ItemStack drop : collected) {
			rollTierDrop(drop);
		}
		level.removeBlock(pos, false);
		if (leaves) {
			this.cooldown = 2;
			damageTool(1);
		} else {
			this.cooldown = 25;
			damageTool(5);
		}
	}

	/**
	 * Deposits {@code base} a number of times governed by the tier drop chance: guaranteed copies for each full
	 * 100% and a random roll for the remainder (e.g. 1.25 &rarr; one guaranteed + 25% of a second).
	 */
	private void rollTierDrop(ItemStack base) {
		if (base.isEmpty()) {
			return;
		}
		int percentage = Math.round(this.dropChance * 100f);
		while (percentage > 0) {
			if (getEntity().getRandom().nextInt(100) < percentage) {
				deposit(base.copy());
			}
			percentage -= 100;
		}
	}

	private boolean plant(Level level, BlockPos pos) {
		// checkerboard spacing (plantSize == 1); parity with the 1.12 (x + z) % 2 skip
		if (((pos.getX() + pos.getZ()) & 1) == 0) {
			return false;
		}
		if (isBroken() || !level.getBlockState(pos).canBeReplaced()) {
			return false;
		}
		for (int i = 0; i < this.saplings.getContainerSize(); i++) {
			ItemStack sapling = this.saplings.getItem(i);
			if (sapling.isEmpty() || !TreeHelper.isSapling(sapling)
					|| !(sapling.getItem() instanceof BlockItem blockItem)) {
				continue;
			}
			BlockState saplingState = blockItem.getBlock().defaultBlockState();
			if (!saplingState.canSurvive(level, pos)) {
				continue;
			}
			level.setBlock(pos, saplingState, Block.UPDATE_ALL);
			sapling.shrink(1);
			this.cooldown = 25;
			return true;
		}
		return false;
	}

	private double horizontalDistSqrToCart(BlockPos pos) {
		int dx = pos.getX() - Mth.floor(getEntity().getX());
		int dz = pos.getZ() - Mth.floor(getEntity().getZ());
		return (double) dx * dx + (double) dz * dz;
	}

	// ------------------------------------------------------------------ GUI

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		super.configure(panel, menu, player);
		int y0 = getBaseContentBottom() + 2;
		for (int i = 0; i < this.saplings.getContainerSize(); i++) {
			panel.addSlot(this.saplings, i, i * 18 + 1, y0, TreeHelper::isSapling, true);
		}
		panel.setSize(Math.max(getBaseWidth(), 3 * 18 + 2), y0 + 18 + 2);
	}
}
