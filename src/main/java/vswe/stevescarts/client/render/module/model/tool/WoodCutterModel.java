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
 * Woodcutter head: five small tipped saw arms spread across Z. Port of
 * {@code models.workers.tools.ModelWoodCutter} (16x8).
 *
 * <p>The alternating saw-swing animation ({@code ModuleWoodcutter#getCutterAngle}) is dropped. The resting X
 * offset per anchor is baked from the {@code applyEffects} null pose ({@code sin/cos(0)}): even-index arms at 0,
 * odd-index arms at {@code 1.25}.</p>
 */
public class WoodCutterModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("wood_cutter"), "main");

	public WoodCutterModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = -2; i <= 2; ++i) {
			int idx = i + 2;
			float anchorX = (idx % 2 == 0) ? 0.0f : 1.25f;
			PartDefinition anchor = root.addOrReplaceChild("anchor" + idx, CubeListBuilder.create(),
					PartPose.offset(anchorX, 0.0f, 0.0f));
			PartDefinition main = anchor.addOrReplaceChild("main" + idx,
					CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -1.5f, -0.5f, 7, 3, 1),
					PartPose.offset(-13.0f, 0.0f, i * 2));
			main.addOrReplaceChild("tip" + idx,
					CubeListBuilder.create().texOffs(0, 4).addBox(-0.5f, -0.5f, -0.5f, 1, 1, 1),
					PartPose.offset(-4.0f, 0.0f, 0.0f));
		}
		return LayerDefinition.create(mesh, 16, 8);
	}
}
