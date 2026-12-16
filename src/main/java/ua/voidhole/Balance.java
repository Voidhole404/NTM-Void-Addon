package ua.voidhole;

import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemSwordAbility;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import java.lang.reflect.Field;
import net.minecraft.item.Item;

final class Balance {
    static void apply() {
        Item[] swords = {ModItems.meteorite_sword, ModItems.meteorite_sword_seared, ModItems.meteorite_sword_reforged,
            ModItems.meteorite_sword_hardened, ModItems.meteorite_sword_alloyed, ModItems.meteorite_sword_machined,
            ModItems.meteorite_sword_treated, ModItems.meteorite_sword_etched, ModItems.meteorite_sword_bred,
            ModItems.meteorite_sword_irradiated, ModItems.meteorite_sword_fused, ModItems.meteorite_sword_baleful, ModItems.crucible};
        int[] damage = {10,15,23,35,49,64,98,140,255,401,666,999,10000};
        try {
            Field field = ItemSwordAbility.class.getDeclaredField("damage");
            field.setAccessible(true);
            for (int i = 0; i < swords.length; i++) field.setFloat(swords[i], damage[i]);
            Field capacity = EnumBatteryPack.class.getDeclaredField("capacity");
            capacity.setAccessible(true);
            for (EnumBatteryPack pack : EnumBatteryPack.VALUES) {
                if (pack.name().equals("BATTERY_DESH")) capacity.setLong(pack, 2_500_000_000L);
                if (pack.name().equals("BATTERY_SCHRABIDIUM")) capacity.setLong(pack, 12_500_000_000L);
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Incompatible HBM item definitions", ex);
        }
    }
}
