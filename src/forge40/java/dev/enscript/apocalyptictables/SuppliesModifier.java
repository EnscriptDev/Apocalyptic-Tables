package dev.enscript.apocalyptictables;

import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

final class SuppliesModifier extends LootModifier {
    static void register(IEventBus bus) {
        var serializers = DeferredRegister.create(ForgeRegistries.Keys.LOOT_MODIFIER_SERIALIZERS, ApocalypticTables.ID);
        serializers.register("supplies", () -> new GlobalLootModifierSerializer<SuppliesModifier>() {
            @Override
            public SuppliesModifier read(ResourceLocation id, JsonObject json, LootItemCondition[] conditions) {
                return new SuppliesModifier(conditions);
            }

            @Override
            public JsonObject write(SuppliesModifier modifier) {
                return makeConditions(modifier.conditions);
            }
        });
        serializers.register(bus);
    }

    private SuppliesModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected List<ItemStack> doApply(List<ItemStack> loot, LootContext context) {
        ApocalypticTables.addSupplies(loot, context);
        return loot;
    }
}
