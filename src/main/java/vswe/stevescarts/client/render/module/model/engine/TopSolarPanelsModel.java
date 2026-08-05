package vswe.stevescarts.client.render.module.model.engine;

import vswe.stevescarts.client.render.module.model.ModuleModel;
import vswe.stevescarts.module.CartModule;
import vswe.stevescarts.module.engine.SolarEngineModule;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * NOTE: geometry is parameterized by {@code count} (2 for SOLAR_ENGINE, 4 for ADVANCED_SOLAR_ENGINE),
 * so this model self-bakes eagerly in its constructor rather than exposing a fixed no-arg
 * {@code LAYER}/{@code createBodyLayer()}. StevesCartsClient must NOT register a layer definition for it.
 */
public class TopSolarPanelsModel extends ModuleModel {
	private final ModelPart[] panels;

	public TopSolarPanelsModel(ResourceLocation texture, int count) {
		super(createBodyLayer(count).bakeRoot(), texture);
		this.panels = new ModelPart[count];
		for (int i = 0; i < count; i++) {
			this.panels[i] = this.getRoot().getChild("panel" + i);
		}
	}

	public static LayerDefinition createBodyLayer(int count) {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < count; i++) {
			float rotation;
			float f;
			switch (i) {
				case 0 -> {
					rotation = 0.0f;
					f = -1.5f;
				}
				case 1 -> {
					rotation = 3.1415927f;
					f = -1.5f;
				}
				case 2 -> {
					rotation = 4.712389f;
					f = -6.0f;
				}
				case 3 -> {
					rotation = 1.5707964f;
					f = -6.0f;
				}
				default -> throw new IllegalArgumentException("Invalid index: " + i);
			}
			root.addOrReplaceChild("panel" + i, CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, 0.0f, -2.0f, 12, 13, 2), PartPose.offsetAndRotation((float) (Math.sin(rotation) * f), -5.0f, (float) (Math.cos(rotation) * f), 0.0f, rotation, 0.0f));
		}
		return LayerDefinition.create(mesh, 32, 16);
	}

	@Override
	public void animateModel(CartModule module, float limbAngle, float limbDistance, float tickDelta) {
		this.root.y = ((SolarEngineModule) module).getTranslation(tickDelta);
		for (ModelPart panel : panels) {
			panel.xRot = -((SolarEngineModule) module).getRotation(tickDelta);
		}
	}
}
