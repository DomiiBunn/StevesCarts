package vswe.stevescarts.client.render.module.model.storage;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.storage.ChestModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class FrontChestModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("front_chest"), "main");

	private final ModelPart lid;
	private final ModelPart lock;

	public FrontChestModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.root.setPos(-3.5f, 0.0f, 0.0f);
		this.root.setRotation(0.0f, 1.5707964f, 0.0f);
		this.lid = this.root.getChild("lid");
		this.lock = this.root.getChild("lock");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 11).addBox(7.0f, 3.0f, 4.0f, 14, 6, 8), PartPose.offset(-14.0f, -5.5f, -18.5f));
		root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(7.0f, -3.0f, -8.0f, 14, 3, 8), PartPose.offset(-14.0f, -1.5f, -6.5f));
		root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).addBox(1.0f, 1.5f, 0.5f, 2, 3, 1), PartPose.offset(2.0f, -4.5f, -16.0f));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		super.animateModel(module, limbAngle, limbDistance, tickDelta);
		this.lid.xRot = this.lock.xRot = ((ChestModule) module).getOpenProgress(tickDelta) * 1.5707964f;
	}
}
