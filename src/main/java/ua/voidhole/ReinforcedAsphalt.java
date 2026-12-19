package ua.voidhole;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.fluid.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.ChemicalPlantRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLiving.SpawnPlacementType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.UUID;

final class ReinforcedAsphalt extends Block {
    private static final AttributeModifier SPEED = new AttributeModifier(
            UUID.fromString("a19fc3cf-f44a-46b6-8555-8ad47609fd42"), "ntmvoid.asphalt", .70D, 2).setSaved(false);

    static final Block ROAD = new ReinforcedAsphalt("reinforced_asphalt", false);
    static final Block LIT = new ReinforcedAsphalt("reinforced_asphalt_light", true);
    static final Block STAIRS = new Steps(ROAD, "reinforced_asphalt_stairs", false);
    static final Block LIT_STAIRS = new Steps(LIT, "reinforced_asphalt_light_stairs", true);
    static final Block[] ALL = {ROAD, LIT, STAIRS, LIT_STAIRS};

    private ReinforcedAsphalt(String name, boolean lit) {
        super(Material.ROCK);
        configure(this, name, lit);
    }

    private static void configure(Block block, String name, boolean lit) {
        block.setRegistryName(VoidAddon.id(name));
        block.setTranslationKey("ntmvoid." + name);
        block.setCreativeTab(MainRegistry.blockTab);
        block.setHardness(15F).setResistance(240F);
        if (lit) block.setLightLevel(1F);
    }

    static void registerRecipes(String recipeClass) {
        if (!ChemicalPlantRecipes.class.getSimpleName().equals(recipeClass)) return;

        ChemicalPlantRecipes.INSTANCE.register(new GenericRecipe("chem.ntmvoid.reinforced_asphalt").setup(100, 100)
                .inputItems(new ComparableStack(Blocks.GRAVEL, 2), new ComparableStack(Blocks.SAND, 2),
                        new OreDictStack(OreDictManager.STEEL.bolt(), 6))
                .inputFluids(new FluidStack(Fluids.BITUMEN, 1000))
                .outputItems(new ItemStack(ROAD, 16)));

        ChemicalPlantRecipes.INSTANCE.register(new GenericRecipe("chem.ntmvoid.reinforced_asphalt_light").setup(100, 100)
                .inputItems(new ComparableStack(ModItems.powder_cement, 6), new ComparableStack(Items.GLOWSTONE_DUST, 16))
                .inputFluids(new FluidStack(Fluids.BITUMEN, 1000))
                .outputItems(new ItemStack(LIT, 16)));
    }

    @Override
    public boolean canCreatureSpawn(IBlockState state, IBlockAccess world, BlockPos pos, SpawnPlacementType type) {
        return false;
    }

    private static final class Steps extends BlockStairs {
        @Override
        public boolean canCreatureSpawn(IBlockState state, IBlockAccess world, BlockPos pos, SpawnPlacementType type) {
            return false;
        }

        Steps(Block road, String name, boolean lit) {
            super(road.getDefaultState());
            configure(this, name, lit);
            setLightOpacity(0);
        }
    }

    static final class RoadItem extends ItemBlock {
        RoadItem(Block block) {
            super(block);
            setRegistryName(block.getRegistryName());
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
            lines.add(TextFormatting.RED + I18n.format("tooltip.ntmvoid.asphalt_nospawn"));
            lines.add(TextFormatting.BLUE + I18n.format("tooltip.ntmvoid.asphalt_speed"));
        }
    }

    static void updateSpeed(EntityPlayer player) {
        IAttributeInstance movement = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        boolean active = false;
        if (player.onGround && !player.capabilities.isFlying && !player.isRiding()) {
            BlockPos below = new BlockPos(player.posX, player.getEntityBoundingBox().minY - .01, player.posZ);
            Block surface = player.world.getBlockState(below).getBlock();
            active = surface instanceof ReinforcedAsphalt || surface instanceof Steps;
        }
        boolean applied = movement.getModifier(SPEED.getID()) != null;
        if (active && !applied) movement.applyModifier(SPEED);
        if (!active && applied) movement.removeModifier(SPEED);
    }
}
