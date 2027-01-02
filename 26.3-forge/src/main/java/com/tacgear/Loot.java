package com.tacgear;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/** Немного снаряжения в сундуках деревень и данжей. */
public final class Loot {
    private Loot() {}

    @SubscribeEvent
    public static void load(LootTableLoadEvent event) {
        if (!event.getName().getNamespace().equals("minecraft")) return;
        String path = event.getName().getPath();
        if (!path.startsWith("chests/")) return;
        boolean wanted = path.startsWith("chests/village/") || path.startsWith("chests/stronghold")
                || switch (path.substring(7)) {
                    case "simple_dungeon", "abandoned_mineshaft", "desert_pyramid", "jungle_temple",
                         "pillager_outpost", "woodland_mansion" -> true;
                    default -> false;
                };
        if (!wanted) return;

        // аптечка 14%
        event.getTable().addPool(LootPool.lootPool().name("tacgear_supplies").setRolls(net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(1)))
                .add(LootItem.lootTableItem(TacGear.MEDKIT.get()).setWeight(14))
                .add(LootItem.lootTableItem(TacGear.BINOCULARS.get()).setWeight(4))
                .add(LootItem.lootTableItem(TacGear.LIGHTER.get()).setWeight(6))
                .add(EmptyLootItem.emptyItem().setWeight(76))
                .build());

        // одна случайная часть брони: около 5%
        LootPool.Builder armor = LootPool.lootPool().name("tacgear_armor").setRolls(net.minecraft.core.Holder.direct(new net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue(1)));
        int count = 0;
        for (var item : TacGear.armor()) {
            armor.add(LootItem.lootTableItem(item.get()));
            count++;
        }
        event.getTable().addPool(armor.add(EmptyLootItem.emptyItem().setWeight(count * 19)).build());
    }
}
