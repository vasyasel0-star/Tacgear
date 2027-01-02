package com.tacgear.client;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Входящие пакеты сервера и клиентские действия предметов; вызываются только на клиенте. */
public final class ClientHandlers {
    private ClientHandlers() {}

    public static void back(int entity, ItemStack bag) {
        Controls.receiveBack(entity, bag);
    }

    public static void chute(int entity, boolean open) {
        Controls.receiveChute(entity, open);
    }

    public static void toss(int entity, int action) {
        ThrowClient.receive(entity, action);
    }

    public static void radio(InteractionHand hand) {
        RadioScreen.open(hand);
    }
}
