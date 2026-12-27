package dev.enscript.apocalyptictables;

import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

final class ItemCatalog {
    static SupplyPool<Supplier<ItemStack>> load() {
        var pool = new SupplyPool<Supplier<ItemStack>>();
        boolean autoDetect = Settings.AUTO_DETECT.get();
        for (var entry : ForgeRegistries.ITEMS.getEntries()) {
            var id = entry.getKey().location();
            Item item = entry.getValue();
            Category category = Category.classify(id.getNamespace(), id.getPath(), tags(item),
                    autoDetect && !(item instanceof BlockItem));
            if (category != null) pool.add(category, item::getDefaultInstance);
        }

        if (Settings.TACZ.get() && ModList.get().isLoaded("tacz")) TaczItems.addTo(pool);
        for (Category category : Category.values()) {
            if (pool.has(category)) continue;
            for (String path : category.fallback) {
                Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse("minecraft:" + path));
                if (item != null && tags(item).stream().noneMatch(tag -> tag.startsWith(ApocalypticTables.ID + ":"))) {
                    pool.add(category, item::getDefaultInstance);
                }
            }
        }
        return pool;
    }

    private static Set<String> tags(Item item) {
        return ForgeRegistries.ITEMS.tags().getReverseTag(item)
                .map(tag -> tag.getTagKeys().map(key -> key.location().toString()).collect(Collectors.toSet()))
                .orElse(Set.of());
    }
}
