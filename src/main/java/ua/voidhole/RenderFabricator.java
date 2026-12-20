package ua.voidhole;

import com.hbm.render.loader.HFRWavefrontObject;
import net.minecraft.util.math.Vec3d;
import com.hbm.render.loader.WaveFrontObjectVAO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

public final class RenderFabricator extends TileEntitySpecialRenderer<TileSolarFabricator> {
    private final WaveFrontObjectVAO model = new HFRWavefrontObject(VoidAddon.id("models/solar_fabricator.obj")).asVBO();
    private final ResourceLocation texture = VoidAddon.id("textures/models/solar_fabricator.png");

    private final WaveFrontObjectVAO emitters = new HFRWavefrontObject(VoidAddon.id("models/solar_emitters.obj")).asVBO();
    private final ResourceLocation idle = VoidAddon.id("textures/models/solar_idle.png");
    private final ResourceLocation synthesis = VoidAddon.id("textures/models/solar_synthesis.png");
    private final ResourceLocation compression = VoidAddon.id("textures/models/solar_compression.png");

    void drawFrame() {
        drawFrame(null);
    }

    private void drawFrame(TileSolarFabricator tile) {
        GlStateManager.color(1, 1, 1);
        bindTexture(texture);
        model.renderAll();
        if (tile == null || !tile.running || tile.ready) {
            bindTexture(idle);
            emitters.renderAll();
            return;
        }
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        try {
            bindTexture(tile.compressing() ? compression : synthesis);
            GlStateManager.disableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            emitters.renderAll();
        } finally {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
            if (lighting) GlStateManager.enableLighting();
        }
    }

    private static void panel(BufferBuilder buffer, float x, float y, float z, float width, float height, int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        buffer.pos(x, y, z).color(r, g, b, 255).endVertex();
        buffer.pos(x + width, y, z).color(r, g, b, 255).endVertex();
        buffer.pos(x + width, y + height, z).color(r, g, b, 255).endVertex();
        buffer.pos(x, y + height, z).color(r, g, b, 255).endVertex();
    }

    private static void bar(BufferBuilder buffer, float y, long value, int max, int color) {
        float width = 13F * Math.min(max, Math.max(0L, value)) / max;
        if (width > 0) panel(buffer, -10.5F, y, 55.81F, width, 1, color);
        if (width < 13) panel(buffer, -10.5F + width, y, 55.81F, 13 - width, 1, 0x394243);
    }

    private void drawProgress(TileSolarFabricator tile) {
        if (!tile.ready && tile.progress == 0 && tile.getPower() == 0) return;
        int ticks = tile.ready ? TileSolarFabricator.TICKS : tile.progress;

        int color = tile.sparking() ? 0xff162c : tile.ready ? 0x98ff91 : tile.running ? 0xffcf51 : 0xe79049;
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        GlStateManager.pushMatrix();
        try {
            GlStateManager.scale(.0625, .0625, .0625);
            GlStateManager.disableLighting();
            GlStateManager.disableTexture2D();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buffer = tess.getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            bar(buffer, 25.1F, ticks, TileSolarFabricator.TICKS, 0xffbc4a);
            bar(buffer, 23.4F, tile.getPower(), TileSolarFabricator.ENERGY, 0x53caff);
            bar(buffer, 21.7F, tile.instability, TileSolarFabricator.FAILURE, tile.sparking() ? 0xff162c : 0xed2436);
            bar(buffer, 20F, tile.ready ? TileSolarFabricator.COMPRESSION : tile.compression,
                    TileSolarFabricator.COMPRESSION, 0x8adbb8);
            float x = tile.ready ? 11.25F : tile.running ? 8.75F : 6.25F;
            RenderSolarCore.box(buffer, x-.012, 24.988, 54.8, x+1.512, 27.012, 55.16, color, 255);
            if (tile.getWorld().getTotalWorldTime() % 20 < 10) {
                for (int i = 0; i < 3; i++) {
                    if (tile.instability * 4 > (i + 1) * TileSolarFabricator.FAILURE)
                        RenderSolarCore.box(buffer, 6.238+i*2.5, 18.988, 54.8, 7.762+i*2.5, 23.012, 55.16, 0xff162c, 255);
                }
            }
            tess.draw();
        } finally {
            GlStateManager.enableTexture2D();
            GlStateManager.enableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
            GlStateManager.color(1, 1, 1, 1);
            GlStateManager.popMatrix();
        }
    }

