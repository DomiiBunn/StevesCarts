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
 * Liquid cleaner body: a central box with side/end/external tubes. Port of {@code models.ModelCleaner}
 * (as used by {@code ModelLiquidDrainer}), 32x32.
 */
public class LiquidCleanerModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("liquid_cleaner"), "main");

	public LiquidCleanerModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("box", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -3.0f, -4.0f, 8, 6, 8),
				PartPose.offset(4.0f, 0.0f, 0.0f));
		for (int i = 0; i < 2; ++i) {
			root.addOrReplaceChild("sidetube" + i, CubeListBuilder.create().texOffs(0, 14).addBox(-2.0f, -2.0f, -1.0f, 4, 4, 2),
					PartPose.offset(4.0f, 0.0f, -5.0f * (i * 2 - 1)));
		}
		root.addOrReplaceChild("tube", CubeListBuilder.create().texOffs(0, 14).addBox(-2.0f, -2.0f, -1.0f, 4, 4, 2),
				PartPose.offsetAndRotation(-1.0f, 0.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
		for (int j = 0; j < 2; ++j) {
			root.addOrReplaceChild("endtube" + j, CubeListBuilder.create().texOffs(0, 14).addBox(-2.0f, -2.0f, -1.0f, 4, 4, 2),
					PartPose.offsetAndRotation(-7.0f, 0.0f, -3.0f * (j * 2 - 1), 0.0f, 1.5707964f, 0.0f));
		}
		root.addOrReplaceChild("connectiontube", CubeListBuilder.create().texOffs(0, 20).addBox(-5.0f, -5.0f, -1.0f, 10, 4, 4),
				PartPose.offsetAndRotation(-5.0f, 3.0f, 0.0f, 0.0f, 1.5707964f, 0.0f));
		for (int k = 0; k < 2; ++k) {
			root.addOrReplaceChild("externaltube" + k, CubeListBuilder.create().texOffs(0, 14).addBox(-2.0f, -2.0f, -1.0f, 4, 4, 2),
					PartPose.offsetAndRotation(-10.95f, 0.0f, -3.05f * (k * 2 - 1), 0.0f, 1.5707964f, 0.0f));
		}
		return LayerDefinition.create(mesh, 32, 32);
	}
}
