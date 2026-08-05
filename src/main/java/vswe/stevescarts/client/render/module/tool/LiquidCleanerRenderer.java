package vswe.stevescarts.client.render.module.tool;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.tool.CleanerTopModel;
import vswe.stevescarts.client.render.module.model.tool.LiquidCleanerModel;
import vswe.stevescarts.module.attachment.LiquidCleanerModule;

/**
 * Draws the liquid cleaner body plus its top plate. Two-model shape copied from {@code CoalEngineRenderer}.
 */
public class LiquidCleanerRenderer extends ModuleRenderer<LiquidCleanerModule> {
	private final LiquidCleanerModel cleanerModel;
	private final CleanerTopModel topModel;

	public LiquidCleanerRenderer(ResourceLocation cleanerTexture, ResourceLocation topTexture) {
		this.cleanerModel = new LiquidCleanerModel(cleanerTexture);
		this.topModel = new CleanerTopModel(topTexture);
	}

	@Override
	public void render(LiquidCleanerModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.topModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.cleanerModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
