package vswe.stevescarts.client.render.module;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.attachment.RailerRenderer;
import vswe.stevescarts.client.render.module.engine.CoalEngineRenderer;
import vswe.stevescarts.client.render.module.engine.SolarEngineRenderer;
import vswe.stevescarts.client.render.module.hull.HullRenderer;
import vswe.stevescarts.client.render.module.hull.MechanicalPigRenderer;
import vswe.stevescarts.client.render.module.model.addon.LeverModel;
import vswe.stevescarts.client.render.module.model.attachment.SeatModel;
import vswe.stevescarts.client.render.module.model.attachment.ToolPlateModel;
import vswe.stevescarts.client.render.module.model.attachment.TorchPlacerModel;
import vswe.stevescarts.client.render.module.model.engine.CoalEngineInsideModel;
import vswe.stevescarts.client.render.module.model.storage.ExtractingChestsModel;
import vswe.stevescarts.client.render.module.model.storage.FrontChestModel;
import vswe.stevescarts.client.render.module.model.storage.SideChestsModel;
import vswe.stevescarts.client.render.module.model.storage.TopChestModel;
import vswe.stevescarts.client.render.module.storage.AdvancedTankRenderer;
import vswe.stevescarts.client.render.module.storage.FrontTankRenderer;
import vswe.stevescarts.client.render.module.storage.OpenTankRenderer;
import vswe.stevescarts.client.render.module.storage.SideTanksRenderer;
import vswe.stevescarts.client.render.module.storage.TopTankRenderer;
import vswe.stevescarts.client.render.module.model.attachment.TrackRemoverModel;
import vswe.stevescarts.client.render.module.model.tool.FarmerModel;
import vswe.stevescarts.client.render.module.tool.DrillRenderer;
import vswe.stevescarts.client.render.module.tool.LiquidCleanerRenderer;
import vswe.stevescarts.client.render.module.tool.WoodCutterRenderer;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.ModuleStorage;
import vswe.stevescarts.module.ModuleType;
import vswe.stevescarts.module.StevesCartsModules;

import static vswe.stevescarts.StevesCarts.id;

/**
 * Rebuilds the {@code ModuleType -> ModuleRenderer} map on every client resource reload and provides the
 * two rendering entry points: {@link #render} (in-world, from {@code CartEntityRenderer}) and
 * {@link #renderItem} (item, from the cart-item BEWLR).
 *
 * <p>Port (Fabric 1.19.2 &rarr; NeoForge 1.21.1): {@code SimpleSynchronousResourceReloadListener} &rarr;
 * {@link ResourceManagerReloadListener} (registered via {@code RegisterClientReloadListenersEvent});
 * {@code reload(ResourceManager)} &rarr; {@link #onResourceManagerReload}; {@code getFabricId()} dropped;
 * {@code TextRenderer}/{@code ItemRenderer} &rarr; {@link Font}/{@link ItemRenderer};
 * {@code MatrixStack}/{@code VertexConsumerProvider} &rarr; {@link PoseStack}/{@link MultiBufferSource}.</p>
 *
 * <p>The {@code register(...)} registrations are a verbatim port: every concrete model constructor keeps its
 * {@code (ResourceLocation texture)} signature (baking its own geometry from its {@code LAYER} internally) and
 * every concrete renderer keeps its original constructor shape.</p>
 */
public class ModuleRenderDispatcher implements ResourceManagerReloadListener {
	public final Map<ModuleType<?>, ModuleRenderer<? extends CartModule>> renderers = new HashMap<>();
	private final Font textRenderer;
	private final ItemRenderer itemRenderer;

	public ModuleRenderDispatcher(Font textRenderer, ItemRenderer itemRenderer) {
		this.textRenderer = textRenderer;
		this.itemRenderer = itemRenderer;
	}

