package com.tacgear;

import com.tacgear.core.ArmorSet;
import com.tacgear.core.ArmorSet.Ability;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class Abilities {
    private Abilities() {}

    static String describe(Ability a) {
        return switch (a) {
            case RESIST -> "сопротивление урону";
            case STRENGTH -> "сила";
            case SPEED -> "скорость";
            case SNIPER -> "присядьте: ночное зрение и невидимость";
            case FIRE -> "огнестойкость";
            case WATER -> "дыхание под водой";
            case STEALTH -> "присядьте: невидимость";
            case NIGHT -> "ночное зрение";
            case HERO -> "скидки у жителей";
            case TANK -> "мощная защита, но медленный шаг";
        };
    }

    private static ArmorSet fullSet(LivingEntity e) {
        ArmorSet found = null;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(e.getItemBySlot(slot).getItem() instanceof TacArmorItem item)) return null;
            if (found != null && found != item.set) return null;
            found = item.set;
        }
        return found;
    }

    private static void give(Player p, MobEffect effect, int level) {
        p.addEffect(new MobEffectInstance(effect, 240, level, false, false, true));
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide) return;
        ArmorSet set = fullSet(p);
        if (set == null) return;
        if (p.tickCount % 20 != 0) return;
        switch (set.ability) {
            case RESIST -> give(p, MobEffects.DAMAGE_RESISTANCE, 0);
            case STRENGTH -> give(p, MobEffects.DAMAGE_BOOST, 0);
            case SPEED -> give(p, MobEffects.MOVEMENT_SPEED, 0);
            case FIRE -> give(p, MobEffects.FIRE_RESISTANCE, 0);
            case WATER -> give(p, MobEffects.WATER_BREATHING, 0);
            case NIGHT -> give(p, MobEffects.NIGHT_VISION, 0);
            case HERO -> give(p, MobEffects.HERO_OF_THE_VILLAGE, 0);
            case TANK -> { give(p, MobEffects.DAMAGE_RESISTANCE, 1); give(p, MobEffects.MOVEMENT_SLOWDOWN, 0); }
            case SNIPER, STEALTH -> {
                if (p.isShiftKeyDown()) {
                    p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, false, false, true));
                    if (set.ability == Ability.SNIPER) give(p, MobEffects.NIGHT_VISION, 0);
                }
            }
            default -> { }
        }
    }
}
