package dev.enscript.apocalyptictables;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

import static dev.enscript.apocalyptictables.Category.*;

final class SupplyPool<T> {
    record Pick<T>(Category category, T item) {}

    private final Map<Category, List<T>> items = new EnumMap<>(Category.class);
    private final Map<T, List<T>> matchingAmmo = new HashMap<>();

    void add(Category category, T item) {
        items.computeIfAbsent(category, key -> new ArrayList<>()).add(item);
    }

    void addGun(T gun, List<T> ammo) {
        add(FIREARMS, gun);
        matchingAmmo.put(gun, ammo);
    }

    boolean has(Category category) {
        return items.containsKey(category);
    }

    List<Pick<T>> chest(IntUnaryOperator random, int gunChance, int space, Abundance tier) {
        if (space <= 0 || tier == Abundance.OFF) return List.of();
        List<Pick<T>> drops = new ArrayList<>();
        boolean surplus = tier == Abundance.SURPLUS;
        int pairedStacks = 0;
        for (int i = 0; i < (surplus ? 2 : 1) && drops.size() + 2 <= space; i++) {
            if (random.applyAsInt(100) >= tier.chance(gunChance)) continue;
            T gun = pick(drops, FIREARMS, random);
            var ammo = matchingAmmo.get(gun);
            if (ammo != null && pickFrom(drops, AMMO, ammo, random) != null) pairedStacks++;
        }

        pick(drops, MEDICINE, random);
        int extraAmmo = surplus ? 3 - pairedStacks : 1;
        for (int i = 0; i < extraAmmo; i++) {
            if (pick(drops, AMMO, random) == null) break;
        }
        if (surplus) pick(drops, MEDICINE, random);
        boolean toolsFirst = random.applyAsInt(2) == 0;
        Category first = toolsFirst ? TOOLS : WEAPONS;
        pick(drops, first, random);
        if (surplus || !has(first) || random.applyAsInt(2) == 0) {
            pick(drops, toolsFirst ? WEAPONS : TOOLS, random);
        }
        return drops.subList(0, Math.min(space, drops.size()));
    }

    List<Pick<T>> single(IntUnaryOperator random) {
        if (items.isEmpty()) return List.of();
        var categories = List.copyOf(items.keySet());
        Category category = categories.get(random.applyAsInt(categories.size()));
        List<T> options = items.get(category);
        return List.of(new Pick<>(category, options.get(random.applyAsInt(options.size()))));
    }

    private T pick(List<Pick<T>> drops, Category category, IntUnaryOperator random) {
        return pickFrom(drops, category, items.getOrDefault(category, List.of()), random);
    }

    private T pickFrom(List<Pick<T>> drops, Category category, List<T> options, IntUnaryOperator random) {
        if (options.isEmpty()) return null;
        T item = options.get(random.applyAsInt(options.size()));
        if (drops.contains(new Pick<>(category, item))) {
            // Only scan the pool on a collision, keeping the redraw uniform.
            var remaining = options.stream().filter(t -> !drops.contains(new Pick<>(category, t))).toList();
            if (remaining.isEmpty()) return null;
            item = remaining.get(random.applyAsInt(remaining.size()));
        }
        drops.add(new Pick<>(category, item));
        return item;
    }
}
