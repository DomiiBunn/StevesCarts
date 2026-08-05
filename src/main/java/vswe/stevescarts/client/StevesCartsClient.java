package vswe.stevescarts.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.StevesCartsMenus;
import vswe.stevescarts.block.StevesCartsBlocks;
import vswe.stevescarts.client.render.CartItemRenderer;
import vswe.stevescarts.client.render.entity.CartEntityRenderer;
import vswe.stevescarts.client.render.module.ModuleRenderDispatcher;
import vswe.stevescarts.client.render.module.model.addon.LeverModel;
import vswe.stevescarts.client.render.module.model.attachment.SeatModel;
import vswe.stevescarts.client.render.module.model.attachment.ToolPlateModel;
import vswe.stevescarts.client.render.module.model.attachment.TorchPlacerModel;
import vswe.stevescarts.client.render.module.model.engine.CoalEngineFrameModel;
import vswe.stevescarts.client.render.module.model.engine.CoalEngineInsideModel;
import vswe.stevescarts.client.render.module.model.engine.SolarPanelBaseModel;
import vswe.stevescarts.client.render.module.model.engine.TopSolarPanelsModel;
import vswe.stevescarts.client.render.module.model.hull.HullModel;
import vswe.stevescarts.client.render.module.model.hull.HullTopModel;
import vswe.stevescarts.client.render.module.model.hull.PigHeadModel;
import vswe.stevescarts.client.render.module.model.hull.PigTailModel;
import vswe.stevescarts.client.render.module.model.storage.AdvancedTankModel;
import vswe.stevescarts.client.render.module.model.storage.ExtractingChestsModel;
import vswe.stevescarts.client.render.module.model.storage.FrontChestModel;
import vswe.stevescarts.client.render.module.model.storage.FrontTankModel;
import vswe.stevescarts.client.render.module.model.storage.OpenTankModel;
import vswe.stevescarts.client.render.module.model.storage.SideChestsModel;
import vswe.stevescarts.client.render.module.model.storage.SideTanksModel;
import vswe.stevescarts.client.render.module.model.storage.TopChestModel;
import vswe.stevescarts.client.render.module.model.storage.TopTankModel;
import vswe.stevescarts.client.render.module.model.attachment.TrackRemoverModel;
import vswe.stevescarts.client.render.module.model.tool.CleanerTopModel;
import vswe.stevescarts.client.render.module.model.tool.DrillModel;
import vswe.stevescarts.client.render.module.model.tool.FarmerModel;
import vswe.stevescarts.client.render.module.model.tool.LiquidCleanerModel;
import vswe.stevescarts.client.render.module.model.tool.WoodCutterModel;
import vswe.stevescarts.entity.StevesCartsEntities;
import vswe.stevescarts.item.StevesCartsItems;
import vswe.stevescarts.screen.CartAssemblerScreen;
import vswe.stevescarts.screen.CartScreen;

/**
 * Client-only entrypoint. Registered as a separate {@code @Mod(dist = CLIENT)} class for the same mod id
 * (the main {@link StevesCarts} constructor notes that client-only listeners are registered from here), so no
 * {@code Dist}-guard is needed in the common mod class and this class never loads on a dedicated server.
 *
 * <p>All registrations are mod-bus events (Fabric client init &rarr; NeoForge):</p>
 * <ul>
 *   <li>{@code HandledScreens.register} &rarr; {@link RegisterMenuScreensEvent}</li>
 *   <li>{@code EntityRendererRegistry.register} &rarr; {@link EntityRenderersEvent.RegisterRenderers}</li>
 *   <li>code-defined model layers &rarr; {@link EntityRenderersEvent.RegisterLayerDefinitions}</li>
 *   <li>dispatcher reload listener &rarr; {@link RegisterClientReloadListenersEvent}</li>
 *   <li>cart-item BEWLR &rarr; {@link RegisterClientExtensionsEvent}</li>
 *   <li>rail {@code BlockRenderLayerMap} &rarr; {@link FMLClientSetupEvent} + {@link ItemBlockRenderTypes}</li>
 * </ul>
 *
 * <p>The dropped {@code CartSpawnS2CPacket.init()}/{@code CartUpdateS2CPacket.init()} calls are gone: spawn data
 * rides {@code IEntityWithComplexSpawn} on the entity, and the S2C module-update payload is registered centrally
 * in {@code StevesCartsPayloads}.</p>
 */
@Mod(value = StevesCarts.MODID, dist = Dist.CLIENT)
public final class StevesCartsClient {

	private static ModuleRenderDispatcher moduleRenderDispatcher;

	public static ModuleRenderDispatcher getModuleRenderDispatcher() {
		return moduleRenderDispatcher;
	}

