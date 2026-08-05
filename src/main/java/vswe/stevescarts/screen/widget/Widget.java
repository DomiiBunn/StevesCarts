package vswe.stevescarts.screen.widget;

import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.joml.Matrix4f;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;

/**
 * Base of the vanilla mini-framework that replaces Cotton's {@code WWidget}. A widget carries
 * menu-relative bounds (its origin offset is baked in by {@code ModulePanel} once the flow layout is
 * fixed), draws itself from {@code (leftPos + x, topPos + y)}, and answers hit-tests / tooltips.
 *
 * <p>Widgets are constructed on both dists (mirroring Cotton) but only {@link #render} / {@link #mouseClicked}
 * / {@link #getTooltip} are ever invoked, and those exclusively client-side.</p>
 */
public abstract class Widget {

	protected int x;
	protected int y;
	protected int width;
	protected int height;

	public void setBounds(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.width = w;
		this.height = h;
	}

	/** Public so {@code ModulePanel.commit} (in the {@code screen} package) can bake in the panel origin. */
	public void offset(int dx, int dy) {
		this.x += dx;
		this.y += dy;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	/** Draws the widget. {@code leftPos/topPos} are the screen origin; the widget adds its own {@code x/y}. */
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
	}

	/** {@code mx/my} are raw screen coordinates. Returns {@code true} when the click was consumed. */
	public boolean mouseClicked(double mx, double my, int button, int leftPos, int topPos) {
		return false;
	}

	/** {@code mx/my} are widget-local coordinates (the screen offsets them and gates on hover). */
	public List<Component> getTooltip(int mx, int my) {
		return List.of();
	}

	// ------------------------------------------------------------------ hover helper

	protected boolean isHovered(int mouseX, int mouseY, int leftPos, int topPos) {
		int lx = leftPos + x;
		int ly = topPos + y;
		return mouseX >= lx && mouseY >= ly && mouseX < lx + width && mouseY < ly + height;
	}

	protected boolean withinBounds(double mx, double my, int leftPos, int topPos) {
		int lx = leftPos + x;
		int ly = topPos + y;
		return mx >= lx && my >= ly && mx < lx + width && my < ly + height;
	}

	// ------------------------------------------------------------------ texture region

	/**
	 * A normalized ({@code [0,1]}) UV sub-region of a texture, matching Cotton's {@code Texture(u1,v1,u2,v2)}.
	 * UVs are stored verbatim so inverted/partial regions survive the port.
	 */
	public record TexRegion(ResourceLocation tex, float u1, float v1, float u2, float v2) {
		public TexRegion withUv(float u1, float v1, float u2, float v2) {
			return new TexRegion(tex, u1, v1, u2, v2);
		}
	}

	// ------------------------------------------------------------------ blit primitive (exact float UVs)

	/**
	 * Blits {@code region} into the {@code w x h} rectangle at {@code (x,y)} with white tint. Uses direct
	 * float UVs (via the tessellator) so fractional / inverted UV regions are preserved exactly — the 9-arg
	 * {@code GuiGraphics.blit} cannot express the inverted V ranges some widgets exploit.
	 */
	public static void blit(GuiGraphics g, TexRegion region, int x, int y, int w, int h) {
		blit(g, region.tex(), x, y, w, h, region.u1(), region.v1(), region.u2(), region.v2(), 0xFFFFFFFF);
	}

	public static void blit(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h,
			float u1, float v1, float u2, float v2, int tint) {
		Matrix4f mat = g.pose().last().pose();

		int ai = (tint >>> 24) & 0xFF;
		float a = (ai == 0 ? 255 : ai) / 255f;
		float r = ((tint >> 16) & 0xFF) / 255f;
		float gr = ((tint >> 8) & 0xFF) / 255f;
		float b = (tint & 0xFF) / 255f;

		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, tex);
		RenderSystem.setShaderColor(r, gr, b, a);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		float x1 = x;
		float x2 = x + w;
		float y1 = y;
		float y2 = y + h;

		BufferBuilder bb = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		bb.addVertex(mat, x1, y2, 0f).setUv(u1, v2);
		bb.addVertex(mat, x2, y2, 0f).setUv(u2, v2);
		bb.addVertex(mat, x2, y1, 0f).setUv(u2, v1);
		bb.addVertex(mat, x1, y1, 0f).setUv(u1, v1);
		MeshData mesh = bb.buildOrThrow();
		BufferUploader.drawWithShader(mesh);

		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend();
	}
}
