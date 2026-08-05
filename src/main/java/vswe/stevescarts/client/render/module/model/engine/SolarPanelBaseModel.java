package vswe.stevescarts.client.render.module.model.engine;

import vswe.stevescarts.StevesCarts;
import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.engine.SolarEngineModule;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class SolarPanelBaseModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("solar_panel_base"), "main");

	private final ModelPart moving;
	private final ModelPart top;

	public SolarPanelBaseModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
		this.moving = this.getRoot().getChild("moving");
		this.top = this.getRoot().getChild("top");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -5.0f, -1.0f, 2, 10, 2), PartPose.offset(0.0f, -4.5f, 0.0f));
		root.addOrReplaceChild("moving", CubeListBuilder.create().texOffs(8, 0).addBox(-2.0f, -3.5f, -2.0f, 4, 7, 4), PartPose.offset(0.0f, 0.0f, 0.0f));
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 12).addBox(-6.0f, -1.5f, -2.0f, 12, 3, 4), PartPose.offset(0.0f, -5.0f, 0.0f));
		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		this.moving.y = ((SolarEngineModule) module).getTranslation(tickDelta);
		this.top.y = this.moving.y - 5.0F;
	}
}
