package vswe.stevescarts.client.render.module.hull;

import java.util.Objects;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.hull.HullModel;
import vswe.stevescarts.client.render.module.model.hull.HullTopModel;
import vswe.stevescarts.module.hull.HullModule;

public class HullRenderer<T extends HullModule> extends ModuleRenderer<T> {
	private final HullModel model;
	private final HullTopModel topModel;

	public HullRenderer(ResourceLocation texture, ResourceLocation topTexture) {
		this.model = new HullModel(texture);
		this.topModel = new HullTopModel(topTexture);
	}

	@Override
	public void render(T module, float entityYaw, float entityPitch, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.model.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		if (Objects.nonNull(module.getEntity()) && module.getEntity().shouldRenderTop()) {
			this.topModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		}
	}
}
