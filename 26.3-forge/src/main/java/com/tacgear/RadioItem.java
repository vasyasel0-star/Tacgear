package com.tacgear;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

import java.util.function.Consumer;

/** Рация: ПКМ передаёт метку всем с рацией на том же канале, Shift+ПКМ меняет канал. */
public class RadioItem extends Item {
    private static final int CHANNELS = 8;

    public RadioItem() {
        super(new Properties().setId(TacGear.itemKey("radio")).stacksTo(1));
    }

    public static int channel(ItemStack stack) {
        return Tags.has(stack) ? Math.floorMod(Tags.get(stack).getIntOr("channel", 0), CHANNELS) : 0;
    }

    private static boolean listens(Player player, int channel) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack s = inventory.getItem(i);
            if (s.getItem() instanceof RadioItem && channel(s) == channel) return true;
        }
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            if (level.isClientSide()) com.tacgear.client.ClientHandlers.radio(hand);
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) send((ServerPlayer) player, stack, true);
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    /** Кому слышно: тот же канал, а если список своих не пуст, то только им (и себе). */
    public static boolean hears(ServerPlayer from, ItemStack radio, ServerPlayer to) {
        if (!listens(to, channel(radio))) return false;
        ListTag friends = friends(radio);
        return to == from || friends.isEmpty() || friends.contains(StringTag.valueOf(to.getStringUUID()));
    }

    public static ListTag friends(ItemStack stack) {
        return Tags.has(stack) ? Tags.get(stack).getListOrEmpty("friends") : new ListTag();
    }

    /** action: 0 канал вперёд, 1 канал назад, 2 передать свои координаты, 3 добавить или убрать игрока. */
    static void action(ServerPlayer player, InteractionHand hand, int action, String id) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof RadioItem radio)) return;
        if (action == 0 || action == 1) {
            Tags.edit(stack, t -> t.putInt("channel", Math.floorMod(channel(stack) + (action == 0 ? 1 : -1), CHANNELS)));
        } else if (action == 2) {
            if (!player.getCooldowns().isOnCooldown(stack)) radio.send(player, stack, false);
        } else if (action == 3) {
            ListTag list = friends(stack);
            if (!list.remove(StringTag.valueOf(id)) && list.size() < 32) list.add(StringTag.valueOf(id));
            Tags.edit(stack, t -> t.put("friends", list));
        }
    }

    private void send(ServerPlayer player, ItemStack stack, boolean look) {
        HitResult hit = player.pick(160, 1, false);
        boolean target = look && hit.getType() == HitResult.Type.BLOCK && hit.getLocation().distanceTo(player.getEyePosition()) > 8;
        BlockPos at = target ? BlockPos.containing(hit.getLocation()) : player.blockPosition();
        int channel = channel(stack);
        ServerLevel server = (ServerLevel) player.level();
        for (ServerPlayer other : server.players()) {
            if (!hears(player, stack, other)) continue;
            int distance = (int) Math.sqrt(other.blockPosition().distSqr(at));
            other.sendSystemMessage(Component.translatable(target ? "message.tacgear.radio.target" : "message.tacgear.radio.here",
                    channel + 1, player.getDisplayName(), at.getX(), at.getY(), at.getZ(), distance)
                    .withStyle(ChatFormatting.GREEN));
            server.playSound(null, other.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4f, 0.6f);
            for (int i = 1; i < 24; i++)
                server.sendParticles(other, ParticleTypes.END_ROD, true, true, at.getX() + 0.5, at.getY() + i * 0.7,
                        at.getZ() + 0.5, 1, 0, 0, 0, 0);
        }
        player.getCooldowns().addCooldown(stack, 40);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("message.tacgear.radio.channel", channel(stack) + 1).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("tooltip.tacgear.radio").withStyle(ChatFormatting.DARK_GRAY));
    }
}
