package vswe.stevescarts.client.render.module.model.engine;

import com.mojang.blaze3d.vertex.PoseStack;

import vswe.stevescarts.StevesCarts;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

public class CoalEngineInsideModel extends AbstractCoalEngineModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("coal_engine_inside"), "main");

	public static final ResourceLocation[] FIRE_TEXTURES = Util.make(new ResourceLocation[4], textures -> {
		for (int i = 0; i < textures.length; i++) {
			textures[i] = StevesCarts.id("textures/modules/engine/engine_fire" + (i + 1) + ".png");
		}
	});
	private final ResourceLocation[] textures;
	private final ResourceLocation otherTexture;

	public CoalEngineInsideModel(ResourceLocation[] textures, ResourceLocation otherTexture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), otherTexture);
		this.textures = textures;
		this.otherTexture = otherTexture;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -2.0f, 0.0f, 7, 4, 0), PartPose.offset(0.0f, -0.5f, 0.3f));
		return LayerDefinition.create(mesh, 8, 4);
	}

	public final void render(int stage, PoseStack pose, MultiBufferSource buffer, int light, int overlay, int color) {
		if (stage < 0) {
			super.renderToBuffer(pose, buffer.getBuffer(this.renderType(this.otherTexture)), light, overlay, color);
		} else {
			super.renderToBuffer(pose, buffer.getBuffer(this.renderType(this.textures[stage])), light, overlay, color);
		}
	}
}
