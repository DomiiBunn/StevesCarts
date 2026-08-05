package vswe.stevescarts.client.render.module;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;

import vswe.stevescarts.module.CartModule;

/**
 * Abstract base for a module's in-world renderer. Port: {@code MatrixStack} &rarr; {@link PoseStack},
 * {@code VertexConsumerProvider} &rarr; {@link MultiBufferSource}; the Fabric {@code @Environment(CLIENT)}
 * annotation is dropped (the whole {@code client} package is client-only).
 */
public abstract class ModuleRenderer<T extends CartModule> {
	public ModuleRenderer() {
	}

	public abstract void render(T module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight);
}
