package ua.voidhole.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.voidhole.*;
import com.hbm.inventory.recipes.loader.GenericRecipe;

@Mixin(value=com.hbm.inventory.recipes.loader.GenericRecipes.class,remap=false)
public abstract class TurbineRecipeMixin {
    @Inject(method="register",at=@At("HEAD"))
    private void ntmvoid$weldedPlate(GenericRecipe recipe,CallbackInfo ci) { MachineRecipes.turbine(recipe); }
}
