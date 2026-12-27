package com.tacgear;

import com.tacgear.core.Designs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;



public final class Network {
    private Network() {}

    private record ToggleGoggles() implements CustomPacketPayload {
        static final Type<ToggleGoggles> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "toggle_goggles"));
        static final StreamCodec<RegistryFriendlyByteBuf, ToggleGoggles> CODEC = StreamCodec.of(
                (buf, m) -> {  }, buf -> new ToggleGoggles());

        @Override
        public Type<ToggleGoggles> type() { return TYPE; }
    }

    private record ToggleLamp() implements CustomPacketPayload {
        static final Type<ToggleLamp> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "toggle_lamp"));
        static final StreamCodec<RegistryFriendlyByteBuf, ToggleLamp> CODEC = StreamCodec.of(
                (buf, m) -> {  }, buf -> new ToggleLamp());

        @Override
        public Type<ToggleLamp> type() { return TYPE; }
    }

    private record Chute(int entity, boolean open) implements CustomPacketPayload {
        static final Type<Chute> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "chute"));
        static final StreamCodec<RegistryFriendlyByteBuf, Chute> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); buf.writeBoolean(m.open()); }, buf -> new Chute(buf.readVarInt(), buf.readBoolean()));

        @Override
        public Type<Chute> type() { return TYPE; }
    }

    /** Окружающим: у этого игрока раскрылся или сложился парашют. */
    static void chute(ServerPlayer player, boolean open) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Chute(player.getId(), open));
    }

    /** Клик по слоту спины. Стак из пакета учитывается только в креативе. */
    /** Клиент нажал клавишу парашюта. */
    private record OpenChute() implements CustomPacketPayload {
        static final Type<OpenChute> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "open_chute"));
        static final StreamCodec<RegistryFriendlyByteBuf, OpenChute> CODEC = StreamCodec.of(
                (buf, m) -> {  }, buf -> new OpenChute());

        @Override
        public Type<OpenChute> type() { return TYPE; }
    }

    public static void openChute() {
        PacketDistributor.sendToServer(new OpenChute());
    }

    private static void openChute(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (Abilities.deploy(player)) {
            chute(player, true);
            player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_ELYTRA.value(),
                    net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.7f);
        } else if (!Abilities.chuteOpen(player)) {
            // сервер не согласен: клиент тоже складывает купол
            PacketDistributor.sendToPlayer(player, new Chute(player.getId(), false));
        }
    }

    private record ClickBack(ItemStack creativeCarried) implements CustomPacketPayload {
        static final Type<ClickBack> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "click_back"));
        static final StreamCodec<RegistryFriendlyByteBuf, ClickBack> CODEC = StreamCodec.of(
                (buf, m) -> { ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, m.creativeCarried()); }, buf -> new ClickBack(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));

        @Override
        public Type<ClickBack> type() { return TYPE; }
    }

    private record SyncBack(int entity, ItemStack bag) implements CustomPacketPayload {
        static final Type<SyncBack> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "sync_back"));
        static final StreamCodec<RegistryFriendlyByteBuf, SyncBack> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, m.bag()); }, buf -> new SyncBack(buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)));

        @Override
        public Type<SyncBack> type() { return TYPE; }
    }

    private record SetStyle(int slot, String camo, int shape) implements CustomPacketPayload {
        static final Type<SetStyle> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "set_style"));
        static final StreamCodec<RegistryFriendlyByteBuf, SetStyle> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.slot()); buf.writeUtf(m.camo(), 64); buf.writeVarInt(m.shape()); }, buf -> new SetStyle(buf.readVarInt(), buf.readUtf(64), buf.readVarInt()));

        @Override
        public Type<SetStyle> type() { return TYPE; }
    }

    private record Radio(boolean offhand, int action, String id) implements CustomPacketPayload {
        static final Type<Radio> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "radio"));
        static final StreamCodec<RegistryFriendlyByteBuf, Radio> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeBoolean(m.offhand()); buf.writeVarInt(m.action()); buf.writeUtf(m.id(), 40); }, buf -> new Radio(buf.readBoolean(), buf.readVarInt(), buf.readUtf(40)));

        @Override
        public Type<Radio> type() { return TYPE; }
    }

    public static void radio(boolean offhand, int action, String id) {
        PacketDistributor.sendToServer(new Radio(offhand, action, id));
    }

    /** Клиент: 0 опустил, 1 целится, 2 метнул. */
    private record ThrowAction(int action) implements CustomPacketPayload {
        static final Type<ThrowAction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "throw_action"));
        static final StreamCodec<RegistryFriendlyByteBuf, ThrowAction> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.action()); }, buf -> new ThrowAction(buf.readVarInt()));

        @Override
        public Type<ThrowAction> type() { return TYPE; }
    }

    private record ThrowPose(int entity, int action) implements CustomPacketPayload {
        static final Type<ThrowPose> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "throw_pose"));
        static final StreamCodec<RegistryFriendlyByteBuf, ThrowPose> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); buf.writeVarInt(m.action()); }, buf -> new ThrowPose(buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<ThrowPose> type() { return TYPE; }
    }

    public static void throwAction(int action) {
        PacketDistributor.sendToServer(new ThrowAction(action));
    }

    private static void throwing(ServerPlayer player, int action) {
        if (player == null || !player.isAlive() || player.isSpectator() || action < 0 || action > 2) return;
        if (action == 2) {
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ThrowingItem item) || player.getCooldowns().isOnCooldown(item)) return;
            ThrownWeapon weapon = new ThrownWeapon(player.level(), player, stack, player.getInventory().selected);
            weapon.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, item.axe ? 1.55f : 1.95f, 0.4f);
            weapon.pickup = player.getAbilities().instabuild
                    ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
            player.level().addFreshEntity(weapon);
            player.getCooldowns().addCooldown(item, 6);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        PacketDistributor.sendToPlayersTrackingEntity(player, new ThrowPose(player.getId(), action));
    }

    /** Клиент: выдернуть воткнутый нож или топор. */
    private record PickWeapon(int entity) implements CustomPacketPayload {
        static final Type<PickWeapon> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TacGear.ID, "pick_weapon"));
        static final StreamCodec<RegistryFriendlyByteBuf, PickWeapon> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.entity()); }, buf -> new PickWeapon(buf.readVarInt()));

        @Override
        public Type<PickWeapon> type() { return TYPE; }
    }

    public static void pickWeapon(int entity) {
        PacketDistributor.sendToServer(new PickWeapon(entity));
    }

    private static void pick(ServerPlayer player, int id) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (player.level().getEntity(id) instanceof ThrownWeapon weapon && weapon.isPickable()
                && weapon.distanceToSqr(player.getEyePosition()) < 36) weapon.playerTouch(player);
    }

    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("8");
        r.playToServer(PickWeapon.TYPE, PickWeapon.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> pick((ServerPlayer) ctx.player(), msg.entity())));
        r.playToServer(OpenChute.TYPE, OpenChute.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> openChute((ServerPlayer) ctx.player())));
        r.playToClient(Chute.TYPE, Chute.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.tacgear.client.BackSlot.chute(msg.entity(), msg.open())));
        r.playToServer(ThrowAction.TYPE, ThrowAction.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> throwing((ServerPlayer) ctx.player(), msg.action())));
        r.playToClient(ThrowPose.TYPE, ThrowPose.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.tacgear.client.ThrowClient.receive(msg.entity(), msg.action())));
        r.playToServer(Radio.TYPE, Radio.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> RadioItem.action((ServerPlayer) ctx.player(),
                msg.offhand() ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND,
                msg.action(), msg.id())));
        r.playToServer(ToggleLamp.TYPE, ToggleLamp.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> lamp((ServerPlayer) ctx.player())));
        r.playToServer(ClickBack.TYPE, ClickBack.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> clickBack((ServerPlayer) ctx.player(), msg)));
        r.playToClient(SyncBack.TYPE, SyncBack.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.tacgear.client.BackSlot.receive(msg.entity(), msg.bag())));
        r.playToServer(SetStyle.TYPE, SetStyle.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> style((ServerPlayer) ctx.player(), msg)));
        r.playToServer(ToggleGoggles.TYPE, ToggleGoggles.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> toggle((ServerPlayer) ctx.player())));
    }

    public static void toggleGoggles() {
        PacketDistributor.sendToServer(new ToggleGoggles());
    }

    public static void toggleLamp() {
        PacketDistributor.sendToServer(new ToggleLamp());
    }

    private static void lamp(ServerPlayer player) {
        if (player == null) return;
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof TacArmorItem item) || !Designs.hasLamp(item.set)) return;
        boolean on = !com.tacgear.Tags.get(head).getBoolean(TacArmorItem.LAMP_TAG);
        com.tacgear.Tags.edit(head, t -> t.putBoolean(TacArmorItem.LAMP_TAG, on));
        player.level().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5f, on ? 1.6f : 1.2f);
    }

    public static void setStyle(int slot, String camo, int shape) {
        PacketDistributor.sendToServer(new SetStyle(slot, camo, shape));
    }

    public static void clickBack(ItemStack creativeCarried) {
        PacketDistributor.sendToServer(new ClickBack(creativeCarried));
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

    /** Себе — с содержимым, окружающим — только внешний вид. */
    static void syncBack(ServerPlayer player) {
        sendBack(player, player);
        PacketDistributor.sendToPlayersTrackingEntity(player, new SyncBack(player.getId(), look(player)));
    }

    static void sendBack(ServerPlayer to, ServerPlayer owner) {
        PacketDistributor.sendToPlayer(to, new SyncBack(owner.getId(), to == owner ? Back.get(owner) : look(owner)));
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
        boolean down = !com.tacgear.Tags.get(head).getBoolean(TacArmorItem.GOGGLES_TAG);
        com.tacgear.Tags.edit(head, t -> t.putBoolean(TacArmorItem.GOGGLES_TAG, down));
        player.level().playSound(null, player.blockPosition(),
                down ? SoundEvents.ARMOR_EQUIP_IRON.value() : SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.8f, 1.6f);
    }
}
