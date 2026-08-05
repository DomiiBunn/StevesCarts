package vswe.stevescarts.data;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;

import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.block.StevesCartsBlocks;
import vswe.stevescarts.block.UpgradeBlock;

/**
 * Blockstates + block models + block-item models for every {@link StevesCartsBlocks} entry.
 *
 * <p>Ports the Fabric {@code StevesCartsModelProvider} onto NeoForge's {@link BlockStateProvider}.
 * Block-item models are emitted here (in the same run) so the block models they parent to are
 * already tracked by the {@link ExistingFileHelper}; the flat item models for component and module
 * items are produced separately by {@link StevesCartsItemModelProvider}.</p>
 */
public class StevesCartsModelProvider extends BlockStateProvider {

	public StevesCartsModelProvider(PackOutput output, ExistingFileHelper exFileHelper) {
		super(output, StevesCarts.MODID, exFileHelper);
	}

	@Override
	protected void registerStatesAndModels() {
		// --- Turnable rails ---
		turnableRail(StevesCartsBlocks.ADVANCED_DETECTOR_RAIL.get());
		turnableRail(StevesCartsBlocks.JUNCTION_RAIL.get());

		// --- Cube blocks with per-face custom textures ---
		cubeCustom(StevesCartsBlocks.CARGO_MANAGER.get(),
				"cargo_manager_bot", "cargo_manager_top", "cargo_manager_yellow", "cargo_manager_blue",
				"cargo_manager_red", "cargo_manager_green", "cargo_manager_top");
		cubeCustom(StevesCartsBlocks.CART_ASSEMBLER.get(),
				"cargo_manager_bot", "cart_assembler_top", "cart_assembler_side_1", "cart_assembler_side_1",
				"cart_assembler_side_1", "cart_assembler_side_1", "cart_assembler_top");
		cubeCustom(StevesCartsBlocks.DETECTOR_JUNCTION.get(),
				"detector_manager_bot", "detector_junction_top", "detector_junction_yellow", "detector_junction_blue",
				"detector_junction_red", "detector_junction_green", "detector_junction_top");
		cubeCustom(StevesCartsBlocks.DETECTOR_MANAGER.get(),
				"detector_manager_bot", "detector_manager_top", "detector_manager_yellow", "detector_manager_blue",
				"detector_manager_red", "detector_manager_green", "detector_manager_top");
		cubeCustom(StevesCartsBlocks.DETECTOR_REDSTONE_UNIT.get(),
				"detector_redstone_bot", "detector_redstone_bot", "detector_redstone_yellow", "detector_redstone_blue",
				"detector_redstone_red", "detector_redstone_green", "detector_redstone_bot");
		cubeCustom(StevesCartsBlocks.DETECTOR_STATION.get(),
				"detector_manager_bot", "detector_station_top", "detector_station_yellow", "detector_station_blue",
				"detector_station_red", "detector_station_green", "detector_station_top");
		cubeCustom(StevesCartsBlocks.DETECTOR_UNIT.get(),
				"detector_manager_bot", "detector_station_top", "detector_unit_yellow", "detector_unit_blue",
				"detector_unit_red", "detector_unit_green", "detector_station_top");
		cubeCustom(StevesCartsBlocks.EXTERNAL_DISTRIBUTOR.get(),
				"cargo_distributor_purple", "cargo_distributor_orange", "cargo_distributor_yellow", "cargo_distributor_blue",
				"cargo_distributor_red", "cargo_distributor_green", "cargo_distributor_blue");
		cubeCustom(StevesCartsBlocks.FLUID_MANAGER.get(),
				"fluid_manager_bot", "fluid_manager_top", "fluid_manager_yellow", "fluid_manager_blue",
				"fluid_manager_red", "fluid_manager_green", "fluid_manager_top");
		cubeCustom(StevesCartsBlocks.MODULE_TOGGLER.get(),
				"module_toggler_bot", "module_toggler_top", "module_toggler_side", "module_toggler_side",
				"module_toggler_side", "module_toggler_side", "module_toggler_top");

		// --- Simple cube_all blocks ---
		cubeAllWithItem(StevesCartsBlocks.ENHANCED_GALGADORIAN_BLOCK.get());
		cubeAllWithItem(StevesCartsBlocks.GALGADORIAN_BLOCK.get());
		cubeAllWithItem(StevesCartsBlocks.REINFORCED_METAL_BLOCK.get());

		// --- Upgrade blocks (FACING + CONNECTED) ---
		StevesCartsBlocks.UPGRADE_BLOCKS.forEach(holder -> upgradeBlock(holder.get()));
	}

	// ------------------------------------------------------------------------

	private void cubeAllWithItem(Block block) {
		simpleBlockWithItem(block, cubeAll(block));
	}

