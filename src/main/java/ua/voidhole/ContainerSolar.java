package ua.voidhole;

import com.hbm.inventory.container.ContainerBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class ContainerSolar extends ContainerBase {
    private final TileSolarFabricator machine;

    public ContainerSolar(InventoryPlayer player, TileSolarFabricator machine) {
        super(player, machine.getCheckedInventory());
        this.machine = machine;
        for (int i = 0; i < 3; i++) {
            final int input = i;
            addSlotToContainer(new SlotItemHandler(tile, i, 15 + i * 30, 32) {
                @Override public boolean isItemValid(ItemStack stack) {
                    return machine.isItemValidForSlot(input, stack);
                }
            });
        }
        addTakeOnlySlots(tile, 3, 171, 32, 1, 1);
        playerInv(player, 22, 157);
    }

    @Override public boolean canInteractWith(EntityPlayer player) { return machine.isUseableByPlayer(player); }

    @Override public boolean enchantItem(EntityPlayer player, int button) {
        if (!canInteractWith(player)) return false;
        if (button == 0) machine.toggle();
        else if (button == 1) machine.startCompression();
        else return false;
        return true;
    }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < 0 || index >= inventorySlots.size()) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        ItemStack stack = slot.getStack();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack old = stack.copy();
        if (index < 4) {
            if (!mergeItemStack(stack, 4, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else {
            int input = 0;
            while (input < 3 && !machine.isItemValidForSlot(input, stack)) input++;
            if (input == 3 || !mergeItemStack(stack, input, input + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(player, stack);
        return old;
    }
}
