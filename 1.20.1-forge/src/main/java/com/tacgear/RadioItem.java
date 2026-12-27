package com.tacgear;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/** Рация: ПКМ передаёт метку всем с рацией на том же канале, Shift+ПКМ меняет канал. */
public class RadioItem extends Item {
    private static final int CHANNELS = 8;

    public RadioItem() {
        super(new Properties().stacksTo(1));
    }

    public static int channel(ItemStack stack) {
        return stack.hasTag() ? Math.floorMod(stack.getTag().getInt("channel"), CHANNELS) : 0;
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // ПКМ открывает меню, Shift+ПКМ отмечает точку, на которую смотрим
        if (!player.isShiftKeyDown()) {
            if (level.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.tacgear.client.RadioScreen.open(hand));
            return InteractionResultHolder.success(stack);
        }
        if (!level.isClientSide) send((ServerPlayer) player, stack, true);
        return InteractionResultHolder.success(stack);
    }

    /** Кому слышно: тот же канал, а если список своих не пуст, то только им (и себе). */
    public static boolean hears(ServerPlayer from, ItemStack radio, ServerPlayer to) {
        if (!listens(to, channel(radio))) return false;
        ListTag friends = friends(radio);
        return to == from || friends.isEmpty() || friends.contains(StringTag.valueOf(to.getStringUUID()));
    }

    public static ListTag friends(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getList("friends", Tag.TAG_STRING) : new ListTag();
    }

    /** action: 0 канал вперёд, 1 канал назад, 2 передать свои координаты, 3 добавить или убрать игрока. */
    static void action(ServerPlayer player, InteractionHand hand, int action, String id) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof RadioItem radio)) return;
        if (action == 0 || action == 1) {
            stack.getOrCreateTag().putInt("channel", Math.floorMod(channel(stack) + (action == 0 ? 1 : -1), CHANNELS));
        } else if (action == 2) {
            if (!player.getCooldowns().isOnCooldown(radio)) radio.send(player, stack, false);
        } else if (action == 3) {
            ListTag list = friends(stack);
            if (!list.remove(StringTag.valueOf(id)) && list.size() < 32) list.add(StringTag.valueOf(id));
            stack.getOrCreateTag().put("friends", list);
        }
    }

    private void send(ServerPlayer player, ItemStack stack, boolean look) {
        HitResult hit = player.pick(160, 1, false);
        boolean target = look && hit.getType() == HitResult.Type.BLOCK && hit.getLocation().distanceTo(player.getEyePosition()) > 8;
        BlockPos at = target ? BlockPos.containing(hit.getLocation()) : player.blockPosition();
        int channel = channel(stack);
        ServerLevel server = player.serverLevel();
        for (ServerPlayer other : server.players()) {
            if (!hears(player, stack, other)) continue;
            int distance = (int) Math.sqrt(other.blockPosition().distSqr(at));
            other.sendSystemMessage(Component.translatable(target ? "message.tacgear.radio.target" : "message.tacgear.radio.here",
                    channel + 1, player.getDisplayName(), at.getX(), at.getY(), at.getZ(), distance)
                    .withStyle(ChatFormatting.GREEN));
            server.playSound(null, other.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4f, 0.6f);
            for (int i = 1; i < 24; i++)
                server.sendParticles(other, ParticleTypes.END_ROD, true, at.getX() + 0.5, at.getY() + i * 0.7,
                        at.getZ() + 0.5, 1, 0, 0, 0, 0);
        }
        player.getCooldowns().addCooldown(this, 40);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("message.tacgear.radio.channel", channel(stack) + 1).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.tacgear.radio").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(com.tacgear.client.CampRender.item("radio"));
    }
}
