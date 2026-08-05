package vswe.stevescarts.client.render.module.model.engine;

import vswe.stevescarts.StevesCarts;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class CoalEngineFrameModel extends AbstractCoalEngineModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("coal_engine_frame"), "main");

	public CoalEngineFrameModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1), PartPose.offset(-4.0f, 0.0f, 0.0f));
		root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -2.5f, -0.5f, 1, 5, 1), PartPose.offset(4.0f, 0.0f, 0.0f));
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5f, -3.5f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(0.0f, -3.0f, 0.0f, 0.0f, 0.0f, 1.5707964f));
		root.addOrReplaceChild("bot", CubeListBuilder.create().texOffs(4, 0).addBox(-0.5f, -3.5f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 1.5707964f));
		return LayerDefinition.create(mesh, 8, 8);
	}
}
