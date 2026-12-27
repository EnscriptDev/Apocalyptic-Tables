package dev.enscript.apocalyptictables;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

final class Settings {
    static final ForgeConfigSpec COMMON;
    static final ForgeConfigSpec.EnumValue<Abundance> ABUNDANCE;

    static {
        var common = new ForgeConfigSpec.Builder();
        ABUNDANCE = common.comment("Loot abundance for hosted worlds.").defineEnum("abundance", Abundance.ABUNDANT);
        COMMON = common.build();
    }

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    static final ForgeConfigSpec.IntValue CONTAINERS = percent("containerChance", 100,
            "Chance to add supplies to a new container.");
    static final ForgeConfigSpec.IntValue FIREARMS = percent("firearmChance", 80,
            "Chance that a boosted container includes a firearm or bow.");
    static final ForgeConfigSpec.IntValue HOSTILES = percent("hostileChance", 25,
            "Chance of one extra stack when a player kills a hostile mob.");
    static final ForgeConfigSpec.IntValue FISHING = percent("fishingChance", 20,
            "Chance of one extra stack when fishing.");
    static final ForgeConfigSpec.BooleanValue AUTO_DETECT = BUILDER
            .comment("Recognize common item names and shared tags alongside explicit Apocalyptic Tables tags.")
            .define("autoDetect", true);
    static final ForgeConfigSpec.BooleanValue TACZ = BUILDER
            .comment("Include guns and ammo from TaCZ and its gun packs when installed.")
            .define("tacz", true);
    static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXTRA = ids("extraTables",
            "Additional loot table IDs to treat as containers.");
    static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDED = ids("excludedTables",
            "Loot table IDs that must never receive extras.");
    static final ForgeConfigSpec.ConfigValue<List<? extends String>> VARIANTS = ids("excludedTaczVariants",
            "TaCZ gun and ammo IDs to omit. Excluding a caliber also omits guns that require it.");

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private static ForgeConfigSpec.IntValue percent(String key, int value, String description) {
        return BUILDER.comment(description).defineInRange(key, value, 0, 100);
    }

    private static ForgeConfigSpec.ConfigValue<List<? extends String>> ids(String key, String description) {
        return BUILDER.comment(description).defineListAllowEmpty(List.of(key), List::of,
                value -> value instanceof String id && id.contains(":") && ResourceLocation.tryParse(id) != null);
    }
}
