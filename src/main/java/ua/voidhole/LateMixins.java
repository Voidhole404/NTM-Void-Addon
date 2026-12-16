package ua.voidhole;

import java.util.List;
import net.minecraftforge.fml.common.Loader;
import zone.rong.mixinbooter.ILateMixinLoader;

public final class LateMixins implements ILateMixinLoader {
    @Override public List<String> getMixinConfigs() {
        return Loader.isModLoaded("leafia") ? List.of("mixins.ntmvoid.json","mixins.ntmvoid.leafia.json")
                : List.of("mixins.ntmvoid.json");
    }
}
