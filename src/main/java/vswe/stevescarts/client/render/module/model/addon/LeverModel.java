package vswe.stevescarts.client.render.module.model.addon;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.addon.Toggleable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class LeverModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("lever"), "main");

	public LeverModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5f, -1.5f, -0.5f, 5, 3, 1), PartPose.offset(0.0f, 2.0f, 8.5f));
		root.addOrReplaceChild("level", CubeListBuilder.create().texOffs(0, 4).addBox(-0.5f, -12.0f, -0.5f, 1, 11, 1), PartPose.offset(0.0f, 2.0f, 8.5f));
		root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(4, 4).addBox(-1.0f, -13.0f, -1.0f, 2, 2, 2), PartPose.offset(0.0f, 2.0f, 8.5f));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		this.root.zRot = 0.3926991f - ((Toggleable) module).getState() * 3.1415927f / 4.0f;
	}
}
