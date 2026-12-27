package com.tacgear;

import com.tacgear.core.Designs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.PacketDistributor;

import java.util.Optional;

public final class Network {
    private Network() {}

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TacGear.ID, "main"), () -> "8", "8"::equals, "8"::equals);

    private record ToggleGoggles() {}

    private record ToggleLamp() {}

    private record Chute(int entity, boolean open) {}

    /** Окружающим: у этого игрока раскрылся или сложился парашют. */
    static void chute(ServerPlayer player, boolean open) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Chute(player.getId(), open));
    }

    /** Клик по слоту спины. Стак из пакета учитывается только в креативе. */
    /** Клиент нажал клавишу парашюта. */
    private record OpenChute() {}

    public static void openChute() {
        CHANNEL.sendToServer(new OpenChute());
    }

    private static void openChute(ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (Abilities.deploy(player)) {
            chute(player, true);
            player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_ELYTRA,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.7f);
        } else if (!Abilities.chuteOpen(player)) {
            // сервер не согласен: клиент тоже складывает купол
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Chute(player.getId(), false));
        }
    }

    private record ClickBack(ItemStack creativeCarried) {}

    private record SyncBack(int entity, ItemStack bag) {}

    private record SetStyle(int slot, String camo, int shape) {}

    private record Radio(boolean offhand, int action, String id) {}

    public static void radio(boolean offhand, int action, String id) {
        CHANNEL.sendToServer(new Radio(offhand, action, id));
    }

    /** Клиент: 0 опустил, 1 целится, 2 метнул. */
    private record ThrowAction(int action) {}

    private record ThrowPose(int entity, int action) {}

    public static void throwAction(int action) {
        CHANNEL.sendToServer(new ThrowAction(action));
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
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), new ThrowPose(player.getId(), action));
    }

    /** Клиент: выдернуть воткнутый нож или топор. */
    private record PickWeapon(int entity) {}

    public static void pickWeapon(int entity) {
        CHANNEL.sendToServer(new PickWeapon(entity));
    }

    private static void pick(ServerPlayer player, int id) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (player.level().getEntity(id) instanceof ThrownWeapon weapon && weapon.isPickable()
                && weapon.distanceToSqr(player.getEyePosition()) < 36) weapon.playerTouch(player);
    }

    static void register() {
        CHANNEL.registerMessage(10, PickWeapon.class, (msg, buf) -> buf.writeVarInt(msg.entity()),
                buf -> new PickWeapon(buf.readVarInt()), (msg, context) -> {
            context.get().enqueueWork(() -> pick(context.get().getSender(), msg.entity()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(9, OpenChute.class, (msg, buf) -> {}, buf -> new OpenChute(), (msg, context) -> {
            context.get().enqueueWork(() -> openChute(context.get().getSender()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(8, Chute.class, (msg, buf) -> {
            buf.writeVarInt(msg.entity());
            buf.writeBoolean(msg.open());
        }, buf -> new Chute(buf.readVarInt(), buf.readBoolean()), (msg, context) -> {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.tacgear.client.BackSlot.chute(msg.entity(), msg.open())));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(6, ThrowAction.class, (msg, buf) -> buf.writeVarInt(msg.action()),
                buf -> new ThrowAction(buf.readVarInt()), (msg, context) -> {
            context.get().enqueueWork(() -> throwing(context.get().getSender(), msg.action()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(7, ThrowPose.class, (msg, buf) -> {
            buf.writeVarInt(msg.entity());
            buf.writeVarInt(msg.action());
        }, buf -> new ThrowPose(buf.readVarInt(), buf.readVarInt()), (msg, context) -> {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.tacgear.client.ThrowClient.receive(msg.entity(), msg.action())));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(5, Radio.class, (msg, buf) -> {
            buf.writeBoolean(msg.offhand());
            buf.writeVarInt(msg.action());
            buf.writeUtf(msg.id(), 40);
        }, buf -> new Radio(buf.readBoolean(), buf.readVarInt(), buf.readUtf(40)), (msg, context) -> {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null) RadioItem.action(player, msg.offhand() ? net.minecraft.world.InteractionHand.OFF_HAND
                        : net.minecraft.world.InteractionHand.MAIN_HAND, msg.action(), msg.id());
            });
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(4, ToggleLamp.class, (msg, buf) -> {}, buf -> new ToggleLamp(), (msg, context) -> {
            context.get().enqueueWork(() -> lamp(context.get().getSender()));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, ClickBack.class, (msg, buf) -> buf.writeItem(msg.creativeCarried()),
                buf -> new ClickBack(buf.readItem()), (msg, context) -> {
            context.get().enqueueWork(() -> clickBack(context.get().getSender(), msg));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3, SyncBack.class, (msg, buf) -> {
            buf.writeVarInt(msg.entity());
            buf.writeItem(msg.bag());
        }, buf -> new SyncBack(buf.readVarInt(), buf.readItem()), (msg, context) -> {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.tacgear.client.BackSlot.receive(msg.entity(), msg.bag())));
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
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

    public static void toggleLamp() {
        CHANNEL.sendToServer(new ToggleLamp());
    }

    private static void lamp(ServerPlayer player) {
        if (player == null) return;
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(head.getItem() instanceof TacArmorItem item) || !Designs.hasLamp(item.set)) return;
        boolean on = !head.getOrCreateTag().getBoolean(TacArmorItem.LAMP_TAG);
        head.getOrCreateTag().putBoolean(TacArmorItem.LAMP_TAG, on);
        player.level().playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.5f, on ? 1.6f : 1.2f);
    }

    public static void setStyle(int slot, String camo, int shape) {
        CHANNEL.sendToServer(new SetStyle(slot, camo, shape));
    }

    public static void clickBack(ItemStack creativeCarried) {
        CHANNEL.sendToServer(new ClickBack(creativeCarried));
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
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), new SyncBack(player.getId(), look(player)));
    }

    static void sendBack(ServerPlayer to, ServerPlayer owner) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> to),
                new SyncBack(owner.getId(), to == owner ? Back.get(owner) : look(owner)));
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
        boolean down = !head.getOrCreateTag().getBoolean(TacArmorItem.GOGGLES_TAG);
        head.getOrCreateTag().putBoolean(TacArmorItem.GOGGLES_TAG, down);
        player.level().playSound(null, player.blockPosition(),
                down ? SoundEvents.ARMOR_EQUIP_IRON : SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8f, 1.6f);
    }
}
