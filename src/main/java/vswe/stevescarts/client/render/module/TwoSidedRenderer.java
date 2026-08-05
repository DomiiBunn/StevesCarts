package vswe.stevescarts.client.render.module;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;

public class TwoSidedRenderer<T extends CartModule> extends ModuleRenderer<T> {
	private final ModuleModel side;
	private final ModuleModel oppositeSide;

	public TwoSidedRenderer(ResourceLocation texture, Function<ResourceLocation, ModuleModel> modelFactory) {
		this.side = modelFactory.apply(texture);
		this.oppositeSide = modelFactory.apply(texture);
		this.oppositeSide.getRoot().yRot = 3.14159267f;
	}

	@Override
	public void render(T module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.side.animateModel(module, 0, 0, tickDelta);
		this.oppositeSide.animateModel(module, 0, 0, tickDelta);
		this.side.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.oppositeSide.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
