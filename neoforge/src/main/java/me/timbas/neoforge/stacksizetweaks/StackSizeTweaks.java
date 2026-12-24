package me.timbas.neoforge.stacksizetweaks;

import me.timbas.stacksizetweaks.StackSizeHelper;
import me.timbas.stacksizetweaks.config.StackSizeTweaksConfigScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(me.timbas.stacksizetweaks.StackSizeTweaks.MOD_ID)
public final class StackSizeTweaks {
    public StackSizeTweaks(IEventBus modBus) {

        me.timbas.stacksizetweaks.StackSizeTweaks.init();
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            me.timbas.stacksizetweaks.StackSizeTweaks.clientInit();

            StackSizeTweaksClient.ClientInit();

            ModLoadingContext.get().registerExtensionPoint(
                    IConfigScreenFactory.class,
                    () -> (client, parent) -> StackSizeTweaksConfigScreen.createScreen(parent)
            );

            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, this::addCountTooltip);
        }

        NeoForge.EVENT_BUS.addListener(this::changeAllStackSizes);
    }

    public void changeAllStackSizes(DefaultDataComponentsBoundEvent event) {
        if (!event.shouldUpdateStaticData()) return;

        for (Item item : BuiltInRegistries.ITEM) {
            DataComponentMap currentComponents = item.components();
            DataComponentMap modifiedComponents = DataComponentMap.builder()
                    .addAll(currentComponents)
                            .set(DataComponents.MAX_STACK_SIZE, StackSizeHelper.getMaxStackSize(item, currentComponents))
                                    .build();

            item.builtInRegistryHolder().bindComponents(modifiedComponents);
        }
    }

    public void addCountTooltip(ItemTooltipEvent event) {
        int count = event.getItemStack().getCount();

        if (me.timbas.stacksizetweaks.StackSizeTweaks.CONFIG.amountTooltip && count > 999)
        {
            String amount = String.format("%,d", count);
            event.getToolTip().add(1, Component.literal(amount).withStyle(ChatFormatting.GRAY));
        }
    }
}
