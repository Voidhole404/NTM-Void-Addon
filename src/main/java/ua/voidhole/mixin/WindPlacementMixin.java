package ua.voidhole.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.voidhole.*;
import com.leafia.dev.blocks.blockbase.AddonBlockDummyable;
import com.leafia.contents.machines.misc.wind_turbines.medium.WindTurbineMediumBlock;
import net.minecraft.world.World;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;

@Mixin(value=WindTurbineMediumBlock.class,remap=false)
public abstract class WindPlacementMixin extends AddonBlockDummyable {
    protected WindPlacementMixin(Material material,String name){super(material,name);}
    @Inject(method={"canPlaceBlockAt","func_176196_c"},at=@At("HEAD"),cancellable=true)
    private void ntmvoid$placement(World world,BlockPos pos,CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(super.canPlaceBlockAt(world,pos));
    }
}
