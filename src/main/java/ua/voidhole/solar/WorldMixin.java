package ua.voidhole.solar;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.voidhole.SolarLight;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.state.IBlockState;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = World.class, remap = false)
public abstract class WorldMixin implements SolarLight.Access {
    @Unique private final List<SolarLight> ntmvoid$lights = new CopyOnWriteArrayList<>();

    @Override public List<SolarLight> ntmvoid$sources() { return ntmvoid$lights; }

    @Inject(method = {"checkLightFor", "func_180500_c"}, at = @At("HEAD"))
    private void ntmvoid$begin(EnumSkyBlock type, BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        if (type == EnumSkyBlock.BLOCK) SolarLight.UPDATING.set(SolarLight.UPDATING.get() + 1);
    }

    @Inject(method = {"checkLightFor", "func_180500_c"}, at = @At("RETURN"))
    private void ntmvoid$end(EnumSkyBlock type, BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        if (type == EnumSkyBlock.BLOCK) SolarLight.UPDATING.set(SolarLight.UPDATING.get() - 1);
    }

    @Inject(method = "markAndNotifyBlock", at = @At("HEAD"))
    private void ntmvoid$changed(BlockPos pos, Chunk chunk, IBlockState before, IBlockState after, int flags, CallbackInfo ci) {
        if (!ntmvoid$lights.isEmpty()) for (SolarLight light : ntmvoid$lights) light.changed(pos);
    }
}
