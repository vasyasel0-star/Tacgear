package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.Protection;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Материалы брони: в 1.21 это записи реестра. */
public final class TacMaterial {
    private TacMaterial() {}

    static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, TacGear.ID);
    private static final Map<ArmorSet, Holder<ArmorMaterial>> ALL = new EnumMap<>(ArmorSet.class);

    static {
        for (ArmorSet set : ArmorSet.values()) ALL.put(set, MATERIALS.register(set.id(), () -> create(set)));
    }

    static Holder<ArmorMaterial> of(ArmorSet set) {
        return ALL.get(set);
    }

    private static ArmorMaterial create(ArmorSet set) {
        Protection p = Protection.of(set);
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, p.helmet());
        defense.put(ArmorItem.Type.CHESTPLATE, p.chest());
        defense.put(ArmorItem.Type.LEGGINGS, p.legs());
        defense.put(ArmorItem.Type.BOOTS, p.boots());
        return new ArmorMaterial(defense, 12, SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", set.craftItem))),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(TacGear.ID, set.id()))),
                p.toughness(), p.knockback());
    }
}
