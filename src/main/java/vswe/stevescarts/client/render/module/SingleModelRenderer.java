package vswe.stevescarts.client.render.module;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;

public class SingleModelRenderer extends ModuleRenderer<CartModule> {
	private final ResourceLocation texture;
	private final ModuleModel model;

	public SingleModelRenderer(ModuleModel model) {
		this.texture = model.getTexture();
		this.model = model;
	}

	@Override
	public void render(CartModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		VertexConsumer consumer = vertexConsumers.getBuffer(this.model.renderType(this.texture));
		this.model.animateModel(module, 0, 0, tickDelta);
		this.model.renderToBuffer(matrices, consumer, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
