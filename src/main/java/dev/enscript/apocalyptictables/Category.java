package dev.enscript.apocalyptictables;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

enum Category {
    FIREARMS("firearms", "guns", "pistol|rifle|shotgun|smg|revolver|carbine|musket|machine_?gun|handgun|sniper|gatling|gun",
            "bow", "crossbow"),
    AMMO("ammo", "ammunition", "ammo|ammunition|bullets?|cartridges?|shotgun_shells?|buckshot|slug|rounds?"
            + "|(?:ammo|bullet|shell)_[0-9][0-9a-z.]*|^[0-9]+mm|^[0-9]+x[0-9]+(?:mm)?",
            "arrow", "spectral_arrow"),
    MEDICINE("medicine", "bandages", "med_?kit|medical_?kit|med_?pack|first_?aid(_?kit)?|bandages?|plaster|morphine"
            + "|painkillers?|antibiotics|suture_?kit|blood_?bag|trauma_?kit|tourniquet|splint|stimpack|band_?aid"
            + "|medical_bag|pain_pills|antibiotic_pills|adrenaline_syringe|morphine_syringe",
            "golden_apple", "honey_bottle"),
    WEAPONS("weapons", "tools/swords", "machete|knife|katana|crowbar|baseball_bat|spear|dagger|sword|hatchet",
            "iron_sword", "diamond_sword", "trident"),
    TOOLS("tools", "tools/pickaxes", "multi_?tool|flashlight|binoculars|bolt_cutters|lockpick|fire_?axe"
            + "|pickaxe|shovel|chainsaw|gas_?mask|walkie_?talkie",
            "diamond_pickaxe", "diamond_axe", "shield", "spyglass", "flint_and_steel");

    private final String tag;
    private final Set<String> sharedTags;
    private final Pattern name;
    final List<String> fallback;

    Category(String tag, String alias, String names, String... fallback) {
        this.tag = "apocalyptictables:" + tag;
        sharedTags = Set.of("forge:" + tag, "c:" + tag, "forge:" + alias, "c:" + alias);
        name = Pattern.compile("(?:^|_)(?:" + names + ")$");
        this.fallback = List.of(fallback);
    }

    static Category classify(String namespace, String path, Set<String> tags, boolean autoDetect) {
        if (namespace.equals("tacz") || tags.contains("apocalyptictables:excluded")) return null;
        for (Category category : values()) {
            if (tags.contains(category.tag)) return category;
        }
        if (!autoDetect || namespace.equals("minecraft") || path.contains("creative") || path.contains("debug")
                || path.startsWith("empty") || path.startsWith("broken_") || path.startsWith("spent_")) return null;

        if (tags.contains("gunswithoutroses:gun")) return FIREARMS;
        if (tags.contains("gunswithoutroses:bullet")) return AMMO;
        if (tags.contains("marbledsfirstaid:firstaiditems") || tags.contains("marbledsfirstaid:medicines")
                || tags.contains("marbledsfirstaid:pills")) return MEDICINE;
        for (Category category : values()) {
            if (category.sharedTags.stream().anyMatch(tags::contains)) return category;
        }
        for (Category category : values()) {
            if (category.name.matcher(path).find()) return category;
        }
        return null;
    }
}
