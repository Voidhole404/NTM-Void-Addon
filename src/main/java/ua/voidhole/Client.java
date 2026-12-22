package ua.voidhole;

import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.render.loader.WaveFrontObjectVAO;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid=VoidAddon.ID, value=Side.CLIENT)
public final class Client {
    private static WaveFrontObjectVAO cigaretteModel;

    @SubscribeEvent public static void describe(net.minecraftforge.event.entity.player.ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        if (item == Item.getItemFromBlock(VoidAddon.hive) || item == Item.getItemFromBlock(VoidAddon.fabricator))
            event.getToolTip().add(net.minecraft.client.resources.I18n.format("tooltip.ntmvoid." + item.getRegistryName().getPath()));
    }

    static void drawCigarette(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        cigaretteModel.renderAll();
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void models(ModelRegistryEvent event) {
        for (Item module : new Item[]{VoidAddon.thermalDistributionModule, VoidAddon.gravityModule}) {
            ModelLoader.setCustomModelResourceLocation(module, 0, new ModelResourceLocation(module.getRegistryName(), "inventory"));
        }
        for (Block star : SolarCore.ALL) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(star), 0,
                    new ModelResourceLocation(star.getRegistryName(), "inventory"));
        }
        for (Block road : ReinforcedAsphalt.ALL) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(road), 0,
                    new ModelResourceLocation(road.getRegistryName(), "inventory"));
        }
        ClientRegistry.bindTileEntitySpecialRenderer(SolarCore.Emitter.class, new RenderSolarCore());
        RenderFabricator fabricator = new RenderFabricator();
        ClientRegistry.bindTileEntitySpecialRenderer(TileSolarFabricator.class, fabricator);
        itemModel(Item.getItemFromBlock(VoidAddon.fabricator), "solar_fabricator", () -> {
            GlStateManager.scale(.063, .063, .063);
            GlStateManager.translate(0, -5, 0);
            GlStateManager.rotate(180, 0, 1, 0);
            fabricator.drawFrame();
        });
        RenderGlyphidHive hive = new RenderGlyphidHive();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMachineGlyphidHive.class,hive);
        Item block = Item.getItemFromBlock(VoidAddon.hive);
        itemModel(block, "machine_glyphid_hive", () -> {
            GlStateManager.scale(.126, .126, .126);
            GlStateManager.translate(0, -1.6, 0);
            hive.drawModel();
        });
        cigaretteModel = new HFRWavefrontObject(VoidAddon.id("models/cigarette.obj")).asVBO();
        ResourceLocation cigaretteTexture = VoidAddon.id("textures/models/cigarette.png");
        itemModel(VoidAddon.cigarette, "filtered_cigarette", () -> drawCigarette(cigaretteTexture));
    }
    private static void itemModel(Item item, String name, Runnable draw) {
        item.setTileEntityItemStackRenderer(new net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer() {
            @Override public void renderByItem(net.minecraft.item.ItemStack stack, float partialTicks) {
                GlStateManager.pushMatrix();
                try {
                    GlStateManager.translate(.5, .5, .5);
                    draw.run();
                } finally {
                    GlStateManager.popMatrix();
                }
            }
        });
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(VoidAddon.id(name), "inventory"));
    }
}
