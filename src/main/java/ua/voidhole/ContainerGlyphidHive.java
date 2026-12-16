package ua.voidhole;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.hbm.inventory.container.ContainerBase;

public class ContainerGlyphidHive extends ContainerBase {
    private final TileEntityMachineGlyphidHive hive;

    public ContainerGlyphidHive(InventoryPlayer player, TileEntityMachineGlyphidHive hive) {
        super(player, hive.getCheckedInventory());
        this.hive = hive;
        addTakeOnlySlots(tile, 0, 145, 40, 1, 1);
        playerInv(player, 8, 87);
    }

    private Boolean lastEnabled;

    @Override public void addListener(net.minecraft.inventory.IContainerListener listener) {
        super.addListener(listener);
        listener.sendWindowProperty(this, 0, hive.enabled ? 1 : 0);
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (lastEnabled == null || lastEnabled != hive.enabled) {
            lastEnabled = hive.enabled;
            for (net.minecraft.inventory.IContainerListener listener : listeners)
                listener.sendWindowProperty(this, 0, hive.enabled ? 1 : 0);
        }
    }

    @Override public void updateProgressBar(int id, int value) {
        if (id == 0) hive.enabled = value != 0;
        else super.updateProgressBar(id, value);
    }

    @Override public boolean canInteractWith(EntityPlayer player) { return hive.isUseableByPlayer(player); }

    @Override
    public boolean enchantItem(EntityPlayer player, int button) {
        if (button != 0 || !canInteractWith(player)) return false;
        hive.toggleEnabled();
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index != 0) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        ItemStack stack = slot.getStack();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack original = stack.copy();
        if (!mergeItemStack(stack, 1, inventorySlots.size(), true)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(player, stack);
        return original;
    }
}
