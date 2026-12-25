package com.tacgear;

import com.tacgear.core.Designs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class Network {
    private Network() {}

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TacGear.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    private record ToggleGoggles() {}

    private record SetStyle(int slot, String camo, int shape) {}

    static void register() {
        CHANNEL.registerMessage(1, SetStyle.class, (msg, buf) -> {
            buf.writeVarInt(msg.slot());
            buf.writeUtf(msg.camo(), 64);
            buf.writeVarInt(msg.shape());
        }, buf -> new SetStyle(buf.readVarInt(), buf.readUtf(64), buf.readVarInt()), (msg, context) -> {
            context.get().enqueueWork(() -> style(context.get().getSender(), msg));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(0, ToggleGoggles.class, (msg, buf) -> {}, buf -> new ToggleGoggles(), (msg, context) -> {
            context.get().enqueueWork(() -> toggle(context.get().getSender()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void toggleGoggles() {
        CHANNEL.sendToServer(new ToggleGoggles());
    }

    public static void setStyle(int slot, String camo, int shape) {
        CHANNEL.sendToServer(new SetStyle(slot, camo, shape));
    }

    private static void style(ServerPlayer player, SetStyle msg) {
        if (player == null || msg.slot() < 0 || msg.slot() >= player.getInventory().getContainerSize()) return;
        ItemStack stack = player.getInventory().getItem(msg.slot());
        if (!(stack.getItem() instanceof BackpackItem) || !BackpackItem.isCamo(msg.camo())) return;
        BackpackItem.setStyle(stack, msg.camo(), Math.floorMod(msg.shape(), BackpackItem.SHAPES));
    }

    private static void toggle(ServerPlayer player) {
        if (player == null) return;
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof TacArmorItem item) || !Designs.hasThermal(item.set)) return;
        boolean down = !head.getOrCreateTag().getBoolean(TacArmorItem.GOGGLES_TAG);
        head.getOrCreateTag().putBoolean(TacArmorItem.GOGGLES_TAG, down);
        player.level().playSound(null, player.blockPosition(),
                down ? SoundEvents.ARMOR_EQUIP_IRON : SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8f, 1.6f);
    }
}
