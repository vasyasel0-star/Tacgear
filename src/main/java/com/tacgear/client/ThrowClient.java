package com.tacgear.client;

import com.tacgear.Network;
import com.tacgear.TacGear;
import com.tacgear.ThrowingItem;
import com.tacgear.core.GearAnim;
import com.tacgear.core.ThrowAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Управление как в RDR 2: зажал клавишу броска — прицелился, нажал атаку — метнул, отпустил — убрал замах.
 * Здесь же удары в ближнем бою и позы игроков.
 */
@Mod.EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ThrowClient {
    private ThrowClient() {}

    private static final class State {
        boolean aiming, axe;
        float aim, lastAim;
        /** Тики броска или -1. */
        int toss = -1;
        int strike = -1000, variant = 1, held;
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();
    /** Слот, из которого начат бросок. */
    private static int tossSlot;

    private static State state(Player p) {
        return STATES.computeIfAbsent(p, key -> new State());
    }

    /** Состояние чужого игрока с сервера: 0 опустил, 1 целится, 2 бросает. */
    public static void receive(int entity, int action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(entity) instanceof Player p) || p == mc.player) return;
        State s = state(p);
        s.aiming = action == 1;
        if (action == 2) s.toss = 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        if (event.phase == TickEvent.Phase.START) {
            input(mc, mc.player);
            return;
        }
        for (Player p : mc.level.players()) update(mc, p);
    }

    /** До того как игра обработает клавиши: забираем щелчок атаки, чтобы он стал броском. */
    private static void input(Minecraft mc, LocalPlayer p) {
        State s = state(p);
        boolean can = mc.screen == null && !p.isSpectator() && p.getMainHandItem().getItem() instanceof ThrowingItem;
        boolean aiming = can && s.toss < 0 && ModClientEvents.THROW_KEY.isDown();
        if (s.aiming && can) {
            while (mc.options.keyAttack.consumeClick()) {
                if (s.toss < 0 && !p.getCooldowns().isOnCooldown(p.getMainHandItem().getItem())) {
                    s.toss = 0;
                    aiming = false;
                    tossSlot = p.getInventory().selected;
                }
            }
        }
        if (aiming != s.aiming) {
            s.aiming = aiming;
            if (s.toss != 0) Network.throwAction(aiming ? 1 : 0);
        }
    }

    private static void update(Minecraft mc, Player p) {
        State s = state(p);
        boolean has = p.getMainHandItem().getItem() instanceof ThrowingItem;
        if (p.getMainHandItem().getItem() instanceof ThrowingItem item) {
            s.axe = item.axe;
            s.held++;
        } else {
            s.held = 0;
            s.strike = -1000;
        }
        s.lastAim = s.aim;
        s.aim = Math.max(0, Math.min(1, s.aim + (s.aiming || s.toss >= 0 ? 0.25f : -0.25f)));
        if (s.toss >= 0) {
            s.toss++;
            if (s.toss == ThrowAnim.RELEASE) {
                if (p == mc.player) {
                    // сменил предмет до того, как оружие ушло из руки: бросок отменяется
                    if (!has || mc.player.getInventory().selected != tossSlot) {
                        s.toss = -1;
                        Network.throwAction(0);
                        return;
                    }
                    Network.throwAction(2);
                }
                s.held = 0;
                mc.level.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), SoundEvents.TRIDENT_THROW,
                        SoundSource.PLAYERS, 0.6f, s.axe ? 1.0f : 1.5f, false);
            }
            if (s.toss >= ThrowAnim.THROW_TICKS) {
                s.toss = -1;
                s.aim = s.lastAim = 0;
            }
            return;
        }
        if (!has) return;
        // ближний бой: два удара чередуются; пока рубим блок, топор работает сверху вниз
        boolean chopping = p == mc.player && mc.gameMode != null && mc.gameMode.isDestroying();
        float length = s.axe ? ThrowAnim.AXE_TICKS : ThrowAnim.KNIFE_TICKS;
        if ((p.swinging && p.swingTime <= 0 || chopping) && p.tickCount - s.strike >= length) {
            s.variant = chopping ? 1 : p.tickCount - s.strike > 30 ? 0 : s.variant ^ 1;
            s.strike = p.tickCount;
            mc.level.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 0.35f, s.axe ? 0.8f : 1.6f, false);
        }
    }

    private static float strike(Player p, State s, float partial) {
        float t = (p.tickCount - s.strike + partial) / (s.axe ? ThrowAnim.AXE_TICKS : ThrowAnim.KNIFE_TICKS);
        return t >= 0 && t < 1 ? t : -1;
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isInvisible() || event.getHand() != InteractionHand.MAIN_HAND) return;
        State s = STATES.get(p);
        if (s == null) return;
        boolean has = event.getItemStack().getItem() instanceof ThrowingItem;
        // последний брошенный: дорисовываем пустую руку, пока не кончится взмах
        if (!has && !(s.toss >= 0 && event.getItemStack().isEmpty())) return;
        event.setCanceled(true);
        float partial = event.getPartialTick();
        float t = strike(p, s, partial);
        float[] v;
        boolean weapon = has;
        if (s.toss >= 0) {
            v = ThrowAnim.toss(s.axe, s.toss + partial);
            weapon = has && s.toss < ThrowAnim.RELEASE;
        } else {
            float aim = s.lastAim + (s.aim - s.lastAim) * partial;
            v = aim > 0 ? ThrowAnim.aim(s.axe, aim) : t >= 0 ? ThrowAnim.strike(s.axe, s.variant, t) : ThrowAnim.rest(s.axe);
        }
        float down = s.toss >= 0 ? 0 : (1 - GearAnim.smooth((s.held + partial) / 6)) * 0.6f;
        v[1] -= down;
        ThrowRender.hand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), p,
                p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1, v, s.axe, weapon);
    }

    /** Поза третьего лица. */
    static void pose(LivingEntity entity, HumanoidModel<?> model, float partial) {
        if (!(entity instanceof Player p)) return;
        State s = STATES.get(p);
        if (s == null || p.isSleeping() || p.isSwimming() || p.isFallFlying()) return;
        boolean has = p.getMainHandItem().getItem() instanceof ThrowingItem;
        float aim = s.lastAim + (s.aim - s.lastAim) * partial;
        float t = has ? strike(p, s, partial) : -1;
        float[] k;
        if (s.toss >= 0 || has && aim > 0) {
            k = new float[]{ThrowAnim.bodyThrow(aim, s.toss < 0 ? -1 : s.toss + partial), 0.1f, 0};
        } else if (t >= 0) {
            k = ThrowAnim.bodyStrike(s.axe, s.variant, t);
        } else {
            return;
        }
        boolean right = p.getMainArm() == HumanoidArm.RIGHT;
        ArmPoses.thrower(k);
        if (right) model.rightArmPose = ArmPoses.THROWER;
        else model.leftArmPose = ArmPoses.THROWER;
    }

    private static boolean aiming() {
        Player p = Minecraft.getInstance().player;
        State s = p == null ? null : STATES.get(p);
        return s != null && (s.aiming || s.toss >= 0);
    }

    /** Пока целимся, атака не бьёт и не ломает блоки. */
    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && aiming()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    /** Как в RDR 2: с поднятым оружием идём медленнее и не бежим. */
    @SubscribeEvent
    public static void move(MovementInputUpdateEvent event) {
        if (!aiming()) return;
        event.getInput().leftImpulse *= 0.6f;
        event.getInput().forwardImpulse *= 0.6f;
        event.getEntity().setSprinting(false);
    }

    /** Лёгкое приближение при прицеливании. */
    @SubscribeEvent
    public static void fov(ComputeFovModifierEvent event) {
        State s = STATES.get(event.getPlayer());
        if (s != null && s.aim > 0) event.setNewFovModifier(event.getNewFovModifier() * (1 - 0.15f * s.aim));
    }

    /** Вместо перекрестия точка прицела и остаток в руке. */
    @SubscribeEvent
    public static void crosshair(RenderGuiOverlayEvent.Pre event) {
        if (!aiming() || !event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id())) return;
        event.setCanceled(true);
        Minecraft mc = Minecraft.getInstance();
        GuiGraphics g = event.getGuiGraphics();
        int x = event.getWindow().getGuiScaledWidth() / 2, y = event.getWindow().getGuiScaledHeight() / 2;
        g.fill(x - 2, y - 2, x + 2, y + 2, 0x90000000);
        g.fill(x - 1, y - 1, x + 1, y + 1, 0xFFFFFFFF);
        if (mc.player.getMainHandItem().getItem() instanceof ThrowingItem)
            g.drawString(mc.font, "x" + mc.player.getMainHandItem().getCount(), x + 9, y + 6, 0xFFFFFFFF);
    }
}
