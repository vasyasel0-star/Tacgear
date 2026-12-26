package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Нужна только для отрисовки: палатка больше одного блока. */
public class TentBlockEntity extends BlockEntity {
    public TentBlockEntity(BlockPos pos, BlockState state) {
        super(TacGear.TENT_ENTITY.get(), pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2);
    }
}
