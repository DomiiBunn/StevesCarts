package vswe.stevescarts.module.tool;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.ToggleButton;

/**
 * Mining tool that carves a tunnel ahead of a moving cart. A single parameterized class covers all four tiers
 * (Iron / Basic / Hardened / Galgadorian) &mdash; they differ only in area size, mining speed and durability,
 * all supplied by the constructor. One block is mined per activation; the tier's {@code timeMult} sets the
 * per-block cooldown (Galgadorian's {@code 0} makes it instantaneous).
 *
 * <p>Ports {@code vswe.stevescarts.modules.workers.tools.ModuleDrill}. Per spec D5/D8, silk-touch, fortune and
 * every drill addon (intelligence, liquid sensors, ore tracker, height control) are treated as absent.</p>
 */
public class DrillModule extends AbstractToolModule {

	public static final ResourceLocation PACKET_DRILL_TOGGLE = StevesCarts.id("drill_toggle");

	/** {@code SCConfig.drillSize} clamp from the 1.12 mining area. */
	private static final int MAX_SIDE = 4;

	private final int blocksOnTop;
	private final int blocksOnSide;
	private final float timeMult;
	private final int maxDurability;
	private final Ingredient repairIngredient;
	private final int repairUnitsPerItem;
	private final int repairSpeed;

	private boolean enabled = true;

	public DrillModule(@Nullable CartEntity entity, ModuleType<?> type, int blocksOnTop, int blocksOnSide,
			float timeMult, int maxDurability, Ingredient repairIngredient, int repairUnitsPerItem, int repairSpeed) {
		super(entity, type);
		this.blocksOnTop = blocksOnTop;
		this.blocksOnSide = blocksOnSide;
		this.timeMult = timeMult;
		this.maxDurability = maxDurability;
		this.repairIngredient = repairIngredient;
		this.repairUnitsPerItem = repairUnitsPerItem;
		this.repairSpeed = repairSpeed;
	}

	@Override
	public int getPriority() {
		return 150;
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

	// ------------------------------------------------------------------ work loop

	@Override
	public void work() {
		Level level = getEntity().level();
		if (level.isClientSide || !this.enabled || isBroken()) {
			return;
		}
		if (this.cooldown > 0) {
			this.cooldown--;
			return;
		}
		Direction dir = travelDirection();
		if (dir == null || dir.getAxis().isVertical()) {
			return;
		}
		Direction perpendicular = dir.getClockWise();
		BlockPos next = getRailPos().relative(dir);
		int side = Math.min(this.blocksOnSide, MAX_SIDE);

		for (int hy = this.blocksOnTop - 1; hy >= 0; hy--) {
			for (int hx = -side; hx <= side; hx++) {
				BlockPos pos = next.above(hy).relative(perpendicular, hx);
				if (isValidBlock(level, pos, hx, hy)) {
					mine(level, pos);
					return;
				}
			}
		}

		// Descend: if the block straight ahead is clear, dig the one beneath it so the cart can follow downhill.
		BlockPos below = next.below();
		if (level.getBlockState(next).isAir() && isValidBlock(level, below, 0, -1)) {
			mine(level, below);
		}
	}

	private boolean isValidBlock(Level level, BlockPos pos, int hx, int hy) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.is(Blocks.BEDROCK)) {
			return false;
		}
		if (state.getDestroySpeed(level, pos) < 0.0F) {
			return false;
		}
		if (state.is(BlockTags.RAILS) || level.getBlockState(pos.above()).is(BlockTags.RAILS)) {
			return false;
		}
		if (!state.getFluidState().isEmpty()) {
			return false;
		}
		// Off-axis: leave delicate redstone/torch wiring alone (only mine it if it sits dead ahead at rail level).
		if ((hx != 0 || hy > 0) && isDelicate(state)) {
			return false;
		}
		return true;
	}

	private static boolean isDelicate(BlockState state) {
		return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(Blocks.REDSTONE_TORCH)
				|| state.is(Blocks.REDSTONE_WALL_TORCH) || state.is(Blocks.REDSTONE_WIRE) || state.is(Blocks.REPEATER)
				|| state.is(Blocks.COMPARATOR) || state.is(Blocks.LEVER);
	}

	private void mine(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		float hardness = state.getDestroySpeed(level, pos);
		if (hardness < 0.0F) {
			return;
		}
		if (level instanceof ServerLevel serverLevel) {
			ToolWorkHelper.drops(state, serverLevel, pos).forEach(this::deposit);
		}
		level.removeBlock(pos, false);
		damageTool(1 + (int) hardness);
		this.cooldown = (int) (this.timeMult * hardness);
		getEntity().stopFor(Math.max(this.cooldown, 1));
	}

	// ------------------------------------------------------------------ enable toggle

	@Override
	public void onActivate() {
		this.enabled = !this.enabled;
	}

	public boolean isEnabled() {
		return this.enabled;
	}

	// ------------------------------------------------------------------ NBT

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putBoolean("Enabled", this.enabled);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.enabled = !nbt.contains("Enabled") || nbt.getBoolean("Enabled");
		super.readFromNbt(nbt, provider);
	}

	// ------------------------------------------------------------------ GUI

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		super.configure(panel, menu, player);

		int y = getBaseContentBottom();
		ToggleButton toggle = new ToggleButton(ToggleButton.BG_NORMAL, ToggleButton.BG_HOVERED,
				ToggleButton.FG_CONTINUE, ToggleButton.FG_STOP, Component.translatable("gui.stevescarts.drill_toggle"));
		if (!this.enabled) {
			toggle.changeTexture();
		}
		toggle.onPress(() -> {
			toggle.changeTexture();
			this.enabled = !toggle.hasSecondTexture();
			panel.sendToServer(PACKET_DRILL_TOGGLE, buf -> buf.writeBoolean(this.enabled));
		});
		panel.add(toggle, 0, y, 24, 12);
		panel.setSize(Math.max(getBaseWidth(), 40), y + 14);

		panel.receiveOnServer(PACKET_DRILL_TOGGLE, buf -> this.enabled = buf.readBoolean());
	}
}
