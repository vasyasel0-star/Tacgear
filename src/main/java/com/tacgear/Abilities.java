package com.tacgear;

import com.tacgear.core.ArmorSet;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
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
        if (event.phase != TickEvent.Phase.END) return;
        ArmorSet set = fullSet(p);
        // движением управляет клиент самого игрока, поэтому эти два свойства считаются на обеих сторонах
        if (!p.level().isClientSide || p.isLocalPlayer()) {
            if (set == ArmorSet.DIVER || set == ArmorSet.COSMONAUT) p.setAirSupply(p.getMaxAirSupply());
            parachute(p);
        }
        if (p.level().isClientSide) return;
        fireSuit(p, set == ArmorSet.FIREFIGHTER);
        if (p.tickCount % 20 == 0 && set == ArmorSet.JUGGERNAUT)
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, true, false, true));
        if (p.tickCount % 20 == 0 && set != null && isHeavy(set) && set != ArmorSet.JUGGERNAUT && set != ArmorSet.EOD)
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, true));
    }

    private static final String CHUTE = "tacgear_chute";
    /** Скорость спуска под куполом, блоков за тик. */
    private static final double CHUTE_SPEED = -0.2;

    public static boolean chuteOpen(Player p) {
        return p.getPersistentData().getBoolean(CHUTE);
    }

    public static void setChute(Player p, boolean open) {
        p.getPersistentData().putBoolean(CHUTE, open);
    }

    /** Ниже этой высоты над землёй купол не раскрывается. */
    private static final int CHUTE_HEIGHT = 3;

    private static boolean canFly(Player p) {
        return !p.onGround() && !p.isInWater() && !p.isInLava() && !p.isShiftKeyDown()
                && !p.isFallFlying() && !p.getAbilities().flying && !p.isPassenger() && !p.onClimbable()
                && Back.get(p).getItem() instanceof ParachuteItem;
    }

    /** Нажата клавиша парашюта: раскрывает, если он надет и до земли не меньше трёх блоков. */
    public static boolean deploy(Player p) {
        if (chuteOpen(p) || !canFly(p)
                || !p.level().noCollision(p, p.getBoundingBox().expandTowards(0, -CHUTE_HEIGHT, 0))) return false;
        setChute(p, true);
        p.fallDistance = 0;
        return true;
    }

    /** Раскрытый купол замедляет падение. Присед или земля складывают его. */
    private static void parachute(Player p) {
        if (!chuteOpen(p)) return;
        if (canFly(p)) {
            Vec3 v = p.getDeltaMovement();
            if (v.y < CHUTE_SPEED) p.setDeltaMovement(v.x, v.y + (CHUTE_SPEED - v.y) * 0.25, v.z);
            p.fallDistance = 0;
            return;
        }
        setChute(p, false);
        if (p instanceof ServerPlayer server) Network.chute(server, false);
    }

    /** Пули TaCZ: каждая часть брони защищает сама, бронежилет и каска не дают умереть с одной пули. */
    @SubscribeEvent
    public static void bullet(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        var type = event.getSource().typeHolder().unwrapKey().orElse(null);
        if (type == null || !type.location().getNamespace().equals("tacz")
                || !type.location().getPath().startsWith("bullet")) return;
        float head = shield(p, EquipmentSlot.HEAD), chest = shield(p, EquipmentSlot.CHEST);
        float total = head * 0.25f + chest * 0.45f + shield(p, EquipmentSlot.LEGS) * 0.2f
                + shield(p, EquipmentSlot.FEET) * 0.1f;
        float amount = event.getAmount() * (1 - total);
        // TaCZ делит пулю на два удара (обычный и бронебойный), поэтому предел на каждый меньше половины здоровья
        if (head > 0 && chest > 0) amount = Math.min(amount, chest >= 0.6f ? 8 : 9.5f);
        event.setAmount(amount);
    }

    private static float shield(Player p, EquipmentSlot slot) {
        return p.getItemBySlot(slot).getItem() instanceof TacArmorItem item
                ? com.tacgear.core.Protection.bulletShield(item.set) : 0;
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
        if (set == ArmorSet.PILOT && source.is(DamageTypes.FLY_INTO_WALL)) k = 0.4f; // шлем лётчика: удар на элитрах
        if (set == ArmorSet.COSMONAUT && source.is(DamageTypeTags.IS_FALL)) k = 0.4f; // мягкая посадка: -60%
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
