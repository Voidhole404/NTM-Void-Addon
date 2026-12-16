package ua.voidhole;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon.ComparableStack;
import com.hbm.inventory.RecipesCommon.OreDictStack;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.RockMillRecipes;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes.ChanceOutput;
import com.hbm.items.ModItems;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import java.util.concurrent.ThreadLocalRandom;
import static com.hbm.inventory.OreDictManager.STEEL;

public final class MachineRecipes {
    public static void assembly(AssemblyMachineRecipes recipes) {
        recipes.register(new GenericRecipe("ass.glyphid_hive").setup(200,100).outputItems(new ItemStack(VoidAddon.hive))
                .inputItems(new ComparableStack(ModBlocks.glyphid_base,64),new ComparableStack(ModBlocks.glyphid_base,64),
                new ComparableStack(ModItems.pipes_steel,16),new ComparableStack(ModItems.biomass,64),
                new ComparableStack(ModItems.biomass_compressed,16),new ComparableStack(ModItems.thermo_element,8),
                new ComparableStack(ModBlocks.cm_circuit,1,BlockEnums.EnumCMCircuit.RED_COPPER)));
    }
    public static void turbine(GenericRecipe recipe) {
        if ("ass.leafia.windtb.medium".equals(recipe.getInternalName()) && recipe.inputItem != null && recipe.inputItem.length == 4)
            recipe.inputItem[1] = new OreDictStack(STEEL.plateWelded(),4);
    }
    public static void rock(RockMillRecipes recipes) {
        recipes.register(new GenericRecipe("rock.dirt").setup(100,25).setNameWrapper("rock.crushing")
                .inputItems(new ComparableStack(Blocks.COBBLESTONE)).outputItems(dirt(.5f),dirt(.25f))
                .setIconToFirstIngredient().setGroup("autoswitch.crushing",recipes));
    }
    private static ChanceOutput dirt(float chance) {
        return new ChanceOutput(new ItemStack(Blocks.DIRT,2),chance) {
            @Override public ItemStack collapse() { return ThreadLocalRandom.current().nextFloat()<chance ? getSingle() : null; }
        };
    }
}
