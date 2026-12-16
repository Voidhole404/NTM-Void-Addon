package ua.voidhole.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.voidhole.*;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;

@Mixin(value=AssemblyMachineRecipes.class,remap=false)
public abstract class AssemblyMachineMixin {
    @Inject(method="registerDefaults",at=@At("TAIL"))
    private void ntmvoid$addRecipe(CallbackInfo ci) {
        MachineRecipes.assembly((AssemblyMachineRecipes)(Object)this);
    }
}