	@SuppressWarnings("unchecked")
	public void renderItem(ItemStack stack, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) {
			return;
		}
		HolderLookup.Provider provider = mc.level.registryAccess();
		float tickDelta = mc.getTimer().getGameTimeDeltaPartialTick(false);
		for (CartModule module : ModuleStorage.read(stack, provider)) {
			ModuleRenderer<CartModule> renderer = (ModuleRenderer<CartModule>) renderers.get(module.getType());
			if (renderer != null) {
				renderer.render(module, 0, tickDelta, matrices, vertexConsumers, light);
			}
		}
	}

	public <T extends CartModule> void render(T module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		if (module.getType().hasRenderer()) {
			ProfilerFiller profiler = Minecraft.getInstance().getProfiler();
			profiler.push("module." + module.getType());

			//noinspection unchecked
			ModuleRenderer<T> renderer = (ModuleRenderer<T>) renderers.get(module.getType());
			if (renderer == null) {
				throw new NullPointerException("No renderer registered for module " + module.getType().toString());
			}

			matrices.pushPose();
			renderer.render(module, entityYaw, tickDelta, matrices, vertexConsumers, entityLight);
			matrices.popPose();

			profiler.pop();
		}
	}

	public ItemRenderer getItemRenderer() {
		return itemRenderer;
	}

	public Font getTextRenderer() {
		return textRenderer;
	}

	public void register(ModuleType<?> type, ModuleRenderer<? extends CartModule> renderer) {
		renderers.put(type, renderer);
	}

	@Override
	public void onResourceManagerReload(ResourceManager manager) {
		this.renderers.clear();

		register(StevesCartsModules.WOODEN_HULL.get(), new HullRenderer<>(id("textures/modules/hull/wooden_hull.png"), id("textures/modules/hull/wooden_hull_top.png")));
		register(StevesCartsModules.STANDARD_HULL.get(), new HullRenderer<>(id("textures/modules/hull/standard_hull.png"), id("textures/modules/hull/standard_hull_top.png")));
		register(StevesCartsModules.REINFORCED_HULL.get(), new HullRenderer<>(id("textures/modules/hull/reinforced_hull.png"), id("textures/modules/hull/reinforced_hull_top.png")));
		register(StevesCartsModules.MECHANICAL_PIG.get(), new MechanicalPigRenderer(id("textures/modules/hull/mechanical_pig.png"), id("textures/modules/hull/mechanical_pig_top.png"), ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png"), id("textures/modules/hull/pig_tail.png")));
		register(StevesCartsModules.GALGADORIAN_HULL.get(), new HullRenderer<>(id("textures/modules/hull/galgadorian_hull.png"), id("textures/modules/hull/galgadorian_hull_top.png")));
		register(StevesCartsModules.CREATIVE_HULL.get(), new HullRenderer<>(id("textures/modules/hull/creative_hull.png"), id("textures/modules/hull/creative_hull_top.png")));

		register(StevesCartsModules.FRONT_CHEST.get(), new SingleModelRenderer(new FrontChestModel(id("textures/modules/storage/front_chest.png"))));
		register(StevesCartsModules.TOP_CHEST.get(), new SingleModelRenderer(new TopChestModel(id("textures/modules/storage/top_chest.png"))));
		register(StevesCartsModules.SIDE_CHESTS.get(), new TwoSidedRenderer<>(id("textures/modules/storage/side_chests.png"), SideChestsModel::new));
		register(StevesCartsModules.EXTRACTING_CHESTS.get(), new TwoSidedRenderer<>(id("textures/modules/storage/extracting_chests.png"), ExtractingChestsModel::new));
		register(StevesCartsModules.FRONT_TANK.get(), new FrontTankRenderer(id("textures/modules/storage/front_tank.png")));
		register(StevesCartsModules.TOP_TANK.get(), new TopTankRenderer(id("textures/modules/storage/top_tank.png")));
		register(StevesCartsModules.SIDE_TANKS.get(), new SideTanksRenderer(id("textures/modules/storage/side_tanks.png")));
		register(StevesCartsModules.OPEN_TANK.get(), new OpenTankRenderer(id("textures/modules/storage/top_tank.png")));
		register(StevesCartsModules.ADVANCED_TANK.get(), new AdvancedTankRenderer(id("textures/modules/storage/advanced_tank.png")));

		register(StevesCartsModules.COAL_ENGINE.get(), new CoalEngineRenderer(id("textures/modules/engine/engine_frame.png"), CoalEngineInsideModel.FIRE_TEXTURES, id("textures/modules/engine/engine_back.png")));
		register(StevesCartsModules.TINY_COAL_ENGINE.get(), new CoalEngineRenderer(id("textures/modules/engine/engine_frame.png"), CoalEngineInsideModel.FIRE_TEXTURES, id("textures/modules/engine/engine_back.png")));
		register(StevesCartsModules.SOLAR_ENGINE.get(), new SolarEngineRenderer(id("textures/modules/engine/solar_engine_base.png"), id("textures/modules/engine/idle_solar_panel.png"), id("textures/modules/engine/active_solar_panel.png"), 2));
		register(StevesCartsModules.ADVANCED_SOLAR_ENGINE.get(), new SolarEngineRenderer(id("textures/modules/engine/solar_engine_base.png"), id("textures/modules/engine/idle_solar_panel.png"), id("textures/modules/engine/active_solar_panel.png"), 4));

		register(StevesCartsModules.SEAT.get(), new SingleModelRenderer(new SeatModel(id("textures/modules/attachment/seat.png"))));
		register(StevesCartsModules.TORCH_PLACER.get(), new TwoSidedRenderer<>(id("textures/modules/attachment/torch_placer.png"), TorchPlacerModel::new));
		register(StevesCartsModules.RAILER.get(), new RailerRenderer());
		register(StevesCartsModules.LARGE_RAILER.get(), new RailerRenderer());
		register(StevesCartsModules.BRIDGE_BUILDER.get(), new SingleModelRenderer(new ToolPlateModel(id("textures/modules/attachment/tool_plate.png"))));

		register(StevesCartsModules.BRAKE.get(), new SingleModelRenderer(new LeverModel(id("textures/modules/addon/red_lever.png"))));

		// Tools
		register(StevesCartsModules.IRON_DRILL.get(), new DrillRenderer(id("textures/modules/tool/drill_iron.png")));
		register(StevesCartsModules.BASIC_DRILL.get(), new DrillRenderer(id("textures/modules/tool/drill_diamond.png")));
		register(StevesCartsModules.HARDENED_DRILL.get(), new DrillRenderer(id("textures/modules/tool/drill_hardened.png")));
		register(StevesCartsModules.GALGADORIAN_DRILL.get(), new DrillRenderer(id("textures/modules/tool/drill_galgadorian.png")));
		register(StevesCartsModules.BASIC_FARMER.get(), new SingleModelRenderer(new FarmerModel(id("textures/modules/tool/farmer_diamond.png"))));
		register(StevesCartsModules.GALGADORIAN_FARMER.get(), new SingleModelRenderer(new FarmerModel(id("textures/modules/tool/farmer_galgadorian.png"))));
		register(StevesCartsModules.BASIC_WOOD_CUTTER.get(), new WoodCutterRenderer(id("textures/modules/tool/woodcutter_diamond.png")));
		register(StevesCartsModules.HARDENED_WOOD_CUTTER.get(), new WoodCutterRenderer(id("textures/modules/tool/woodcutter_hardened.png")));
		register(StevesCartsModules.GALGADORIAN_WOOD_CUTTER.get(), new WoodCutterRenderer(id("textures/modules/tool/woodcutter_galgadorian.png")));
		register(StevesCartsModules.TRACK_REMOVER.get(), new SingleModelRenderer(new TrackRemoverModel(id("textures/modules/attachment/track_remover.png"))));
		register(StevesCartsModules.LIQUID_CLEANER.get(), new LiquidCleanerRenderer(id("textures/modules/attachment/liquid_cleaner.png"), id("textures/modules/attachment/cleaner_top.png")));

		StevesCarts.LOGGER.info("Registered " + renderers.size() + " module renderers");
	}
}
