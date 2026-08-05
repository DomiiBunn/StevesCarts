package vswe.stevescarts.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import vswe.stevescarts.client.StevesCartsClient;
import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.screen.widget.WCart;

/**
 * Reproduces vanilla {@code MinecartRenderer#render} (the snap-to-rail block) verbatim, but splices the cart's
 * module loop in place of {@code this.model.renderToBuffer(...)}, delegating each module to the
 * {@link vswe.stevescarts.client.render.module.ModuleRenderDispatcher}.
 *
 * <p>Port (Fabric 1.19.2 &rarr; NeoForge 1.21.1): {@code MatrixStack} &rarr; {@link PoseStack};
 * {@code VertexConsumerProvider} &rarr; {@link MultiBufferSource}; {@code Vec3f.POSITIVE_*.getDegreesQuaternion}
 * &rarr; {@link Axis}; {@code MathHelper} &rarr; {@link Mth}; {@code Vec3d} &rarr; {@link Vec3};
 * {@code getTexture} &rarr; {@link #getTextureLocation}. The Yarn accessors map to
 * {@code xOld/yOld/zOld}, {@code getPos}/{@code getPosOffs}, {@code xRotO}/{@code getXRot()},
 * {@code getHurtTime}/{@code getDamage}/{@code getHurtDir}.</p>
 */
public class CartEntityRenderer extends EntityRenderer<CartEntity> {
	public CartEntityRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);
	}

	@Override
	public ResourceLocation getTextureLocation(CartEntity entity) {
		// render() is fully overridden and never falls through to the default texture path.
		return null;
	}

	@Override
	public void render(CartEntity entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
		if (entity.isInvisible()) {
			return;
		}
		// In-world, default to the last rail-derived yaw (stable) rather than the entity's near-constant
		// yRot, so that a frame where rail snapping fails (junctions) doesn't snap the cart to a flat facing.
		// The GUI assembler preview (WCart.renderingCart) keeps the passed mouse-driven yaw so it can orbit.
		if (!WCart.renderingCart) {
			yaw = entity.getRenderYaw();
		}
		matrices.pushPose();
		long l = (long) entity.getId() * 493286711L;
		l = l * l * 4392167121L + l * 98761L;
		float h = (((float) (l >> 16 & 7L) + 0.5f) / 8.0f - 0.5f) * 0.004f;
		float j = (((float) (l >> 20 & 7L) + 0.5f) / 8.0f - 0.5f) * 0.004f;
		float k = (((float) (l >> 24 & 7L) + 0.5f) / 8.0f - 0.5f) * 0.004f;
		matrices.translate(h, j, k);
		double renderX = Mth.lerp(tickDelta, entity.xOld, entity.getX());
		double renderY = Mth.lerp(tickDelta, entity.yOld, entity.getY());
		double renderZ = Mth.lerp(tickDelta, entity.zOld, entity.getZ());
		Vec3 vec3d = entity.getPos(renderX, renderY, renderZ);
		float renderPitch = Mth.lerp(tickDelta, entity.xRotO, entity.getXRot());
		if (vec3d != null) {
			Vec3 vec3d2 = entity.getPosOffs(renderX, renderY, renderZ, 0.3f);
			Vec3 vec3d3 = entity.getPosOffs(renderX, renderY, renderZ, -0.3f);
			if (vec3d2 == null) {
				vec3d2 = vec3d;
			}
			if (vec3d3 == null) {
				vec3d3 = vec3d;
			}
			matrices.translate(vec3d.x - renderX, (vec3d2.y + vec3d3.y) / 2.0 - renderY, vec3d.z - renderZ);
			Vec3 vec3d4 = vec3d3.add(-vec3d2.x, -vec3d2.y, -vec3d2.z);
			if (vec3d4.length() != 0.0) {
				vec3d4 = vec3d4.normalize();
				yaw = (float) (Math.atan2(vec3d4.z, vec3d4.x) * 180.0 / Math.PI);
				renderPitch = (float) (Math.atan(vec3d4.y) * 73.0);
				if (!WCart.renderingCart) {
					// The rail-offset vector gives the rail AXIS, which is ambiguous by 180deg and does not
					// know which way the cart travels. Vanilla minecarts are symmetric so they don't care, but
					// our modules are directional. Disambiguate using the (synced) velocity direction so the
					// front always leads the direction of travel; this stops the cart appearing to move backwards.
					Vec3 velocity = entity.getDeltaMovement();
					if (velocity.horizontalDistance() > 1.0E-4) {
						float travelYaw = (float) (Math.atan2(velocity.z, velocity.x) * 180.0 / Math.PI);
						// The cart model's front corresponds to the rail-axis yaw that is ~180deg from the
						// travel heading, so flip to the axis choice FARTHEST from travelYaw (front leads travel).
						if (Mth.degreesDifferenceAbs(yaw, travelYaw) < 90.0f) {
							yaw += 180.0f;
							renderPitch = -renderPitch;
						}
						entity.setRenderYaw(yaw);
					} else {
						// Essentially stopped: keep the last stable facing rather than flipping to the rail axis.
						yaw = entity.getRenderYaw();
					}
				}
			}
		}
		matrices.translate(0.0, 0.375, 0.0);
		matrices.mulPose(Axis.YP.rotationDegrees(180.0f - yaw));
		matrices.mulPose(Axis.ZP.rotationDegrees(-renderPitch));
		float p = (float) entity.getHurtTime() - tickDelta;
		float q = entity.getDamage() - tickDelta;
		if (q < 0.0f) {
			q = 0.0f;
		}
		if (p > 0.0f) {
			matrices.mulPose(Axis.XP.rotationDegrees(Mth.sin(p) * p * q / 10.0f * (float) entity.getHurtDir()));
		}
		matrices.scale(-1.0f, -1.0f, 1.0f);
		for (CartModule module : entity.getModules()) {
			StevesCartsClient.getModuleRenderDispatcher().render(module, yaw, tickDelta, matrices, vertexConsumers, light);
		}

		matrices.popPose();
	}
}
