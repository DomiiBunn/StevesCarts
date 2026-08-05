package vswe.stevescarts.screen.widget;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import vswe.stevescarts.StevesCarts;

/**
 * Replacement for the Cotton {@code WFluidSlot}. Draws a 36x51 tank frame with a
 * fluid column inside whose height is proportional to {@code amount/capacity},
 * tinted with the fluid's client tint colour. Consumes a NeoForge {@link FluidTank}
 * (exposed by {@code TankModule.getTank()} per SHARED-DESIGN &sect;D).
 */
public class FluidWidget extends Widget {
	public static final ResourceLocation TEXTURE = StevesCarts.id("textures/gui/tank.png");

	// Fluid render region inside the frame (matches the original WFluidSlot: +1,+1 / 34x49).
	private static final int FLUID_X = 1;
	private static final int FLUID_Y = 1;
	private static final int FLUID_W = 34;
	private static final int FLUID_H = 49;

	private final FluidTank tank;

	public FluidWidget(FluidTank tank) {
		this.tank = tank;
		this.width = 36;
		this.height = 51;
	}

	@Override
	public void render(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int px = leftPos + this.x;
		int py = topPos + this.y;

		renderFluid(graphics, px + FLUID_X, py + FLUID_Y);

		// Frame drawn on top of the fluid, matching the original draw order.
		graphics.blit(TEXTURE, px, py, 0.0F, 0.0F, 36, 51, 36, 51);
	}

	private void renderFluid(GuiGraphics graphics, int originX, int originY) {
		FluidStack fluid = this.tank.getFluid();
		int capacity = this.tank.getCapacity();
		if (fluid.isEmpty() || capacity <= 0) {
			return;
		}

		int amount = Math.min(this.tank.getFluidAmount(), capacity);
		int fillHeight = (int) ((long) amount * FLUID_H / capacity);
		if (fillHeight <= 0) {
			return;
		}

		IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(fluid.getFluid());
		TextureAtlasSprite sprite = Minecraft.getInstance()
			.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
			.apply(ext.getStillTexture(fluid));
		int tint = ext.getTintColor(fluid);
		float r = ((tint >> 16) & 0xFF) / 255.0F;
		float g = ((tint >> 8) & 0xFF) / 255.0F;
		float b = (tint & 0xFF) / 255.0F;

		int bottom = originY + FLUID_H;
		int top = bottom - fillHeight;

		graphics.setColor(r, g, b, 1.0F);
		graphics.enableScissor(originX, top, originX + FLUID_W, bottom);
		// Tile the 16x16 still sprite from the bottom up, clipped by the scissor.
		for (int ty = bottom - 16; ty + 16 > top; ty -= 16) {
			for (int tx = originX; tx < originX + FLUID_W; tx += 16) {
				graphics.blit(tx, ty, 0, 16, 16, sprite);
			}
		}
		graphics.disableScissor();
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public List<Component> getTooltip(int mouseX, int mouseY) {
		if (mouseX < this.x || mouseX >= this.x + this.width || mouseY < this.y || mouseY >= this.y + this.height) {
			return List.of();
		}
		FluidStack fluid = this.tank.getFluid();
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable("tooltip.stevescarts.fluid.max").append(this.tank.getCapacity() + " mB"));
		lines.add(Component.translatable("tooltip.stevescarts.fluid.current").append(this.tank.getFluidAmount() + " mB"));
		if (!fluid.isEmpty()) {
			lines.add(Component.translatable("tooltip.stevescarts.fluid.name")
				.append(fluid.getHoverName())
				.withStyle(ChatFormatting.GRAY));
		}
		return lines;
	}
}
