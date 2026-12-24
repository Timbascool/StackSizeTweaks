package me.timbas.stacksizetweaks.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.timbas.stacksizetweaks.StackSizeTweaks;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {
    @WrapMethod(method = "getRedstoneSignalFromContainer")
    private static int modifyMaxStackSize(Container container, Operation<Integer> original)
    {
        int signal = original.call(container);
        if (signal == 0 || !StackSizeTweaks.CONFIG.vanillaComparatorAmounts) return signal;

        int size = container.getContainerSize();
        float fullness = 0;

        for (int i = 0; i < size; i++) {
            ItemStack stack = container.getItem(i);
            int max = Math.min(64, container.getMaxStackSize(stack));
            fullness += Math.min(1.0f, (float) stack.getCount() / max);
        }
        return Mth.floor(fullness / size * 14.0f) + 1;
    }
}
