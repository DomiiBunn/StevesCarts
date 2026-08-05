package vswe.stevescarts.module;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class ModuleItem extends Item {
	private final Supplier<ModuleType<?>> type;

	public ModuleItem(Item.Properties properties, Supplier<ModuleType<?>> type) {
		super(properties.stacksTo(1));
		this.type = type;
	}

	public ModuleType<?> getType() {
		return this.type.get();
	}

	@Override
	public String getDescriptionId() {
		return getType().getTranslationKey();
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		// TODO
	}
}
