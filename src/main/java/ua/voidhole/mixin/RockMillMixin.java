package ua.voidhole.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.voidhole.*;
import com.hbm.inventory.recipes.RockMillRecipes;

@Mixin(value=RockMillRecipes.class,remap=false)
public abstract class RockMillMixin {
    @Inject(method="registerDefaults",at=@At("TAIL"))
    private void ntmvoid$addRecipe(CallbackInfo ci) {
        MachineRecipes.rock((RockMillRecipes)(Object)this);
    }
}
