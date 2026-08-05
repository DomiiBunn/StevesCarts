package vswe.stevescarts.client.render.module.attachment;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import vswe.stevescarts.client.render.module.ModuleRenderer;
import vswe.stevescarts.module.attachment.RailerModule;

public class RailerRenderer extends ModuleRenderer<RailerModule> {
	public RailerRenderer() {
	}

	@Override
	public void render(RailerModule module, float entityYaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int entityLight) {
		ItemStack first = module.getFirst();
		if (first.isEmpty() || !(first.getItem() instanceof BlockItem blockItem)) {
			return;
		}
		BlockState state = blockItem.getBlock().defaultBlockState();
		matrices.pushPose();
		matrices.translate(-0.5, -0.3, -0.5);
		matrices.mulPose(Axis.XP.rotation(3.1415927f));
		matrices.mulPose(Axis.YP.rotation(1.5707964f));
		Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, matrices, vertexConsumers, entityLight, OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}
