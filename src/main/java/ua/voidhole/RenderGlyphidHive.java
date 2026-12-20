package ua.voidhole;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.WaveFrontObjectVAO;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderGlyphidHive extends TileEntitySpecialRenderer<TileEntityMachineGlyphidHive> {
    private static final WaveFrontObjectVAO MODEL = new HFRWavefrontObject(
            new ResourceLocation("ntmvoid", "models/hive.obj")).asVBO();
    private static final ResourceLocation TEXTURE = new ResourceLocation("ntmvoid", "textures/models/hive.png");

    @Override
    public void render(TileEntityMachineGlyphidHive hive, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y, z + 0.5);
        GlStateManager.rotate(hive.front().getRotationDegrees(), 0, 1, 0);
        double phase = (hive.getWorld().getTotalWorldTime() % 24 + partialTicks) * Math.PI / 12;
        if (net.minecraftforge.client.MinecraftForgeClient.getRenderPass() == 1) {
            if (destroyStage < 0) drawTank(hive.water.getFill());
        } else drawModel(hive.pumpsActive() ? (1 - Math.cos(phase)) * 3.5 / 16 : 0);
        GlStateManager.popMatrix();
    }

    void drawModel() {
        drawModel(0);
        drawTank(0);
    }

    private void drawTank(int water) {
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean depth = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean alpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();
        GlStateManager.disableAlpha();
        GlStateManager.enableCull();
        try {
            if (water > 0) {
                double level = Math.min(1, (double)water / TileEntityMachineGlyphidHive.WATER_CAPACITY);
                double top = (20.04 + 23.92 * level) / 16;
                GlStateManager.disableTexture2D();
                Tessellator tess = Tessellator.getInstance();
                BufferBuilder buf = tess.getBuffer();
                buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
                RenderSolarCore.box(buf, 23.65/16, 20.04/16, -28.85/16, 37.35/16, top, -15.15/16, 0x168fbf, 205);
                RenderSolarCore.box(buf, 23.64/16, Math.max(20.04/16, top-.024), -28.86/16, 37.36/16, top+.001, -15.14/16, 0x60d9f4, 155);
                tess.draw();
                GlStateManager.enableTexture2D();
            }
            GlStateManager.color(1, 1, 1, 1);
            bindTexture(TEXTURE);
            MODEL.renderPart("Glass");
        } finally {
            GlStateManager.enableTexture2D();
            if (lighting) GlStateManager.enableLighting();
            if (alpha) GlStateManager.enableAlpha();
            if (!blend) GlStateManager.disableBlend();
            if (!cull) GlStateManager.disableCull();
            GlStateManager.depthMask(depth);
        }
    }

    private void drawModel(double travel) {
        GlStateManager.color(1, 1, 1);
        bindTexture(TEXTURE);
        MODEL.renderPart("Model");
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, travel, 0);
        MODEL.renderPart("Piston1");
        GlStateManager.translate(0, -2 * travel, 0);
        MODEL.renderPart("Piston2");
        GlStateManager.popMatrix();
    }

}
