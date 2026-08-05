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

public class SideChestsModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("side_chests"), "main");

	private final ModelPart lid;
	private final ModelPart lock;

	public SideChestsModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.lid = this.getRoot().getChild("lid");
		this.lock = this.getRoot().getChild("lock");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 7).addBox(8.0f, 3.0f, 2.0f, 16, 6, 4), PartPose.offset(-16.0f, -5.5f, -14.0f));
		root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(8.0f, -3.0f, -4.0f, 16, 3, 4), PartPose.offset(-16.0f, -1.5f, -8.0f));
		root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 17).addBox(-15.0f, -1.5f, -7.5f, 2, 3, 1), PartPose.offset(14.0f, -1.5f, -5.5f));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		super.animateModel(module, limbAngle, limbDistance, tickDelta);
		this.lid.xRot = this.lock.xRot = ((ChestModule) module).getOpenProgress(tickDelta) * 1.5707964f;
	}
}
