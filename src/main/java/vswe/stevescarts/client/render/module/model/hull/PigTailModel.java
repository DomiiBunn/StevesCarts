package vswe.stevescarts.client.render.module.model.hull;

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

public class PigTailModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("pig_tail"), "main");

	public PigTailModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.root.loadPose(PartPose.offsetAndRotation(10.0f, -4.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5f, -0.5f, -0.0f, 3, 1, 1), PartPose.offset(0.0f, 0.0f, 0.0f));
		root.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -1.5f, -0.0f, 1, 3, 1), PartPose.offset(2.0f, -2.0f, 0.0f));
		root.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -0.5f, -0.0f, 2, 1, 1), PartPose.offset(0.5f, -4.0f, 0.0f));
		root.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -0.5f, -0.0f, 1, 1, 1), PartPose.offset(-1.0f, -3.0f, 0.0f));
		root.addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -0.5f, -0.0f, 1, 1, 1), PartPose.offset(0.0f, -2.0f, 0.0f));
		return LayerDefinition.create(mesh, 64, 32);
	}
}
