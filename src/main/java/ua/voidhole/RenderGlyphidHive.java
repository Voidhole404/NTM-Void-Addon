package ua.voidhole;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.WaveFrontObjectVAO;
import net.minecraft.client.renderer.GlStateManager;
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
        drawModel();
        GlStateManager.popMatrix();
    }

    void drawModel() {
        GlStateManager.color(1, 1, 1);
        bindTexture(TEXTURE);
        MODEL.renderAll();
    }

}
