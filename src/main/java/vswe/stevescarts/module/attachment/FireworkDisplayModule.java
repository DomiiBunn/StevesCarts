package vswe.stevescarts.module.attachment;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.Configurable;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.screen.CartMenu;
import vswe.stevescarts.screen.ModulePanel;
import vswe.stevescarts.screen.widget.Label;

/**
 * On cart activation, launches a firework from the highest occupied slot of a 15-slot inventory. Per the
 * port's §H decision the firework is spawned directly as a {@link FireworkRocketEntity} with the vanilla
 * "straight up" motion (rather than reconstructing a synthetic dispenser {@code BlockSource}), consuming one
 * rocket from the slot exactly as the original dispenser behaviour did.
 */
public class FireworkDisplayModule extends CartModule implements Configurable {
	public static final BlockState DISPENSER_BLOCKSTATE = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.UP);

	private final SimpleContainer inventory = new SimpleContainer(15);

	public FireworkDisplayModule(CartEntity minecart, ModuleType<?> type) {
		super(minecart, type);
	}

	@Override
	public void writeToNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		nbt.put("Fireworks", this.inventory.createTag(provider));
		super.writeToNbt(nbt, provider);
	}

	@Override
	public void readFromNbt(CompoundTag nbt, HolderLookup.Provider provider) {
		this.inventory.fromTag(nbt.getList("Fireworks", Tag.TAG_COMPOUND), provider);
		super.readFromNbt(nbt, provider);
	}

	@Override
	public void onActivate() {
		int nextIndex = -1;
		for (int i = 0; i < this.inventory.getContainerSize(); i++) {
			if (!this.inventory.getItem(i).isEmpty()) {
				nextIndex = i;
			}
		}

		if (nextIndex != -1) {
			Level level = this.getEntity().level();
			if (level.isClientSide) {
				return;
			}
			ItemStack stack = this.inventory.getItem(nextIndex);
			FireworkRocketEntity rocket = new FireworkRocketEntity(level,
					this.getEntity().getX(), this.getEntity().getY(), this.getEntity().getZ(), stack);
			level.addFreshEntity(rocket);
			stack.shrink(1);
		}
	}

	@Override
	public void configure(ModulePanel panel, CartMenu menu, Player player) {
		panel.add(new Label(this.getType().getTranslationText()), 0, 0);
		for (int i = 0; i < this.inventory.getContainerSize(); i++) {
			int col = i % 5;
			int row = i / 5;
			panel.addSlot(this.inventory, i, col * 18 + 1, 10 + row * 18 + 1, stack -> stack.is(Items.FIREWORK_ROCKET), true);
		}
		panel.setSize(90, 64);
	}
}
