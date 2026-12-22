package ua.voidhole;

import com.hbm.items.ModItems;
import com.hbm.items.block.ItemBlockBase;
import com.hbm.main.MainRegistry;
import com.hbm.util.CompatExternal;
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
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = VoidAddon.ID, name = "Void Addon", version = "0.0.18", acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:hbm;after:leafia;after:hbmspace")
@Mod.EventBusSubscriber(modid = VoidAddon.ID)
public final class VoidAddon {
    public static final String ID = "ntmvoid";
    static final SoundEvent SOLAR_RUNNING = new SoundEvent(id("solar_running")).setRegistryName(id("solar_running"));
    static final SoundEvent SOLAR_ALARM = new SoundEvent(id("solar_alarm")).setRegistryName(id("solar_alarm"));
    static final SoundEvent HIVE_RUNNING = new SoundEvent(id("hive_running")).setRegistryName(id("hive_running"));

    @SubscribeEvent public static void sounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(HIVE_RUNNING, SOLAR_RUNNING, SOLAR_ALARM);
    }

    public static Block fabricator;
    public static Block hive;
    public static Item cigarette;
    static Item thermalDistributionModule;
    static Item gravityModule;

    private static Item module(String name) {
        return new Item().setRegistryName(id(name)).setTranslationKey(ID + "." + name)
                .setCreativeTab(MainRegistry.partsTab).setMaxStackSize(64);
    }
    static ResourceLocation id(String name) { return new ResourceLocation(ID, name); }

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) {
        hive = new MachineGlyphidHive(Material.IRON, "machine_glyphid_hive")
                .setCreativeTab(MainRegistry.machineTab).setHardness(5).setResistance(100);
        fabricator = new SolarFabricator().setCreativeTab(MainRegistry.machineTab).setHardness(5).setResistance(100);
        event.getRegistry().register(fabricator);
        GameRegistry.registerTileEntity(TileSolarFabricator.class, id("tile_solar_fabricator"));
        event.getRegistry().register(hive);
        event.getRegistry().registerAll(ReinforcedAsphalt.ALL);
        event.getRegistry().registerAll(SolarCore.ALL);
        GameRegistry.registerTileEntity(SolarCore.Emitter.class, id("solar_core"));
        GameRegistry.registerTileEntity(TileEntityMachineGlyphidHive.class, id("tileentity_machine_glyphid_hive"));
    }
    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) {
        cigarette = new FilteredCigarette().setRegistryName(id("filtered_cigarette"))
                .setTranslationKey("filtered_cigarette").setMaxStackSize(16).setCreativeTab(MainRegistry.consumableTab);
        thermalDistributionModule = module("thermal_distribution_module");
        gravityModule = module("gravity_module");
        event.getRegistry().registerAll(cigarette, thermalDistributionModule, gravityModule);
        for (Block star : SolarCore.ALL) {
            event.getRegistry().register(new net.minecraft.item.ItemBlock(star).setRegistryName(star.getRegistryName()));
        }
        for (Block road : ReinforcedAsphalt.ALL) event.getRegistry().register(new ReinforcedAsphalt.RoadItem(road));
        event.getRegistry().register(new ItemBlockBase(fabricator).setRegistryName(fabricator.getRegistryName()));
        event.getRegistry().register(new ItemBlockBase(hive).setRegistryName(hive.getRegistryName()));
    }
    @SubscribeEvent public static void recipes(RegistryEvent.Register<IRecipe> event) {
        GameRegistry.addShapedRecipe(id("reinforced_asphalt_stairs"), null, new ItemStack(ReinforcedAsphalt.STAIRS, 4),
                "#  ", "## ", "###", '#', ReinforcedAsphalt.ROAD);
        GameRegistry.addShapedRecipe(id("reinforced_asphalt_light_stairs"), null, new ItemStack(ReinforcedAsphalt.LIT_STAIRS, 4),
                "#  ", "## ", "###", '#', ReinforcedAsphalt.LIT);
        GameRegistry.addShapelessRecipe(id("filtered_cigarette"), null, new ItemStack(cigarette),
                net.minecraft.item.crafting.Ingredient.fromStacks(new ItemStack(ModItems.plant_item,1,
                        com.hbm.items.ItemEnums.EnumPlantType.TOBACCO.ordinal())),
                net.minecraft.item.crafting.Ingredient.fromItem(Items.PAPER),
                net.minecraft.item.crafting.Ingredient.fromItem(ModItems.filter_coal));
    }
    @SubscribeEvent public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) ReinforcedAsphalt.updateSpeed(event.player);
    }

    @SubscribeEvent public static void solarChunks(net.minecraftforge.event.world.ChunkEvent event) {
        if (event instanceof net.minecraftforge.event.world.ChunkEvent.Load || event instanceof net.minecraftforge.event.world.ChunkEvent.Unload)
            for (SolarLight light : SolarLight.sources(event.getWorld()))
                light.chunkChanged(event.getChunk().x, event.getChunk().z);
    }

    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event) {
        Smoking.register();
        CompatExternal.registerRecipeRegisterListener(ReinforcedAsphalt::registerRecipes);
    }
    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        Balance.apply();
        if (event.getSide().isClient()) SmokingClient.init();
    }
}
