package dev.enscript.apocalyptictables;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static dev.enscript.apocalyptictables.Category.*;
import static org.junit.jupiter.api.Assertions.*;

class SupplyPoolTest {
    @Test
    void prioritizesMatchingAmmoAndDoesNotRepeatASoleCaliber() {
        var pool = new SupplyPool<String>();
        pool.add(AMMO, "12g");
        pool.addGun("shotgun", List.of("12g"));
        pool.add(MEDICINE, "bandage");
        for (int space = 0; space <= 4; space++) {
            var picks = pool.chest(bound -> 0, 100, space, Abundance.ABUNDANT);
            var items = picks.stream().map(SupplyPool.Pick::item).toList();
            assertEquals(switch (space) {
                case 0 -> List.of();
                case 1 -> List.of("bandage");
                case 2 -> List.of("shotgun", "12g");
                default -> List.of("shotgun", "12g", "bandage");
            }, items);
        }
    }

    @Test
    void largeGunPacksDoNotCrowdOutOtherFinds() {
        var pool = new SupplyPool<String>();
        for (int i = 0; i < 200; i++) pool.addGun("rifle" + i, List.of("common"));
        for (var caliber : List.of("a", "common", "b", "c")) pool.add(AMMO, caliber);
        pool.add(MEDICINE, "medkit");
        pool.add(TOOLS, "flashlight");
        pool.add(WEAPONS, "knife");
        var random = new Random(5143);
        var counts = new HashMap<String, Integer>();
        for (int i = 0; i < 12000; i++) {
            var picks = pool.chest(random::nextInt, 100, 27, Abundance.ABUNDANT);
            assertEquals(FIREARMS, picks.get(0).category());
            assertEquals("common", picks.get(1).item());
            assertEquals("medkit", picks.get(2).item());
            assertEquals(AMMO, picks.get(3).category());
            for (var pick : picks) counts.merge(pick.item(), 1, Integer::sum);
        }
        assertEquals(12000, counts.get("common"));
        for (String caliber : List.of("a", "b", "c")) assertEquals(4000, counts.get(caliber), 250);
        for (String gear : List.of("knife", "flashlight")) assertEquals(9000, counts.get(gear), 250);
        for (int i = 0; i < 200; i++) assertTrue(counts.containsKey("rifle" + i));
    }

    @Test
    void extraDropsChooseACategoryBeforeAnItem() {
        var pool = new SupplyPool<String>();
        pool.add(MEDICINE, "plaster");
        for (int i = 0; i < 100; i++) pool.add(AMMO, "ammo" + i);
        var random = new Random(42);
        int medical = 0;
        for (int i = 0; i < 10000; i++) {
            var picks = pool.single(random::nextInt);
            assertEquals(1, picks.size());
            if (picks.get(0).category() == MEDICINE) medical++;
        }
        assertEquals(5000, medical, 200);
    }

    @Test
    void recognizesCommonPackItemsAndRespectsOverrides() {
        assertEquals(MEDICINE, classify("apocalypsenow", "medicalkit", Set.of(), true));
        assertEquals(MEDICINE, classify("firstaid", "morphine", Set.of(), true));
        assertEquals(FIREARMS, classify("cgm", "assault_rifle", Set.of(), true));
        assertEquals(AMMO, classify("cgm", "basic_bullet", Set.of(), true));
        assertEquals(AMMO, classify("other", "custom_payload", Set.of("forge:ammunition"), true));
        assertEquals(AMMO, classify("other", "ammo_9mm", Set.of(), true));
        assertNull(classify("other", "barrel_9mm", Set.of(), true));
        assertEquals(TOOLS, classify("other", "knife", Set.of("apocalyptictables:tools"), false));
        assertNull(classify("other", "knife", Set.of("apocalyptictables:excluded", "c:tools"), true));
        assertNull(classify("tacz", "ammo", Set.of("forge:ammo"), true));
        assertNull(classify("other", "empty_blood_bag", Set.of(), true));
        assertNull(classify("other", "creative_ammo", Set.of(), true));
        assertNull(classify("other", "medkit_recipe", Set.of(), true));
        assertNull(classify("other", "medkit", Set.of(), false));
    }

    @Test
    void onlyContainerPathsGetChestLoot() {
        assertTrue(ApocalypticTables.isContainer("chests/hospital/medicalsupply"));
        assertTrue(ApocalypticTables.isContainer("crates/military"));
        assertFalse(ApocalypticTables.isContainer("blocks/chests/birch"));
        assertFalse(ApocalypticTables.isContainer("entities/zombie"));
        assertFalse(ApocalypticTables.isContainer("gameplay/fishing"));
    }
}
