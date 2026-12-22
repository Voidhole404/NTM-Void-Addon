package ua.voidhole;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

final class RenderSolarCore extends TileEntitySpecialRenderer<SolarCore.Emitter> {
    static final int[] FACES = {
            0, 1, 3, 2, 4, 6, 7, 5,
            0, 2, 6, 4, 1, 5, 7, 3,
            0, 4, 5, 1, 2, 3, 7, 6
    };
    private static final int[] OPACITY = {57, 32, 14};

    @Override
    public void render(SolarCore.Emitter tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (destroyStage >= 0) return;
        net.minecraft.block.Block block = tile.getBlockType();
        if (block instanceof SolarCore) drawHalo(x + .5, y + .5, z + .5, alpha, ((SolarCore)block).haloColor);
    }

    static void box(BufferBuilder buf, double x, double y, double z, double X, double Y, double Z, int rgb, int alpha) {
        for (int i = FACES.length-1; i >= 0; i--) {
            int corner = FACES[i];
            buf.pos((corner & 1) == 0 ? x : X, (corner & 2) == 0 ? y : Y, (corner & 4) == 0 ? z : Z)
                    .color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).endVertex();
        }
    }

    static void drawHalo(double x, double y, double z, float alpha) {
        drawHalo(x, y, z, alpha, SolarCore.SUN.haloColor);
    }

    private static void drawHalo(double x, double y, double z, float alpha, int rgb) {
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x, y, z);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableAlpha();
            GlStateManager.disableCull();
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.getBuffer();
            buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i < OPACITY.length; i++) {
                double r = .5 + (i + 1) / 16.0;
                for (int corner : FACES) {
                    buf.pos((corner & 1) == 0 ? -r : r, (corner & 2) == 0 ? -r : r, (corner & 4) == 0 ? -r : r)
                            .color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Math.round(OPACITY[i] * alpha)).endVertex();
                }
            }
            tess.draw();
        } finally {
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            if (!blend) GlStateManager.disableBlend();
            if (cull) GlStateManager.enableCull();
            GlStateManager.depthMask(depthWrite);
            GlStateManager.enableAlpha();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture2D();
            GlStateManager.popMatrix();
        }
    }
}
