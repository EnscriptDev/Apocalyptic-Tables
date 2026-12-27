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
    private final Map<T, T> matchingAmmo = new HashMap<>();

    void add(Category category, T item) {
        items.computeIfAbsent(category, key -> new ArrayList<>()).add(item);
    }

    void addGun(T gun, T ammo) {
        add(FIREARMS, gun);
        matchingAmmo.put(gun, ammo);
    }

    boolean has(Category category) {
        return items.containsKey(category);
    }

    List<Pick<T>> chest(IntUnaryOperator random, int gunChance, int space) {
        if (space <= 0) return List.of();
        List<Pick<T>> drops = new ArrayList<>();
        T gun = space >= 2 && random.applyAsInt(100) < gunChance ? choose(FIREARMS, random) : null;
        T paired = matchingAmmo.get(gun);
        if (gun != null) drops.add(new Pick<>(FIREARMS, gun));
        if (paired != null) drops.add(new Pick<>(AMMO, paired));

        pick(drops, MEDICINE, random);
        List<T> ammo = items.getOrDefault(AMMO, List.of());
        if (paired == null) {
            pick(drops, AMMO, random);
        } else if (ammo.size() > 1) {
            // Skip the matching stack without biasing the other calibers.
            int last = ammo.size() - 1;
            T spare = ammo.get(random.applyAsInt(last));
            drops.add(new Pick<>(AMMO, spare.equals(paired) ? ammo.get(last) : spare));
        }

        boolean toolsFirst = random.applyAsInt(2) == 0;
        Category first = toolsFirst ? TOOLS : WEAPONS;
        pick(drops, first, random);
        if (!has(first) || random.applyAsInt(2) == 0) {
            pick(drops, toolsFirst ? WEAPONS : TOOLS, random);
        }
        return drops.subList(0, Math.min(space, drops.size()));
    }

    List<Pick<T>> single(IntUnaryOperator random) {
        if (items.isEmpty()) return List.of();
        var categories = List.copyOf(items.keySet());
        Category category = categories.get(random.applyAsInt(categories.size()));
        return List.of(new Pick<>(category, choose(category, random)));
    }

    private void pick(List<Pick<T>> drops, Category category, IntUnaryOperator random) {
        T item = choose(category, random);
        if (item != null) drops.add(new Pick<>(category, item));
    }

    private T choose(Category category, IntUnaryOperator random) {
        List<T> options = items.get(category);
        return options == null ? null : options.get(random.applyAsInt(options.size()));
    }
}
