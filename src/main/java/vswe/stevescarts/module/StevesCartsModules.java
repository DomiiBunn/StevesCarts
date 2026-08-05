package vswe.stevescarts.module;

import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.StevesCartsRegistries;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.addon.BrakeModule;
import vswe.stevescarts.module.addon.InvisibilityModule;
import vswe.stevescarts.item.StevesCartsItems;
import vswe.stevescarts.module.attachment.BridgeBuilderModule;
import vswe.stevescarts.module.attachment.FertilizerModule;
import vswe.stevescarts.module.attachment.FireworkDisplayModule;
import vswe.stevescarts.module.attachment.HydratorModule;
import vswe.stevescarts.module.attachment.LiquidCleanerModule;
import vswe.stevescarts.module.attachment.RailerModule;
import vswe.stevescarts.module.attachment.SeatModule;
import vswe.stevescarts.module.attachment.TorchPlacerModule;
import vswe.stevescarts.module.attachment.TrackRemoverModule;
import vswe.stevescarts.module.engine.AdvancedThermalEngineModule;
import vswe.stevescarts.module.engine.CoalEngineModule;
import vswe.stevescarts.module.engine.SolarEngineModule;
import vswe.stevescarts.module.engine.ThermalEngineModule;
import vswe.stevescarts.module.hull.HullData;
import vswe.stevescarts.module.hull.HullModule;
import vswe.stevescarts.module.hull.HullModuleType;
import vswe.stevescarts.module.storage.ChestModule;
import vswe.stevescarts.module.storage.ExtractingChestsModule;
import vswe.stevescarts.module.storage.TankModule;
import vswe.stevescarts.module.tool.DrillModule;
import vswe.stevescarts.module.tool.FarmerModule;
import vswe.stevescarts.module.tool.ToolModuleType;
import vswe.stevescarts.module.tool.TreeTapModule;
import vswe.stevescarts.module.tool.WoodcutterModule;

