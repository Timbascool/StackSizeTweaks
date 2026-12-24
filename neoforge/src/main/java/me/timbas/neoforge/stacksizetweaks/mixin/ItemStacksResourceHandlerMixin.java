package me.timbas.neoforge.stacksizetweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.timbas.stacksizetweaks.StackSizeTweaks;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStacksResourceHandler.class)
public class ItemStacksResourceHandlerMixin {
    @ModifyReturnValue(
            method = "getCapacity(ILnet/neoforged/neoforge/transfer/item/ItemResource;)I",
            at = @At("RETURN")
    )
    private int increaseMaxStackSize(int original, int index, ItemResource resource) {
        return resource.isEmpty() ? StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE : Math.min(resource.getMaxStackSize(), StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE);
    }
}
