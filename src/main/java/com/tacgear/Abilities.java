package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Единственный эффект брони: замедление в полном тяжёлом комплекте. */
public final class Abilities {
    private Abilities() {}

    static boolean isHeavy(ArmorSet set) {
        return set.ability == ArmorSet.Ability.TANK;
    }

    private static boolean wearsFullHeavy(Player p) {
        ArmorSet found = null;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(p.getItemBySlot(slot).getItem() instanceof TacArmorItem item)) return false;
            if (found != null && found != item.set) return false;
            found = item.set;
        }
        return isHeavy(found);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide || p.tickCount % 20 != 0) return;
        if (wearsFullHeavy(p))
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, true));
    }
}
