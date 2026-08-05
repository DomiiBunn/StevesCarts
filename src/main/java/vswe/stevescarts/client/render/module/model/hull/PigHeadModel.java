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

public class PigHeadModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("pig_head"), "main");

	public PigHeadModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("full_head", CubeListBuilder.create().texOffs(0, 0).addBox("head", -4.0f, -4.0f, -8.0f, 8, 8, 8).texOffs(16, 16).addBox("snout", -2.0f, 0.0f, -9.0f, 4, 3, 1), PartPose.offsetAndRotation(-9.0f, -5.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
		return LayerDefinition.create(mesh, 64, 32);
	}
}
