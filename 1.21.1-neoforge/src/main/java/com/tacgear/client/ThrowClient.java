package com.tacgear.client;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import com.tacgear.ModSounds;
import com.tacgear.Network;
import com.tacgear.TacGear;
import com.tacgear.ThrowingItem;
import com.tacgear.ThrownWeapon;
import com.tacgear.core.GearAnim;
import com.tacgear.core.ThrowAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Управление как в RDR 2: зажал клавишу броска — прицелился, нажал атаку — метнул, отпустил — убрал замах.
 * Здесь же удары в ближнем бою и позы игроков.
 */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ThrowClient {
    private ThrowClient() {}

    private static final class State {
        boolean aiming, axe;
        /** Щёлкнули атакой, пока нож ещё в воздухе: бросим, как только поймаем. */
        boolean queued;
        float aim, lastAim;
        /** Тики броска или -1. */
        int toss = -1;
        int strike = -1000, variant, held;
        /** Что задел текущий удар: 0 воздух, 1 тело, 2 дерево, 3 твёрдое. */
        int hit;
        ThrowingItem item;
        Vec3 point;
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
    public static void beforeTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        input(mc, mc.player);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        for (Player p : mc.level.players()) update(mc, p);
    }

    /** До того как игра обработает клавиши: забираем щелчок атаки, чтобы он стал броском. */
    private static void input(Minecraft mc, LocalPlayer p) {
        State s = state(p);
        boolean can = mc.screen == null && !p.isSpectator() && p.getMainHandItem().getItem() instanceof ThrowingItem;
        boolean aiming = can && s.toss < 0 && ModClientEvents.THROW_KEY.isDown();
        if (s.aiming && can) {
            while (mc.options.keyAttack.consumeClick()) s.queued = true;
            if (p.getCooldowns().isOnCooldown(p.getMainHandItem().getItem())) s.queued = false;
            if (s.queued && s.toss < 0 && (s.axe || s.aim >= 1)) {
                s.queued = false;
                s.toss = 0;
                aiming = false;
                tossSlot = p.getInventory().selected;
            }
        } else {
            s.queued = false;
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
            if (s.item != item) { // взяли в руку или сменили нож на топор
                s.held = 0;
                s.strike = -1000;
                s.item = item;
            }
            s.axe = item.axe;
            s.held++;
        } else {
            s.held = 0;
            s.strike = -1000;
            if (s.toss < 0) s.item = null;
        }
        s.lastAim = s.aim;
        float step = s.axe ? 0.25f : 1 / ThrowAnim.JUGGLE_TICKS;
        s.aim = Math.max(0, Math.min(1, s.aim + (s.aiming || s.toss >= 0 ? step : -step)));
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
                s.held = (int) ThrowAnim.DRAW_TICKS;
                sound(mc, p, ModSounds.WEAPON_THROW.get(), 1);
            }
            if (s.toss >= ThrowAnim.THROW_TICKS) {
                s.toss = -1;
                s.aim = s.lastAim = 0;
                s.held = 0; // достаём следующее
            }
            return;
        }
        if (!has) return;
        boolean chopping = p == mc.player && mc.gameMode != null && mc.gameMode.isDestroying();
        float length = ThrowAnim.length(s.axe, s.variant);
        if ((p.swinging && p.swingTime <= 0 || chopping) && p.tickCount - s.strike >= length - 1) start(mc, p, s, chopping);
        int age = p.tickCount - s.strike;
        length = ThrowAnim.length(s.axe, s.variant);
        if (age == Math.round(length * 0.28f))
            sound(mc, p, (s.axe ? ModSounds.AXE_SWING : ModSounds.KNIFE_SWING).get(), s.variant == 2 && s.axe ? 1 : 0.8f);
        if (age == impactTick(s)) impact(mc, p, s);
    }

    /** Новый удар: выбираем анимацию и запоминаем, во что целимся. */
    private static void start(Minecraft mc, Player p, State s, boolean chopping) {
        int gap = p.tickCount - s.strike;
        s.strike = p.tickCount;
        s.hit = 0;
        s.point = null;
        if (p == mc.player && mc.hitResult instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity target) {
            s.hit = 1;
            s.point = target.position().add(0, target.getBbHeight() * 0.65, 0);
        }
        BlockState block = target(mc, p);
        if (chopping && s.axe && block != null && block.is(BlockTags.MINEABLE_WITH_AXE)) s.variant = ThrowAnim.WOOD;
        else if (chopping && s.axe) s.variant = 2;
        else if (!s.axe) s.variant = gap < 28 && s.variant == 0 ? 1 : 0; // укол, потом обратный взмах
        else s.variant = gap < 28 && s.variant < 2 ? s.variant + 1 : 0;
    }

    private static BlockState target(Minecraft mc, Player p) {
        if (p != mc.player || !(mc.hitResult instanceof BlockHitResult b) || b.getType() != HitResult.Type.BLOCK)
            return null;
        return mc.level.getBlockState(b.getBlockPos());
    }

    private static int impactTick(State s) {
        return (int) Math.ceil(ThrowAnim.length(s.axe, s.variant) * ThrowAnim.IMPACT);
    }

    /** Момент попадания: звук и частицы. Отдачу камеры считает {@link #camera}. */
    private static void impact(Minecraft mc, Player p, State s) {
        BlockState block = target(mc, p);
        if (s.hit == 1) {
            for (int i = 0; i < 10; i++)
                mc.level.addParticle(ParticleTypes.CRIT, s.point.x, s.point.y, s.point.z,
                        (p.getRandom().nextFloat() - 0.5) * 0.8, p.getRandom().nextFloat() * 0.4,
                        (p.getRandom().nextFloat() - 0.5) * 0.8);
            return;
        }
        if (block == null || block.isAir()) return;
        BlockHitResult b = (BlockHitResult) mc.hitResult;
        boolean wood = block.is(BlockTags.MINEABLE_WITH_AXE);
        s.hit = wood ? 2 : 3;
        Vec3 at = b.getLocation();
        int count = wood && s.axe ? 28 : 8;
        for (int i = 0; i < count; i++) // щепки летят от грани в сторону игрока
            mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, block), at.x, at.y, at.z,
                    b.getDirection().getStepX() * 3 + (p.getRandom().nextFloat() - 0.5) * 4,
                    b.getDirection().getStepY() * 3 + p.getRandom().nextFloat() * 3,
                    b.getDirection().getStepZ() * 3 + (p.getRandom().nextFloat() - 0.5) * 4);
    }

    private static void sound(Minecraft mc, Player p, SoundEvent sound, float volume) {
        float pitch = 0.95f + p.getRandom().nextFloat() * 0.1f;
        mc.level.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    /** Доля удара 0..1 или -1. При попадании клинок на 1.5 тика «вязнет» в цели. */
    private static float strike(Player p, State s, float partial) {
        float age = p.tickCount - s.strike + partial, length = ThrowAnim.length(s.axe, s.variant);
        if (age < 0 || age >= length) return -1;
        float at = length * ThrowAnim.IMPACT, stop = 1.5f;
        if (s.hit != 0 && age > at) age = age < at + stop ? at : at + (age - at - stop) * (length - at) / (length - at - stop);
        return age / length;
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
        float draw = (s.held + partial) / ThrowAnim.DRAW_TICKS;
        float aim = s.lastAim + (s.aim - s.lastAim) * partial;
        float[] v;
        boolean weapon = has;
        float trail = -1;
        if (s.toss >= 0) {
            v = ThrowAnim.toss(s.axe, s.toss + partial);
            weapon = has && s.toss < ThrowAnim.RELEASE;
        } else if (aim > 0) {
            v = ThrowAnim.aim(s.axe, aim);
        } else if (t >= 0) {
            v = ThrowAnim.strike(s.axe, s.variant, t);
            if (s.axe && t > 0.32f && t < 0.66f && !(s.hit != 0 && t > ThrowAnim.IMPACT + 0.04f)) trail = t;
        } else if (draw < 1) {
            v = ThrowAnim.draw(s.axe, draw);
        } else {
            v = ThrowAnim.rest(s.axe);
            // покачивание в руке от дыхания
            float time = p.tickCount + partial;
            v[0] += 0.004f * (float) Math.sin(time * 0.045f);
            v[1] += 0.008f * (float) Math.sin(time * 0.09f);
        }
        int right = p.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        ThrowRender.hand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), p, right, v,
                s.axe, weapon, s.axe ? 0 : s.toss >= 0 ? 1 : aim);
        if (trail >= 0 && weapon)
            ThrowRender.trail(event.getPoseStack(), event.getMultiBufferSource(), right, s.axe, s.variant, trail);
    }

    /** Эффекты камеры: {наклон, поворот, крен, угол обзора}. */
    private static float[] effects(float partial) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        State s = p == null ? null : STATES.get(p);
        if (s == null || !mc.options.getCameraType().isFirstPerson()) return null;
        float[] r = new float[4];
        if (s.toss >= 0) {
            r = ThrowAnim.tossCamera(s.toss + partial);
        } else if (p.getMainHandItem().getItem() instanceof ThrowingItem) {
            float t = strike(p, s, partial);
            if (t >= 0) r = ThrowAnim.camera(s.axe, s.variant, t);
            float draw = (s.held + partial) / ThrowAnim.DRAW_TICKS;
            if (draw < 1) {
                float wave = (float) Math.sin(Math.PI * draw);
                r[0] += 1.6f * wave;
                r[2] -= (s.axe ? 2.2f : 1.4f) * wave;
            }
            // отдача от попадания: быстрая затухающая тряска
            float since = p.tickCount - s.strike + partial - ThrowAnim.length(s.axe, s.variant) * ThrowAnim.IMPACT;
            if (s.hit != 0 && since > 0 && since < 7) {
                float power = (s.axe ? s.hit == 1 ? 2.4f : 2.8f : 0.7f) * (float) Math.exp(-since * 0.6f);
                r[0] += power * (float) Math.cos(since * 2.6f);
                r[1] += power * 0.45f * (float) Math.sin(since * 3.4f);
                r[2] += power * 0.8f * (float) Math.sin(since * 2.9f);
                r[3] -= power * 1.2f;
            }
        }
        float aim = s.lastAim + (s.aim - s.lastAim) * partial;
        if (s.toss < 0) r[2] += 1.5f * GearAnim.smooth(aim);
        // камера провожает подброшенный нож и вздрагивает, когда его ловят
        if (s.toss < 0 && !s.axe && aim > 0 && p.getMainHandItem().getItem() instanceof ThrowingItem) {
            float[] k = ThrowAnim.juggleCamera(aim);
            for (int i = 0; i < r.length; i++) r[i] += k[i];
        }
        return r;
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        float[] k = effects((float) event.getPartialTick());
        if (k == null) return;
        float side = Minecraft.getInstance().player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        float power = Minecraft.getInstance().options.screenEffectScale().get().floatValue()
                * com.tacgear.Settings.CAMERA_SHAKE.get() / 100f;
        event.setPitch(event.getPitch() + k[0] * power);
        event.setYaw(event.getYaw() + k[1] * side * power);
        event.setRoll(event.getRoll() + k[2] * side * power);
    }

    @SubscribeEvent
    public static void punch(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) return; // руку не растягиваем
        float[] k = effects((float) event.getPartialTick());
        if (k != null) event.setFOV(event.getFOV() + k[3] * Minecraft.getInstance().options.fovEffectScale().get());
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
        // по торчащему оружию ванильные пакеты не отправляем: за удар по «стреле» сервер отключает игрока
        if ((event.isAttack() || event.isUseItem())
                && Minecraft.getInstance().hitResult instanceof EntityHitResult e
                && e.getEntity() instanceof ThrownWeapon weapon) {
            event.setSwingHand(false);
            event.setCanceled(true);
            if (event.getHand() == InteractionHand.MAIN_HAND) Network.pickWeapon(weapon.getId());
            return;
        }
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

    /** Затемнение по краям, пока нож наготове: взгляд собирается в центр. */
    private static void vignette(GuiGraphics g, int w, int h, float aim) {
        int steps = 16, band = Math.max(1, h / 4 / steps);
        for (int i = 0; i < steps; i++) {
            float edge = 1 - (float) i / steps;
            int color = (int) (30 * aim * edge * edge) << 24;
            int near = i * band, far = near + band;
            g.fill(0, near, w, far, color);
            g.fill(0, h - far, w, h - near, color);
            g.fill(near, far, far, h - far, color);
            g.fill(w - far, far, w - near, h - far, color);
        }
    }

    /** Вместо перекрестия точка прицела и остаток в руке. */
    @SubscribeEvent
    public static void crosshair(RenderGuiLayerEvent.Pre event) {
        if (!aiming() || !event.getName().equals(VanillaGuiLayers.CROSSHAIR)) return;
        event.setCanceled(true);
        GuiGraphics g = event.getGuiGraphics();
        int w = Minecraft.getInstance().getWindow().getGuiScaledWidth(), h = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        State s = state(Minecraft.getInstance().player);
        if (!s.axe) vignette(g, w, h, s.aim);
        int x = w / 2, y = h / 2;
        g.fill(x - 2, y - 2, x + 2, y + 2, 0x90000000);
        g.fill(x - 1, y - 1, x + 1, y + 1, 0xFFFFFFFF);
    }
}
