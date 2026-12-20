package ua.voidhole.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.voidhole.SolarLight;

@Pseudo
@Mixin(targets = "meldexun.nothirium.mc.renderer.chunk.SectionRenderCache", remap = false)
public abstract class NothiriumLightMixin {
    @Shadow @Final protected World world;

    @Inject(method = "getLight(Lnet/minecraft/util/math/BlockPos;II)I", at = @At("RETURN"), cancellable = true, require = 0)
    private void ntmvoid$solarLight(BlockPos pos, int sky, int block, CallbackInfoReturnable<Integer> ci) {
        int packed = ci.getReturnValueI();
        int original = (packed >>> 4) & 15;
        int light = SolarLight.sample(world, pos, original);
        if (light > original) ci.setReturnValue((packed & ~0xF0) | (light << 4));
    }
}
