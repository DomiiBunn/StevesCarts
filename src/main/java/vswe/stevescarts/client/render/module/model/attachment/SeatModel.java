package vswe.stevescarts.client.render.module.model.attachment;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class SeatModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("seat"), "main");

	public SeatModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("sit", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -2.0f, -2.0f, 8, 4, 4), PartPose.offset(0.0f, 1.0f, 0.0f));
		root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 8).addBox(-4.0f, -2.0f, -1.0f, 8, 12, 2), PartPose.offset(0.0f, -7.0f, 3.0f));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		super.animateModel(module, limbAngle, limbDistance, tickDelta);
		Entity entity = module.getEntity();
		this.root.yRot = 3.1415926F;
		if (entity == null) {
			this.root.yRot /= 2.0f;
			return;
		}
		Entity firstPassenger = module.getEntity().getFirstPassenger();
		if (firstPassenger != null) {
			this.root.yRot += (float) Math.toRadians(firstPassenger.getViewYRot(tickDelta));
		} else {
			this.root.yRot /= 2.0f;
		}
	}
}
