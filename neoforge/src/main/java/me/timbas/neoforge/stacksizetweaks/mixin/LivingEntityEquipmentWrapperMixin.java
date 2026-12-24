package me.timbas.neoforge.stacksizetweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.timbas.stacksizetweaks.StackSizeTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.neoforged.neoforge.transfer.item.LivingEntityEquipmentWrapper$SlotWrapper")
public class LivingEntityEquipmentWrapperMixin {
    @ModifyExpressionValue(
            method = "getCapacity(Lnet/neoforged/neoforge/transfer/item/ItemResource;)I",
            at = @At(value = "CONSTANT", args = "intValue=99")
    )
    private int increaseMaxStackSize(int original) {
        return StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE;
    }
}
