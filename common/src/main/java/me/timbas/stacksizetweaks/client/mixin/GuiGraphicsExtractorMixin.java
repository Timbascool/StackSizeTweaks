package me.timbas.stacksizetweaks.client.mixin;

import me.timbas.stacksizetweaks.config.FontOption;
import me.timbas.stacksizetweaks.StackSizeTweaks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {

    @Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
    private void changeItemCountText(Font font, ItemStack itemStack, int x, int y, @Nullable String countText, CallbackInfo ci) {

        if (countText != null) return;

        if (itemStack.getCount() != 1) {
            String newText = stacksizetweaks$formatCount(itemStack.getCount(), StackSizeTweaks.CONFIG.shortenItemAmounts);
            Component renderedText = stacksizetweaks$makeText(newText, StackSizeTweaks.CONFIG.customFont);

            ((GuiGraphicsExtractor) (Object) this).text(font, renderedText, x + 17 - font.width(renderedText), y + 9, -1, true);
        }

        ci.cancel();
    }

    @Unique
    private static final FontDescription SMALL_FONT =
            new FontDescription.Resource(
                    Identifier.fromNamespaceAndPath(StackSizeTweaks.MOD_ID, "small_font")
            );

    @Unique
    private static final FontDescription TINY_FONT =
            new FontDescription.Resource(
                    Identifier.fromNamespaceAndPath(StackSizeTweaks.MOD_ID, "tiny_font")
            );

    @Unique
    private static Component stacksizetweaks$makeText(String text, FontOption fontOption) {

        return switch (fontOption) {
            case Vanilla -> Component.literal(text);

            case Small -> Component.literal(text)
                    .withStyle(style -> style.withFont(SMALL_FONT));

            case Tiny -> Component.literal(text)
                    .withStyle(style -> style.withFont(TINY_FONT));

            case null -> Component.literal(text);
        };
    }

    @Unique
    private static String stacksizetweaks$formatCount(int count, boolean shortened) {

        if (count < 1_000) return Integer.toString(count);

        int limit = shortened ? 100 : 1_000;
        int last = 2;

        for (int i = 0; ; i++) {
            long unit = new long[]{1_000, 1_000_000, 1_000_000_000}[i];
            String suffix = new String[]{"K", "M", "B"}[i];

            long tenths = (count * 10L + unit / 2) / unit;
            if (tenths < 100) {
                return tenths % 10 == 0
                        ? tenths / 10 + suffix
                        : tenths / 10 + "." + tenths % 10 + suffix;
            }

            long whole = (count + unit / 2) / unit;
            if (whole < limit || i == last) return whole + suffix;
        }
    }
}