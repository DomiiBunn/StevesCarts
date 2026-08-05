package vswe.stevescarts.module.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.module.storage.ChestModule;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.screen.widget.ToggleButton;

/**
 * Picks up the rail the cart just left behind, storing it in an on-cart chest. Enabled by default and toggled
 * both by an activator-rail pulse ({@link #onActivate()}) and a GUI button ({@code remover_toggle}). Parity
 * with the 1.12 remover: the rail is only broken if it fully fits into cart storage &mdash; nothing is spilled
 * to the world &mdash; and the cart is briefly halted ({@code stopFor(12)}) after a successful pickup.
 *
 * <p>Registered incompatible with railers so a cart cannot both lay and tear up track.</p>
 */
public class TrackRemoverModule extends CartModule implements Worker, Configurable {
	public static final ResourceLocation PACKET_REMOVER_TOGGLE = StevesCarts.id("remover_toggle");

	private boolean enabled = true;

	public TrackRemoverModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public int getPriority() {
		return HIGHER_PRIORITY;
	}

	@Override
	public void onActivate() {
		this.enabled = !this.enabled;
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putBoolean("Enabled", this.enabled);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.enabled = nbt.getBoolean("Enabled");
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void work() {
		Level level = this.getEntity().level();
		if (level.isClientSide || !this.enabled || !this.checkMovement()) {
			return;
		}
		Vec3 velocity = this.getEntity().getDeltaMovement().normalize();
		Direction dir = Direction.fromDelta((int) velocity.x, (int) velocity.y, (int) velocity.z);
		if (dir == null) {
			return;
		}
		BlockPos behind = this.getRailPos().relative(dir.getOpposite());
		// The trailing rail may sit one block above or below the cart's rail (slopes).
		BlockPos target = this.findRail(level, behind);
		if (target == null) {
			return;
		}
		BlockState state = level.getBlockState(target);
		ItemStack drop = new ItemStack(state.getBlock().asItem());
		// Parity: only remove the rail if it fits fully into cart storage (chest-only, never spills).
		if (this.storeInChests(drop)) {
			level.setBlock(target, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			this.getEntity().stopFor(12);
		}
	}

	private BlockPos findRail(Level level, BlockPos base) {
		if (level.getBlockState(base).is(BlockTags.RAILS)) {
			return base;
		}
		if (level.getBlockState(base.below()).is(BlockTags.RAILS)) {
			return base.below();
		}
		if (level.getBlockState(base.above()).is(BlockTags.RAILS)) {
			return base.above();
		}
		return null;
	}

	/**
	 * Inserts the stack into the cart's chests only (no world spill). Returns {@code true} iff the whole stack
	 * was stored, mirroring the original {@code addItemToChest} "fully stored" gate.
	 */
	private boolean storeInChests(ItemStack stack) {
		for (CartModule module : this.getEntity().getModules()) {
			if (module instanceof ChestModule chest) {
				stack = HopperBlockEntity.addItem(null, chest, stack, null);
				if (stack.isEmpty()) {
					return true;
				}
			}
		}
		return stack.isEmpty();
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);

		ToggleButton toggle = new ToggleButton(
				ToggleButton.BG_NORMAL,
				ToggleButton.BG_HOVERED,
				ToggleButton.FG_CONTINUE,
				ToggleButton.FG_STOP,
				Component.translatable("screen.stevescarts.track_remover.toggle"));
		toggle.setFgIndex(this.enabled ? 0 : 1);
		toggle.onPress(() -> {
			this.enabled = !this.enabled;
			toggle.changeTexture();
			panel.sendToServer(PACKET_REMOVER_TOGGLE, buf -> buf.writeBoolean(this.enabled));
		});
		panel.add(toggle, 1, 15);
		panel.setSize(54, 30);

		panel.receiveOnServer(PACKET_REMOVER_TOGGLE, buf -> this.enabled = buf.readBoolean());
	}
}
