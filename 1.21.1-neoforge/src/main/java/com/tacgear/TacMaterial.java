package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.Protection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;

public record TacMaterial(ArmorSet set) implements ArmorMaterial {
    private static int index(ArmorItem.Type type) {
        return switch (type) { case HELMET -> 0; case CHESTPLATE -> 1; case LEGGINGS -> 2; case BOOTS -> 3; };
    }
    @Override public int getDurabilityForType(ArmorItem.Type type) {
        return new int[]{11, 16, 15, 13}[index(type)] * (15 + set.tier * 8);
    }
    @Override public int getDefenseForType(ArmorItem.Type type) {
        Protection p = Protection.of(set);
        return switch (type) { case HELMET -> p.helmet(); case CHESTPLATE -> p.chest(); case LEGGINGS -> p.legs(); case BOOTS -> p.boots(); };
    }
    @Override public int getEnchantmentValue() { return 12; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() {
        return Ingredient.of(ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("minecraft", set.craftItem)));
    }
    @Override public String getName() { return TacGear.ID + ":" + set.id(); }
    @Override public float getToughness() { return Protection.of(set).toughness(); }
    @Override public float getKnockbackResistance() { return Protection.of(set).knockback(); }
}
