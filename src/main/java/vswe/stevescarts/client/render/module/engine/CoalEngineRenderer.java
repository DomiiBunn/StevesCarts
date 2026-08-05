package vswe.stevescarts.client.render.module.engine;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.engine.CoalEngineFrameModel;
import vswe.stevescarts.client.render.module.model.engine.CoalEngineInsideModel;
import vswe.stevescarts.module.engine.CoalEngineModule;

public class CoalEngineRenderer extends ModuleRenderer<CoalEngineModule> {
	private final CoalEngineFrameModel frameModel;
	private final CoalEngineInsideModel insideModel;

	public CoalEngineRenderer(ResourceLocation frameTexture, ResourceLocation[] fireTextures, ResourceLocation otherTexture) {
		this.frameModel = new CoalEngineFrameModel(frameTexture);
		this.insideModel = new CoalEngineInsideModel(fireTextures, otherTexture);
	}

	@Override
	public void render(CoalEngineModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.frameModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.insideModel.render(module.getFireIndex(), matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
