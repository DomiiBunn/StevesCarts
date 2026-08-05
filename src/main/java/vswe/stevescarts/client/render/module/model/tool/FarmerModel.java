package vswe.stevescarts.client.render.module.model.tool;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Farmer rig: a large rotating cylindrical tiller with nail-studded outer bars. Port of
 * {@code models.workers.tools.ModelFarmer} (128x64).
 *
 * <p>The full rig/farm animation ({@code getRigAngle}/{@code getFarmAngle}) is dropped; geometry is baked at the
 * {@code applyEffects} null pose: {@code mainAnchor} Z-rotation {@code 3.926991} (5pi/4), farm angle 0. The old
 * {@code extraMult()} of {@code 0.45} is reproduced by scaling in {@link #renderToBuffer} (this model is drawn
 * through {@code SingleModelRenderer}, which does not scale).</p>
 */
public class FarmerModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("farmer"), "main");

	private static final float MODEL_MULT = 0.45f;

	public FarmerModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	private static float nailRot(int i) {
		return (i + 0.5f) * 6.2831855f / 6.0f;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition mainAnchor = root.addOrReplaceChild("mainAnchor", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-18.0f, 4.0f, 0.0f, 0.0f, 0.0f, 3.926991f));

		int child = 0;
		for (int i = -1; i <= 1; i += 2) {
			mainAnchor.addOrReplaceChild("smallarm" + (child++),
					CubeListBuilder.create().texOffs(26, 23).addBox(-1.0f, -1.0f, -1.0f, 8, 2, 2),
					PartPose.offset(0.0f, 0.0f, i * 17));
		}
		mainAnchor.addOrReplaceChild("mainarm",
				CubeListBuilder.create().texOffs(0, 37).addBox(-30.0f, -2.0f, -2.0f, 60, 4, 4),
				PartPose.offsetAndRotation(8.0f, 0.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
		for (int j = -1; j <= 1; j += 2) {
			mainAnchor.addOrReplaceChild("extra" + (child++),
					CubeListBuilder.create().texOffs(26, 27).addBox(-2.5f, -2.5f, -1.0f, 5, 5, 2),
					PartPose.offset(8.0f, 0.0f, j * 30));
			mainAnchor.addOrReplaceChild("bigarm" + (child++),
					CubeListBuilder.create().texOffs(26, 17).addBox(-1.0f, -2.0f, -1.0f, 16, 4, 2),
					PartPose.offset(8.0f, 0.0f, j * 32));
		}

		PartDefinition anchor = mainAnchor.addOrReplaceChild("anchor", CubeListBuilder.create(),
				PartPose.offset(22.0f, 0.0f, 0.0f));

		final float start = -1.5f;
		final float end = 1.5f;
		for (float k = -1.5f; k <= 1.5f; ++k) {
			for (int l = 0; l < 6; ++l) {
				anchor.addOrReplaceChild("side" + (child++),
						CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -8.8f, -1.0f, 10, 4, 2),
						PartPose.offsetAndRotation(0.0f, 0.0f, k * 20.0f + l % 2 * 0.005f, 0.0f, 0.0f, l * 6.2831855f / 6.0f));
			}
			if (k == start || k == end) {
				anchor.addOrReplaceChild("sidecenter" + (child++),
						CubeListBuilder.create().texOffs(0, 12).addBox(-6.0f, -6.0f, -0.5f, 12, 12, 1),
						PartPose.offset(0.0f, 0.0f, k * 20.0f));
			} else {
				for (int l = 0; l < 3; ++l) {
					anchor.addOrReplaceChild("sidecenter2_" + (child++),
							CubeListBuilder.create().texOffs(26, 12).addBox(-1.0f, -2.0f, -0.5f, 8, 4, 1),
							PartPose.offsetAndRotation(0.0f, 0.0f, k * 20.0f, 0.0f, 0.0f, (l + 0.25f) * 6.2831855f / 3.0f));
				}
			}
		}
		for (int m = 0; m < 6; ++m) {
			anchor.addOrReplaceChild("middle" + m,
					CubeListBuilder.create().texOffs(0, 6).addBox(-30.0f, -1.7f, -1.0f, 60, 2, 2),
					PartPose.offsetAndRotation(0.0f, 0.0f, m % 2 * 0.005f, m * 6.2831855f / 6.0f, 1.5707964f, 0.0f));
		}
		for (int m = 0; m < 6; ++m) {
			PartDefinition nailAnchor = anchor.addOrReplaceChild("nailAnchor" + m, CubeListBuilder.create(),
					PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, nailRot(m), 1.5707964f, 0.0f));
			PartDefinition outer = nailAnchor.addOrReplaceChild("outer" + m,
					CubeListBuilder.create().texOffs(0, 10).addBox(-30.0f, -0.5f, -0.5f, 60, 1, 1),
					PartPose.offsetAndRotation(0.0f, -8.8f, 0.0f, nailRot(m), 0.0f, 0.0f));
			for (int j2 = -13; j2 <= 13; ++j2) {
				if (Math.abs(j2) > 6 || Math.abs(j2) < 4) {
					outer.addOrReplaceChild("nail" + m + "_" + (j2 + 13),
							CubeListBuilder.create().texOffs(44, 13).addBox(-0.5f, -1.5f, -0.5f, 1, 3, 1),
							PartPose.offset(j2 * 2, -2.0f, 0.0f));
				}
			}
		}
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
		matrices.pushPose();
		matrices.scale(MODEL_MULT, MODEL_MULT, MODEL_MULT);
		super.renderToBuffer(matrices, vertices, light, overlay, color);
		matrices.popPose();
	}
}
