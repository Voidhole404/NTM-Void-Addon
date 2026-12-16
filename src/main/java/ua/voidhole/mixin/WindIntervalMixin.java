package ua.voidhole.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.voidhole.*;
import com.leafia.contents.machines.misc.wind_turbines.WindTurbineTEBase;

@Mixin(value=WindTurbineTEBase.class,remap=false)
public abstract class WindIntervalMixin {
    @Unique private int ntmvoid$remaining;
    @Inject(method="updateObstructed",at=@At("HEAD"),cancellable=true)
    private void ntmvoid$check(double height,int range,CallbackInfo ci) {
        WindTurbineTEBase turbine=(WindTurbineTEBase)(Object)this;
        if (--ntmvoid$remaining<=0) {
            turbine.obstructed=turbine.checkForObstruction(height,range);
            ntmvoid$remaining=600+turbine.getWorld().rand.nextInt(201);
        }
        ci.cancel();
    }
}