import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registration aggregator for every {@link ModuleType}. Owns the module {@link #ITEMS} register
 * (one {@link ModuleItem} per module type) and drives all {@code MODULE_TYPES.register} calls.
 *
 * <p>The old circular dependency (a {@code ModuleType} used to create and register its own item
 * inside its constructor) is broken with lazy suppliers: the type and its item are registered as
 * name-aligned siblings, and the type is {@link ModuleType#bindItem bound} to its item supplier
 * during the deferred registration of the type. Every static field is a
 * {@link DeferredHolder}; downstream callers use {@code .get()}.</p>
 */
public class StevesCartsModules {
	/** Module items &mdash; one {@link ModuleItem} per registered {@link ModuleType}, name-aligned to the type. */
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StevesCarts.MODID);

	private static final DeferredRegister<ModuleType<?>> MODULE_TYPES = StevesCartsRegistries.MODULE_TYPES;

	// Hulls
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> WOODEN_HULL = registerHull("wooden_hull", HullModule::new, new HullData(50, 1, 0, 15));
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> STANDARD_HULL = registerHull("standard_hull", HullModule::new, new HullData(200, 3, 6, 50));
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> REINFORCED_HULL = registerHull("reinforced_hull", HullModule::new, new HullData(500, 5, 12, 150));
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> MECHANICAL_PIG = registerHull("mechanical_pig", HullModule::new, EnumSet.of(ModuleSide.FRONT), new HullData(150, 4, 2, 50));
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> CREATIVE_HULL = registerHull("creative_hull", HullModule::new, new HullData(10000, 5, 12, 150));
	public static final DeferredHolder<ModuleType<?>, HullModuleType<HullModule>> GALGADORIAN_HULL = registerHull("galgadorian_hull", HullModule::new, new HullData(1000, 5, 12, 150));

	// Storage
	public static final DeferredHolder<ModuleType<?>, ModuleType<ChestModule>> FRONT_CHEST = registerRegularChest("front_chest", (entity, type) -> new ChestModule(entity, type, 4, 3), EnumSet.of(ModuleSide.FRONT), 5);
	public static final DeferredHolder<ModuleType<?>, ModuleType<ChestModule>> TOP_CHEST = registerRegularChest("top_chest", (entity, type) -> new ChestModule(entity, type, 6, 3), EnumSet.of(ModuleSide.TOP), 5);
	public static final DeferredHolder<ModuleType<?>, ModuleType<ChestModule>> SIDE_CHESTS = registerRegularChest("side_chests", (entity, type) -> new ChestModule(entity, type, 5, 3), EnumSet.of(ModuleSide.LEFT, ModuleSide.RIGHT), 3);
	public static final DeferredHolder<ModuleType<?>, ModuleType<ChestModule>> EXTRACTING_CHESTS = registerRegularChest("extracting_chests", ExtractingChestsModule::new, EnumSet.of(ModuleSide.LEFT, ModuleSide.RIGHT, ModuleSide.CENTER), 75);
	public static final DeferredHolder<ModuleType<?>, ModuleType<TankModule>> TOP_TANK = registerRegularTank("top_tank", 14, EnumSet.of(ModuleSide.TOP), 22, false);
	public static final DeferredHolder<ModuleType<?>, ModuleType<TankModule>> FRONT_TANK = registerRegularTank("front_tank", 8, EnumSet.of(ModuleSide.FRONT), 15, false);
	public static final DeferredHolder<ModuleType<?>, ModuleType<TankModule>> SIDE_TANKS = registerRegularTank("side_tanks", 8, EnumSet.of(ModuleSide.LEFT, ModuleSide.RIGHT), 10, false);
	public static final DeferredHolder<ModuleType<?>, ModuleType<TankModule>> OPEN_TANK = registerRegularTank("open_tank", 14, EnumSet.of(ModuleSide.TOP), 22, false);
	public static final DeferredHolder<ModuleType<?>, ModuleType<TankModule>> ADVANCED_TANK = registerRegularTank("advanced_tank", 32, EnumSet.of(ModuleSide.CENTER, ModuleSide.TOP), 54, true);

	// Engines
	public static final DeferredHolder<ModuleType<?>, ModuleType<CoalEngineModule>> TINY_COAL_ENGINE = registerCoalEngine("tiny_coal_engine", 1, 0.5f, 2, ModuleTags.INCOMPATIBLE_WITH_TINY_COAL_ENGINE);
	public static final DeferredHolder<ModuleType<?>, ModuleType<CoalEngineModule>> COAL_ENGINE = registerCoalEngine("coal_engine", 3, 2.25f, 15, ModuleTags.INCOMPATIBLE_WITH_COAL_ENGINE);
	public static final DeferredHolder<ModuleType<?>, ModuleType<SolarEngineModule>> SOLAR_ENGINE = registerSolarEngine("solar_engine", 12, 100000L);
	public static final DeferredHolder<ModuleType<?>, ModuleType<SolarEngineModule>> ADVANCED_SOLAR_ENGINE = registerSolarEngine("advanced_solar_engine", 20, 200000L);
	public static final DeferredHolder<ModuleType<?>, ModuleType<ThermalEngineModule>> THERMAL_ENGINE = registerThermalEngine("thermal_engine", ThermalEngineModule::new, 28, 1, ModuleTags.INCOMPATIBLE_WITH_THERMAL_ENGINE);
	public static final DeferredHolder<ModuleType<?>, ModuleType<ThermalEngineModule>> ADVANCED_THERMAL_ENGINE = registerThermalEngine("advanced_thermal_engine", AdvancedThermalEngineModule::new, 58, 2, ModuleTags.INCOMPATIBLE_WITH_ADVANCED_THERMAL_ENGINE);

	// Attachments
	public static final DeferredHolder<ModuleType<?>, ModuleType<SeatModule>> SEAT = registerModule("seat",
			() -> new ModuleType<>(SeatModule::new, StevesCarts.id("seat"), 3, EnumSet.of(ModuleSide.CENTER, ModuleSide.TOP), ModuleGroup.ATTACHMENT, true, false, true, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<FireworkDisplayModule>> FIREWORK_DISPLAY = registerModule("firework_display",
			() -> new ModuleType<>(FireworkDisplayModule::new, StevesCarts.id("firework_display"), 45, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ATTACHMENT, false, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<TorchPlacerModule>> TORCH_PLACER = registerModule("torch_placer",
			() -> new ModuleType<>(TorchPlacerModule::new, StevesCarts.id("torch_placer"), 14, EnumSet.of(ModuleSide.LEFT, ModuleSide.RIGHT), ModuleGroup.ATTACHMENT, true, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<RailerModule>> RAILER = registerModule("railer",
			() -> new ModuleType<>((minecart, type) -> new RailerModule(minecart, type, 1), StevesCarts.id("railer"), 3, EnumSet.of(ModuleSide.TOP), ModuleGroup.ATTACHMENT, true, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<RailerModule>> LARGE_RAILER = registerModule("large_railer",
			() -> new ModuleType<>((minecart, type) -> new RailerModule(minecart, type, 2), StevesCarts.id("large_railer"), 9, EnumSet.of(ModuleSide.TOP), ModuleGroup.ATTACHMENT, true, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<BridgeBuilderModule>> BRIDGE_BUILDER = registerModule("bridge_builder",
			() -> new ModuleType<>(BridgeBuilderModule::new, StevesCarts.id("bridge_builder"), 12, EnumSet.of(ModuleSide.FRONT), ModuleGroup.ATTACHMENT, true, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<HydratorModule>> HYDRATOR = registerModule("hydrator",
			() -> new ModuleType<>(HydratorModule::new, StevesCarts.id("hydrator"), 6, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ATTACHMENT, false, false, false, null,
					Util.make(new Object2IntOpenHashMap<>(), m -> m.put(ModuleTags.TANKS, 1))));

	// Addons
	public static final DeferredHolder<ModuleType<?>, ModuleType<BrakeModule>> BRAKE = registerModule("brake",
			() -> new ModuleType<>(BrakeModule::new, StevesCarts.id("brake"), 12, EnumSet.of(ModuleSide.RIGHT), ModuleGroup.ADDON, true, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<InvisibilityModule>> INVISIBILITY_CORE = registerModule("invisibility_core",
			() -> new ModuleType<>(InvisibilityModule::new, StevesCarts.id("invisibility_core"), 21, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ADDON, false, false, false, null, null));

	// Tools (worker modules — WORKERS-SPEC §2). Drills run at literal priority 150; farmers/woodcutters NORMAL.
	// Galgadorian tiers are unbreakable (Ingredient.EMPTY / maxDur 0). Concrete classes land in Phase T1.
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<DrillModule>> IRON_DRILL = registerTool("iron_drill",
			(c, t) -> new DrillModule(c, t, 3, 1, 40f, 50_000, Ingredient.of(Tags.Items.INGOTS_IRON), 20_000, 50), 3, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<DrillModule>> BASIC_DRILL = registerTool("basic_drill",
			(c, t) -> new DrillModule(c, t, 3, 1, 8f, 300_000, Ingredient.of(Tags.Items.GEMS_DIAMOND), 100_000, 50), 10, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<DrillModule>> HARDENED_DRILL = registerTool("hardened_drill",
			(c, t) -> new DrillModule(c, t, 5, 2, 4f, 1_000_000, Ingredient.of(StevesCartsItems.REINFORCED_METAL), 450_000, 200), 45, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<DrillModule>> GALGADORIAN_DRILL = registerTool("galgadorian_drill",
			(c, t) -> new DrillModule(c, t, 9, 4, 0f, 0, Ingredient.EMPTY, 0, 0), 150, true);

	public static final DeferredHolder<ModuleType<?>, ToolModuleType<FarmerModule>> BASIC_FARMER = registerTool("basic_farmer",
			(c, t) -> new FarmerModule(c, t, 1, 300_000, Ingredient.of(Tags.Items.GEMS_DIAMOND), 150_000, 500), 36, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<FarmerModule>> GALGADORIAN_FARMER = registerTool("galgadorian_farmer",
			(c, t) -> new FarmerModule(c, t, 2, 0, Ingredient.EMPTY, 0, 0), 55, true);

	public static final DeferredHolder<ModuleType<?>, ToolModuleType<WoodcutterModule>> BASIC_WOOD_CUTTER = registerTool("basic_wood_cutter",
			(c, t) -> new WoodcutterModule(c, t, 0.80f, 320_000, Ingredient.of(Tags.Items.GEMS_DIAMOND), 160_000, 150), 34, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<WoodcutterModule>> HARDENED_WOOD_CUTTER = registerTool("hardened_wood_cutter",
			(c, t) -> new WoodcutterModule(c, t, 1.00f, 640_000, Ingredient.of(StevesCartsItems.REINFORCED_METAL), 320_000, 400), 65, false);
	public static final DeferredHolder<ModuleType<?>, ToolModuleType<WoodcutterModule>> GALGADORIAN_WOOD_CUTTER = registerTool("galgadorian_wood_cutter",
			(c, t) -> new WoodcutterModule(c, t, 1.25f, 0, Ingredient.EMPTY, 0, 0), 120, true);

	public static final DeferredHolder<ModuleType<?>, ModuleType<TreeTapModule>> TREE_TAP = registerModule("tree_tap",
			() -> new ModuleType<>(TreeTapModule::new, StevesCarts.id("tree_tap"), 15, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ATTACHMENT, false, false, false, null,
					Util.make(new Object2IntOpenHashMap<>(), m -> m.put(ModuleTags.WOODCUTTERS, 1))));

	// Non-tool worker attachments (WORKERS-SPEC §2.3) — plain ModuleType, no durability.
	public static final DeferredHolder<ModuleType<?>, ModuleType<FertilizerModule>> FERTILIZER = registerModule("fertilizer",
			() -> new ModuleType<>(FertilizerModule::new, StevesCarts.id("fertilizer"), 10, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ATTACHMENT, false, false, false, null, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<TrackRemoverModule>> TRACK_REMOVER = registerModule("track_remover",
			() -> new ModuleType<>(TrackRemoverModule::new, StevesCarts.id("track_remover"), 8, EnumSet.of(ModuleSide.TOP, ModuleSide.BACK), ModuleGroup.ATTACHMENT, true, false, false, ModuleTags.INCOMPATIBLE_WITH_TRACK_REMOVER, null));
	public static final DeferredHolder<ModuleType<?>, ModuleType<LiquidCleanerModule>> LIQUID_CLEANER = registerModule("liquid_cleaner",
			() -> new ModuleType<>(LiquidCleanerModule::new, StevesCarts.id("liquid_cleaner"), 30, EnumSet.of(ModuleSide.CENTER), ModuleGroup.ATTACHMENT, true, false, false, null,
					Util.make(new Object2IntOpenHashMap<>(), m -> m.put(ModuleTags.TANKS, 1))));

	private StevesCartsModules() {
	}

	/**
	 * Registers a module {@link ModuleType} and its paired name-aligned {@link ModuleItem} as siblings,
	 * lazily binding the type to its item to break the type&harr;item cycle.
	 */
	private static <T extends CartModule, M extends ModuleType<T>> DeferredHolder<ModuleType<?>, M> registerModule(String name, Supplier<M> typeSupplier) {
		AtomicReference<DeferredItem<ModuleItem>> itemRef = new AtomicReference<>();
		DeferredHolder<ModuleType<?>, M> typeHolder = MODULE_TYPES.register(name, () -> {
			M type = typeSupplier.get();
			type.bindItem(itemRef.get());
			return type;
		});
		itemRef.set(ITEMS.register(name, () -> new ModuleItem(new Item.Properties(), () -> typeHolder.get())));
		return typeHolder;
	}

	private static <T extends HullModule> DeferredHolder<ModuleType<?>, HullModuleType<T>> registerHull(String name, BiFunction<CartEntity, ModuleType<T>, T> factory, EnumSet<ModuleSide> sides, HullData hullData) {
		ResourceLocation id = StevesCarts.id(name);
		return registerModule(name, () -> new HullModuleType<>(factory, id, sides, hullData));
	}

	private static <T extends HullModule> DeferredHolder<ModuleType<?>, HullModuleType<T>> registerHull(String name, BiFunction<CartEntity, ModuleType<T>, T> factory, HullData hullData) {
		return registerHull(name, factory, EnumSet.noneOf(ModuleSide.class), hullData);
	}

	private static <T extends ChestModule> DeferredHolder<ModuleType<?>, ModuleType<T>> registerRegularChest(String name, BiFunction<CartEntity, ModuleType<T>, T> factory, EnumSet<ModuleSide> sides, int cost) {
		ResourceLocation id = StevesCarts.id(name);
		return registerModule(name, () -> new ModuleType<>(factory, id, cost, sides, ModuleGroup.STORAGE, true, false, false, null, null));
	}

	private static DeferredHolder<ModuleType<?>, ModuleType<TankModule>> registerRegularTank(String name, int buckets, EnumSet<ModuleSide> sides, int moduleCost, boolean noHullTop) {
		ResourceLocation id = StevesCarts.id(name);
		int capacityMb = buckets * FluidType.BUCKET_VOLUME;
		return registerModule(name, () -> new ModuleType<>((entity, type) -> new TankModule(entity, type, capacityMb), id, moduleCost, sides, ModuleGroup.STORAGE, true, false, noHullTop, null, null));
	}

	private static DeferredHolder<ModuleType<?>, ModuleType<CoalEngineModule>> registerCoalEngine(String name, int fuelSlots, float multiplier, int cost, TagKey<ModuleType<?>> incompatibilities) {
		ResourceLocation id = StevesCarts.id(name);
		return registerModule(name, () -> new ModuleType<>((cartEntity, moduleType) -> new CoalEngineModule(cartEntity, moduleType, fuelSlots, multiplier), id, cost, EnumSet.of(ModuleSide.BACK), ModuleGroup.ENGINE, true, false, false, incompatibilities, null));
	}

	private static DeferredHolder<ModuleType<?>, ModuleType<SolarEngineModule>> registerSolarEngine(String name, int cost, long maxPower) {
		ResourceLocation id = StevesCarts.id(name);
		return registerModule(name, () -> new ModuleType<>((cartEntity, moduleType) -> new SolarEngineModule(cartEntity, moduleType, maxPower), id, cost, EnumSet.of(ModuleSide.CENTER, ModuleSide.TOP), ModuleGroup.ENGINE, true, false, true, null, null));
	}

	private static DeferredHolder<ModuleType<?>, ModuleType<ThermalEngineModule>> registerThermalEngine(String name, BiFunction<CartEntity, ModuleType<ThermalEngineModule>, ThermalEngineModule> factory, int cost, int tanks, TagKey<ModuleType<?>> incompat) {
		ResourceLocation id = StevesCarts.id(name);
		Object2IntMap<TagKey<ModuleType<?>>> reqs = new Object2IntOpenHashMap<>();
		reqs.put(ModuleTags.TANKS, tanks);
		return registerModule(name, () -> new ModuleType<>(factory, id, cost, EnumSet.noneOf(ModuleSide.class), ModuleGroup.ENGINE, false, false, false, incompat, reqs));
	}

	/**
	 * Registers a worker tool as a {@link ToolModuleType} in {@link ModuleGroup#TOOL} (the assembler's single
	 * tool slot enforces "one tool" &mdash; no dedicated tag needed). Mounted on {@link ModuleSide#FRONT} with
	 * an on-cart renderer. {@code unbreakable} flows into {@link ToolModuleType#isUnbreakable()}, which the
	 * durability plumbing in {@link vswe.stevescarts.module.tool.AbstractToolModule} branches on.
	 */
	private static <T extends CartModule> DeferredHolder<ModuleType<?>, ToolModuleType<T>> registerTool(String name, BiFunction<CartEntity, ModuleType<T>, T> factory, int cost, boolean unbreakable) {
		ResourceLocation id = StevesCarts.id(name);
		return registerModule(name, () -> new ToolModuleType<>(factory, id, cost, EnumSet.of(ModuleSide.FRONT), ModuleGroup.TOOL, true, false, false, null, null, unbreakable));
	}
}
