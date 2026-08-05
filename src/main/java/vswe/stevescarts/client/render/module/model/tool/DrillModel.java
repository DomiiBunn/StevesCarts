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
 * Drill head: a stack of six nested square rings tapering to a point, mounted on a {@code drillAnchor}
 * rotated {@code -90deg} about Y. Port of {@code models.workers.tools.ModelDrill} (32x32).
 *
 * <p>The drill spin animation ({@code ModuleDrill#getDrillRotation}) is dropped; the head renders static (MVP).</p>
 */
public class DrillModel extends ModuleModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(StevesCarts.id("drill"), "main");

	public DrillModel(ResourceLocation texture) {
		super(Minecraft.getInstance().getEntityModels().bakeLayer(LAYER), texture);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition drillAnchor = root.addOrReplaceChild("drillAnchor", CubeListBuilder.create(),
				PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.0f, 4.712389f, 0.0f));
		int srcY = 0;
		for (int i = 0; i < 6; ++i) {
			drillAnchor.addOrReplaceChild("drill" + i,
					CubeListBuilder.create().texOffs(0, srcY).addBox(-3.0f + i * 0.5f, -3.0f + i * 0.5f, i, 6 - i, 6 - i, 1),
					PartPose.offset(0.0f, 0.0f, 11.0f));
			srcY += 7 - i;
		}
		return LayerDefinition.create(mesh, 32, 32);
	}
}
