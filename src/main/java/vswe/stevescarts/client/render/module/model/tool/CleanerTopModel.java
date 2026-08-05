package vswe.stevescarts.client.render.module.model.tool;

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

/**
 * Top plate the liquid cleaner mounts on. Port of {@code models.ModelHullTop} geometry (single flat plate),
 * using the dedicated {@code cleanermodeltop.png} texture (64x16). Colour tint dropped (useColors=false).
 */
public class CleanerTopModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("cleaner_top"), "main");

	public CleanerTopModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -6.0f, -1.0f, 16, 12, 2),
				PartPose.offsetAndRotation(0.0f, -4.0f, 0.0f, -1.5707964f, 0.0f, 0.0f));
		return LayerDefinition.create(mesh, 64, 16);
	}
}
