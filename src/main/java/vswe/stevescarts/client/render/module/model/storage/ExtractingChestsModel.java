package vswe.stevescarts.client.render.module.model.storage;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.storage.ExtractingChestsModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class ExtractingChestsModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("extracting_chests"), "main");

	private final ModelPart base;
	private final ModelPart lid;
	private final ModelPart lock;

	public ExtractingChestsModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.base = this.getRoot().getChild("base");
		this.lid = this.getRoot().getChild("lid");
		this.lock = this.getRoot().getChild("lock");
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		ExtractingChestsModule ecm = ((ExtractingChestsModule) module);
		this.lid.xRot = this.lock.xRot = ecm.getRotationOffset(tickDelta) * -1.5707964f;
		this.base.z = ecm.getTranslationOffset(tickDelta);
		this.lid.z = this.lock.z = this.base.z + 16.0F;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 17).addBox(8.0f, 3.0f, 2.0f, 16, 6, 14), PartPose.offset(-16.0f, -5.5f, -14.0f));
		root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(8.0f, -3.0f, -14.0f, 16, 3, 14), PartPose.offset(-16.0f, -1.5f, 2.0f));
		root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 37).addBox(1.0f, 1.5f, 0.5f, 2, 3, 1), PartPose.offset(-2.0f, -4.5f, -13.5f));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
