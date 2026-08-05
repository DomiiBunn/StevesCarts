package vswe.stevescarts.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import vswe.stevescarts.screen.widget.Widget;

/**
 * Shared fluid sprite/tint helper (replaces RebornCore {@code RenderUtil}/LBA {@code DefaultFluidVolumeRenderer}).
 * Both the in-world tank renderers and the GUI {@code FluidWidget} resolve the still-fluid sprite + tint the
 * same way here.
 *
 * <ul>
 *   <li><b>World</b>: emits six faces of a proportional cuboid into the caller's {@link MultiBufferSource}
 *       ({@code RenderType.translucent()}) — the caller's buffer source is threaded through, never a fresh one.
 *       {@code /16} normalization and each renderer's literal cuboid dimensions are preserved verbatim.</li>
 *   <li><b>GUI</b>: a tiled, bottom-anchored, height-proportional blit of the sprite, tinted.</li>
 * </ul>
 */
public final class FluidCuboidRenderer {

	private FluidCuboidRenderer() {
	}

	// ================================================================== sprite/tint resolution

	private static TextureAtlasSprite sprite(FluidStack fluid) {
		IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
		ResourceLocation still = ext.getStillTexture(fluid);
		return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
	}

	private static int tint(FluidStack fluid) {
		return IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(fluid);
	}

	// ================================================================== GUI mode

	public static void renderGuiTank(GuiGraphics g, FluidTank tank, int x, int y, int width, int height) {
		renderGuiTank(g, tank.getFluid(), tank.getCapacity(), x, y, width, height);
	}

	/** Fills the {@code width x height} rect from the bottom up, proportional to {@code amount/capacity}. */
	public static void renderGuiTank(GuiGraphics g, FluidStack fluid, int capacity, int x, int y, int width, int height) {
		if (fluid.isEmpty() || capacity <= 0) {
			return;
		}
		int amount = fluid.getAmount();
		if (amount <= 0) {
			return;
		}
		int filled = (int) ((long) height * amount / capacity);
		if (filled <= 0) {
			return;
		}
		if (filled > height) {
			filled = height;
		}

		TextureAtlasSprite sprite = sprite(fluid);
		int tint = tint(fluid);
		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();

		int bottom = y + height;
		int drawn = 0;
		while (drawn < filled) {
			int th = Math.min(16, filled - drawn);
			int ty = bottom - drawn - th;
			// Partial (top) tile clips to the bottom of the sprite.
			float vTop = v1 - (th / 16.0f) * (v1 - v0);
			int dxRem = width;
			int dx = x;
			while (dxRem > 0) {
				int tw = Math.min(16, dxRem);
				float uRight = u0 + (tw / 16.0f) * (u1 - u0);
				Widget.blit(g, InventoryMenu.BLOCK_ATLAS, dx, ty, tw, th, u0, vTop, uRight, v1, tint);
				dx += tw;
				dxRem -= tw;
			}
			drawn += th;
		}
	}

	// ================================================================== World mode

	/**
	 * Emits a proportional fluid cuboid. {@code x,y,z} / {@code sizeX,sizeY,sizeZ} are in the same
	 * (pre-{@code /16}) space as the original {@code FluidRenderUtil.renderFluidCuboid} calls; the maximum Y
	 * is scaled by the fill percentage exactly as the original did.
	 */
	public static void renderFluidCuboid(PoseStack matrices, MultiBufferSource buffers, FluidTank tank,
			float x, float y, float z, float sizeX, float sizeY, float sizeZ, int light) {
		FluidStack fluid = tank.getFluid();
		if (fluid.isEmpty() || tank.getCapacity() <= 0) {
			return;
		}
		float tankPercent = tank.getFluidAmount() / (float) tank.getCapacity();

		float x1 = x / 16.0f;
		float y1 = y / 16.0f;
		float z1 = z / 16.0f;
		float x2 = (x + sizeX) / 16.0f;
		float y2 = (y + sizeY) / 16.0f * tankPercent;
		float z2 = (z + sizeZ) / 16.0f;

		TextureAtlasSprite sprite = sprite(fluid);
		int tint = tint(fluid);
		int a = (tint >>> 24) & 0xFF;
		if (a == 0) {
			a = 255;
		}
		int r = (tint >> 16) & 0xFF;
		int gg = (tint >> 8) & 0xFF;
		int b = tint & 0xFF;

		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();

		VertexConsumer vc = buffers.getBuffer(RenderType.translucent());
		PoseStack.Pose pose = matrices.last();
		FaceEmitter e = new FaceEmitter(vc, pose, light, r, gg, b, a, u0, v0, u1, v1);

		// Down (-Y)
		e.quad(x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, 0f, -1f, 0f);
		// Up (+Y)
		e.quad(x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, 0f, 1f, 0f);
		// North (-Z)
		e.quad(x2, y1, z1, x2, y2, z1, x1, y2, z1, x1, y1, z1, 0f, 0f, -1f);
		// South (+Z)
		e.quad(x1, y1, z2, x1, y2, z2, x2, y2, z2, x2, y1, z2, 0f, 0f, 1f);
		// West (-X)
		e.quad(x1, y1, z1, x1, y2, z1, x1, y2, z2, x1, y1, z2, -1f, 0f, 0f);
		// East (+X)
		e.quad(x2, y1, z2, x2, y2, z2, x2, y2, z1, x2, y1, z1, 1f, 0f, 0f);
	}

	private record FaceEmitter(VertexConsumer vc, PoseStack.Pose pose, int light, int r, int g, int b, int a,
			float u0, float v0, float u1, float v1) {

		void quad(float ax, float ay, float az, float bx, float by, float bz,
				float cx, float cy, float cz, float dx, float dy, float dz,
				float nx, float ny, float nz) {
			vertex(ax, ay, az, u0, v1, nx, ny, nz);
			vertex(bx, by, bz, u1, v1, nx, ny, nz);
			vertex(cx, cy, cz, u1, v0, nx, ny, nz);
			vertex(dx, dy, dz, u0, v0, nx, ny, nz);
		}

		private void vertex(float px, float py, float pz, float u, float v, float nx, float ny, float nz) {
			vc.addVertex(pose, px, py, pz)
					.setColor(r, g, b, a)
					.setUv(u, v)
					.setLight(light)
					.setNormal(pose, nx, ny, nz);
		}
	}
}
