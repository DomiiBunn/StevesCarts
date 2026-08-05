package vswe.stevescarts.client.render.module.engine;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.engine.SolarPanelBaseModel;
import vswe.stevescarts.client.render.module.model.engine.TopSolarPanelsModel;
import vswe.stevescarts.module.engine.SolarEngineModule;

public class SolarEngineRenderer extends ModuleRenderer<SolarEngineModule> {
	private final SolarPanelBaseModel base;
	private final ResourceLocation idleTexture;
	private final TopSolarPanelsModel top;

	public SolarEngineRenderer(ResourceLocation baseTexture, ResourceLocation idleTexture, ResourceLocation activeTexture, int panelCount) {
		this.base = new SolarPanelBaseModel(baseTexture);
		this.idleTexture = idleTexture;
		this.top = new TopSolarPanelsModel(activeTexture, panelCount);
	}

	@Override
	public void render(SolarEngineModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.base.animateModel(module, 0, 0, tickDelta);
		this.top.animateModel(module, 0, 0, tickDelta);
		this.base.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		if (module.getSkyLight() > 5 && module.shouldShowActive()) {
			this.top.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		} else {
			VertexConsumer vertexConsumer = vertexConsumers.getBuffer(this.top.renderType(this.idleTexture));
			this.top.renderToBuffer(matrices, vertexConsumer, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		}
	}
}
