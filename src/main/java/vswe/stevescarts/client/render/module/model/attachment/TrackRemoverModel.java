package vswe.stevescarts.client.render.module.model.attachment;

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
 * Track remover: a plate, a bent pipe run, and an end plate. Port of {@code models.workers.ModelTrackRemover}
 * (64x64). The old {@code setModelMult(0.6f)} is reproduced by scaling in {@link #renderToBuffer} (this model is
 * drawn through {@code SingleModelRenderer}, which does not scale).
 */
public class TrackRemoverModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("track_remover"), "main");

	private static final float MODEL_MULT = 0.6f;

	public TrackRemoverModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -0.5f, 10, 10, 1),
				PartPose.offsetAndRotation(0.0f, -5.5f, 0.0f, 1.5707964f, 0.0f, 0.0f));

		PartDefinition pipe = root.addOrReplaceChild("pipe",
				CubeListBuilder.create().texOffs(0, 11).addBox(-2.5f, -2.5f, -2.5f, 6, 5, 5),
				PartPose.offsetAndRotation(0.0f, -9.5f, 0.0f, 0.0f, 0.0f, 1.5707964f));
		PartDefinition pipe2 = pipe.addOrReplaceChild("pipe2",
				CubeListBuilder.create().texOffs(0, 21).addBox(-2.5f, -2.5f, -2.5f, 19, 5, 5),
				PartPose.offsetAndRotation(0.005f, -0.005f, -0.005f, 0.0f, 0.0f, -1.5707964f));
		PartDefinition pipe3 = pipe2.addOrReplaceChild("pipe3",
				CubeListBuilder.create().texOffs(22, 0).addBox(-2.5f, -2.5f, -2.5f, 14, 5, 5),
				PartPose.offsetAndRotation(14.005f, -0.005f, 0.005f, 0.0f, 0.0f, 1.5707964f));
		pipe3.addOrReplaceChild("end",
				CubeListBuilder.create().texOffs(0, 31).addBox(-7.0f, -11.0f, -0.5f, 14, 14, 1),
				PartPose.offsetAndRotation(12.0f, 0.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
		matrices.pushPose();
		matrices.scale(MODEL_MULT, MODEL_MULT, MODEL_MULT);
		super.renderToBuffer(matrices, vertices, light, overlay, color);
		matrices.popPose();
	}
}
