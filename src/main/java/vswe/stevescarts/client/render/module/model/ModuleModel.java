package vswe.stevescarts.client.render.module.model;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.module.CartModule;

/**
 * Base for all code-defined module models. Wraps a {@link Model} plus a {@link ModelPart} root and a
 * texture, and exposes a {@code render(...)} convenience that resolves the buffer from the stored texture.
 *
 * <p>Port notes (Fabric 1.19.2 &rarr; NeoForge 1.21.1):</p>
 * <ul>
 *   <li>{@code Model(Function&lt;Identifier, RenderLayer&gt;)} &rarr; {@code Model(Function&lt;ResourceLocation, RenderType&gt;)}.
 *       {@code RenderLayer::getEntityCutoutNoCull} &rarr; {@code RenderType::entityCutoutNoCull}.</li>
 *   <li>The 1.21.1 abstract method is {@code renderToBuffer(PoseStack, VertexConsumer, int light, int overlay, int color)};
 *       the old float-tint {@code render(..., r,g,b,a)} is gone (see GOTCHA #1). Call sites pass {@code 0xFFFFFFFF}.</li>
 *   <li>{@code getLayer(texture)} is replaced by {@link Model#renderType(ResourceLocation)} (a final {@code Model} method).</li>
 * </ul>
 */
public abstract class ModuleModel extends Model {
	protected final ResourceLocation texture;
	protected final ModelPart root;

	public ModuleModel(Function<ResourceLocation, RenderType> renderType, ResourceLocation texture, ModelPart root) {
		super(renderType);
		this.texture = texture;
		this.root = root;
	}

	public ModuleModel(ModelPart root, ResourceLocation texture) {
		this(RenderType::entityCutoutNoCull, texture, root);
	}

	/** Convenience: resolves the buffer for the stored texture and renders the root into it. */
	public final void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, int color) {
		this.root.render(matrices, vertexConsumers.getBuffer(this.renderType(this.texture)), light, overlay, color);
	}

	@Override
	public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
		this.root.render(matrices, vertices, light, overlay, color);
	}

	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
	}

	public ModelPart getRoot() {
		return root;
	}

	public ResourceLocation getTexture() {
		return texture;
	}
}
