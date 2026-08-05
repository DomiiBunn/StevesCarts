package vswe.stevescarts.module.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;
import vswe.stevescarts.screen.widget.LightThresholdWidget;

/**
 * Places torches around the rail when the local light drops below a configurable threshold, consuming from a
 * 3-slot torch inventory. The threshold slider syncs C2S over {@code threshold_update}.
 */
public class TorchPlacerModule extends CartModule implements Configurable, Worker {
	public static final ResourceLocation PACKET_THRESHOLD_UPDATE = StevesCarts.id("threshold_update");

	private static final BlockState TORCH_STATE = Blocks.TORCH.defaultBlockState();
	private final SimpleContainer torchInventory;
	private int threshold = 7;

	public TorchPlacerModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
		this.torchInventory = new SimpleContainer(3);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Inventory", this.torchInventory.createTag(provider));
		nbt.putInt("Threshold", this.threshold);
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.torchInventory.fromTag(nbt.getList("Inventory", Tag.TAG_COMPOUND), provider);
		this.threshold = nbt.getInt("Threshold");
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void work() {
		Level level = this.getEntity().level();
		if (level.isClientSide) {
			return;
		}
		int x = (int) Math.floor(this.getEntity().getX());
		int y = (int) Math.floor(this.getEntity().getY());
		int z = (int) Math.floor(this.getEntity().getZ());
		BlockPos.MutableBlockPos railPos = new BlockPos.MutableBlockPos(x, y, z);

		if (level.getBlockState(railPos.below()).is(BlockTags.RAILS)) {
			railPos.move(Direction.DOWN);
		}

		for (int i = 0; i < 4; i++) {
			BlockPos pos = railPos.relative(Direction.from2DDataValue(i));
			if (level.getMaxLocalRawBrightness(pos) > this.threshold || !level.getBlockState(pos).isAir()) {
				continue;
			}
			if (Block.canSupportCenter(level, pos.below(), Direction.UP)) {
				for (int slot = 0; slot < this.torchInventory.getContainerSize(); slot++) {
					ItemStack stack = this.torchInventory.getItem(slot);
					if (!stack.isEmpty() && stack.is(Items.TORCH)) {
						level.setBlock(pos, TORCH_STATE, Block.UPDATE_ALL);
						stack.shrink(1);
						break;
					}
				}
			}
		}
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);

		for (int i = 0; i < this.torchInventory.getContainerSize(); i++) {
			panel.addSlot(this.torchInventory, i, i * 18 + 1, 15 + 1, stack -> stack.is(Items.TORCH), true);
		}

		LightThresholdWidget thresholdWidget = new LightThresholdWidget(
				() -> this.getEntity().level().getMaxLocalRawBrightness(this.getEntity().blockPosition()),
				this.threshold,
				i -> {
					this.threshold = i;
					panel.sendToServer(PACKET_THRESHOLD_UPDATE, buf -> buf.writeByte((byte) i));
				});
		panel.add(thresholdWidget, 0, 35, 46, 9);
		panel.setSize(60, 45);

		panel.receiveOnServer(PACKET_THRESHOLD_UPDATE, buf -> this.threshold = buf.readByte());
	}

	public boolean hasTorch(int index) {
		return this.torchInventory.getItem(index).is(Items.TORCH);
	}
}
