package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.Protection;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

/** Материалы брони для Minecraft 26.3. */
public final class TacMaterial {
    private TacMaterial() {}

    private static final Map<ArmorSet, ArmorMaterial> ALL = new EnumMap<>(ArmorSet.class);

    static {
        for (ArmorSet set : ArmorSet.values()) ALL.put(set, create(set));
    }

    static ArmorMaterial of(ArmorSet set) {
        return ALL.get(set);
    }

    private static ArmorMaterial create(ArmorSet set) {
        Protection p = Protection.of(set);
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        defense.put(ArmorType.HELMET, p.helmet());
        defense.put(ArmorType.CHESTPLATE, p.chest());
        defense.put(ArmorType.LEGGINGS, p.legs());
        defense.put(ArmorType.BOOTS, p.boots());
        TagKey<Item> repair = TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(TacGear.ID, "repairs_" + set.craftItem));
        return new ArmorMaterial(
                15 + set.tier * 8,
                defense,
                12,
                SoundEvents.ARMOR_EQUIP_LEATHER,
                p.toughness(),
                p.knockback(),
                repair,
                ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TacGear.ID, set.id()))
        );
    }
}
