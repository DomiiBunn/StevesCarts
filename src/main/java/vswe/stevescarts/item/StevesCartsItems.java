package vswe.stevescarts.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import vswe.stevescarts.StevesCarts;

public class StevesCartsItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StevesCarts.MODID);

	// Ordered list of component items; consumed by StevesCartsCreativeTabs to populate the components tab.
	private static final List<DeferredItem<CartComponentItem>> COMPONENT_ITEMS = new ArrayList<>();

	// Components
	public static final DeferredItem<CartComponentItem> WOODEN_WHEELS = component("wooden_wheels");
	public static final DeferredItem<CartComponentItem> IRON_WHEELS = component("iron_wheels");
	public static final DeferredItem<CartComponentItem> RED_PIGMENT = component("red_pigment");
	public static final DeferredItem<CartComponentItem> GREEN_PIGMENT = component("green_pigment");
	public static final DeferredItem<CartComponentItem> BLUE_PIGMENT = component("blue_pigment");
	public static final DeferredItem<CartComponentItem> GLASS_O_MAGIC = component("glass_o_magic");
	public static final DeferredItem<CartComponentItem> DYNAMITE = component("dynamite");
	public static final DeferredItem<CartComponentItem> SIMPLE_PCB = component("simple_pcb");
	public static final DeferredItem<CartComponentItem> GRAPHICAL_INTERFACE = component("graphical_interface");
	public static final DeferredItem<CartComponentItem> RAW_HANDLE = component("raw_handle");
	public static final DeferredItem<CartComponentItem> REFINED_HANDLE = component("refined_handle");
	public static final DeferredItem<CartComponentItem> SPEED_HANDLE = component("speed_handle");
	public static final DeferredItem<CartComponentItem> WHEEL = component("wheel");
	public static final DeferredItem<CartComponentItem> SAW_BLADE = component("saw_blade");
	public static final DeferredItem<CartComponentItem> ADVANCED_PCB = component("advanced_pcb");
	public static final DeferredItem<CartComponentItem> WOOD_CUTTING_CORE = component("wood_cutting_core");
	public static final DeferredItem<CartComponentItem> RAW_HARDENER = component("raw_hardener");
	public static final DeferredItem<CartComponentItem> REFINED_HARDENER = component("refined_hardener");
	public static final DeferredItem<CartComponentItem> HARDENED_MESH = component("hardened_mesh");
	public static final DeferredItem<CartComponentItem> STABILIZED_METAL = component("stabilized_metal");
	public static final DeferredItem<CartComponentItem> REINFORCED_METAL = component("reinforced_metal");
	public static final DeferredItem<CartComponentItem> REINFORCED_WHEELS = component("reinforced_wheels");
	public static final DeferredItem<CartComponentItem> PIPE = component("pipe");
	public static final DeferredItem<CartComponentItem> SHOOTING_STATION = component("shooting_station");
	public static final DeferredItem<CartComponentItem> ENTITY_SCANNER = component("entity_scanner");
	public static final DeferredItem<CartComponentItem> ENTITY_ANALYZER = component("entity_analyzer");
	public static final DeferredItem<CartComponentItem> EMPTY_DISK = component("empty_disk");
	public static final DeferredItem<CartComponentItem> TRI_TORCH = component("tri_torch");
	public static final DeferredItem<CartComponentItem> CHEST_PANE = component("chest_pane");
	public static final DeferredItem<CartComponentItem> LARGE_CHEST_PANE = component("large_chest_pane");
	public static final DeferredItem<CartComponentItem> HUGE_CHEST_PANE = component("huge_chest_pane");
	public static final DeferredItem<CartComponentItem> CHEST_LOCK = component("chest_lock");
	public static final DeferredItem<CartComponentItem> IRON_PANE = component("iron_pane");
	public static final DeferredItem<CartComponentItem> LARGE_IRON_PANE = component("large_iron_pane");
	public static final DeferredItem<CartComponentItem> HUGE_IRON_PANE = component("huge_iron_pane");
	public static final DeferredItem<CartComponentItem> DYNAMIC_PANE = component("dynamic_pane");
	public static final DeferredItem<CartComponentItem> LARGE_DYNAMIC_PANE = component("large_dynamic_pane");
	public static final DeferredItem<CartComponentItem> HUGE_DYNAMIC_PANE = component("huge_dynamic_pane");
	public static final DeferredItem<CartComponentItem> CLEANING_FAN = component("cleaning_fan");
	public static final DeferredItem<CartComponentItem> CLEANING_CORE = component("cleaning_core");
	public static final DeferredItem<CartComponentItem> CLEANING_TUBE = component("cleaning_tube");
	public static final DeferredItem<CartComponentItem> FUSE = component("fuse");
	public static final DeferredItem<CartComponentItem> SOLAR_PANEL = component("solar_panel");
	public static final DeferredItem<CartComponentItem> EYE_OF_GALGADOR = component("eye_of_galgador");
	public static final DeferredItem<CartComponentItem> LUMP_OF_GALGADOR = component("lump_of_galgador");
	public static final DeferredItem<CartComponentItem> GALGADORIAN_METAL = component("galgadorian_metal");
	public static final DeferredItem<CartComponentItem> LARGE_LUMP_OF_GALGADOR = component("large_lump_of_galgador");
	public static final DeferredItem<CartComponentItem> ENHANCED_GALGADORIAN_METAL = component("enhanced_galgadorian_metal");
	public static final DeferredItem<CartComponentItem> STOLEN_PRESENT = component("stolen_present");
	public static final DeferredItem<CartComponentItem> GREEN_WRAPPING_PAPER = component("green_wrapping_paper");
	public static final DeferredItem<CartComponentItem> RED_WRAPPING_PAPER = component("red_wrapping_paper");
	public static final DeferredItem<CartComponentItem> WARM_HAT = component("warm_hat");
	public static final DeferredItem<CartComponentItem> RED_GIFT_RIBBON = component("red_gift_ribbon");
	public static final DeferredItem<CartComponentItem> YELLOW_GIFT_RIBBON = component("yellow_gift_ribbon");
	public static final DeferredItem<CartComponentItem> SOCK = component("sock");
	public static final DeferredItem<CartComponentItem> STUFFED_SOCK = component("stuffed_sock");
	public static final DeferredItem<CartComponentItem> ADVANCED_SOLAR_PANEL = component("advanced_solar_panel");
	public static final DeferredItem<CartComponentItem> BLANK_UPGRADE = component("blank_upgrade");
	public static final DeferredItem<CartComponentItem> TANK_VALVE = component("tank_valve");
	public static final DeferredItem<CartComponentItem> TANK_PANE = component("tank_pane");
	public static final DeferredItem<CartComponentItem> LARGE_TANK_PANE = component("large_tank_pane");
	public static final DeferredItem<CartComponentItem> HUGE_TANK_PANE = component("huge_tank_pane");
	public static final DeferredItem<CartComponentItem> FLUID_CLEANING_CORE = component("fluid_cleaning_core");
	public static final DeferredItem<CartComponentItem> FLUID_CLEANING_TUBE = component("fluid_cleaning_tube");
	public static final DeferredItem<CartComponentItem> EXPLOSIVE_EASTER_EGG = component("explosive_easter_egg");
	public static final DeferredItem<CartComponentItem> BURNING_EASTER_EGG = component("burning_easter_egg");
	public static final DeferredItem<CartComponentItem> GLISTERING_EASTER_EGG = component("glistering_easter_egg");
	public static final DeferredItem<CartComponentItem> CHOCOLATE_EASTER_EGG = component("chocolate_easter_egg");
	public static final DeferredItem<CartComponentItem> PAINTED_EASTER_EGG = component("painted_easter_egg");
	public static final DeferredItem<CartComponentItem> BASKET = component("basket");
	public static final DeferredItem<CartComponentItem> OAK_LOG = component("oak_log");
	public static final DeferredItem<CartComponentItem> OAK_TWIG = component("oak_twig");
	public static final DeferredItem<CartComponentItem> SPRUCE_LOG = component("spruce_log");
	public static final DeferredItem<CartComponentItem> SPRUCE_TWIG = component("spruce_twig");
	public static final DeferredItem<CartComponentItem> BIRCH_LOG = component("birch_log");
	public static final DeferredItem<CartComponentItem> BIRCH_TWIG = component("birch_twig");
	public static final DeferredItem<CartComponentItem> JUNGLE_LOG = component("jungle_log");
	public static final DeferredItem<CartComponentItem> JUNGLE_TWIG = component("jungle_twig");
	public static final DeferredItem<CartComponentItem> HARDENED_SAW_BLADE = component("hardened_saw_blade");
	public static final DeferredItem<CartComponentItem> GALGADORIAN_SAW_BLADE = component("galgadorian_saw_blade");
	public static final DeferredItem<CartComponentItem> GALGADORIAN_WHEELS = component("galgadorian_wheels");
	public static final DeferredItem<CartComponentItem> IRON_BLADE = component("iron_blade");
	public static final DeferredItem<CartComponentItem> BLADE_ARM = component("blade_arm");

	public static final DeferredItem<CartItem> CART = ITEMS.registerItem("cart",
			properties -> new CartItem(properties.stacksTo(1)));

	private static DeferredItem<CartComponentItem> component(String name) {
		DeferredItem<CartComponentItem> item = ITEMS.registerItem(name, CartComponentItem::new);
		COMPONENT_ITEMS.add(item);
		return item;
	}

	/** Ordered, unmodifiable view of the component items, for the components creative tab. */
	public static List<DeferredItem<CartComponentItem>> componentItems() {
		return Collections.unmodifiableList(COMPONENT_ITEMS);
	}

	public static void register(IEventBus bus) {
		ITEMS.register(bus);
	}
}
