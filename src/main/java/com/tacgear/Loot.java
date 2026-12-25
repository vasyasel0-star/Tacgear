package com.tacgear;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegistryObject;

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

        // аптечка 14%, фонарь 8%
        event.getTable().addPool(LootPool.lootPool().name("tacgear_supplies").setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(TacGear.MEDKIT.get()).setWeight(14))
                .add(LootItem.lootTableItem(TacGear.HEADLAMP.get()).setWeight(8))
                .add(LootItem.lootTableItem(TacGear.KNIFE.get()).setWeight(5))
                .add(LootItem.lootTableItem(TacGear.BINOCULARS.get()).setWeight(4))
                .add(LootItem.lootTableItem(TacGear.LIGHTER.get()).setWeight(6))
                .add(EmptyLootItem.emptyItem().setWeight(63))
                .build());

        // одна случайная часть брони: около 5%
        LootPool.Builder armor = LootPool.lootPool().name("tacgear_armor").setRolls(ConstantValue.exactly(1));
        int count = 0;
        for (RegistryObject<Item> item : TacGear.armor()) {
            armor.add(LootItem.lootTableItem(item.get()));
            count++;
        }
        event.getTable().addPool(armor.add(EmptyLootItem.emptyItem().setWeight(count * 19)).build());
    }
}
