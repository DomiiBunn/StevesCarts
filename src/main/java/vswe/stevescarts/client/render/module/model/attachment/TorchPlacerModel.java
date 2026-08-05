package vswe.stevescarts.client.render.module.model.attachment;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.attachment.TorchPlacerModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class TorchPlacerModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("torch_placer"), "main");

	private final ModelPart torch0;
	private final ModelPart torch1;
	private final ModelPart torch2;

	public TorchPlacerModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.torch0 = this.getRoot().getChild("torch0");
		this.torch1 = this.getRoot().getChild("torch1");
		this.torch2 = this.getRoot().getChild("torch2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -2.0f, -1.0f, 14, 4, 2), PartPose.offset(0.0f, -2.0f, -9.0f));
		for (int i = -1; i <= 1; ++i) {
			root.addOrReplaceChild("holder" + (i + 1), CubeListBuilder.create().texOffs(0, 6).addBox(-1.0f, -1.0f, -0.5f, 2, 2, 1), PartPose.offset(i * 4, -2.0f, -10.5f));
			root.addOrReplaceChild("torch" + (i + 1), CubeListBuilder.create().texOffs(0, 9).addBox(-1.0f, -5.0f, -1.0f, 2, 10, 2), PartPose.offset(i * 4, -2.0f, -12.0f));
		}
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		if (module.getEntity() == null) {
			this.torch0.visible = true;
			this.torch1.visible = true;
			this.torch2.visible = true;
		}
		TorchPlacerModule t = ((TorchPlacerModule) module);
		this.torch0.visible = t.hasTorch(0);
		this.torch1.visible = t.hasTorch(1);
		this.torch2.visible = t.hasTorch(2);
	}
}
