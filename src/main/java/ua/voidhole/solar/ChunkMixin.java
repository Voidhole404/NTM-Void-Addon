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

@Mixin(value = Chunk.class, remap = false)
public abstract class ChunkMixin {
    @Inject(method = {"getLightFor", "func_177413_a"}, at = @At("RETURN"), cancellable = true)
    private void ntmvoid$block(EnumSkyBlock type, BlockPos pos, CallbackInfoReturnable<Integer> ci) {
        if (type == EnumSkyBlock.BLOCK) ntmvoid$light(pos, ci);
    }

    @Inject(method = {"getLightSubtracted", "func_177443_a"}, at = @At("RETURN"), cancellable = true)
    private void ntmvoid$total(BlockPos pos, int amount, CallbackInfoReturnable<Integer> ci) {
        ntmvoid$light(pos, ci);
    }

    private void ntmvoid$light(BlockPos pos, CallbackInfoReturnable<Integer> ci) {
        int old = ci.getReturnValueI();
        int value = SolarLight.sample(((Chunk)(Object)this).getWorld(), pos, old);
        if (value > old) ci.setReturnValue(value);
    }
}
