package vswe.stevescarts.client.render.module.hull;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.model.hull.PigHeadModel;
import vswe.stevescarts.client.render.module.model.hull.PigTailModel;
import vswe.stevescarts.module.hull.HullModule;

public class MechanicalPigRenderer extends HullRenderer<HullModule> {
	private final PigHeadModel headModel;
	private final PigTailModel tailModel;

	public MechanicalPigRenderer(ResourceLocation texture, ResourceLocation topTexture, ResourceLocation headTexture, ResourceLocation tailTexture) {
		super(texture, topTexture);
		this.headModel = new PigHeadModel(headTexture);
		this.tailModel = new PigTailModel(tailTexture);
	}

	@Override
	public void render(HullModule module, float entityYaw, float entityPitch, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		super.render(module, entityYaw, entityPitch, matrices, vertexConsumers, entityLight);
		this.headModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.tailModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
