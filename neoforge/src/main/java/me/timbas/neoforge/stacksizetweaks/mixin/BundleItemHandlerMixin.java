package me.timbas.neoforge.stacksizetweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.timbas.stacksizetweaks.StackSizeTweaks;
import net.neoforged.neoforge.transfer.item.BundleItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BundleItemHandler.class)
public class BundleItemHandlerMixin {
    @ModifyExpressionValue(
            method = "getCapacityAsLong(ILnet/neoforged/neoforge/transfer/item/ItemResource;)J",
            at = @At(value = "CONSTANT", args = "intValue=99")
    )
    private int increaseMaxStackSize(int original) {
        return StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE;
    }
}