	public StevesCartsClient(IEventBus modBus, ModContainer container) {
		modBus.addListener(this::onRegisterMenuScreens);
		modBus.addListener(this::onRegisterRenderers);
		modBus.addListener(this::onRegisterLayerDefinitions);
		modBus.addListener(this::onRegisterReloadListeners);
		modBus.addListener(this::onRegisterClientExtensions);
		modBus.addListener(this::onClientSetup);
	}

	private void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
		event.register(StevesCartsMenus.CART.get(), CartScreen::new);
		event.register(StevesCartsMenus.CART_ASSEMBLER.get(), CartAssemblerScreen::new);
	}

	private void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(StevesCartsEntities.CART.get(), CartEntityRenderer::new);
	}

	private void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		// addon
		event.registerLayerDefinition(LeverModel.LAYER, LeverModel::createBodyLayer);
		// attachment
		event.registerLayerDefinition(SeatModel.LAYER, SeatModel::createBodyLayer);
		event.registerLayerDefinition(ToolPlateModel.LAYER, ToolPlateModel::createBodyLayer);
		event.registerLayerDefinition(TorchPlacerModel.LAYER, TorchPlacerModel::createBodyLayer);
		// engine
		event.registerLayerDefinition(CoalEngineFrameModel.LAYER, CoalEngineFrameModel::createBodyLayer);
		event.registerLayerDefinition(CoalEngineInsideModel.LAYER, CoalEngineInsideModel::createBodyLayer);
		event.registerLayerDefinition(SolarPanelBaseModel.LAYER, SolarPanelBaseModel::createBodyLayer);
		// TopSolarPanelsModel uses a per-count parameterized layer (createBodyLayer(int)); not statically registered.
		// hull
		event.registerLayerDefinition(HullModel.LAYER, HullModel::createBodyLayer);
		event.registerLayerDefinition(HullTopModel.LAYER, HullTopModel::createBodyLayer);
		event.registerLayerDefinition(PigHeadModel.LAYER, PigHeadModel::createBodyLayer);
		event.registerLayerDefinition(PigTailModel.LAYER, PigTailModel::createBodyLayer);
		// storage
		event.registerLayerDefinition(AdvancedTankModel.LAYER, AdvancedTankModel::createBodyLayer);
		event.registerLayerDefinition(ExtractingChestsModel.LAYER, ExtractingChestsModel::createBodyLayer);
		event.registerLayerDefinition(FrontChestModel.LAYER, FrontChestModel::createBodyLayer);
		event.registerLayerDefinition(FrontTankModel.LAYER, FrontTankModel::createBodyLayer);
		event.registerLayerDefinition(OpenTankModel.LAYER, OpenTankModel::createBodyLayer);
		event.registerLayerDefinition(SideChestsModel.LAYER, SideChestsModel::createBodyLayer);
		event.registerLayerDefinition(SideTanksModel.LAYER, SideTanksModel::createBodyLayer);
		event.registerLayerDefinition(TopChestModel.LAYER, TopChestModel::createBodyLayer);
		event.registerLayerDefinition(TopTankModel.LAYER, TopTankModel::createBodyLayer);
		// tool (drills/farmers/woodcutters reuse the already-registered ToolPlateModel.LAYER plate)
		event.registerLayerDefinition(DrillModel.LAYER, DrillModel::createBodyLayer);
		event.registerLayerDefinition(FarmerModel.LAYER, FarmerModel::createBodyLayer);
		event.registerLayerDefinition(WoodCutterModel.LAYER, WoodCutterModel::createBodyLayer);
		event.registerLayerDefinition(TrackRemoverModel.LAYER, TrackRemoverModel::createBodyLayer);
		event.registerLayerDefinition(LiquidCleanerModel.LAYER, LiquidCleanerModel::createBodyLayer);
		event.registerLayerDefinition(CleanerTopModel.LAYER, CleanerTopModel::createBodyLayer);
	}

	private void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
		Minecraft mc = Minecraft.getInstance();
		moduleRenderDispatcher = new ModuleRenderDispatcher(mc.font, mc.getItemRenderer());
		event.registerReloadListener(moduleRenderDispatcher);
	}

	private void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
		final CartItemRenderer renderer = new CartItemRenderer();
		event.registerItem(new IClientItemExtensions() {
			@Override
			public BlockEntityWithoutLevelRenderer getCustomRenderer() {
				return renderer;
			}
		}, StevesCartsItems.CART.get());
	}

	private void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemBlockRenderTypes.setRenderLayer(StevesCartsBlocks.ADVANCED_DETECTOR_RAIL.get(), RenderType.cutoutMipped());
			ItemBlockRenderTypes.setRenderLayer(StevesCartsBlocks.JUNCTION_RAIL.get(), RenderType.cutoutMipped());
		});
	}
}
