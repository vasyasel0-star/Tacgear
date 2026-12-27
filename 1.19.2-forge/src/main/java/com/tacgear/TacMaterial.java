package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.Protection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;

public record TacMaterial(ArmorSet set) implements ArmorMaterial {
    private static int index(EquipmentSlot type) {
        return switch (type) { case HEAD -> 0; case CHEST -> 1; case LEGS -> 2; default -> 3; };
    }
    @Override public int getDurabilityForSlot(EquipmentSlot type) {
        return new int[]{11, 16, 15, 13}[index(type)] * (15 + set.tier * 8);
    }
    @Override public int getDefenseForSlot(EquipmentSlot type) {
        Protection p = Protection.of(set);
        return switch (type) { case HEAD -> p.helmet(); case CHEST -> p.chest(); case LEGS -> p.legs(); case FEET -> p.boots(); default -> 0; };
    }
    @Override public int getEnchantmentValue() { return 12; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() {
        return Ingredient.of(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", set.craftItem)));
    }
    @Override public String getName() { return TacGear.ID + ":" + set.id(); }
    @Override public float getToughness() { return Protection.of(set).toughness(); }
    @Override public float getKnockbackResistance() { return Protection.of(set).knockback(); }
}
