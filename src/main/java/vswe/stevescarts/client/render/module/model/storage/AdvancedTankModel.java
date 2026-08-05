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

public class AdvancedTankModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("advanced_tank"), "main");

	public AdvancedTankModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 2; ++i) {
			root.addOrReplaceChild("side" + i, CubeListBuilder.create().texOffs(0, 13).addBox(-8.0f, -6.5f, -0.5f, 16, 13, 1), PartPose.offset(0.0f, -4.5f, -5.5f + i * 11));
			root.addOrReplaceChild("topbot" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -6.0f, -0.5f, 16, 12, 1), PartPose.offsetAndRotation(0.0f, 2.5f - i * 14, 0.0f, 1.5707964f, 0.0F, 0.0F));
			root.addOrReplaceChild("frontback" + i, CubeListBuilder.create().texOffs(0, 27).addBox(-5.0f, -6.5f, -0.5f, 10, 13, 1), PartPose.offsetAndRotation(-7.5f + i * 15, -4.5f, 0.0f, 0.0F, 1.5707964f, 0.0F));
		}
		return LayerDefinition.create(mesh, 64, 64);
	}
}
