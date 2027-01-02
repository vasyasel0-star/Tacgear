package com.tacgear;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Simple Voice Chat: с рацией в руке ваш голос слышат свои на канале на любом расстоянии. */
@ForgeVoicechatPlugin
public class RadioVoice implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return TacGear.ID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::microphone);
    }

    private void microphone(MicrophonePacketEvent event) {
        VoicechatConnection from = event.getSenderConnection();
        if (from == null || !(from.getPlayer().getPlayer() instanceof ServerPlayer sender)) return;
        ItemStack radio = sender.getMainHandItem().getItem() instanceof RadioItem
                ? sender.getMainHandItem() : sender.getOffhandItem();
        if (!(radio.getItem() instanceof RadioItem)) return;
        VoicechatServerApi api = event.getVoicechat();
        for (ServerPlayer other : sender.level().getServer().getPlayerList().getPlayers()) {
            if (other == sender || !RadioItem.hears(sender, radio, other)) continue;
            VoicechatConnection to = api.getConnectionOf(other.getUUID());
            if (to != null) api.sendStaticSoundPacketTo(to, event.getPacket().staticSoundPacketBuilder().build());
        }
    }
}
