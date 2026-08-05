package vswe.stevescarts.client.render.module.storage;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import vswe.stevescarts.client.render.FluidCuboidRenderer;

/**
 * Thin adapter over {@link FluidCuboidRenderer} (replaces the RebornCore {@code Tank} + LBA
 * {@code DefaultFluidVolumeRenderer} pipeline). The caller's active {@link MultiBufferSource} and packed
 * light are threaded through instead of grabbing a fresh entity buffer source, and each tank renderer's
 * literal cuboid dimensions are preserved verbatim by the delegate's {@code /16} normalization.
 */
public final class FluidRenderUtil {

	private FluidRenderUtil() {
	}

	public static void renderFluidCuboid(PoseStack matrices, MultiBufferSource buffers, FluidTank tank,
			float x, float y, float z, float sizeX, float sizeY, float sizeZ, int light) {
		FluidCuboidRenderer.renderFluidCuboid(matrices, buffers, tank, x, y, z, sizeX, sizeY, sizeZ, light);
	}
}
