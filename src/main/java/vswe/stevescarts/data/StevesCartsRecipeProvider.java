package vswe.stevescarts.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import net.neoforged.neoforge.common.Tags;

import vswe.stevescarts.item.StevesCartsItems;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.StevesCartsModules;

/**
 * Crafting recipes for hulls, storage modules, engines, attachments and addons.
 *
 * <p>Ports the Fabric {@code StevesCartsRecipeProvider} onto the vanilla 1.21.1
 * {@link RecipeProvider#buildRecipes(RecipeOutput)} API. Common-tag inputs use the canonical
 * NeoForge {@link Tags.Items} constants ({@code c:ingots/iron}, {@code c:dusts/redstone},
 * {@code c:dyes/red}, {@code c:cobblestones}) rather than hand-built {@code c:} keys.</p>
 */
public class StevesCartsRecipeProvider extends RecipeProvider {

	public StevesCartsRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected void buildRecipes(RecipeOutput exporter) {
		createHull(exporter, StevesCartsModules.WOODEN_HULL.get(), ItemTags.PLANKS, StevesCartsItems.WOODEN_WHEELS);
		createHull(exporter, StevesCartsModules.STANDARD_HULL.get(), Tags.Items.INGOTS_IRON, StevesCartsItems.IRON_WHEELS);
		createHull(exporter, StevesCartsModules.REINFORCED_HULL.get(), StevesCartsItems.REINFORCED_METAL, StevesCartsItems.REINFORCED_WHEELS);
		createHull(exporter, StevesCartsModules.MECHANICAL_PIG.get(), Items.PORKCHOP, StevesCartsItems.IRON_WHEELS);
		createHull(exporter, StevesCartsModules.GALGADORIAN_HULL.get(), StevesCartsItems.GALGADORIAN_METAL, StevesCartsItems.GALGADORIAN_WHEELS);

		shaped(StevesCartsModules.FRONT_CHEST.get()).pattern("X#X").pattern("XCX").pattern("###")
				.define('X', StevesCartsItems.CHEST_PANE).define('#', StevesCartsItems.LARGE_CHEST_PANE).define('C', StevesCartsItems.CHEST_LOCK)
				.unlockedBy("has_base_item", has(Items.CHEST)).save(exporter);
		shaped(StevesCartsModules.TOP_CHEST.get()).pattern("###").pattern("XCX").pattern("###")
				.define('X', StevesCartsItems.CHEST_PANE).define('#', StevesCartsItems.LARGE_CHEST_PANE).define('C', StevesCartsItems.CHEST_LOCK)
				.unlockedBy("has_base_item", has(Items.CHEST)).save(exporter);
		shaped(StevesCartsModules.SIDE_CHESTS.get()).pattern("#X#").pattern("LCL").pattern("#X#")
				.define('X', StevesCartsItems.CHEST_PANE).define('L', StevesCartsItems.LARGE_CHEST_PANE).define('#', StevesCartsItems.HUGE_CHEST_PANE).define('C', StevesCartsItems.CHEST_LOCK)
				.unlockedBy("has_base_item", has(Items.CHEST)).save(exporter);
		shaped(StevesCartsModules.EXTRACTING_CHESTS.get()).pattern("###").pattern("LCL").pattern("XDX")
				.define('X', StevesCartsItems.HUGE_DYNAMIC_PANE).define('D', StevesCartsItems.LARGE_DYNAMIC_PANE).define('L', StevesCartsItems.LARGE_IRON_PANE).define('#', StevesCartsItems.HUGE_IRON_PANE).define('C', StevesCartsItems.CHEST_LOCK)
				.unlockedBy("has_base_item", has(Items.CHEST)).save(exporter);
		shaped(StevesCartsModules.TOP_TANK.get()).pattern("###").pattern("XCX").pattern("###")
				.define('X', StevesCartsItems.TANK_PANE).define('#', StevesCartsItems.HUGE_TANK_PANE).define('C', StevesCartsItems.TANK_VALVE)
				.unlockedBy("has_base_item", has(Items.GLASS)).save(exporter);
		shaped(StevesCartsModules.FRONT_TANK.get()).pattern("X#X").pattern("XCX").pattern("###")
				.define('X', StevesCartsItems.TANK_PANE).define('#', StevesCartsItems.LARGE_TANK_PANE).define('C', StevesCartsItems.TANK_VALVE)
				.unlockedBy("has_base_item", has(Items.GLASS)).save(exporter);
		shaped(StevesCartsModules.SIDE_TANKS.get()).pattern("#X#").pattern("LCL").pattern("#X#")
				.define('X', StevesCartsItems.TANK_PANE).define('L', StevesCartsItems.LARGE_TANK_PANE).define('#', StevesCartsItems.HUGE_TANK_PANE).define('C', StevesCartsItems.TANK_VALVE)
				.unlockedBy("has_base_item", has(Items.GLASS)).save(exporter);
		shaped(StevesCartsModules.OPEN_TANK.get()).pattern("X X").pattern("XCX").pattern("###")
				.define('X', StevesCartsItems.TANK_PANE).define('#', StevesCartsItems.HUGE_TANK_PANE).define('C', StevesCartsItems.TANK_VALVE)
				.unlockedBy("has_base_item", has(Items.GLASS)).save(exporter);
		shaped(StevesCartsModules.ADVANCED_TANK.get()).pattern("XXX").pattern("XCX").pattern("XXX")
				.define('X', StevesCartsItems.HUGE_TANK_PANE).define('C', StevesCartsItems.TANK_VALVE)
				.unlockedBy("has_base_item", has(Items.GLASS)).save(exporter);
		shaped(StevesCartsModules.SEAT.get()).pattern(" #").pattern(" #").pattern("X#")
				.define('X', ItemTags.WOODEN_SLABS).define('#', ItemTags.PLANKS)
				.unlockedBy("has_base_item", has(ItemTags.WOODEN_SLABS)).save(exporter);
		shaped(StevesCartsModules.TINY_COAL_ENGINE.get()).pattern("#X#").pattern(" P ")
				.define('#', Tags.Items.INGOTS_IRON).define('P', Items.PISTON).define('X', Items.FURNACE)
				.unlockedBy("has_base_item", has(Items.FURNACE)).save(exporter);
		shaped(StevesCartsModules.COAL_ENGINE.get()).pattern("###").pattern("#X#").pattern(" P ")
				.define('#', Tags.Items.INGOTS_IRON).define('P', Items.PISTON).define('X', Items.FURNACE)
				.unlockedBy("has_base_item", has(Items.FURNACE)).save(exporter);
		shaped(StevesCartsModules.SOLAR_ENGINE.get()).pattern("#I#").pattern("IXI").pattern(" P ")
				.define('I', Tags.Items.INGOTS_IRON).define('#', StevesCartsItems.SOLAR_PANEL).define('P', Items.PISTON).define('X', StevesCartsItems.SIMPLE_PCB)
				.unlockedBy("has_base_item", has(StevesCartsItems.SOLAR_PANEL)).save(exporter);
		shaped(StevesCartsModules.ADVANCED_SOLAR_ENGINE.get()).pattern("I#I").pattern("#X#").pattern("P#P")
				.define('I', Tags.Items.INGOTS_IRON).define('#', StevesCartsItems.ADVANCED_SOLAR_PANEL).define('P', Items.PISTON).define('X', StevesCartsItems.ADVANCED_PCB)
				.unlockedBy("has_base_item", has(StevesCartsItems.ADVANCED_SOLAR_PANEL)).save(exporter);
		shaped(StevesCartsModules.THERMAL_ENGINE.get()).pattern("OOO").pattern("#X#").pattern("P P")
				.define('O', Items.NETHER_BRICK).define('#', Items.OBSIDIAN).define('X', Items.FURNACE).define('P', Items.PISTON)
				.unlockedBy("has_base_item", has(Items.OBSIDIAN)).save(exporter);
		shaped(StevesCartsModules.ADVANCED_THERMAL_ENGINE.get()).pattern("OOO").pattern("#X#").pattern("P P")
				.define('O', Items.NETHER_BRICK).define('#', StevesCartsItems.REINFORCED_METAL).define('X', StevesCartsModules.THERMAL_ENGINE.get()).define('P', Items.PISTON)
				.unlockedBy("has_base_item", has(Items.OBSIDIAN)).save(exporter);
		shaped(StevesCartsModules.BRAKE.get()).pattern("  R").pattern("#S ").pattern("X# ")
				.define('R', Tags.Items.DYES_RED).define('S', StevesCartsItems.REFINED_HANDLE).define('#', Tags.Items.INGOTS_IRON).define('X', Tags.Items.DUSTS_REDSTONE)
				.unlockedBy("has_base_item", has(StevesCartsItems.REFINED_HANDLE)).save(exporter);
		shaped(StevesCartsModules.INVISIBILITY_CORE.get()).pattern(" X ").pattern("XEX").pattern(" # ")
				.define('E', Items.ENDER_EYE).define('#', Items.GOLDEN_CARROT).define('X', StevesCartsItems.GLASS_O_MAGIC)
				.unlockedBy("has_base_item", has(StevesCartsItems.REFINED_HANDLE)).save(exporter);
		shaped(StevesCartsModules.FIREWORK_DISPLAY.get()).pattern("#D#").pattern("CFC").pattern("XSX")
				.define('X', StevesCartsItems.SIMPLE_PCB).define('F', StevesCartsItems.FUSE).define('#', ItemTags.WOODEN_FENCES).define('D', Items.DISPENSER).define('S', Items.FLINT_AND_STEEL).define('C', Items.CRAFTING_TABLE)
				.unlockedBy("has_base_item", has(Items.FIREWORK_ROCKET)).save(exporter);
		shaped(StevesCartsModules.TORCH_PLACER.get()).pattern("X X").pattern("# #").pattern("###")
				.define('X', StevesCartsItems.TRI_TORCH).define('#', Tags.Items.INGOTS_IRON)
				.unlockedBy("has_base_item", has(Items.TORCH)).save(exporter);
		shaped(StevesCartsModules.RAILER.get()).pattern("###").pattern("XRX").pattern("###")
				.define('X', Tags.Items.INGOTS_IRON).define('#', Tags.Items.COBBLESTONES).define('R', Items.RAIL)
				.unlockedBy("has_base_item", has(Items.RAIL)).save(exporter);
		shaped(StevesCartsModules.LARGE_RAILER.get()).pattern("###").pattern("XRX").pattern("###")
				.define('#', Tags.Items.INGOTS_IRON).define('X', StevesCartsModules.RAILER.get()).define('R', Items.RAIL)
				.unlockedBy("has_base_item", has(StevesCartsModules.RAILER.get())).save(exporter);
		shaped(StevesCartsModules.BRIDGE_BUILDER.get()).pattern(" R ").pattern("X#X").pattern(" P ")
				.define('R', Tags.Items.DUSTS_REDSTONE).define('X', Items.BRICKS).define('P', Items.PISTON).define('#', StevesCartsItems.SIMPLE_PCB)
				.unlockedBy("has_base_item", has(StevesCartsModules.RAILER.get())).save(exporter);
		shaped(StevesCartsModules.HYDRATOR.get()).pattern("I#I").pattern(" X ")
				.define('I', Tags.Items.INGOTS_IRON).define('#', Items.GLASS_BOTTLE).define('X', ItemTags.WOODEN_FENCES)
				.unlockedBy("has_base_item", has(Items.GLASS_BOTTLE)).save(exporter);

		// --- Drills ---
		shaped(StevesCartsModules.IRON_DRILL.get()).pattern("XX ").pattern(" XX").pattern("XX ")
				.define('X', Tags.Items.INGOTS_IRON).unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(exporter);
		shaped(StevesCartsModules.BASIC_DRILL.get()).pattern("#X ").pattern(" #X").pattern("#X ")
				.define('#', Tags.Items.INGOTS_IRON).define('X', Tags.Items.GEMS_DIAMOND)
				.unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND)).save(exporter);
		shaped(StevesCartsModules.HARDENED_DRILL.get()).pattern("#X ").pattern("BDX").pattern("#X ")
				.define('#', StevesCartsItems.HARDENED_MESH).define('X', StevesCartsItems.REINFORCED_METAL)
				.define('B', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('D', StevesCartsModules.BASIC_DRILL.get())
				.unlockedBy("has_drill", has(StevesCartsModules.BASIC_DRILL.get())).save(exporter);
		shaped(StevesCartsModules.GALGADORIAN_DRILL.get()).pattern("#X ").pattern("BDX").pattern("#X ")
				.define('#', StevesCartsItems.GALGADORIAN_METAL).define('X', StevesCartsItems.ENHANCED_GALGADORIAN_METAL)
				.define('B', Tags.Items.STORAGE_BLOCKS_DIAMOND).define('D', StevesCartsModules.HARDENED_DRILL.get())
				.unlockedBy("has_drill", has(StevesCartsModules.HARDENED_DRILL.get())).save(exporter);

		// --- Farmers ---
		shaped(StevesCartsModules.BASIC_FARMER.get()).pattern("DDD").pattern(" I ").pattern("#X#")
				.define('D', Tags.Items.GEMS_DIAMOND).define('I', Tags.Items.INGOTS_IRON).define('X', Tags.Items.INGOTS_GOLD).define('#', StevesCartsItems.SIMPLE_PCB)
				.unlockedBy("has_diamond", has(Tags.Items.GEMS_DIAMOND)).save(exporter);
		shaped(StevesCartsModules.GALGADORIAN_FARMER.get()).pattern("DDD").pattern(" # ").pattern(" X ")
				.define('D', StevesCartsItems.GALGADORIAN_METAL).define('#', StevesCartsModules.BASIC_FARMER.get()).define('X', StevesCartsItems.SIMPLE_PCB)
				.unlockedBy("has_farmer", has(StevesCartsModules.BASIC_FARMER.get())).save(exporter);

		// --- Woodcutters ---
		shaped(StevesCartsModules.BASIC_WOOD_CUTTER.get()).pattern("###").pattern("#I#").pattern(" X ")
				.define('#', StevesCartsItems.SAW_BLADE).define('I', Tags.Items.INGOTS_IRON).define('X', StevesCartsItems.WOOD_CUTTING_CORE)
				.unlockedBy("has_saw", has(StevesCartsItems.SAW_BLADE)).save(exporter);
		shaped(StevesCartsModules.HARDENED_WOOD_CUTTER.get()).pattern("###").pattern("#I#").pattern(" X ")
				.define('#', StevesCartsItems.REINFORCED_METAL).define('I', Tags.Items.INGOTS_IRON).define('X', StevesCartsModules.BASIC_WOOD_CUTTER.get())
				.unlockedBy("has_cutter", has(StevesCartsModules.BASIC_WOOD_CUTTER.get())).save(exporter);
		shaped(StevesCartsModules.GALGADORIAN_WOOD_CUTTER.get()).pattern("###").pattern("#I#").pattern(" X ")
				.define('#', StevesCartsItems.GALGADORIAN_METAL).define('I', Tags.Items.INGOTS_IRON).define('X', StevesCartsModules.HARDENED_WOOD_CUTTER.get())
				.unlockedBy("has_cutter", has(StevesCartsModules.HARDENED_WOOD_CUTTER.get())).save(exporter);

		// --- Others ---
		shaped(StevesCartsModules.TRACK_REMOVER.get()).pattern("###").pattern("# #").pattern("#  ")
				.define('#', Tags.Items.INGOTS_IRON).unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON)).save(exporter);
		shaped(StevesCartsModules.FERTILIZER.get()).pattern("F F").pattern("#X#").pattern("XPX")
				.define('F', Items.BONE_MEAL).define('#', Items.GLASS_BOTTLE).define('X', Items.LEATHER).define('P', StevesCartsItems.SIMPLE_PCB)
				.unlockedBy("has_bone_meal", has(Items.BONE_MEAL)).save(exporter);
		shaped(StevesCartsModules.LIQUID_CLEANER.get()).pattern("#X#").pattern("# #").pattern("# #")
				.define('#', StevesCartsItems.FLUID_CLEANING_TUBE).define('X', StevesCartsItems.FLUID_CLEANING_CORE)
				.unlockedBy("has_tube", has(StevesCartsItems.FLUID_CLEANING_TUBE)).save(exporter);
		shaped(StevesCartsModules.TREE_TAP.get()).pattern("X X").pattern(" # ").pattern(" I ")
				.define('X', StevesCartsItems.SIMPLE_PCB).define('#', ItemTags.PLANKS).define('I', Tags.Items.INGOTS_IRON)
				.unlockedBy("has_pcb", has(StevesCartsItems.SIMPLE_PCB)).save(exporter);
	}

	private ShapedRecipeBuilder shaped(ItemLike result) {
		return ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result);
	}

	private void createHull(RecipeOutput exporter, ModuleType<?> output, TagKey<Item> body, ItemLike wheels) {
		shaped(output)
				.define('#', body)
				.define('X', wheels)
				.pattern("# #")
				.pattern("###")
				.pattern("X X")
				.unlockedBy("has_base_item", has(body))
				.save(exporter);
	}

	private void createHull(RecipeOutput exporter, ModuleType<?> output, ItemLike body, ItemLike wheels) {
		shaped(output)
				.define('#', body)
				.define('X', wheels)
				.pattern("# #")
				.pattern("###")
				.pattern("X X")
				.unlockedBy("has_base_item", has(body))
				.save(exporter);
	}
}
