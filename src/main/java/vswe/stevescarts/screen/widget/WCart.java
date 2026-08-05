package vswe.stevescarts.screen.widget;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Quaternionf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;

import vswe.stevescarts.entity.CartEntity;
import vswe.stevescarts.module.ModuleType;

/**
 * Live cart-entity preview replacing Cotton's {@code WCart}: a 187&times;120 dark frame with an inner black
 * rectangle, inside which a client-only {@link CartEntity} is rendered rotating to follow the mouse.
 *
 * <p>The entity is rebuilt from the current assembler module list via {@link #refresh()} (the screen calls
 * this when the slot contents change). The in-GUI entity render is a <b>custom non-living renderer</b>
 * ({@code InventoryScreen.renderEntityInInventory*} only handles {@code LivingEntity}); it is fully wired to
 * {@link EntityRenderDispatcher} here and lights up once the Wave&nbsp;5 {@code CartEntityRenderer} is
 * registered.</p>
 */
public class WCart extends Widget {

	/** Shared flag consulted by the entity/renderer subsystem to branch GUI-preview rendering. */
	public static boolean renderingCart = false;

	private final Supplier<List<ModuleType<?>>> modules;
	private final Supplier<Level> levelSupplier;
	private final DoubleSupplier roll;
	private final DoubleSupplier yaw;
	private CartEntity entity;

	public WCart(Supplier<List<ModuleType<?>>> modules, int width, int height,
			Supplier<Level> levelSupplier, DoubleSupplier roll, DoubleSupplier yaw) {
		this.modules = modules;
		this.levelSupplier = levelSupplier;
		this.roll = roll;
		this.yaw = yaw;
		this.width = width;
		this.height = height;
		refresh();
	}

	/** Rebuilds the preview entity from the current module-type list (called on slot change). */
	public void refresh() {
		Level level = levelSupplier.get();
		if (level != null) {
			this.entity = new CartEntity(level, modules.get());
		}
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int ax = leftPos + x;
		int ay = topPos + y;
		g.fill(ax, ay, ax + width, ay + height, 0xFF303030);
		g.fill(ax + 2, ay + 2, ax + width - 2, ay + height - 2, 0xFF000000);
		if (entity == null) {
			return;
		}
		int localMx = mouseX - ax;
		int localMy = mouseY - ay;
		renderEntity(g, ax + width / 2f, ay + height / 1.5f, localMx, localMy);
	}

	/**
	 * Custom entity-in-GUI render. Ports the original mouse-follow rotation ({@code yaw = 180 + atan(mx/40)*40},
	 * {@code pitch = -atan(my/40)*20}) to a 1.21.1 {@code PoseStack} + JOML-quaternion pipeline.
	 * Wave&nbsp;5's {@code CartEntityRenderer} completes the visible model.
	 */
	private void renderEntity(GuiGraphics g, float cx, float cy, int mouseX, int mouseY) {
		// Mirrors vanilla InventoryScreen#renderEntityInInventoryFollowsAngle for 1.21.1, adapted for the
		// non-living cart: the mouse-X component is fed as the render yaw (the minecart renderer ignores
		// setYRot off-rail and uses the passed yaw), so the preview orbits horizontally as well as tilting.
		float yawComponent = (float) Math.atan(mouseX / 40.0f);
		float pitchComponent = (float) Math.atan(mouseY / 40.0f);
		float previewYaw = 180.0f + yawComponent * 40.0f;
		entity.setYRot(previewYaw);
		entity.setXRot(-pitchComponent * 20.0f);

		Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI);
		Quaternionf camPitch = new Quaternionf().rotateX(pitchComponent * 20.0f * ((float) Math.PI / 180.0f));
		pose.mul(camPitch);

		float scale = 50.0f;
		g.pose().pushPose();
		g.pose().translate(cx, cy, 50.0);
		g.pose().scale(scale, scale, -scale);
		g.pose().mulPose(pose);

		Lighting.setupForEntityInInventory();
		EntityRenderDispatcher erd = Minecraft.getInstance().getEntityRenderDispatcher();
		erd.overrideCameraOrientation(camPitch.conjugate(new Quaternionf()).rotateY((float) Math.PI));
		erd.setRenderShadow(false);
		renderingCart = true;
		try {
			RenderSystem.runAsFancy(() -> erd.render(entity, 0.0, 0.0, 0.0, previewYaw, 1.0f, g.pose(), g.bufferSource(), 0xF000F0));
		} finally {
			renderingCart = false;
		}
		g.flush();
		erd.setRenderShadow(true);

		g.pose().popPose();
		Lighting.setupFor3DItems();
	}
}
