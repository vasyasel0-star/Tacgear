package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Невидимый источник света фонаря. Сам исчезает, когда рядом больше нет включённого фонаря. */
public class LampLightBlock extends Block implements SimpleWaterloggedBlock {
    public LampLightBlock() {
        super(BlockBehaviour.Properties.of().setId(TacGear.blockKey("lamp_light")).replaceable().noCollision().noLootTable().noOcclusion()
                .instabreak().pushReaction(PushReaction.POPPED).lightLevel(state -> 14));
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide()) level.scheduleTick(pos, this, 2);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean used = level.players().stream().anyMatch(p -> HelmetLamp.isOn(p) && pos.equals(HelmetLamp.lightPos(level, p)));
        // игрок бежит, а новый свет ещё не поставлен: подождём, иначе свет мигает
        boolean moving = !used && level.players().stream().anyMatch(p -> {
            if (!HelmetLamp.isOn(p) || p.blockPosition().distSqr(pos) > 16) return false;
            BlockPos next = HelmetLamp.lightPos(level, p);
            return next != null && !level.getBlockState(next).is(this);
        });
        if (used || moving) level.scheduleTick(pos, this, moving ? 1 : 2);
        else level.removeBlock(pos, false);
    }
}
