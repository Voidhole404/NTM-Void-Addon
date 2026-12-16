package ua.voidhole;

import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = VoidAddon.ID, name = "Void Addon", version = "0.0.10", acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:hbm;after:leafia;after:hbmspace")
@Mod.EventBusSubscriber(modid = VoidAddon.ID)
public final class VoidAddon {
    public static final String ID = "ntmvoid";
    static final SoundEvent HIVE_RUNNING = new SoundEvent(id("hive_running")).setRegistryName(id("hive_running"));

    @SubscribeEvent public static void sounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(HIVE_RUNNING);
    }

    public static Block hive;
    public static Item cigarette;
    static ResourceLocation id(String name) { return new ResourceLocation(ID, name); }

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) {
        hive = new MachineGlyphidHive(Material.IRON, "machine_glyphid_hive")
                .setCreativeTab(MainRegistry.machineTab).setHardness(5).setResistance(100);
        event.getRegistry().register(hive);
        GameRegistry.registerTileEntity(TileEntityMachineGlyphidHive.class, id("tileentity_machine_glyphid_hive"));
    }
    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) {
        cigarette = new FilteredCigarette().setRegistryName(id("filtered_cigarette"))
                .setTranslationKey("filtered_cigarette").setMaxStackSize(16).setCreativeTab(MainRegistry.consumableTab);
        event.getRegistry().register(cigarette);
        event.getRegistry().register(new ItemBlockBase(hive).setRegistryName(hive.getRegistryName()));
    }
    @SubscribeEvent public static void recipes(RegistryEvent.Register<IRecipe> event) {
        GameRegistry.addShapelessRecipe(id("filtered_cigarette"), null, new ItemStack(cigarette),
                net.minecraft.item.crafting.Ingredient.fromStacks(new ItemStack(ModItems.plant_item,1,
                        com.hbm.items.ItemEnums.EnumPlantType.TOBACCO.ordinal())),
                net.minecraft.item.crafting.Ingredient.fromItem(Items.PAPER),
                net.minecraft.item.crafting.Ingredient.fromItem(ModItems.filter_coal));
    }
    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event) {
        Smoking.register();
    }
    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        Balance.apply();
        if (event.getSide().isClient()) SmokingClient.init();
    }
}
