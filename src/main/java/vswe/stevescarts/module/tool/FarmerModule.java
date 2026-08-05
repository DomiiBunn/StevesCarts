package vswe.stevescarts.module.tool;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
 * Farms a {@code range}&times;{@code range} area centered one block ahead of and below the rail. Each activation
 * performs a single action &mdash; harvest a grown crop, till grass/dirt into farmland, or plant a seed from the
 * 3-slot seed inventory onto farmland &mdash; then freezes the cart for the action's cooldown (self-scheduler,
 * {@link AbstractToolModule}). Ports the 1.12 {@code ModuleFarmer} logic; the {@code ISuppliesModule}
 * auto-shutdown folds into the simple "no plantable seed &rarr; skip plant" fallthrough.
 */
public class FarmerModule extends AbstractToolModule {

	private final int range;
	private final int maxDurability;
	private final Ingredient repairIngredient;
	private final int repairUnitsPerItem;
	private final int repairSpeed;

	private final SimpleContainer seeds = new SimpleContainer(3);

	public FarmerModule(@Nullable CartEntity entity, ModuleType<?> type, int range, int maxDurability,
			Ingredient repairIngredient, int repairUnitsPerItem, int repairSpeed) {
		super(entity, type);
		this.range = range;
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

	// ------------------------------------------------------------------ work

	@Override
	public void work() {
		Level level = this.getEntity().level();
		if (level.isClientSide || isBroken()) {
			return;
		}
		if (this.cooldown > 0) {
			this.cooldown--;
			return;
		}
		BlockPos soil = frontCenter().below();
		for (int i = -this.range; i <= this.range; i++) {
			for (int j = -this.range; j <= this.range; j++) {
				BlockPos pos = soil.offset(i, 0, j);
				if (harvest(level, pos) || till(level, pos) || plant(level, pos)) {
					this.getEntity().stopFor(Math.max(this.cooldown, 1));
					return;
				}
			}
		}
	}

	/** Harvests a grown crop sitting on the soil block at {@code pos} (crop occupies {@code pos.above()}). */
	private boolean harvest(Level level, BlockPos pos) {
		BlockPos cropPos = pos.above();
		BlockState state = level.getBlockState(cropPos);
		if (state.isAir() || !CropHelper.isReadyToHarvest(level, cropPos, state)) {
			return false;
		}
		ToolWorkHelper.drops(state, (ServerLevel) level, cropPos).forEach(this::deposit);
		level.removeBlock(cropPos, false);
		damageTool(3);
		this.cooldown = 25;
		return true;
	}

	/** Tills grass/dirt at {@code pos} into farmland when the space above is clear. */
	private boolean till(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (level.getBlockState(pos.above()).isAir() && (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT))) {
			level.setBlock(pos, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_ALL);
			this.cooldown = 10;
			return true;
		}
		return false;
	}

	/** Plants the first plantable seed from the seed inventory onto empty farmland at {@code pos}. */
	private boolean plant(Level level, BlockPos pos) {
		if (!level.getBlockState(pos).is(Blocks.FARMLAND) || !level.getBlockState(pos.above()).isAir()) {
			return false;
		}
		BlockPos plantPos = pos.above();
		for (int slot = 0; slot < this.seeds.getContainerSize(); slot++) {
			ItemStack seed = this.seeds.getItem(slot);
			if (seed.isEmpty()) {
				continue;
			}
			BlockState crop = CropHelper.plantStateFor(seed, level, plantPos);
			if (crop != null) {
				level.setBlock(plantPos, crop, Block.UPDATE_ALL);
				seed.shrink(1);
				this.cooldown = 25;
				return true;
			}
		}
		return false;
	}

	// ------------------------------------------------------------------ NBT

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Seeds", this.seeds.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.seeds.fromTag(nbt.getList("Seeds", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	// ------------------------------------------------------------------ GUI

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		super.configure(panel, menu, player);
		int y = getBaseContentBottom();
		for (int i = 0; i < this.seeds.getContainerSize(); i++) {
			panel.addSlot(this.seeds, i, i * 18 + 1, y, CropHelper::isSeed, true);
		}
		panel.setSize(Math.max(getBaseWidth(), 3 * 18), y + 18 + 1);
	}
}
