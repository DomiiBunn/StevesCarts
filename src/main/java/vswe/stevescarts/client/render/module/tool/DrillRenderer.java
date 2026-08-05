package vswe.stevescarts.client.render.module.tool;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.attachment.ToolPlateModel;
import vswe.stevescarts.client.render.module.model.tool.DrillModel;
import vswe.stevescarts.module.tool.DrillModule;

import static vswe.stevescarts.StevesCarts.id;

/**
 * Draws a drill head (tier-specific texture) plus the shared tool plate. Two-model shape copied from
 * {@code CoalEngineRenderer}.
 */
public class DrillRenderer extends ModuleRenderer<DrillModule> {
	private final DrillModel drillModel;
	private final ToolPlateModel plateModel;

	public DrillRenderer(ResourceLocation drillTexture) {
		this.drillModel = new DrillModel(drillTexture);
		this.plateModel = new ToolPlateModel(id("textures/modules/attachment/tool_plate.png"));
	}

	@Override
	public void render(DrillModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.drillModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.plateModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
