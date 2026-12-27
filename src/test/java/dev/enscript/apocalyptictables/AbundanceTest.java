package dev.enscript.apocalyptictables;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.lwjgl.glfw.GLFW;

import static dev.enscript.apocalyptictables.Abundance.*;
import static dev.enscript.apocalyptictables.Category.*;
import static org.junit.jupiter.api.Assertions.*;

class AbundanceTest {
    @Test
    void sliderSnapsToTiersWithMouseAndKeyboard() {
        var tier = new AtomicReference<Abundance>();
        var slider = AbundanceScreen.slider(0, 0, 208, ABUNDANT, tier::set);
        assertEquals(ABUNDANT, tier.get());
        slider.onClick(5, 10);
        assertEquals(OFF, tier.get());
        slider.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
        assertEquals(SCARCE, tier.get());
        slider.onClick(110, 10);
        assertEquals(STOCKED, tier.get());
        slider.onClick(206, 10);
        assertEquals(SURPLUS, tier.get());
        slider.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
        assertEquals(SURPLUS, tier.get());
    }

    @Test
    void tiersScaleChancesAndStacksWithinLimits() {
        assertEquals(0, OFF.chance(100));
        assertEquals(20, SCARCE.chance(80));
        assertEquals(48, STOCKED.chance(80));
        assertEquals(80, ABUNDANT.chance(80));
        assertEquals(100, SURPLUS.chance(80));
        assertEquals(0, SURPLUS.chance(0));
        assertEquals(8, SCARCE.count(AMMO, 64, bound -> 0));
        assertEquals(32, STOCKED.count(AMMO, 64, bound -> bound - 1));
        assertEquals(64, ABUNDANT.count(AMMO, 64, bound -> bound - 1));
        assertEquals(16, SURPLUS.count(AMMO, 16, bound -> bound - 1));
        assertEquals(1, SURPLUS.count(MEDICINE, 1, bound -> 0));
    }

    @Test
    void surplusAddsDistinctItemsEvenWhenGunsShareACaliber() {
        var pool = new SupplyPool<String>();
        for (String id : List.of("9mm", "12g", "308")) pool.add(AMMO, id);
        pool.addGun("pistol", List.of("9mm"));
        pool.addGun("smg", List.of("9mm"));
        pool.add(TOOLS, "pickaxe");
        pool.add(WEAPONS, "knife");
        pool.add(MEDICINE, "medkit");
        pool.add(MEDICINE, "bandage");
        assertTrue(pool.chest(bound -> 0, 80, 27, OFF).isEmpty());
        var items = pool.chest(bound -> 0, 80, 27, SURPLUS).stream().map(SupplyPool.Pick::item).toList();
        assertEquals(9, items.size());
        assertEquals(9, items.stream().distinct().count());
        assertEquals(List.of("pistol", "9mm"), pool.chest(bound -> 0, 80, 2, SURPLUS)
                .stream().map(SupplyPool.Pick::item).toList());
    }
}