    private static void tube(BufferBuilder buf, Vec3d[] path, double radius, int rgb, int alpha) {
        Vec3d along = path[path.length-1].subtract(path[0]).normalize();
        Vec3d u = along.crossProduct(new Vec3d(0, 1, 0)).normalize();
        Vec3d v = along.crossProduct(u);
        Vec3d[] ring = new Vec3d[8];
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            ring[i] = u.scale(radius * Math.cos(a)).add(v.scale(radius * Math.sin(a)));
        }
        for (int j = 1; j < path.length; j++) {
            for (int i = 0; i < ring.length; i++) {
                Vec3d p = ring[i], q = ring[(i+1)%8];
                vertex(buf, path[j-1], p, rgb, alpha);
                vertex(buf, path[j-1], q, rgb, alpha);
                vertex(buf, path[j], q, rgb, alpha);
                vertex(buf, path[j], p, rgb, alpha);
            }
        }
    }

    private static void vertex(BufferBuilder buf, Vec3d c, Vec3d d, int col, int alpha) {
        buf.pos(c.x+d.x, c.y+d.y, c.z+d.z).color(col>>16&255, col>>8&255, col&255, alpha).endVertex();
    }

    private void drawArcs(TileSolarFabricator tile, double x, double y, double z) {
        long tick = tile.getWorld().getTotalWorldTime();
        java.util.Random random = new java.util.Random(tile.getPos().toLong() ^ (tick / 2 * 7919));
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depth = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean alpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.enableCull();
        GlStateManager.depthMask(false);
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        float lu = OpenGlHelper.lastBrightnessX, lv = OpenGlHelper.lastBrightnessY;
        try {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
            Tessellator tess = Tessellator.getInstance();
            BufferBuilder buf = tess.getBuffer();
            buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            for (int i = 0; i < 4; i++) {
                double sx = (i & 1) == 0 ? -2.33 : 2.33;
                double sz = (i & 2) == 0 ? -2.33 : 2.33;
                int winding = 7 + (int)((tick / 5 + i * 7) % 19);
                double sy = (23.5 + winding * 300.0 / 99.0) / 16.0;
                Vec3d start = new Vec3d(sx, sy, sz);
                Vec3d end = new Vec3d(x, y, z);
                Vec3d delta = end.subtract(start);
                Vec3d u = delta.crossProduct(new Vec3d(0, 1, 0)).normalize();
                Vec3d v = delta.normalize().crossProduct(u);
                Vec3d[] path = new Vec3d[14];
                path[0] = start;
                path[path.length-1] = end;
                for (int j = 1; j < path.length-1; j++) {
                    double t = (double) j / (path.length-1);
                    double spread = .09 + .16 * Math.sin(Math.PI*t);
                    path[j] = start.add(delta.scale(t)).add(u.scale((random.nextDouble()*2-1)*spread))
                            .add(v.scale((random.nextDouble()*2-1)*spread));
                }
                tube(buf, path, .132, 0x176cff, 76);
                tube(buf, path, .084, 0x36caff, 170);
                tube(buf, path, .045, 0xf1ffff, 255);
            }
            tess.draw();
        } finally {
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lu, lv);
            GlStateManager.depthMask(depth);
            GlStateManager.enableTexture2D();
            if (lighting) GlStateManager.enableLighting();
            if (alpha) GlStateManager.enableAlpha();
            if (!blend) GlStateManager.disableBlend();
            if (!cull) GlStateManager.disableCull();
        }
    }

    @Override public void render(TileSolarFabricator tile, double x, double y, double z, float partial, int stage, float alpha) {
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x + .5, y, z + .5);
            GlStateManager.rotate(tile.front().getRotationDegrees() + 180, 0, 1, 0);
            boolean haloPass = net.minecraftforge.client.MinecraftForgeClient.getRenderPass() == 1;
            if (haloPass && stage >= 0) return;
            if (!haloPass) drawFrame(tile);
            GlStateManager.translate(0, 1, 0);
            if (!haloPass) drawProgress(tile);
            if (!tile.ready && tile.progress == 0) return;
            float scale = tile.sunSize();
            double phase = (tile.getWorld().getTotalWorldTime() % 80 + partial) * Math.PI / 40;
            double shake = tile.shakeAmplitude();
            double dx = shake * (.65 * Math.sin(phase * 23) + .35 * Math.sin(phase * 37));
            double dy = shake * (.6 * Math.sin(phase * 31) + .4 * Math.sin(phase * 17));
            double dz = shake * (.7 * Math.cos(phase * 29) + .3 * Math.cos(phase * 41));
            double sunY = 4.5 - .1875 * Math.cos(phase) + dy;
            if (haloPass && tile.running && !tile.ready) drawArcs(tile, dx, sunY, dz);
            GlStateManager.translate(dx, sunY, dz);
            GlStateManager.scale(scale, scale, scale);
            if (haloPass) {
                RenderSolarCore.drawHalo(0, 0, 0, alpha);
                return;
            }
            bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
            GlStateManager.disableLighting();
            try {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
                net.minecraft.client.renderer.texture.TextureAtlasSprite tex = Minecraft.getMinecraft()
                        .getTextureMapBlocks().getAtlasSprite("ntmvoid:blocks/solar_core");
                Tessellator tess = Tessellator.getInstance();
                BufferBuilder buf = tess.getBuffer();
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                GlStateManager.color(1, 1, 1, 1);
                for (int i=0; i<24; i++) {
                    int c = RenderSolarCore.FACES[23-i];
                    buf.pos((c&1)==0 ? -.5 : .5, (c&2)==0 ? -.5 : .5, (c&4)==0 ? -.5 : .5)
                            .tex((i&2)==0 ? tex.getMinU() : tex.getMaxU(), ((i+1)&2)==0 ? tex.getMinV() : tex.getMaxV()).endVertex();
                }
                tess.draw();
            } finally {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                GlStateManager.enableLighting();
                GlStateManager.color(1, 1, 1);
            }
        } finally {
            GlStateManager.popMatrix();
        }
    }
}
