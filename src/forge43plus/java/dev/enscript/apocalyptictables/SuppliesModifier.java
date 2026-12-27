package dev.enscript.apocalyptictables;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

final class SuppliesModifier extends LootModifier {
    private static final Codec<SuppliesModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, SuppliesModifier::new));

    static void register(IEventBus bus) {
        var codecs = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ApocalypticTables.ID);
        codecs.register("supplies", () -> CODEC);
        codecs.register(bus);
    }

    private SuppliesModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        ApocalypticTables.addSupplies(loot, context);
        return loot;
    }
}
