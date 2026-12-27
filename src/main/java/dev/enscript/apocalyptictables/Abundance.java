package dev.enscript.apocalyptictables;

import java.util.function.IntUnaryOperator;

enum Abundance {
    OFF(0, 0),
    SCARCE(25, 8),
    STOCKED(60, 16),
    ABUNDANT(100, 32),
    SURPLUS(200, 64);

    private final int percent;
    private final int minimumRounds;

    Abundance(int percent, int minimumRounds) {
        this.percent = percent;
        this.minimumRounds = minimumRounds;
    }

    int chance(int base) {
        return Math.min(100, Math.round(base * percent / 100f));
    }

    int count(Category category, int maxStack, IntUnaryOperator random) {
        int count = switch (category) {
            case AMMO -> minimumRounds + random.applyAsInt(minimumRounds + 1);
            case MEDICINE -> {
                int minimum = Math.max(1, minimumRounds / 16);
                yield minimum + random.applyAsInt(minimum + 1);
            }
            default -> 1;
        };
        return Math.min(count, maxStack);
    }
}
