package vswe.stevescarts.client.render.module.storage;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.storage.FrontTankModel;
import vswe.stevescarts.module.storage.TankModule;

public class FrontTankRenderer extends ModuleRenderer<TankModule> {
	private final FrontTankModel model;

	public FrontTankRenderer(ResourceLocation texture) {
		this.model = new FrontTankModel(texture);
	}

	@Override
	public void render(TankModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		matrices.pushPose();
		matrices.scale(1.001F, 1.001F, 1.001F); // Fixes z-fighting
		this.model.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		matrices.popPose();
		FluidRenderUtil.renderFluidCuboid(matrices, vertexConsumers, module.getTank(), -17.0f, -3.0f, -5.0f, 6.0f, 6.0f, 12.0f, entityLight);
	}
}
