package com.tacgear;

import net.minecraft.world.entity.EquipmentSlot;

public final class Slots {
    private Slots() {}

    /** Порядок как у ArmorItem.Type в 1.20: шлем, куртка, штаны, обувь. */
    public static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static String name(EquipmentSlot slot) {
        return switch (slot) { case HEAD -> "helmet"; case CHEST -> "chestplate"; case LEGS -> "leggings"; default -> "boots"; };
    }
}
