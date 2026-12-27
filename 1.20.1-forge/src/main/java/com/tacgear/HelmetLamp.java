package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Динамический свет фонаря и зажигалки: невидимый блок света следует за головой игрока. */
public final class HelmetLamp {
    private HelmetLamp() {}

    static boolean isOn(Player p) {
        return p.isAlive() && !p.isSpectator()
                && (TacArmorItem.lampOn(p.getItemBySlot(EquipmentSlot.HEAD)) || LighterItem.burning(p));
    }

    private static boolean canHold(Level level, BlockPos pos) {
        if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(TacGear.LAMP_LIGHT.get())
                || state.is(net.minecraft.world.level.block.Blocks.WATER) && state.getFluidState().isSource();
    }

    /** Блок у глаз, а если он занят — над головой или у ног. */
    static BlockPos lightPos(Level level, Player p) {
        BlockPos eye = BlockPos.containing(p.getX(), p.getEyeY(), p.getZ());
        for (BlockPos pos : new BlockPos[]{eye, eye.above(), p.blockPosition()})
            if (canHold(level, pos)) return pos;
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide || !isOn(p)) return;
        Level level = p.level();
        BlockPos pos = lightPos(level, p);
        if (pos == null || level.getBlockState(pos).is(TacGear.LAMP_LIGHT.get())) return;
        boolean water = level.getFluidState(pos).getType() == Fluids.WATER;
        level.setBlock(pos, TacGear.LAMP_LIGHT.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, water), 3);
    }
}
