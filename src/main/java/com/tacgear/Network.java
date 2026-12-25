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

    static void register() {
        CHANNEL.registerMessage(0, ToggleGoggles.class, (msg, buf) -> {}, buf -> new ToggleGoggles(), (msg, context) -> {
            context.get().enqueueWork(() -> toggle(context.get().getSender()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void toggleGoggles() {
        CHANNEL.sendToServer(new ToggleGoggles());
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
