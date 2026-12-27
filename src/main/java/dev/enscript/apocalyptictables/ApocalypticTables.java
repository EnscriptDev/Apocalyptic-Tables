package dev.enscript.apocalyptictables;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ApocalypticTables.ID)
public final class ApocalypticTables {
    static final String ID = "apocalyptictables";
    private static volatile SupplyPool<Supplier<ItemStack>> catalog;

    // Older Forge builds only support the no-argument mod constructor.
    @SuppressWarnings("removal")
    public ApocalypticTables() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        SuppliesModifier.register(bus);
        bus.addListener((ModConfigEvent event) -> {
            if (event.getConfig().getSpec() == Settings.SPEC) catalog = null;
        });
        MinecraftForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> {
            if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) catalog = null;
        });
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Settings.COMMON);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Settings.SPEC);
    }

    static void addSupplies(List<ItemStack> loot, LootContext context) {
        var tier = Settings.ABUNDANCE.get();
        if (tier == Abundance.OFF) return;
        var table = context.getQueriedLootTableId();
        String path = table.getPath();
        if (Settings.EXCLUDED.get().contains(table.toString())) return;

        boolean container = isContainer(path) || Settings.EXTRA.get().contains(table.toString());
        int chance;
        if (container) {
            chance = Settings.CONTAINERS.get();
        } else if (path.equals("gameplay/fishing")) {
            chance = Settings.FISHING.get();
        } else if (path.startsWith("entities/") && context.hasParam(LootContextParams.LAST_DAMAGE_PLAYER)
                && context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Enemy) {
            chance = Settings.HOSTILES.get();
        } else {
            return;
        }

        var random = context.getRandom();
        if (chance == 0 || random.nextInt(100) >= tier.chance(chance)) return;
        int space = container ? capacity(context) - loot.size() : 1;
        if (space <= 0) return;

        var pool = catalog;
        if (pool == null) catalog = pool = ItemCatalog.load();
        var picks = container ? pool.chest(random::nextInt, Settings.FIREARMS.get(), space, tier)
                              : pool.single(random::nextInt);
        for (var pick : picks) {
            ItemStack stack = pick.item().get();
            if (stack.isEmpty()) continue;
            stack.setCount(tier.count(pick.category(), stack.getMaxStackSize(), random::nextInt));
            loot.add(stack);
        }
    }

    static boolean isContainer(String path) {
        return path.startsWith("chests/") || path.startsWith("chest/") || path.startsWith("containers/")
                || path.startsWith("barrels/") || path.startsWith("crates/") || path.startsWith("supply_drops/")
                || path.startsWith("airdrops/") || path.startsWith("loot_bags/");
    }

    private static int capacity(LootContext context) {
        var origin = context.getParamOrNull(LootContextParams.ORIGIN);
        if (origin != null) {
            var pos = new BlockPos(Mth.floor(origin.x), Mth.floor(origin.y), Mth.floor(origin.z));
            var level = context.getLevel();
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof Container container) {
                return container.getContainerSize();
            }
        }
        return 27;
    }
}
