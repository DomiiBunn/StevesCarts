package vswe.stevescarts.client.render.module.storage;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.storage.SideTanksModel;
import vswe.stevescarts.module.storage.TankModule;

public class SideTanksRenderer extends ModuleRenderer<TankModule> {
	private final SideTanksModel model;

	public SideTanksRenderer(ResourceLocation texture) {
		this.model = new SideTanksModel(texture);
	}

	@Override
	public void render(TankModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		matrices.pushPose();
		matrices.scale(1.001F, 1.001F, 1.001F); // Fixes z-fighting
		this.model.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		matrices.popPose();
		FluidRenderUtil.renderFluidCuboid(matrices, vertexConsumers, module.getTank(), -7.0f, -2.5f, -13.0f, 10.0f, 4.0f, 4.0f, entityLight);
		FluidRenderUtil.renderFluidCuboid(matrices, vertexConsumers, module.getTank(), -7.0f, -2.5f, 9.0f, 10.0f, 4.0f, 4.0f, entityLight);
	}
}
