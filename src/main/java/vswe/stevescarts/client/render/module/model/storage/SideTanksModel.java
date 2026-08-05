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

public class SideTanksModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("side_tanks"), "main");

	public SideTanksModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 2; ++i) {
			for (int j = 0; j < 2; ++j) {
				root.addOrReplaceChild("side" + i + j, CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -3.0f, -0.5f, 12, 6, 1), PartPose.offset(-2.0f, -0.5f, -10.5f + i * 22 - 3.0f + j * 5));
				root.addOrReplaceChild("topbot" + i + j, CubeListBuilder.create().texOffs(0, 7).addBox(-6.0f, -2.0f, -0.5f, 12, 4, 1), PartPose.offsetAndRotation(-2.0f, -3.0f + j * 5, -11.0f + i * 22, 1.5707964f, 0.0F, 0.0F));
			}
			root.addOrReplaceChild("front" + i, CubeListBuilder.create().texOffs(26, 0).addBox(-2.0f, -2.0f, -0.5f, 4, 4, 1), PartPose.offsetAndRotation(-7.5f, -0.5f, -11.0f + i * 22, 0.0F, 1.5707964f, 0.0F));
			root.addOrReplaceChild("back" + i, CubeListBuilder.create().texOffs(36, 0).addBox(-2.0f, -2.0f, -0.5f, 4, 4, 1), PartPose.offsetAndRotation(4.5f, -0.5f, -11.0f + i * 22, 0.0F, 1.5707964f, 0.0F));
			root.addOrReplaceChild("tube1" + i, CubeListBuilder.create().texOffs(26, 5).addBox(-1.0f, -1.0f, -1.0f, 2, 2, 2), PartPose.offset(5.5f, -0.5f, -11.0f + i * 22));
			root.addOrReplaceChild("tube2" + i, CubeListBuilder.create().texOffs(26, 5).addBox(-2.0f, -1.0f, -1.0f, 4, 2, 2), PartPose.offsetAndRotation(7.5f, -0.5f, -10.0f + i * 20, 0.0F, 1.5707964f, 0.0F));
			root.addOrReplaceChild("connection" + i, CubeListBuilder.create().texOffs(36, 0).addBox(-2.0f, -2.0f, -0.5f, 4, 4, 1), PartPose.offset(7.5f, -0.5f, -8.5f + i * 17));
		}
		return LayerDefinition.create(mesh, 64, 16);
	}
}
