package vswe.stevescarts.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import vswe.stevescarts.client.StevesCartsClient;

/**
 * Built-in item renderer for the cart item: draws the cart's modules via the shared
 * {@link vswe.stevescarts.client.render.module.ModuleRenderDispatcher}.
 *
 * <p>Port: Fabric's {@code BuiltinItemRendererRegistry} lambda has no NeoForge equivalent, so this becomes a
 * {@link BlockEntityWithoutLevelRenderer} (BEWLR) registered through {@code RegisterClientExtensionsEvent}
 * ({@code IClientItemExtensions#getCustomRenderer}).</p>
 */
public class CartItemRenderer extends BlockEntityWithoutLevelRenderer {

	public CartItemRenderer() {
		super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		StevesCartsClient.getModuleRenderDispatcher().renderItem(stack, matrices, vertexConsumers, light);
	}
}
