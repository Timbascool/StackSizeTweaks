package me.timbas.stacksizetweaks.network;

import me.timbas.stacksizetweaks.StackSizeTweaks;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class PayLoadHandler {

    public static void handlePickUpServer(ServerPlayer player, int slotIndex, int amount, int containerId)
    {
        AbstractContainerMenu menu = player.containerMenu;

        if (player.isSpectator() || !menu.stillValid(player)) return;
        if (slotIndex < 0 || slotIndex >= menu.slots.size()) return;

        if (containerId != menu.containerId) return;
        if (amount <= 0 || amount > StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE) return;

        if (!menu.isValidSlotIndex(slotIndex)) return;
        Slot slot = menu.getSlot(slotIndex);

        ItemStack carried = menu.getCarried();
        ItemStack clicked = slot.getItem();

        // If empty slot, leave desired amount, else pick up desired amount
        boolean emptySlot = clicked.isEmpty();
        if (emptySlot)
        {
            if (carried.isEmpty()) return;

            amount = Math.min(amount, carried.getCount());
            amount = Math.min(amount, carried.getMaxStackSize());


            ItemStack placed = carried.copyWithCount(amount);

            amount = Math.min(amount, slot.getMaxStackSize(placed));
            if (amount <= 0) return;

            placed.setCount(amount);

            if (!slot.mayPlace(placed)) return;

            slot.set(placed);
            carried.shrink(amount);
        }
        else
        {
            if (!slot.mayPickup(player)) return;
            if (!ItemStack.isSameItemSameComponents(clicked, carried) && !carried.isEmpty()) return;

            int freeAmount = carried.isEmpty() ? clicked.getMaxStackSize() : carried.getMaxStackSize() - carried.getCount();
            amount = Math.min(amount, freeAmount);
            if (amount <= 0) return;

            Optional<ItemStack> removed = slot.tryRemove(amount, amount, player);

            removed.ifPresent(itemStack -> {
                if (carried.isEmpty()) {
                    menu.setCarried(itemStack);
                }
                else {
                    carried.grow(itemStack.getCount());
                }

                slot.onTake(player, itemStack);
            });
        }

        slot.setChanged();
        menu.broadcastFullState();
        slot.container.setChanged();
    }

    public static void handlePickUpClient(Player player, int slotIndex, int amount, int containerId)
    {
        AbstractContainerMenu menu = player.containerMenu;

        if (slotIndex < 0 || slotIndex >= menu.slots.size()) return;

        if (containerId != menu.containerId) return;
        if (amount <= 0 || amount > StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE) return;

        if (!menu.isValidSlotIndex(slotIndex)) return;
        Slot slot = menu.getSlot(slotIndex);

        ItemStack carried = menu.getCarried();
        ItemStack clicked = slot.getItem();

        if (menu instanceof CreativeModeInventoryScreen.ItemPickerMenu && player.isCreative()) {
            if (clicked.isEmpty() || !slot.mayPickup(player)) return;

            if (carried.isEmpty()) {
                menu.setCarried(clicked.copyWithCount(Math.min(amount, clicked.getMaxStackSize())));
            } else if (ItemStack.isSameItemSameComponents(clicked, carried)) {
                carried.grow(Math.min(amount, carried.getMaxStackSize() - carried.getCount()));
            }
            return;
        }

        // If empty slot, leave desired amount, else pick up desired amount
        boolean emptySlot = clicked.isEmpty();
        if (emptySlot)
        {
            if (carried.isEmpty()) return;

            amount = Math.min(amount, carried.getCount());
            amount = Math.min(amount, carried.getMaxStackSize());


            ItemStack placed = carried.copyWithCount(amount);

            amount = Math.min(amount, slot.getMaxStackSize(placed));
            if (amount <= 0) return;

            placed.setCount(amount);

            if (!slot.mayPlace(placed)) return;

            slot.set(placed);
            carried.shrink(amount);
        }
        else
        {
            if (!slot.mayPickup(player)) return;
            if (!ItemStack.isSameItemSameComponents(clicked, carried) && !carried.isEmpty()) return;

            int freeAmount = carried.isEmpty() ? clicked.getMaxStackSize() : carried.getMaxStackSize() - carried.getCount();
            amount = Math.min(amount, freeAmount);
            if (amount <= 0) return;

            Optional<ItemStack> removed = slot.tryRemove(amount, amount, player);

            removed.ifPresent(itemStack -> {
                if (carried.isEmpty()) {
                    menu.setCarried(itemStack);
                }
                else {
                    carried.grow(itemStack.getCount());
                }

                slot.onTake(player, itemStack);
            });
        }
        
        player.inventoryMenu.broadcastChanges();
    }
}
