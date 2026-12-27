package dev.enscript.apocalyptictables;

import com.electronwill.nightconfig.core.CommentedConfig;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder
@PrefixGameTestTemplate(false)
public class LootGameTest {
    @GameTest(template = "bastion/mobs/empty")
    public static void lootNewChests(GameTestHelper helper) {
        // Forge saves tier changes immediately and reuses the file on the next server run.
        var original = ConfigTracker.INSTANCE.configSets().get(ModConfig.Type.COMMON).stream()
                .filter(config -> config.getSpec() == Settings.COMMON).findFirst().orElseThrow().getConfigData();
        var defaults = CommentedConfig.inMemory();
        Settings.COMMON.correct(defaults);
        try {
            Settings.COMMON.setConfig(defaults);
            checkLoot(helper);
        } finally {
            Settings.COMMON.setConfig(original);
        }
        helper.succeed();
    }

    private static void checkLoot(GameTestHelper helper) {
        if (Settings.ABUNDANCE.get() != Abundance.ABUNDANT) helper.fail("Expected Abundant by default");
        boolean tacz = Boolean.getBoolean("apocalyptictables.testTacz");
        boolean gear = Boolean.getBoolean("apocalyptictables.testGear");
        boolean medicine = Boolean.getBoolean("apocalyptictables.testMedicine");
        if (ModList.get().isLoaded("tacz") != tacz) helper.fail("Unexpected TaCZ installation");
        if (ModList.get().isLoaded("gunswithoutroses") != gear) helper.fail("Unexpected Guns Without Roses installation");
        var pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, Blocks.CHEST);
        var chest = (ChestBlockEntity) helper.getBlockEntity(pos);
        var random = new Random(782);
        var table = ResourceLocation.tryParse("fieldtest:chests/locker");
        var coverage = tacz && !gear ? new TaczCheck() : null;
        var seen = new HashSet<String>();
        int samples = 2048;
        for (int i = 0; i < samples; i++) {
            chest.setLootTable(table, random.nextLong());
            chest.unpackLootTable(null);
            if (chest.countItem(Items.PAPER) != 1) helper.fail("Missing original loot");
            if (!medicine && chest.countItem(Items.GHAST_TEAR) < 2) helper.fail("Missing tagged medicine");
            if (gear) {
                checkOtherMods(helper, chest, seen);
            } else if (coverage != null) {
                coverage.checkChest(helper, chest);
            } else if (chest.countItem(Items.ARROW) + chest.countItem(Items.SPECTRAL_ARROW) < 32) {
                helper.fail("Missing fallback ammunition");
            }
            chest.clearContent();
            chest.unpackLootTable(null);
            if (!chest.isEmpty()) helper.fail("Loot generated twice");
        }
        if (coverage != null) coverage.verify(helper, samples);
        if (gear) {
            for (String item : Set.of("iron_gun", "gold_gun", "diamond_gatling", "diamond_shotgun", "diamond_sniper",
                    "flint_bullet", "iron_bullet", "blaze_bullet")) {
                if (!seen.contains("gunswithoutroses:" + item)) helper.fail("Missing " + item);
            }
            if (tacz && !seen.contains("tacz:modern_kinetic_gun")) helper.fail("Missing TaCZ guns");
        }
        if (medicine && !seen.containsAll(Set.of("marbledsfirstaid:medkit", "marbledsfirstaid:first_aid_kit",
                "deltasmedkit:bandage", "deltasmedkit:medkit", "minecraft:ghast_tear"))) {
            helper.fail("Missing medicine in mixed loot: " + seen);
        }

        chest.setLootTable(ResourceLocation.tryParse("minecraft:chests/simple_dungeon"), 82L);
        chest.unpackLootTable(null);
        if (!medicine && chest.countItem(Items.GHAST_TEAR) < 2) helper.fail("Missing vanilla chest bonus");

        Settings.ABUNDANCE.set(Abundance.OFF);
        chest.clearContent();
        chest.setLootTable(table, 82L);
        chest.unpackLootTable(null);
        if (chest.countItem(Items.PAPER) != 1) helper.fail("Off removed the original loot");
        for (int i = 0; i < chest.getContainerSize(); i++) {
            var stack = chest.getItem(i);
            if (!stack.isEmpty() && !stack.is(Items.PAPER)) helper.fail("Off still generated bonuses");
        }
        if (coverage != null) {
            Settings.ABUNDANCE.set(Abundance.SURPLUS);
            chest.clearContent();
            chest.setLootTable(table, 82L);
            chest.unpackLootTable(null);
            coverage.verifySurplus(helper, chest);
        }
    }

    private static void checkOtherMods(GameTestHelper helper, ChestBlockEntity chest, Set<String> seen) {
        boolean gun = false;
        boolean bullet = false;
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            var stack = chest.getItem(slot);
            if (stack.isEmpty()) continue;
            var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            seen.add(id.toString());
            if (id.getNamespace().equals("gunswithoutroses")) {
                if (id.getPath().endsWith("_bullet")) bullet = true;
                else gun = true;
            }
        }
        if (gun && !bullet) helper.fail("Gun spawned without bullets from its mod");
    }
}
