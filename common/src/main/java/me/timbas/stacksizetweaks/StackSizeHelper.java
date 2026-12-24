package me.timbas.stacksizetweaks;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class StackSizeHelper {

    public static Map<String, Integer> overridesMap = new LinkedHashMap<>();
    public static Map<TagKey<Item>, Integer> tagOverridesMap = new LinkedHashMap<>();

    public static Map<String, Integer> containerOverridesMap = new LinkedHashMap<>();
    public static Map<TagKey<Block>, Integer> blockTagOverridesMap = new LinkedHashMap<>();
    public static Map<TagKey<EntityType<?>>, Integer> entityTagOverridesMap = new LinkedHashMap<>();

    public static int getMaxStackSize(Item item, DataComponentMap components) {
        // Exceptions

        // Item cannot have both durability and be stackable
        if (components.has(DataComponents.MAX_DAMAGE))
        {
            Integer maxStackSize = components.get(DataComponents.MAX_STACK_SIZE);
            return maxStackSize == null ? 1 : maxStackSize;
        }

        int newStackSize;

        // Handle overrides
        Identifier id = BuiltInRegistries.ITEM.getKey(item);

        // var foodComponent = components.get(DataComponents.FOOD);

        var useRemainder = components.get(DataComponents.USE_REMAINDER);
        Item remainderItem = useRemainder == null ? null : useRemainder.convertInto().item().value();

        Integer maxStackSize = components.get(DataComponents.MAX_STACK_SIZE);
        Integer tagLimit = getItemTagOverride(item);

        if (overridesMap.containsKey(id.toString())) {
            newStackSize = overridesMap.get(id.toString());
        }
        else if (tagLimit != null) {
            newStackSize = tagLimit;
        }
        // Handle manual overrides
        else if (item == Items.REDSTONE || item == Items.STRING || item == Items.RESIN_CLUMP) {
            newStackSize = StackSizeTweaks.CONFIG.itemStackLimit;
        }

        // Handle categories

        // Potions
        else if (components.has(DataComponents.POTION_CONTENTS) && item != Items.TIPPED_ARROW) {
            newStackSize = StackSizeTweaks.CONFIG.potionStackLimit;
        }
        // Buckets
        else if (components.has(DataComponents.BUCKET_ENTITY_DATA) || item instanceof BucketItem || item instanceof SolidBucketItem || item instanceof MobBucketItem || item == Items.MILK_BUCKET) {
            newStackSize = StackSizeTweaks.CONFIG.bucketStackLimit;
        }
        // Discs and goat horns
        else if (components.has(DataComponents.JUKEBOX_PLAYABLE) || item == Items.GOAT_HORN) {
            newStackSize = StackSizeTweaks.CONFIG.playableStackLimit;
        }
        // Stews
        else if (remainderItem == Items.BOWL) {
            newStackSize = StackSizeTweaks.CONFIG.stewStackLimit;
        }
        // Foods
        else if (components.has(DataComponents.FOOD)) {
            newStackSize = StackSizeTweaks.CONFIG.foodStackLimit;
        }
        // Enchanted books
        else if (item == Items.ENCHANTED_BOOK) {
            newStackSize = StackSizeTweaks.CONFIG.enchantedBookStackLimit;
        }
        // Boats and minecarts
        else if (item instanceof BoatItem || item instanceof MinecartItem)
        {
            newStackSize = StackSizeTweaks.CONFIG.vehicleStackLimit;
        }
        // Beds
        else if (item instanceof BlockItem blockItem && blockItem.getBlock().defaultBlockState().is(BlockTags.BEDS))
        {
            newStackSize = StackSizeTweaks.CONFIG.bedStackLimit;
        }
        // Banner patterns
        else if (components.has(DataComponents.PROVIDES_BANNER_PATTERNS))
        {
            newStackSize = StackSizeTweaks.CONFIG.bannerPatternStackLimit;
        }
        // Items with a default stack size of 1
        else if (maxStackSize != null && maxStackSize.equals(1)) {
            newStackSize = StackSizeTweaks.CONFIG.nonStackableStackLimit;
        }
        // Items with a default stack size of 16
        else if (maxStackSize != null && maxStackSize.equals(16)) {
            newStackSize = StackSizeTweaks.CONFIG.lowStackLimit;
        }
        // Blocks
        else if (item instanceof BlockItem) {
            newStackSize = StackSizeTweaks.CONFIG.blockStackLimit;
        }
        // Items
        else {
            newStackSize = StackSizeTweaks.CONFIG.itemStackLimit;
        }


        // -1 in config means max possible stack size 0 means default
        if (maxStackSize != null && newStackSize == 0)
        {
            newStackSize = maxStackSize;
        }
        if (newStackSize < 0) newStackSize = StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE;

        return Math.clamp(newStackSize, 1, StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE);
    }


    public static Map<String, Integer> mapFromOverrides(List<String> overrides) {

        Map<String, Integer> map = new LinkedHashMap<>();
        if (overrides == null) return map;

        for (String entry : overrides) {

            if (entry == null || entry.isBlank()) continue;

            String[] parts = entry.split("=", 2);
            if (parts.length < 2) {
                StackSizeTweaks.LOGGER.warn("Invalid StackSizeTweaks override entry: {}", entry);
                continue;
            }

            String key = parts[0].trim();
            boolean isTag = key.startsWith("#");

            Identifier parsed = Identifier.tryParse(isTag ? key.substring(1) : key);
            if (parsed == null) {
                StackSizeTweaks.LOGGER.warn("Invalid ide in StackSizeTweaks override entry: {}", entry);
                continue;
            }

            String id = (isTag ? "#" : "") + parsed;

            try {
                int value = Integer.parseInt(parts[1].trim());
                map.put(id, value);
            }
            catch (NumberFormatException e) {
                StackSizeTweaks.LOGGER.warn("Couldn't parse StackSizeTweaks override entry: {}", entry);
            }
        }

        return map;
    }

    public static <T> Map<TagKey<T>, Integer> tagsFromOverrides(Map<String, Integer> overrides, ResourceKey<Registry<T>> registry) {
        Map<TagKey<T>, Integer> tags = new LinkedHashMap<>();

        for (var entry : overrides.entrySet()) {
            String key = entry.getKey().trim();
            Integer limit = entry.getValue();

            if (!key.startsWith("#")) continue;

            Identifier id = Identifier.tryParse(key.substring(1));

            if (id == null) {
                StackSizeTweaks.LOGGER.warn("Invalid tag in item/container overrides {}", key);
                continue;
            }

            tags.put(TagKey.create(registry, id), limit);
        }
        return tags;
    }

    private static Integer getItemTagOverride(Item item) {
        Holder<Item> holder = BuiltInRegistries.ITEM.wrapAsHolder(item);

        for (Map.Entry<TagKey<Item>, Integer> entry : tagOverridesMap.entrySet()) {
            if (holder.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }

    public static int getContainerMaxStackSize(Container container) {
        Integer limit = null;

        if (container instanceof BlockEntity blockEntity) {
            limit = findBlockContainerMaxStackSize(blockEntity, blockTagOverridesMap);
        }

        if (container instanceof Entity entity) {
            limit = findEntityContainerMaxStackSize(entity, entityTagOverridesMap);
        }

        if (limit == null || limit <= 0)
            return StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE;

        return Math.min(limit, StackSizeTweaks.ABSOLUTE_MAX_STACK_SIZE);
    }

    private static Integer findBlockContainerMaxStackSize(BlockEntity block, Map<TagKey<Block>, Integer> tags) {
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(block.getType());
        if (id != null) {
            Integer limit = containerOverridesMap.get(id.toString());
            if (limit != null) return limit;
        }
        for (var entry : tags.entrySet()) {
            if (block.getBlockState().is(entry.getKey()))
                return entry.getValue();
        }
        return null;
    }

    private static Integer findEntityContainerMaxStackSize(Entity entity, Map<TagKey<EntityType<?>>, Integer> tags) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id != null) {
            Integer limit = containerOverridesMap.get(id.toString());
            if (limit != null) return limit;
        }
        for (var entry : tags.entrySet()) {
            if (entity.is(entry.getKey()))
                return entry.getValue();
        }
        return null;
    }
}
