package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Нужна только для отрисовки: палатка больше одного блока. */
public class TentBlockEntity extends BlockEntity {
    public TentBlockEntity(BlockPos pos, BlockState state) {
        super(TacGear.TENT_ENTITY.get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel world) {
            for (ServerPlayer p : world.getServer().getPlayerList().getPlayers()) {
                var cfg = p.getRespawnConfig();
                if (cfg != null && pos.equals(cfg.respawnData().pos()) && cfg.respawnData().dimension() == world.dimension()) {
                    p.setRespawnPosition(null, false);
                }
            }
        }
        super.preRemoveSideEffects(pos, state);
    }

    /** Палатка больше одного блока: без этого она пропадает, когда её нижний блок вне кадра. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(getBlockPos()).inflate(2);
    }
}
