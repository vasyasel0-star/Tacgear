package com.tacgear;

import com.tacgear.core.Designs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class Network {
    private Network() {}

    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Identifier.fromNamespaceAndPath(TacGear.ID, "main"))
            .networkProtocolVersion(8)
            .simpleChannel();

    private record ToggleGoggles() {
        static final StreamCodec<RegistryFriendlyByteBuf, ToggleGoggles> CODEC = StreamCodec.of(
                (buf, m) -> {}, buf -> new ToggleGoggles());
    }

    private record ToggleLamp() {
        static final StreamCodec<RegistryFriendlyByteBuf, ToggleLamp> CODEC = StreamCodec.of(
                (buf, m) -> {}, buf -> new ToggleLamp());
    }

    private record Chute(int entity, boolean open) {
        static final StreamCodec<RegistryFriendlyByteBuf, Chute> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); buf.writeBoolean(m.open()); },
                buf -> new Chute(buf.readVarInt(), buf.readBoolean()));
    }

    static void chute(ServerPlayer player, boolean open) {
        CHANNEL.send(new Chute(player.getId(), open), PacketDistributor.TRACKING_ENTITY_AND_SELF.with(player));
    }

    private record OpenChute() {
        static final StreamCodec<RegistryFriendlyByteBuf, OpenChute> CODEC = StreamCodec.of(
                (buf, m) -> {}, buf -> new OpenChute());
    }

    public static void openChute() {
        CHANNEL.send(new OpenChute(), PacketDistributor.SERVER.noArg());
    }

    private static void openChute(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (Abilities.deploy(player)) {
            chute(player, true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA.value(),
                    SoundSource.PLAYERS, 1, 0.7f);
        } else if (!Abilities.chuteOpen(player)) {
            CHANNEL.send(new Chute(player.getId(), false), PacketDistributor.PLAYER.with(player));
        }
    }

    private record ClickBack(ItemStack creativeCarried) {
        static final StreamCodec<RegistryFriendlyByteBuf, ClickBack> CODEC = StreamCodec.of(
                (buf, m) -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, m.creativeCarried()),
                buf -> new ClickBack(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));
    }

    private record SyncBack(int entity, ItemStack bag) {
        static final StreamCodec<RegistryFriendlyByteBuf, SyncBack> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, m.bag()); },
                buf -> new SyncBack(buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));
    }

    private record SetStyle(int slot, String camo, int shape) {
        static final StreamCodec<RegistryFriendlyByteBuf, SetStyle> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.slot()); buf.writeUtf(m.camo(), 64); buf.writeVarInt(m.shape()); },
                buf -> new SetStyle(buf.readVarInt(), buf.readUtf(64), buf.readVarInt()));
    }

    private record Radio(boolean offhand, int action, String id) {
        static final StreamCodec<RegistryFriendlyByteBuf, Radio> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeBoolean(m.offhand()); buf.writeVarInt(m.action()); buf.writeUtf(m.id(), 40); },
                buf -> new Radio(buf.readBoolean(), buf.readVarInt(), buf.readUtf(40)));
    }

    public static void radio(boolean offhand, int action, String id) {
        CHANNEL.send(new Radio(offhand, action, id), PacketDistributor.SERVER.noArg());
    }

    private record ThrowAction(int action) {
        static final StreamCodec<RegistryFriendlyByteBuf, ThrowAction> CODEC = StreamCodec.of(
                (buf, m) -> buf.writeVarInt(m.action()),
                buf -> new ThrowAction(buf.readVarInt()));
    }

    private record ThrowPose(int entity, int action) {
        static final StreamCodec<RegistryFriendlyByteBuf, ThrowPose> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); buf.writeVarInt(m.action()); },
                buf -> new ThrowPose(buf.readVarInt(), buf.readVarInt()));
    }

    public static void throwAction(int action) {
        CHANNEL.send(new ThrowAction(action), PacketDistributor.SERVER.noArg());
    }

    private static void throwing(ServerPlayer player, int action) {
        if (player == null || !player.isAlive() || player.isSpectator() || action < 0 || action > 2) return;
        if (action == 2) {
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ThrowingItem item) || player.getCooldowns().isOnCooldown(stack)) return;
            ThrownWeapon weapon = new ThrownWeapon(player.level(), player, stack, player.getInventory().getSelectedSlot());
            weapon.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, item.axe ? 1.55f : 1.95f, 0.4f);
            weapon.pickup = player.getAbilities().instabuild
                    ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
            player.level().addFreshEntity(weapon);
            player.getCooldowns().addCooldown(stack, 6);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        CHANNEL.send(new ThrowPose(player.getId(), action), PacketDistributor.TRACKING_ENTITY.with(player));
    }

    private record PickWeapon(int entity) {
        static final StreamCodec<RegistryFriendlyByteBuf, PickWeapon> CODEC = StreamCodec.of(
                (buf, m) -> buf.writeVarInt(m.entity()),
                buf -> new PickWeapon(buf.readVarInt()));
    }

    public static void pickWeapon(int entity) {
        CHANNEL.send(new PickWeapon(entity), PacketDistributor.SERVER.noArg());
    }

    private static void pick(ServerPlayer player, int id) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (player.level().getEntity(id) instanceof ThrownWeapon weapon && weapon.isPickable()
                && weapon.distanceToSqr(player.getEyePosition()) < 36) weapon.playerTouch(player);
    }

    static void register() {
        CHANNEL.messageBuilder(PickWeapon.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(PickWeapon.CODEC)
                .consumerMainThread((msg, ctx) -> pick(ctx.getSender(), msg.entity()))
                .add();
        CHANNEL.messageBuilder(OpenChute.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(OpenChute.CODEC)
                .consumerMainThread((msg, ctx) -> openChute(ctx.getSender()))
                .add();
        CHANNEL.messageBuilder(Chute.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(Chute.CODEC)
                .consumerMainThread((msg, ctx) -> com.tacgear.client.ClientHandlers.chute(msg.entity(), msg.open()))
                .add();
        CHANNEL.messageBuilder(ThrowAction.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(ThrowAction.CODEC)
                .consumerMainThread((msg, ctx) -> throwing(ctx.getSender(), msg.action()))
                .add();
        CHANNEL.messageBuilder(ThrowPose.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(ThrowPose.CODEC)
                .consumerMainThread((msg, ctx) -> com.tacgear.client.ClientHandlers.toss(msg.entity(), msg.action()))
                .add();
        CHANNEL.messageBuilder(Radio.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(Radio.CODEC)
                .consumerMainThread((msg, ctx) -> RadioItem.action(ctx.getSender(),
                        msg.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND,
                        msg.action(), msg.id()))
                .add();
        CHANNEL.messageBuilder(ToggleLamp.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(ToggleLamp.CODEC)
                .consumerMainThread((msg, ctx) -> lamp(ctx.getSender()))
                .add();
        CHANNEL.messageBuilder(ClickBack.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(ClickBack.CODEC)
                .consumerMainThread((msg, ctx) -> clickBack(ctx.getSender(), msg))
                .add();
        CHANNEL.messageBuilder(SyncBack.class, NetworkDirection.PLAY_TO_CLIENT)
                .codec(SyncBack.CODEC)
                .consumerMainThread((msg, ctx) -> com.tacgear.client.ClientHandlers.back(msg.entity(), msg.bag()))
                .add();
        CHANNEL.messageBuilder(SetStyle.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(SetStyle.CODEC)
                .consumerMainThread((msg, ctx) -> style(ctx.getSender(), msg))
                .add();
        CHANNEL.messageBuilder(ToggleGoggles.class, NetworkDirection.PLAY_TO_SERVER)
                .codec(ToggleGoggles.CODEC)
                .consumerMainThread((msg, ctx) -> toggle(ctx.getSender()))
                .add();
        CHANNEL.build();
    }

    public static void toggleGoggles() {
        CHANNEL.send(new ToggleGoggles(), PacketDistributor.SERVER.noArg());
    }

    public static void toggleLamp() {
        CHANNEL.send(new ToggleLamp(), PacketDistributor.SERVER.noArg());
    }

    private static void lamp(ServerPlayer player) {
        if (player == null) return;
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof TacArmorItem item) || !Designs.hasLamp(item.set)) return;
        boolean on = !Tags.get(head).getBooleanOr(TacArmorItem.LAMP_TAG, false);
        Tags.edit(head, t -> t.putBoolean(TacArmorItem.LAMP_TAG, on));
        player.level().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5f, on ? 1.6f : 1.2f);
    }

    public static void setStyle(int slot, String camo, int shape) {
        CHANNEL.send(new SetStyle(slot, camo, shape), PacketDistributor.SERVER.noArg());
    }

    public static void clickBack(ItemStack creativeCarried) {
        CHANNEL.send(new ClickBack(creativeCarried), PacketDistributor.SERVER.noArg());
    }

    private static void clickBack(ServerPlayer player, ClickBack msg) {
        if (player == null || !player.isAlive() || player.isSpectator() || player.containerMenu != player.inventoryMenu) return;
        boolean creative = player.isCreative();
        ItemStack carried = creative ? msg.creativeCarried() : player.inventoryMenu.getCarried();
        if (carried.isEmpty() || carried.getItem() instanceof BackpackItem || carried.getItem() instanceof ParachuteItem) {
            ItemStack old = Back.get(player);
            Back.set(player, carried.copy());
            if (!creative) {
                player.inventoryMenu.setCarried(old);
                player.inventoryMenu.broadcastChanges();
            }
        }
        syncBack(player);
    }

    static void syncBack(ServerPlayer player) {
        sendBack(player, player);
        CHANNEL.send(new SyncBack(player.getId(), look(player)), PacketDistributor.TRACKING_ENTITY.with(player));
    }

    static void sendBack(ServerPlayer to, ServerPlayer owner) {
        CHANNEL.send(new SyncBack(owner.getId(), to == owner ? Back.get(owner) : look(owner)), PacketDistributor.PLAYER.with(to));
    }

    private static ItemStack look(ServerPlayer player) {
        ItemStack bag = Back.get(player);
        if (bag.isEmpty()) return bag;
        if (bag.getItem() instanceof ParachuteItem)
            return ParachuteItem.styled(bag.getItem(), ParachuteItem.style(bag));
        ItemStack look = new ItemStack(TacGear.BACKPACK.get());
        BackpackItem.setStyle(look, BackpackItem.camo(bag), 0);
        return look;
    }

    private static void style(ServerPlayer player, SetStyle msg) {
        if (player == null || !player.isCreative() || msg.slot() < 0 || msg.slot() >= player.getInventory().getContainerSize()) return;
        ItemStack stack = player.getInventory().getItem(msg.slot());
        if (!(stack.getItem() instanceof BackpackItem) || !BackpackItem.isCamo(msg.camo())) return;
        BackpackItem.setStyle(stack, msg.camo(), Math.floorMod(msg.shape(), BackpackItem.SHAPES));
    }

    private static void toggle(ServerPlayer player) {
        if (player == null) return;
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof TacArmorItem item) || !Designs.hasThermal(item.set)) return;
        boolean down = !Tags.get(head).getBooleanOr(TacArmorItem.GOGGLES_TAG, false);
        Tags.edit(head, t -> t.putBoolean(TacArmorItem.GOGGLES_TAG, down));
        player.level().playSound(null, player.blockPosition(),
                down ? SoundEvents.ARMOR_EQUIP_IRON.value() : SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.8f, 1.6f);
    }
}