	private void cubeCustom(Block block, String down, String up, String north, String south, String east, String west, String particle) {
		String n = name(block);
		BlockModelBuilder model = models()
				.cube(n, blockTex(down), blockTex(up), blockTex(north), blockTex(south), blockTex(east), blockTex(west))
				.texture("particle", blockTex(particle));
		simpleBlock(block, model);
		// item model parents to the block model (matches the original datagen output)
		itemModels().withExistingParent(n, StevesCarts.id("block/" + n));
	}

	private void turnableRail(Block block) {
		String n = name(block);
		ModelFile flat = models().withExistingParent(n, mcLoc("block/rail_flat")).texture("rail", blockTex(n));
		ModelFile corner = models().withExistingParent(n + "_corner", mcLoc("block/rail_curved")).texture("rail", blockTex(n + "_corner"));
		ModelFile raisedNe = models().withExistingParent(n + "_raised_ne", mcLoc("block/template_rail_raised_ne")).texture("rail", blockTex(n));
		ModelFile raisedSw = models().withExistingParent(n + "_raised_sw", mcLoc("block/template_rail_raised_sw")).texture("rail", blockTex(n));

		VariantBlockStateBuilder b = getVariantBuilder(block);
		railVariant(b, RailShape.NORTH_SOUTH, flat, 0);
		railVariant(b, RailShape.EAST_WEST, flat, 90);
		railVariant(b, RailShape.ASCENDING_EAST, raisedNe, 90);
		railVariant(b, RailShape.ASCENDING_WEST, raisedSw, 90);
		railVariant(b, RailShape.ASCENDING_NORTH, raisedNe, 0);
		railVariant(b, RailShape.ASCENDING_SOUTH, raisedSw, 0);
		railVariant(b, RailShape.SOUTH_EAST, corner, 0);
		railVariant(b, RailShape.SOUTH_WEST, corner, 90);
		railVariant(b, RailShape.NORTH_WEST, corner, 180);
		railVariant(b, RailShape.NORTH_EAST, corner, 270);

		// flat item model (parent item/generated, layer0 = rail texture)
		itemModels().withExistingParent(n, mcLoc("item/generated")).texture("layer0", blockTex(n));
	}

	private void railVariant(VariantBlockStateBuilder b, RailShape shape, ModelFile model, int yRot) {
		b.partialState().with(BlockStateProperties.RAIL_SHAPE, shape)
				.modelForState().modelFile(model).rotationY(yRot).addModel();
	}

	private void upgradeBlock(UpgradeBlock block) {
		String n = name(block);
		ResourceLocation icon = blockTex(n + "_icon");
		ResourceLocation front = blockTex("upgrade_side_0");

		ModelFile main = models().withExistingParent(n, StevesCarts.id("block/upgrade"))
				.texture("layer0", icon).texture("front", front);
		ModelFile horizontal = models().withExistingParent(n + "_horizontal", StevesCarts.id("block/upgrade_horizontal"))
				.texture("layer0", icon).texture("front", front);
		ModelFile horizontalDown = models().withExistingParent(n + "_horizontal_down", StevesCarts.id("block/upgrade_horizontal_down"))
				.texture("layer0", icon).texture("front", front);
		ModelFile idle = models().withExistingParent(n + "_idle", StevesCarts.id("block/upgrade_idle"))
				.texture("layer0", icon).texture("front", front);

		VariantBlockStateBuilder b = getVariantBuilder(block);
		for (Direction dir : Direction.values()) {
			b.partialState().with(BlockStateProperties.FACING, dir).with(UpgradeBlock.CONNECTED, false)
					.modelForState().modelFile(idle).addModel();
		}
		b.partialState().with(BlockStateProperties.FACING, Direction.DOWN).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(horizontalDown).addModel();
		b.partialState().with(BlockStateProperties.FACING, Direction.UP).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(horizontal).addModel();
		b.partialState().with(BlockStateProperties.FACING, Direction.EAST).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(main).addModel();
		b.partialState().with(BlockStateProperties.FACING, Direction.SOUTH).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(main).rotationY(90).addModel();
		b.partialState().with(BlockStateProperties.FACING, Direction.WEST).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(main).rotationY(180).addModel();
		b.partialState().with(BlockStateProperties.FACING, Direction.NORTH).with(UpgradeBlock.CONNECTED, true)
				.modelForState().modelFile(main).rotationY(270).addModel();

		// flat item model (parent item/generated, layer0 = upgrade icon)
		itemModels().withExistingParent(n, mcLoc("item/generated")).texture("layer0", icon);
	}

	private static String name(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block).getPath();
	}

	private static ResourceLocation blockTex(String path) {
		return StevesCarts.id("block/" + path);
	}
}
