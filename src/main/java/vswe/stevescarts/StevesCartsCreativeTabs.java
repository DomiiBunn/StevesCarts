package vswe.stevescarts;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import vswe.stevescarts.block.StevesCartsBlocks;
import vswe.stevescarts.item.CartComponentItem;
import vswe.stevescarts.item.StevesCartsItems;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.StevesCartsModules;

/**
 * The three creative tabs (components, blocks, modules). Tabs are registered empty and populated in
 * {@link #buildContents(BuildCreativeModeTabContentsEvent)} so the module tab can iterate the fully
 * populated custom {@code ModuleType} registry at the right time.
 */
public final class StevesCartsCreativeTabs {

	public static final DeferredRegister<CreativeModeTab> TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StevesCarts.MODID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> COMPONENTS = TABS.register("components",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.stevescarts.components"))
					.icon(() -> StevesCartsItems.WOODEN_WHEELS.get().getDefaultInstance())
					.build());

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOCKS = TABS.register("blocks",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.stevescarts.blocks"))
					.icon(() -> StevesCartsBlocks.CART_ASSEMBLER.get().asItem().getDefaultInstance())
					.build());

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MODULES = TABS.register("modules",
			() -> CreativeModeTab.builder()
					.title(Component.translatable("itemGroup.stevescarts.modules"))
					.icon(() -> StevesCartsModules.STANDARD_HULL.get().asItem().getDefaultInstance())
					.build());

	private StevesCartsCreativeTabs() {
	}

	public static void buildContents(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == COMPONENTS.getKey()) {
			for (DeferredItem<CartComponentItem> item : StevesCartsItems.componentItems()) {
				event.accept(item.get());
			}
			event.accept(StevesCartsItems.CART.get());
		} else if (event.getTabKey() == BLOCKS.getKey()) {
			for (DeferredItem<?> item : StevesCartsBlocks.BLOCK_ITEMS) {
				event.accept(item.get());
			}
		} else if (event.getTabKey() == MODULES.getKey()) {
			for (ModuleType<?> type : StevesCartsRegistries.MODULE_TYPE_REGISTRY) {
				event.accept(type.asItem());
			}
		}
	}
}
