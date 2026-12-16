package ua.voidhole;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import static org.lwjgl.opengl.GL11.*;

/** Camera-space mesh. Local -Z points from the black filter to the ember. */
final class MouthCigarette {
    private static final int SIDES = 7;
    private static final double SCALE = .92;
    private static final double RADIUS = .056;
    private static final double LENGTH = 1.60;

    static void render(Minecraft mc, float partial) {
        double aspect = (double) mc.displayWidth / Math.max(1, mc.displayHeight);
        double time = (mc.player.ticksExisted + (double) partial) / 20;
        double yaw = Math.toRadians(25 + .45 * Math.sin(time * 1.7));
        double x = .16 * aspect * .70;
        double y = -.72 + .006 * Math.sin(time * 2.3);
        double filterZ = -.92; // Keep the near cap below the frame throughout the sway.
        double heat = .83 + .10 * Math.sin(time * 3) + .06 * Math.sin(time * 11);

        // Use the same eye-level block and sky light as ItemRenderer.setLightmap.
        EntityPlayer player = mc.player;
        int light = mc.world.getCombinedLight(new BlockPos(player.posX,
                player.posY + player.getEyeHeight(), player.posZ), 0);
        float oldX = OpenGlHelper.lastBrightnessX, oldY = OpenGlHelper.lastBrightnessY;
        mc.entityRenderer.enableLightmap();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 65535, light >>> 16);

