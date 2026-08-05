package vswe.stevescarts.client.render.module.model.storage;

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

public class FrontTankModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("front_tank"), "main");

	public FrontTankModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 2; ++i) {
			root.addOrReplaceChild("side" + i, CubeListBuilder.create().texOffs(0, 15).addBox(-4.0f, -3.0f, -0.5f, 8, 6, 1), PartPose.offset(-14.0f, 0.0f, -6.5f + i * 13));
			root.addOrReplaceChild("topbot" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -7.0f, -0.5f, 8, 14, 1), PartPose.offsetAndRotation(-14.0f, 3.5f - i * 7, 0.0f, 1.5707964f, 0.0F, 0.0F));
			root.addOrReplaceChild("frontback" + i, CubeListBuilder.create().texOffs(0, 22).addBox(-6.0f, -3.0f, -0.5f, 12, 6, 1), PartPose.offsetAndRotation(-17.5f + i * 7, 0.0f, 0.0f, 0.0F, 1.5707964f, 0.0F));
		}
		return LayerDefinition.create(mesh, 32, 32);
	}
}
