package dev.enscript.apocalyptictables;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.GunItemManager;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class TaczItems {
    static void addTo(SupplyPool<Supplier<ItemStack>> pool) {
        var excluded = Settings.VARIANTS.get();
        var ammo = new HashMap<ResourceLocation, Supplier<ItemStack>>();
        for (var entry : TimelessAPI.getAllCommonAmmoIndex()) {
            var id = entry.getKey();
            if (excluded.contains(id.toString())) continue;
            Supplier<ItemStack> stack = () -> AmmoItemBuilder.create().setId(id).build();
            ammo.put(id, stack);
            pool.add(Category.AMMO, stack);
        }

        for (var entry : TimelessAPI.getAllCommonGunIndex()) {
            var id = entry.getKey();
            var index = entry.getValue();
            var data = index.getGunData();
            if (excluded.contains(id.toString()) || !ammo.containsKey(data.getAmmoId())
                    || data.getFireModeSet().isEmpty() || data.getAmmoAmount() <= 0
                    || GunItemManager.getGunItemRegistryObject(index.getPojo().getItemType()) == null) continue;

            pool.addGun(() -> GunItemBuilder.create().setId(id)
                    .setFireMode(data.getFireModeSet().get(0))
                    .setAmmoCount(data.getAmmoAmount()).setAmmoInBarrel(true).build(),
                    List.of(ammo.get(data.getAmmoId())));
        }
    }
}
