package vswe.stevescarts.block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import vswe.stevescarts.StevesCarts;

/**
 * Block + block-item registration hub.
 *
 * <p>Replaces the Fabric {@code Registry.register(Registry.BLOCK/ITEM, ...)} pattern with NeoForge
 * {@link DeferredRegister}. Blocks are registered against a {@link DeferredRegister.Blocks}; a paired
 * {@link BlockItem} is registered for each against a dedicated {@link DeferredRegister.Items}
 * (kept separate from {@code StevesCartsItems.ITEMS} so the two are not double-registered).</p>
 *
 * <p>{@link #BLOCK_ITEMS} preserves declaration order and is consumed by
 * {@code StevesCartsCreativeTabs} to populate the blocks tab.</p>
 */
public final class StevesCartsBlocks {

	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StevesCarts.MODID);
	public static final DeferredRegister.Items BLOCK_ITEMS_REG = DeferredRegister.createItems(StevesCarts.MODID);

	/** Ordered list of every block's {@link BlockItem}, iterated (in declaration order) by the blocks creative tab. */
	public static final List<DeferredItem<?>> BLOCK_ITEMS = new ArrayList<>();

	/** Ordered list of the upgrade blocks, for the model datagen provider (Wave 6). */
	public static final List<DeferredBlock<UpgradeBlock>> UPGRADE_BLOCKS = new ArrayList<>();

	// Upgrade blocks (metal, strength 5.0/6.0)
	public static final DeferredBlock<UpgradeBlock> BATTERIES_UPGRADE = upgrade("batteries_upgrade");
	public static final DeferredBlock<UpgradeBlock> POWER_CRYSTAL_UPGRADE = upgrade("power_crystal_upgrade");
	public static final DeferredBlock<UpgradeBlock> MODULE_KNOWLEDGE_UPGRADE = upgrade("module_knowledge_upgrade");
	public static final DeferredBlock<UpgradeBlock> INDUSTRIAL_ESPIONAGE_UPGRADE = upgrade("industrial_espionage_upgrade");
	public static final DeferredBlock<UpgradeBlock> EXPERIENCED_ASSEMBLER_UPGRADE = upgrade("experienced_assembler_upgrade");
	public static final DeferredBlock<UpgradeBlock> NEW_ERA_UPGRADE = upgrade("new_era_upgrade");
	public static final DeferredBlock<UpgradeBlock> CO2_FRIENDLY_UPGRADE = upgrade("co2_friendly_upgrade");
	public static final DeferredBlock<UpgradeBlock> GENERIC_ENGINE_UPGRADE = upgrade("generic_engine_upgrade");
	public static final DeferredBlock<UpgradeBlock> MODULE_INPUT_UPGRADE = upgrade("module_input_upgrade");
	public static final DeferredBlock<UpgradeBlock> PRODUCTION_INPUT_UPGRADE = upgrade("production_input_upgrade");
	public static final DeferredBlock<UpgradeBlock> CART_DEPLOYER_UPGRADE = upgrade("cart_deployer_upgrade");
	public static final DeferredBlock<UpgradeBlock> CART_MODIFIER_UPGRADE = upgrade("cart_modifier_upgrade");
	public static final DeferredBlock<UpgradeBlock> CART_CRANE_UPGRADE = upgrade("cart_crane_upgrade");
	public static final DeferredBlock<UpgradeBlock> REDSTONE_CONTROL_UPGRADE = upgrade("redstone_control_upgrade");
	public static final DeferredBlock<UpgradeBlock> CREATIVE_MODE_UPGRADE = upgrade("creative_mode_upgrade");
	public static final DeferredBlock<UpgradeBlock> QUICK_DEMOLISHER_UPGRADE = upgrade("quick_demolisher_upgrade");
	public static final DeferredBlock<UpgradeBlock> ENTROPY_UPGRADE = upgrade("entropy_upgrade");
	public static final DeferredBlock<UpgradeBlock> MANAGER_BRIDGE_UPGRADE = upgrade("manager_bridge_upgrade");
	public static final DeferredBlock<UpgradeBlock> THERMAL_ENGINE_UPGRADE = upgrade("thermal_engine_upgrade");
	public static final DeferredBlock<UpgradeBlock> SOLAR_PANEL_UPGRADE = upgrade("solar_panel_upgrade");

	// Cart assembler + stone machine blocks (strength 1.5)
	public static final DeferredBlock<CartAssemblerBlock> CART_ASSEMBLER =
			registerBlockAndItem("cart_assembler", CartAssemblerBlock::new, stoneMachineProps());
	public static final DeferredBlock<Block> CARGO_MANAGER = registerBlockAndItem("cargo_manager", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> FLUID_MANAGER = registerBlockAndItem("fluid_manager", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> EXTERNAL_DISTRIBUTOR = registerBlockAndItem("external_distributor", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> MODULE_TOGGLER = registerBlockAndItem("module_toggler", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> DETECTOR_MANAGER = registerBlockAndItem("detector_manager", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> DETECTOR_UNIT = registerBlockAndItem("detector_unit", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> DETECTOR_STATION = registerBlockAndItem("detector_station", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> DETECTOR_JUNCTION = registerBlockAndItem("detector_junction", Block::new, stoneMachineProps());
	public static final DeferredBlock<Block> DETECTOR_REDSTONE_UNIT = registerBlockAndItem("detector_redstone_unit", Block::new, stoneMachineProps());

	// Rails (metal, strength 1.5)
	public static final DeferredBlock<JunctionRailBlock> JUNCTION_RAIL =
			registerBlockAndItem("junction_rail", JunctionRailBlock::new, metalRailProps());
	public static final DeferredBlock<AdvancedDetectorRailBlock> ADVANCED_DETECTOR_RAIL =
			registerBlockAndItem("advanced_detector_rail", AdvancedDetectorRailBlock::new, metalRailProps());

	// Metal storage blocks (metal, requires tool, strength 1.5)
	public static final DeferredBlock<Block> REINFORCED_METAL_BLOCK = registerBlockAndItem("reinforced_metal_block", Block::new, metalBlockProps());
	public static final DeferredBlock<Block> GALGADORIAN_BLOCK = registerBlockAndItem("galgadorian_block", Block::new, metalBlockProps());
	public static final DeferredBlock<Block> ENHANCED_GALGADORIAN_BLOCK = registerBlockAndItem("enhanced_galgadorian_block", Block::new, metalBlockProps());

	private StevesCartsBlocks() {
	}

	private static BlockBehaviour.Properties upgradeProps() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6.0F).sound(SoundType.METAL);
	}

	private static BlockBehaviour.Properties stoneMachineProps() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F).sound(SoundType.STONE);
	}

	private static BlockBehaviour.Properties metalRailProps() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL);
	}

	private static BlockBehaviour.Properties metalBlockProps() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.5F).sound(SoundType.METAL);
	}

	private static DeferredBlock<UpgradeBlock> upgrade(String name) {
		DeferredBlock<UpgradeBlock> block = registerBlockAndItem(name, UpgradeBlock::new, upgradeProps());
		UPGRADE_BLOCKS.add(block);
		return block;
	}

	private static <T extends Block> DeferredBlock<T> registerBlockAndItem(
			String name, Function<BlockBehaviour.Properties, ? extends T> ctor, BlockBehaviour.Properties props) {
		DeferredBlock<T> block = BLOCKS.registerBlock(name, ctor, props);
		DeferredItem<BlockItem> item = BLOCK_ITEMS_REG.registerSimpleBlockItem(name, block);
		BLOCK_ITEMS.add(item);
		return block;
	}

	public static void register(IEventBus bus) {
		BLOCKS.register(bus);
		BLOCK_ITEMS_REG.register(bus);
	}
}
