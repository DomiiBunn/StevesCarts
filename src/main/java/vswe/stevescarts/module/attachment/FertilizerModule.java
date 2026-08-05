package vswe.stevescarts.module.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.Worker;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.DurabilityBar;
import vswe.stevescarts.screen.widget.Label;

/**
 * Bonemeals crop-like blocks in a small area around the cart's rail position, consuming a stored fertilizer
 * charge. The charge is loaded from a filtered single-slot supply inventory ({@code tick()}): bone meal adds
 * +4, a whole bone adds +12, up to {@link #MAX} (768). Each successful bonemeal spends 2 charge.
 *
 * <p>Priority is {@link Worker#HIGHEST_PRIORITY} so fertilizing runs before harvesting/tilling workers. The
 * charge total is pushed to the viewing client over {@code fert_update} for the GUI bar. No on-cart renderer.</p>
 */
public class FertilizerModule extends CartModule implements Worker, Configurable {
	public static final ResourceLocation PACKET_FERT_UPDATE = StevesCarts.id("fert_update");

	private static final int MAX = 768;

	private final SimpleContainer supply = new SimpleContainer(1);
	private final int range = 1;
	private int fert;
	private int lastSentFert = -1;

	public FertilizerModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public int getPriority() {
		return HIGHEST_PRIORITY;
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.putShort("Fert", (short) this.fert);
		nbt.put("Supply", this.supply.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.fert = nbt.getShort("Fert");
		this.supply.fromTag(nbt.getList("Supply", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void tick() {
		Level level = this.getEntity().level();
		if (level.isClientSide) {
			return;
		}
		ItemStack stack = this.supply.getItem(0);
		if (stack.isEmpty()) {
			return;
		}
		if (stack.is(Items.BONE_MEAL) && this.fert <= MAX - 4) {
			stack.shrink(1);
			this.fert = Math.min(MAX, this.fert + 4);
		} else if (stack.is(Items.BONE) && this.fert <= MAX - 12) {
			stack.shrink(1);
			this.fert = Math.min(MAX, this.fert + 12);
		}
	}

	@Override
	public void work() {
		Level level = this.getEntity().level();
		if (level.isClientSide) {
			return;
		}
		BlockPos center = this.getRailPos();
		RandomSource random = level.getRandom();
		for (int i = -this.range; i <= this.range; i++) {
			for (int j = -this.range; j <= this.range; j++) {
				if (this.fert > 0 && random.nextInt(25) == 0) {
					this.fertilize(level, center.offset(i, 0, j));
				}
			}
		}
	}

	private void fertilize(Level level, BlockPos pos) {
		if (this.fert <= 0) {
			return;
		}
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof BonemealableBlock bonemealable) {
			if (bonemealable.isValidBonemealTarget(level, pos, state)) {
				RandomSource random = level.getRandom();
				if (bonemealable.isBonemealSuccess(level, random, pos, state)) {
					bonemealable.performBonemeal((ServerLevel) level, random, pos, state);
					this.fert -= 2;
				}
			}
		}
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);
		panel.addSlot(this.supply, 0, 1, 15 + 1, stack -> stack.is(Items.BONE) || stack.is(Items.BONE_MEAL), true);
		panel.add(new DurabilityBar(() -> this.fert, () -> MAX), 22, 18, 40, 6);
		panel.setSize(66, 33);

		panel.addTicker(() -> {
			if (this.fert != this.lastSentFert) {
				this.lastSentFert = this.fert;
				panel.sendToClient(PACKET_FERT_UPDATE, buf -> buf.writeVarInt(this.fert));
			}
		});
		panel.receiveOnClient(PACKET_FERT_UPDATE, buf -> this.fert = buf.readVarInt());
	}
}
