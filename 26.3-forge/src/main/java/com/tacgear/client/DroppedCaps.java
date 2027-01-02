package com.tacgear.client;

import com.tacgear.MedkitItem;
import com.tacgear.TacGear;
import com.tacgear.core.MedkitAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;

/** Сорванные колпачки от шприцев: падают в мире и немного лежат на земле. Существуют только на клиенте. */
final class DroppedCaps {
    private DroppedCaps() {}

    private static final int LIFE = 600, LIMIT = 40; // 30 секунд

    private record Cap(ItemEntity entity, long dies) {}

    private static final ArrayDeque<Cap> CAPS = new ArrayDeque<>();
    private static int nextId = -1_000_000;

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            CAPS.clear();
            return;
        }
        if (mc.isPaused()) return;
        long now = mc.level.getGameTime();
        while (!CAPS.isEmpty() && (CAPS.size() > LIMIT || CAPS.peek().dies < now || CAPS.peek().entity.level() != mc.level)) {
            Cap old = CAPS.poll();
            if (old.entity.level() == mc.level) mc.level.removeEntity(old.entity.getId(), Entity.RemovalReason.DISCARDED);
        }
        for (AbstractClientPlayer p : mc.level.players())
            if (p.isUsingItem() && p.getUseItem().getItem() instanceof MedkitItem && p.getTicksUsingItem() == MedkitAnim.S_CAP)
                drop(mc, p, now);
    }

    private static void drop(Minecraft mc, AbstractClientPlayer p, long now) {
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), side = new Vec3(-forward.z, 0, forward.x);
        Vec3 at = p.getEyePosition().add(forward.scale(0.4)).add(side.scale(0.1)).add(0, -0.4, 0);
        Vec3 speed = p.getDeltaMovement().multiply(1, 0, 1).add(forward.scale(0.05)).add(side.scale(0.04)).add(0, 0.08, 0);
        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(TacGear.ID, "syringe_cap"));
        ItemEntity cap = new ItemEntity(mc.level, at.x, at.y, at.z, stack);
        cap.setDeltaMovement(speed);
        cap.setNeverPickUp();
        cap.setId(nextId--);
        mc.level.addEntity(cap);
        CAPS.add(new Cap(cap, now + LIFE));
    }
}
