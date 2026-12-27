package com.tacgear;

import com.tacgear.client.LighterRender;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.event.tick;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Армейская зажигалка: светит как факел, пока в руке, не изнашивается,
 * поджигает блоки, костры, свечи, TNT, крипера и мобов.
 */
public class LighterItem extends Item {
    /** Тик после доставания, на котором появляется огонь (как в анимации). */
    private static final int LIT_AFTER = 11;

    /** Сколько тиков игрок держит зажигалку. Только на сервере. */
    private static final Map<Player, Integer> HELD = new WeakHashMap<>();

    public LighterItem() {
        super(new Properties().stacksTo(1));
    }

    private static boolean holds(Player p) {
        return p.getMainHandItem().getItem() instanceof LighterItem || p.getOffhandItem().getItem() instanceof LighterItem;
    }

    static boolean burning(Player p) {
        return HELD.getOrDefault(p, 0) >= LIT_AFTER && holds(p) && !p.isUnderWater();
    }

    /** Звуки крышки и пламени. Регистрируется в TacGear. */
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void tick(TickEvent.PlayerTickEvent event) {
            Player p = event.player;
            if (event.phase != TickEvent.Phase.END || p.level().isClientSide) return;
            int held = HELD.getOrDefault(p, 0);
            if (p.isAlive() && !p.isSpectator() && holds(p)) {
                if (held == 0) play(p, ModSounds.LIGHTER_OPEN.get(), 0.9f);
                else if (held >= LIT_AFTER && (held - LIT_AFTER) % 29 == 0 && !p.isUnderWater()) play(p, ModSounds.LIGHTER_BURN.get(), 0.1f);
                HELD.put(p, held + 1);
            } else if (held > 0) {
                if (held > 5) play(p, ModSounds.LIGHTER_CLOSE.get(), 0.8f);
                // гасим хвост пламени сразу, а не через пару секунд
                if (p instanceof ServerPlayer sp) sp.connection.send(new ClientboundStopSoundPacket(
                        ResourceLocation.fromNamespaceAndPath(TacGear.ID, "lighter_burn"), SoundSource.PLAYERS));
                HELD.remove(p);
            }
        }

        private static void play(Player p, net.minecraft.sounds.SoundEvent sound, float volume) {
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, volume, 1);
        }
    }

    private static void strike(Level level, Player player, BlockPos pos) {
        level.playSound(player, pos, ModSounds.LIGHTER_STRIKE.get(), SoundSource.PLAYERS, 1,
                0.95f + level.getRandom().nextFloat() * 0.1f);
    }

    /** Свечу на торте зажигаем раньше, чем блок успеет отрезать кусок. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || player.isUnderWater() || !CandleCakeBlock.canLight(state)) return InteractionResult.PASS;
        strike(level, player, pos);
        level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || player.isUnderWater()) return InteractionResult.FAIL;

        if (CampfireBlock.canLight(state) || CandleBlock.canLight(state)) {
            strike(level, player, pos);
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        } else if (state.getBlock() instanceof TntBlock) {
            strike(level, player, pos);
            if (!level.isClientSide) {
                state.onCaughtFire(level, pos, context.getClickedFace(), player);
                level.removeBlock(pos, false);
            }
        } else {
            BlockPos at = pos.relative(context.getClickedFace());
            BlockState there = level.getBlockState(at);
            // наш невидимый свет не должен мешать огню
            boolean lamp = there.is(TacGear.LAMP_LIGHT.get()) && there.getFluidState().isEmpty();
            BlockState fire = BaseFireBlock.getState(level, at);
            if (!(lamp ? fire.canSurvive(level, at) : BaseFireBlock.canBePlacedAt(level, at, context.getHorizontalDirection())))
                return InteractionResult.FAIL;
            strike(level, player, at);
            level.setBlock(at, fire, 11);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, at);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.isUnderWater() || target.isInWaterOrRain() || !target.isAlive()) return InteractionResult.PASS;
        if (target instanceof Player other && !player.canHarmPlayer(other)) return InteractionResult.PASS;
        boolean creeper = target instanceof Creeper;
        if (!creeper && target.fireImmune()) return InteractionResult.PASS;
        Level level = player.level();
        strike(level, player, target.blockPosition());
        if (!level.isClientSide) {
            if (target instanceof Creeper c) c.ignite();
            else {
                target.setSecondsOnFire(5);
                target.setLastHurtByMob(player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(LighterRender.EXTENSIONS);
    }
}
