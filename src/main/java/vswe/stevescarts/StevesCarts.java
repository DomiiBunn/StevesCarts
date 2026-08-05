package vswe.stevescarts;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vswe.stevescarts.block.StevesCartsBlocks;
import vswe.stevescarts.block.entity.StevesCartsBlockEntities;
import vswe.stevescarts.data.StevesCartsDatagen;
import vswe.stevescarts.entity.StevesCartsEntities;
import vswe.stevescarts.item.StevesCartsItems;
import vswe.stevescarts.module.StevesCartsModules;
import vswe.stevescarts.network.StevesCartsPayloads;

@Mod(StevesCarts.MODID)
public final class StevesCarts {
	public static final String MODID = "stevescarts";
	public static final Logger LOGGER = LoggerFactory.getLogger("StevesCarts");

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MODID, path);
	}

	public StevesCarts(IEventBus bus, ModContainer container) {
		// Content registration (deferred onto the mod event bus; no eager Registry.register anywhere).
		StevesCartsRegistries.MODULE_TYPES.register(bus);   // custom registry content
		StevesCartsModules.ITEMS.register(bus);             // module items
		StevesCartsItems.ITEMS.register(bus);               // components + cart item
		StevesCartsBlocks.register(bus);                    // blocks + block-items
		StevesCartsBlockEntities.register(bus);
		StevesCartsEntities.ENTITIES.register(bus);
		StevesCartsMenus.MENUS.register(bus);
		StevesCartsCreativeTabs.TABS.register(bus);

		// Event wiring (mod event bus).
		bus.addListener(StevesCartsRegistries::onNewRegistry);   // NewRegistryEvent
		bus.addListener(StevesCartsPayloads::register);          // RegisterPayloadHandlersEvent
		bus.addListener(StevesCartsCapabilities::register);      // RegisterCapabilitiesEvent
		bus.addListener(StevesCartsCreativeTabs::buildContents); // BuildCreativeModeTabContentsEvent
		bus.addListener(StevesCartsDatagen::gatherData);         // GatherDataEvent (datagen, Dist-agnostic)
		// client-only listeners are registered from StevesCartsClient (Dist.CLIENT)

		LOGGER.info("Steves Carts is done for now, now to let other mods have their turn..."); // easter egg :>
	}
}
