package vswe.stevescarts.item;

import java.util.Collection;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.entity.StevesCartsEntities;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleStorage;

/**
 * The cart item: places a {@link CartEntity} on a right-clicked rail, transferring module data + custom
 * name; borrows the cart entity's translation key; shows a shift-to-expand tooltip.
 */
public class CartItem extends Item {

	public static final Component PRESS_SHIFT = Component.translatable("tooltip.stevescarts.press_shift").withStyle(ChatFormatting.GRAY);

	public CartItem(Properties settings) {
		super(settings);
	}

	public static ItemStack createStack(Collection<CartModule> modules, HolderLookup.Provider provider) {
		ItemStack stack = StevesCartsItems.CART.get().getDefaultInstance();
		ModuleStorage.write(stack, modules, provider);
		return stack;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos blockPos = context.getClickedPos();
		BlockState blockState = level.getBlockState(blockPos);
		if (!blockState.is(BlockTags.RAILS)) {
			return InteractionResult.FAIL;
		}
		ItemStack itemStack = context.getItemInHand();
		if (!level.isClientSide) {
			RailShape railShape = blockState.getBlock() instanceof BaseRailBlock rail
					? blockState.getValue(rail.getShapeProperty())
					: RailShape.NORTH_SOUTH;
			double d = 0.0;
			if (railShape.isAscending()) {
				d = 0.5;
			}
			CartEntity entity = new CartEntity(StevesCartsEntities.CART.get(), level);
			entity.setPos((double) blockPos.getX() + 0.5, (double) blockPos.getY() + 0.0625 + d, (double) blockPos.getZ() + 0.5);
			entity.createModuleData(ModuleStorage.read(itemStack, level.registryAccess()));
			if (itemStack.has(DataComponents.CUSTOM_NAME)) {
				entity.setCustomName(itemStack.getHoverName());
			}
			level.addFreshEntity(entity);
			level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, blockPos);
		}
		itemStack.shrink(1);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		if (!(Screen.hasShiftDown() || flag.isAdvanced())) {
			tooltip.add(PRESS_SHIFT);
			return;
		}
		// TODO (parity with source: expanded module tooltip not yet implemented)
	}

	@Override
	public String getDescriptionId() {
		return StevesCartsEntities.CART.get().getDescriptionId();
	}
}
