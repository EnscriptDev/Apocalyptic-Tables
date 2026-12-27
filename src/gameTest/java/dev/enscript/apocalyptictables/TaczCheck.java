package dev.enscript.apocalyptictables;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;

final class TaczCheck {
    private final Set<ResourceLocation> seenAmmo = new HashSet<>();
    private final Set<ResourceLocation> seenGuns = new HashSet<>();
    private int guns;

    void checkChest(GameTestHelper helper, Container chest) {
        var ammo = new HashSet<ResourceLocation>();
        ResourceLocation needed = null;
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            var stack = chest.getItem(slot);
            if (stack.getCount() > stack.getMaxStackSize()) helper.fail("Stack exceeds its limit");
            if (stack.getItem() instanceof IAmmo item) {
                var id = item.getAmmoId(stack);
                if (TimelessAPI.getCommonAmmoIndex(id).isEmpty()) helper.fail("Unknown ammo " + id);
                ammo.add(id);
                seenAmmo.add(id);
            }
            if (stack.getItem() instanceof IGun gun) {
                if (needed != null) helper.fail("More than one gun");
                var data = TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
                if (gun.getCurrentAmmoCount(stack) != data.getAmmoAmount()) helper.fail("Incorrect magazine size");
                if (!gun.hasBulletInBarrel(stack)) helper.fail("No round chambered");
                if (!data.getFireModeSet().contains(gun.getFireMode(stack))) helper.fail("Invalid fire mode");
                needed = data.getAmmoId();
                seenGuns.add(gun.getGunId(stack));
                guns++;
            }
        }
        if (ammo.isEmpty()) helper.fail("No TaCZ ammo");
        if (needed != null && (!ammo.contains(needed) || ammo.size() != 2)) helper.fail("Expected matching and spare ammo");
    }

    void verify(GameTestHelper helper, int samples) {
        if (guns < samples * 0.75 || guns > samples * 0.85) helper.fail("Unexpected gun count: " + guns);
        for (var ammo : TimelessAPI.getAllCommonAmmoIndex()) {
            if (!seenAmmo.contains(ammo.getKey())) helper.fail("Missing caliber " + ammo.getKey());
        }
        for (var gun : TimelessAPI.getAllCommonGunIndex()) {
            if (!seenGuns.contains(gun.getKey())) helper.fail("Missing gun " + gun.getKey());
        }
    }

    void verifySurplus(GameTestHelper helper, Container chest) {
        var guns = new HashSet<ResourceLocation>();
        var ammo = new HashSet<ResourceLocation>();
        for (int i = 0; i < chest.getContainerSize(); i++) {
            var stack = chest.getItem(i);
            if (stack.getItem() instanceof IGun gun) guns.add(gun.getGunId(stack));
            if (stack.getItem() instanceof IAmmo item) ammo.add(item.getAmmoId(stack));
        }
        if (guns.size() != 2 || ammo.size() != 3) helper.fail("Missing surplus weapons or ammo");
        for (var gun : guns) {
            var data = TimelessAPI.getCommonGunIndex(gun).orElseThrow().getGunData();
            if (!ammo.contains(data.getAmmoId())) helper.fail("Missing ammo for " + gun);
        }
    }
}
