package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Свойства полных комплектов: огнестойкость, защита от взрывов и урона, защита от яда и иссушения. */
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
        if (p.tickCount % 20 == 0 && set == ArmorSet.JUGGERNAUT)
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false, true));
        if (p.tickCount % 20 == 0 && set != null && isHeavy(set) && set != ArmorSet.JUGGERNAUT && set != ArmorSet.EOD)
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, true));
    }

    /** Доля урона, которую комплект пропускает. */
    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ArmorSet set = fullSet(p);
        if (set == null) return;
        DamageSource source = event.getSource();
        float k = 1;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            if (set == ArmorSet.EOD) k = 0.4f;                 // сапёрный костюм: -60% от взрывов
            else if (set == ArmorSet.JUGGERNAUT) k = 0.7f;     // -30% и сверху Сопротивление I
        }
        if (set == ArmorSet.TANKER && source.is(DamageTypeTags.IS_FIRE)) k = 0.6f; // огнеупорный комбинезон
        if (k < 1) event.setAmount(event.getAmount() * k);
    }

    /** Химзащита не пропускает яд, радиационный костюм — иссушение. */
    @SubscribeEvent
    public static void effect(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ArmorSet set = fullSet(p);
        MobEffect e = event.getEffectInstance().getEffect();
        if (set == ArmorSet.CHEM_LAB && e == MobEffects.POISON || set == ArmorSet.RAD_SUIT && e == MobEffects.WITHER)
            event.setResult(Event.Result.DENY);
    }
}
