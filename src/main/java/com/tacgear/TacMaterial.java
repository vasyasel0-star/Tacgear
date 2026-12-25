package com.tacgear;

import com.tacgear.core.ArmorSet;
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
        int[][] d = {{1, 4, 3, 1}, {2, 6, 5, 2}, {3, 7, 6, 3}, {3, 8, 6, 3}};
        return d[set.tier][index(type)];
    }
    @Override public int getEnchantmentValue() { return 12; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() {
        return Ingredient.of(ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", set.craftItem)));
    }
    @Override public String getName() { return TacGear.ID + ":" + set.id(); }
    @Override public float getToughness() { return Math.max(0, set.tier - 1); }
    @Override public float getKnockbackResistance() { return set.tier == 3 ? 0.2f : 0; }
}
