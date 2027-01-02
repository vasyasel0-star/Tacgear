package com.tacgear.client;

import com.tacgear.TacArmorItem;
import com.tacgear.core.Designs;
import net.minecraft.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

/** Плавная анимация опускания очков. */
public final class GoggleState {
    private GoggleState() {}

    private static final float DURATION_MS = 450;
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();

    private static final class State {
        boolean down;
        long since;
        State(boolean down) { this.down = down; }
    }

    public static boolean hasThermalHelmet(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TacArmorItem item && Designs.hasThermal(item.set);
    }

    /** 0 = подняты, 1 = на глазах. */
    public static float progress(LivingEntity e) {
        if (!hasThermalHelmet(e)) {
            STATES.remove(e);
            return 0;
        }
        ItemStack head = e.getItemBySlot(EquipmentSlot.HEAD);
        boolean down = com.tacgear.Tags.has(head) && com.tacgear.Tags.get(head).getBooleanOr(TacArmorItem.GOGGLES_TAG, false);
        State state = STATES.computeIfAbsent(e, k -> new State(down));
        if (state.down != down) {
            state.down = down;
            state.since = Util.getMillis();
        }
        float t = Mth.clamp((Util.getMillis() - state.since) / DURATION_MS, 0, 1);
        return down ? t : 1 - t;
    }

    public static boolean moving(LivingEntity e) {
        float p = progress(e);
        return p > 0 && p < 1;
    }
}