        // Isolate fixed-function state from Minecraft's cached GlStateManager state.
        glPushAttrib(GL_ENABLE_BIT | GL_CURRENT_BIT | GL_COLOR_BUFFER_BIT |
                GL_POLYGON_BIT | GL_LIGHTING_BIT | GL_TRANSFORM_BIT | GL_TEXTURE_BIT);
        glMatrixMode(GL_PROJECTION);
        glPushMatrix();
        glLoadIdentity();
        glFrustum(-.07 * aspect, .07 * aspect, -.07, .07, .1, 5);
        glMatrixMode(GL_MODELVIEW);
        glPushMatrix();
        try {
            glLoadIdentity();
            if (mc.gameSettings.viewBobbing) applyBobbing(player, partial);
            glTranslated(x, y, filterZ);
            glScaled(SCALE, SCALE, SCALE);
            glDisable(GL_TEXTURE_2D);
            glDisable(GL_LIGHTING);
            glDisable(GL_FOG);
            glDisable(GL_ALPHA_TEST);
            glDisable(GL_DEPTH_TEST);
            glDisable(GL_BLEND);
            glShadeModel(GL_SMOOTH);
            glEnable(GL_CULL_FACE);
            glFrontFace(GL_CCW);
            glCullFace(GL_BACK);
            glPushMatrix();
            try {
                glRotated(-Math.toDegrees(yaw), 0, 1, 0);
                barrel(heat);
            } finally { glPopMatrix(); }

            // Only the ember and its halo emit light.
            setLightmapEnabled(false);
            glDisable(GL_CULL_FACE);
            glEnable(GL_BLEND);
            glTranslated(LENGTH * Math.sin(yaw), 0, -LENGTH * Math.cos(yaw));
            glBlendFunc(GL_SRC_ALPHA, GL_ONE);
            glow(heat);
            glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
            setLightmapEnabled(true);
            smoke(time);
        } finally {
            glPopMatrix();
            glMatrixMode(GL_PROJECTION);
            glPopMatrix();
            glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, oldX, oldY);
            mc.entityRenderer.disableLightmap();
        }
    }

    private static void setLightmapEnabled(boolean enabled) {
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        if (enabled) glEnable(GL_TEXTURE_2D);
        else glDisable(GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    // Same phase and transforms as EntityRenderer.applyBobbing in 1.12.2.
    private static void applyBobbing(EntityPlayer player, float partial) {
        float step = player.distanceWalkedModified - player.prevDistanceWalkedModified;
        float phase = -(player.distanceWalkedModified + step * partial) * (float) Math.PI;
        float sway = player.prevCameraYaw + (player.cameraYaw - player.prevCameraYaw) * partial;
        float pitch = player.prevCameraPitch + (player.cameraPitch - player.prevCameraPitch) * partial;
        float lateral = MathHelper.sin(phase) * sway;
        glTranslatef(lateral * .5F, -Math.abs(MathHelper.cos(phase) * sway), 0);
        glRotatef(lateral * 3, 0, 0, 1);
        glRotatef(Math.abs(MathHelper.cos(phase - .2F) * sway) * 5 + pitch, 1, 0, 0);
    }

    private static void barrel(double heat) {
        glBegin(GL_QUADS);
        for (int i = 0; i < SIDES; i++) {
            double a = 2 * Math.PI * i / SIDES, b = 2 * Math.PI * (i + 1) / SIDES;
            double shade = .76 + .22 * Math.sin((a + b) / 2);
            band(a, b, 0, .37, 0x24252a, shade);
            band(a, b, .37, .39, 0x101115, shade);
            band(a, b, .39, 1.46, 0xeee9d9, shade);
            band(a, b, 1.46, 1.49, 0x8b6346, shade);
            band(a, b, 1.57, LENGTH, i % 3 == 0 ? 0xa05d39 : 0x635652, shade);
        }
        glEnd();
        setLightmapEnabled(false);
        glBegin(GL_QUADS);
        for (int i = 0; i < SIDES; i++) {
            double a = 2 * Math.PI * i / SIDES, b = 2 * Math.PI * (i + 1) / SIDES;
            band(a, b, 1.49, 1.57, 0xff8624, heat + .07 * Math.cos(i * 4));
        }
        glEnd();
        setLightmapEnabled(true);
        // Near cap below the viewport. The far cap faces away.
        glColor3f(.055f, .055f, .06f);
        glBegin(GL_TRIANGLE_FAN);
        glVertex3d(0, 0, 0);
        for (int i = 0; i <= SIDES; i++) rim(2 * Math.PI * i / SIDES, 0);
        glEnd();
    }

    private static void band(double a, double b, double start, double end, int rgb, double shade) {
        glColor3d((rgb >> 16) * shade / 255, ((rgb >> 8) & 255) * shade / 255, (rgb & 255) * shade / 255);
        rim(a, start);
        rim(a, end);
        rim(b, end);
        rim(b, start);
    }

    private static void rim(double angle, double distance) {
        glVertex3d(RADIUS * Math.cos(angle), RADIUS * Math.sin(angle), -distance);
    }

    private static void glow(double heat) {
        glBegin(GL_TRIANGLE_FAN);
        glColor4d(1, .42, .08, .45 * heat);
        glVertex3d(-.015, 0, 0);
        glColor4d(1, .22, .02, 0);
        for (int i = 0; i <= 24; i++) {
            double angle = Math.PI * i / 12;
            glVertex3d(-.015 + .14 * Math.cos(angle), .14 * Math.sin(angle), 0);
        }
        glEnd();
    }

    // Two strips share a translucent centerline and fade to clear edges.
    private static void smoke(double time) {
        for (int side = -1; side <= 1; side += 2) {
            glBegin(GL_TRIANGLE_STRIP);
            for (int i = 0; i <= 40; i++) {
                double t = i / 40.0;
                double phase = time * 2.8 - 8 * t;
                double drift = t * (.08 * Math.sin(phase) + .036 * Math.sin(phase * 2.1));
                double width = .012 + .078 * t * t;
                double alpha = .32 * (1 - t) * (.72 + .28 * Math.sin(phase * 1.4));
                double height = .045 + .58 * t;
                glColor4d(.84, .86, .88, alpha);
                glVertex3d(drift, height, 0);
                glColor4d(.84, .86, .88, 0);
                glVertex3d(drift + side * width, height, 0);
            }
            glEnd();
        }
    }
}
