package com.tacgear;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Свой слот «спина». PERSISTED_NBT_TAG сохраняется с игроком и переносится Forge после возрождения. */
public final class Back {
    private Back() {}

    private static final String KEY = "tacgear_back";

    public static ItemStack get(Player player) {
        return ItemStack.parseOptional(player.registryAccess(),
                player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY));
    }

    public static void set(Player player, ItemStack stack) {
        CompoundTag root = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        root.put(KEY, stack.saveOptional(player.registryAccess()));
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack bag = get(player);
        if (bag.isEmpty() || player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        event.getDrops().add(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), bag));
        set(player, ItemStack.EMPTY);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        Network.syncBack((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        Network.syncBack((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Network.syncBack((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target)
            Network.sendBack((ServerPlayer) event.getEntity(), target);
    }
}
