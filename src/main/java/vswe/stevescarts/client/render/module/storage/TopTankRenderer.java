package vswe.stevescarts.client.render.module.storage;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.storage.TopTankModel;
import vswe.stevescarts.module.storage.TankModule;

public class TopTankRenderer extends ModuleRenderer<TankModule> {
	private final TopTankModel model;

	public TopTankRenderer(ResourceLocation texture) {
		this.model = new TopTankModel(texture);
	}

	@Override
	public void render(TankModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		matrices.pushPose();
		matrices.scale(1.001F, 1.001F, 1.001F); // Fixes z-fighting
		this.model.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		matrices.popPose();
		FluidRenderUtil.renderFluidCuboid(matrices, vertexConsumers, module.getTank(), -7.0f, -11.5f, -5.0f, 14.0f, 5.0f, 10.0f, entityLight);
	}
}
