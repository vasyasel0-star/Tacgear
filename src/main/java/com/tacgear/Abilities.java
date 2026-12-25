package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Эффекты брони: замедление в тяжёлом комплекте и огнестойкость в костюме пожарного. */
public final class Abilities {
    private Abilities() {}

    static boolean isHeavy(ArmorSet set) {
        return set.ability == ArmorSet.Ability.TANK;
    }

    /** Комплект, надетый целиком, или null. */
    private static ArmorSet fullSet(Player p) {
        ArmorSet found = null;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(p.getItemBySlot(slot).getItem() instanceof TacArmorItem item)) return null;
            if (found != null && found != item.set) return null;
            found = item.set;
        }
        return found;
    }

    private static final int FIRE_TICKS = 40;

    /** Наш эффект: фоновый, без частиц и короткий. Зелья под эти признаки не подходят. */
    private static boolean fromSuit(MobEffectInstance e) {
        return e.isAmbient() && !e.isVisible() && e.endsWithin(FIRE_TICKS);
    }

    private static void fireSuit(Player p, boolean worn) {
        MobEffectInstance current = p.getEffect(MobEffects.FIRE_RESISTANCE);
        if (current != null && !fromSuit(current)) return; // эффект от зелья не трогаем
        if (worn)
            p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, FIRE_TICKS, 0, true, false, true));
        else if (current != null)
            p.removeEffect(MobEffects.FIRE_RESISTANCE);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide) return;
        ArmorSet set = fullSet(p);
        fireSuit(p, set == ArmorSet.FIREFIGHTER);
        if (p.tickCount % 20 == 0 && set != null && isHeavy(set))
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, true));
    }
}
