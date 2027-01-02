package com.tacgear;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/** Свой слот «спина». PERSISTED_NBT_TAG сохраняется с игроком и переносится Forge после возрождения. */
public final class Back {
    private Back() {}

    private static final String KEY = "tacgear_back";

    public static ItemStack get(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        CompoundTag tag = persisted.getCompoundOrEmpty(KEY);
        if (tag.isEmpty()) return ItemStack.EMPTY;
        return ItemStack.CODEC.parse(player.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
                .result().orElse(ItemStack.EMPTY);
    }

    public static void set(Player player, ItemStack stack) {
        CompoundTag root = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        if (stack.isEmpty()) {
            root.remove(KEY);
        } else {
            net.minecraft.nbt.Tag encoded = ItemStack.CODEC.encodeStart(
                    player.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), stack)
                    .result().orElse(new CompoundTag());
            root.put(KEY, encoded);
        }
        player.getPersistentData().put("PlayerPersisted", root);
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack bag = get(player);
        if (bag.isEmpty() || ((ServerLevel) player.level()).getGameRules().get(GameRules.KEEP_INVENTORY)) return;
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
