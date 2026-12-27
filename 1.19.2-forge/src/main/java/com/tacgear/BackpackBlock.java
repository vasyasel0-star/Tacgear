package com.tacgear;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ShulkerBoxMenu;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BackpackBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape NS = Block.box(2, 0, 3, 14, 15, 13), EW = Block.box(3, 0, 2, 13, 15, 14);

    public BackpackBlock() {
        super(BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.WOOL).strength(0.8f).sound(SoundType.WOOL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BackpackBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof BackpackBlockEntity be) be.setBag(net.minecraftforge.items.ItemHandlerHelper.copyStackWithSize(stack, 1));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BackpackBlockEntity be) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ShulkerBoxMenu(id, inventory, be.container()) {
                @Override
                public boolean stillValid(Player user) {
                    return !be.isRemoved() && user.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 64;
                }
            }, be.bag().getHoverName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Сломал игрок: рюкзак с вещами сразу в руку, а если она занята, то в свободный слот. */
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BackpackBlockEntity be) {
            if (player.getMainHandItem().isEmpty()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, be.bag());
                be.taken = true;
            } else {
                int slot = player.getInventory().getFreeSlot();
                if (slot >= 0) {
                    player.getInventory().setItem(slot, be.bag());
                    be.taken = true;
                }
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    /** Взрыв или полный инвентарь: рюкзак выпадает на землю вместе с вещами. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BackpackBlockEntity be && !be.taken)
            Block.popResource(level, pos, be.bag());
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        ItemStack stack = new ItemStack(this);
        if (level.getBlockEntity(pos) instanceof BackpackBlockEntity be)
            BackpackItem.setStyle(stack, BackpackItem.camo(be.bag()), BackpackItem.shape(be.bag()));
        return stack;
    }

    @Override
    public PushReaction getPistonPushReaction(net.minecraft.world.level.block.state.BlockState state) {
        return PushReaction.BLOCK;
    }
}
