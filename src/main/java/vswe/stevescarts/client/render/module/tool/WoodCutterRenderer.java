package vswe.stevescarts.client.render.module.tool;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.client.render.module.model.attachment.ToolPlateModel;
import vswe.stevescarts.client.render.module.model.tool.WoodCutterModel;
import vswe.stevescarts.module.tool.WoodcutterModule;

import static vswe.stevescarts.StevesCarts.id;

/**
 * Draws a woodcutter head (tier-specific texture) plus the shared tool plate. Two-model shape copied from
 * {@code CoalEngineRenderer}.
 */
public class WoodCutterRenderer extends ModuleRenderer<WoodcutterModule> {
	private final WoodCutterModel cutterModel;
	private final ToolPlateModel plateModel;

	public WoodCutterRenderer(ResourceLocation cutterTexture) {
		this.cutterModel = new WoodCutterModel(cutterTexture);
		this.plateModel = new ToolPlateModel(id("textures/modules/attachment/tool_plate.png"));
	}

	@Override
	public void render(WoodcutterModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		this.cutterModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
		this.plateModel.render(matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
	}
}
