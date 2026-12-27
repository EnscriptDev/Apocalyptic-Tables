package dev.enscript.apocalyptictables;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder
@PrefixGameTestTemplate(false)
public class LootGameTest {
    @GameTest(template = "bastion/mobs/empty")
    public static void lootNewChests(GameTestHelper helper) {
        boolean tacz = Boolean.getBoolean("apocalyptictables.testTacz");
        if (ModList.get().isLoaded("tacz") != tacz) helper.fail("Unexpected TaCZ installation");
        var pos = new BlockPos(0, 1, 0);
        helper.setBlock(pos, Blocks.CHEST);
        var chest = (ChestBlockEntity) helper.getBlockEntity(pos);
        var random = new Random(782);
        var table = ResourceLocation.tryParse("fieldtest:chests/locker");
        var coverage = tacz ? new TaczCheck() : null;
        int samples = 2048;
        for (int i = 0; i < samples; i++) {
            chest.setLootTable(table, random.nextLong());
            chest.unpackLootTable(null);
            if (chest.countItem(Items.PAPER) != 1) helper.fail("Missing original loot");
            if (chest.countItem(Items.GHAST_TEAR) < 2) helper.fail("Missing tagged medicine");
            if (coverage != null) {
                coverage.checkChest(helper, chest);
            } else if (chest.countItem(Items.ARROW) + chest.countItem(Items.SPECTRAL_ARROW) < 32) {
                helper.fail("Missing fallback ammunition");
            }
            chest.clearContent();
            chest.unpackLootTable(null);
            if (!chest.isEmpty()) helper.fail("Loot generated twice");
        }
        if (coverage != null) coverage.verify(helper, samples);

        chest.setLootTable(ResourceLocation.tryParse("minecraft:chests/simple_dungeon"), 82L);
        chest.unpackLootTable(null);
        if (chest.countItem(Items.GHAST_TEAR) < 2) helper.fail("Missing vanilla chest bonus");
        helper.succeed();
    }
}
