package com.tacgear;

import net.minecraft.world.ItemInteractionResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

import javax.annotation.Nullable;

/** Походный котелок: многоразовый переносной костёр. */
public class KazanokBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 11, 15);

    public KazanokBlock() {
        super(BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.LANTERN).noOcclusion()
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 14 : 0));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KazanokBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, TacGear.KAZANOK_ENTITY.get(), KazanokBlockEntity::cook);
    }

    /**
     * ПКМ пустой рукой тушит огонь, ПКМ едой кладёт её. Разжигание — в {@link Events}.
     * Чтобы перенести котелок, его просто ломают.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !state.getValue(LIT)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(LIT, false), 3);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.2f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (held.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof KazanokBlockEntity be) || be.recipe(held).isEmpty())
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && be.put(held, player.getAbilities().instabuild))
            level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.3f, 1.4f);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Разжигание зажигалкой из мода, огнивом или огненным шаром. Регистрируется в TacGear. */
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void ignite(PlayerInteractEvent.RightClickBlock event) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            Player player = event.getEntity();
            ItemStack held = event.getItemStack();
            boolean flint = held.getItem() instanceof FlintAndSteelItem, charge = held.getItem() instanceof FireChargeItem,
                    lighter = held.getItem() instanceof LighterItem;
            if (!(state.getBlock() instanceof KazanokBlock) || player.isSpectator() || !(flint || charge || lighter)) return;
            // забираем клик себе, чтобы рядом не появился обычный огонь
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            if (state.getValue(LIT) || player.isUnderWater() || level.isClientSide) return;
            level.setBlock(pos, state.setValue(LIT, true), 3);
            level.playSound(null, pos, lighter ? ModSounds.LIGHTER_STRIKE.get()
                    : charge ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.9f, 1);
            if (flint) held.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(event.getHand()));
            else if (charge && !player.getAbilities().instabuild) held.shrink(1);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        if (random.nextInt(10) == 0)
            level.playLocalSound(x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5f + random.nextFloat(), random.nextFloat() * 0.7f + 0.6f, false);
        if (random.nextInt(12) == 0)
            level.addParticle(ParticleTypes.LAVA, x, y + 0.2, z, random.nextFloat() / 2, 5.0e-5, random.nextFloat() / 2);
        level.addParticle(ParticleTypes.SMOKE, x + random.nextDouble() * 0.3 - 0.15, y + 0.75,
                z + random.nextDouble() * 0.3 - 0.15, 0, 0.03, 0);
        if (random.nextInt(4) == 0)
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x + random.nextDouble() * 0.2 - 0.1,
                    y + 0.9, z + random.nextDouble() * 0.2 - 0.1, 0, 0.05, 0);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof KazanokBlockEntity be)
            Containers.dropContents(level, pos, be.items);
        super.onRemove(state, level, pos, newState, moving);
    }
    @Override
    protected com.mojang.serialization.MapCodec<KazanokBlock> codec() {
        return simpleCodec(properties -> new KazanokBlock());
    }
}
