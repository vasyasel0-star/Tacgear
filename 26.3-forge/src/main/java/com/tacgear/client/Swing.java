package com.tacgear.client;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** Ловит начало нового взмаха рукой: в 26.3 счётчика swingTime больше нет. */
final class Swing {
    private Swing() {}

    private static final class State {
        int tick = -1;
        float last;
        boolean was, started;
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();

    static boolean started(Player p) {
        State s = STATES.computeIfAbsent(p, k -> new State());
        if (s.tick != p.tickCount) {
            s.tick = p.tickCount;
            boolean now = p.isSwinging();
            float value = now ? p.getSwingAnimation(1) : 0;
            s.started = now && (!s.was || value < s.last);
            s.was = now;
            s.last = value;
        }
        return s.started;
    }

    static boolean mainHand(Player p) {
        var swing = p.getCurrentSwing();
        return swing != null && swing.hand() == InteractionHand.MAIN_HAND;
    }
}
