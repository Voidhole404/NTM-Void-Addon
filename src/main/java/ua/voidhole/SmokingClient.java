package ua.voidhole;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.particle.ParticleSmokeNormal;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

@Mod.EventBusSubscriber(modid=VoidAddon.ID,value=Side.CLIENT)
public final class SmokingClient {
    private static final Set<UUID> lit = new HashSet<>();
    private static final KeyBinding discard = new KeyBinding("key.ntmvoid.discard", Keyboard.KEY_H, "key.categories.ntmvoid");
    private static final ResourceLocation texture = VoidAddon.id("textures/models/cigarette_lit.png");
    static void init() {
        ClientRegistry.registerKeyBinding(discard);
        for (RenderPlayer renderer : Minecraft.getMinecraft().getRenderManager().getSkinMap().values())
            renderer.addLayer(new MouthLayer(renderer));
    }
    static void receive(Smoking.State message) {
        Minecraft mc=Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world==null || mc.world.provider.getDimension()!=message.dimension) return;
            if (message.ticks>0) lit.add(message.id); else lit.remove(message.id);
        });
    }
    @SubscribeEvent public static void unload(WorldEvent.Unload e) {
        if(e.getWorld().isRemote) lit.clear();
    }
    @SubscribeEvent public static void key(InputEvent.KeyInputEvent e) {
        Minecraft mc=Minecraft.getMinecraft();
        if(discard.isPressed() && mc.player!=null && lit.contains(mc.player.getUniqueID()))
            Smoking.CHANNEL.sendToServer(new Smoking.Discard());
    }
    private static void drawFromFilter(){
        // The filter is at +7/16 on the authored model's X axis.
        GlStateManager.translate(-7.0/16,0,0);
        GlStateManager.color(1,1,1,1);
        Client.drawCigarette(texture);
    }
    private static final class MouthLayer implements LayerRenderer<AbstractClientPlayer> {
        private final RenderPlayer renderer;
        MouthLayer(RenderPlayer renderer){this.renderer=renderer;}
        public boolean shouldCombineTextures(){return false;}
        public void doRenderLayer(AbstractClientPlayer player,float limb,float amount,float partial,float age,float yaw,float pitch,float scale){
            if(player.isInvisible() || !lit.contains(player.getUniqueID())) return;
            GlStateManager.pushMatrix();
            try {
                if(player.isSneaking()) GlStateManager.translate(0,.2,0);
                renderer.getMainModel().bipedHead.postRender(scale);
                GlStateManager.translate(-1.25*scale,-1.75*scale,-4*scale);
                GlStateManager.rotate(-45,0,1,0);
                GlStateManager.scale(.25,.25,.25);
                drawFromFilter();
            } finally { GlStateManager.popMatrix(); }
        }
    }
    private static int puffAge(EntityPlayer player) {
        return Math.floorMod(player.ticksExisted + player.getUniqueID().hashCode(), 113);
    }
    @SubscribeEvent public static void firstPerson(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.thirdPersonView != 0 || mc.gameSettings.hideGUI || mc.player == null ||
                mc.getRenderViewEntity() != mc.player || !lit.contains(mc.player.getUniqueID())) return;
        MouthCigarette.render(mc, event.getPartialTicks());
    }
    @SubscribeEvent public static void smoke(TickEvent.ClientTickEvent e) {
        Minecraft mc=Minecraft.getMinecraft();
        if(e.phase!=TickEvent.Phase.END || mc.world==null || mc.isGamePaused() || lit.isEmpty()) return;
        for(EntityPlayer player:mc.world.playerEntities) {
            if(!lit.contains(player.getUniqueID()) || player.isInvisible() || puffAge(player)!=0 ||
                    (player==mc.getRenderViewEntity() && mc.gameSettings.thirdPersonView==0)) continue;
            Vec3d forward=Vec3d.fromPitchYaw(player.rotationPitch,player.rotationYawHead);
            Vec3d side=Vec3d.fromPitchYaw(0,player.rotationYawHead+90);
            Vec3d tip=player.getPositionEyes(1).add(forward.scale(.40)).add(side.scale(.23)).add(0,-.14,0);
            mc.effectRenderer.addEffect(new Wisp(mc.world,tip));
        }
    }
    private static final class Wisp extends ParticleSmokeNormal {
        Wisp(World world,Vec3d tip){
            super(world,tip.x,tip.y,tip.z,0,.006,0,.35f);
            particleAlpha=.13f;
            setRBGColorF(.75f,.75f,.75f);
            particleMaxAge=20;
        }
        @Override public int getFXLayer(){return 0;}
    }
}
