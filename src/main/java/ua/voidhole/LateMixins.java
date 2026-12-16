package ua.voidhole;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

public final class LateMixins implements ILateMixinLoader {
    @Override public List<String> getMixinConfigs() {
        return Loader.isModLoaded("leafia") ? Arrays.asList("mixins.ntmvoid.json","mixins.ntmvoid.leafia.json")
                : Collections.singletonList("mixins.ntmvoid.json");
    }
}
