package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Что происходит, когда брошенным ножом или топором попадают по блоку. */
final class WeaponTriggers {
    private WeaponTriggers() {}

    static void hit(ThrownWeapon weapon, BlockHitResult hit, Player player) {
        Level level = weapon.level();
        // кнопки, рычаги, плиты и свечи без столкновения: клинок долетает до опоры за ними
        BlockPos front = hit.getBlockPos().relative(hit.getDirection());
        for (BlockPos pos : new BlockPos[]{front, hit.getBlockPos()}) {
            if (!level.mayInteract(player, pos)) continue;
            BlockState state = level.getBlockState(pos);
            VoxelShape shape = state.getShape(level, pos);
            if (shape.isEmpty() || !shape.bounds().move(pos).inflate(0.25).contains(hit.getLocation())) continue;
            if (activate(weapon, level, pos, state, player)) return;
        }
    }

    private static boolean activate(ThrownWeapon weapon, Level level, BlockPos pos, BlockState state, Player player) {
        Block block = state.getBlock();
        if (block instanceof ButtonBlock || block instanceof BasePressurePlateBlock) {
            weapon.held = pos.immutable();
            hold(level, weapon.held);
            click(level, pos, SoundEvents.STONE_BUTTON_CLICK_ON);
        } else if (block instanceof LeverBlock lever) {
            lever.pull(state, level, pos, null);
            click(level, pos, SoundEvents.LEVER_CLICK);
        } else if (block instanceof DoorBlock door && state.is(BlockTags.WOODEN_DOORS)) {
            door.setOpen(player, level, state, pos, !state.getValue(DoorBlock.OPEN));
        } else if (state.is(BlockTags.WOODEN_TRAPDOORS) || block instanceof FenceGateBlock) {
            level.setBlock(pos, state.cycle(BlockStateProperties.OPEN), 10);
            click(level, pos, SoundEvents.WOODEN_TRAPDOOR_OPEN);
        } else if (block instanceof AbstractCandleBlock && state.getValue(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), 11);
            click(level, pos, SoundEvents.CANDLE_EXTINGUISH);
        } else if (block instanceof LanternBlock && player.mayBuild()) {
            level.destroyBlock(pos, true, player); // фонарь сбит и падает предметом
        } else {
            return false;
        }
        return true;
    }

    /** Вызывается каждый тик, пока клинок торчит: кнопка или плита не отжимается. */
    static void hold(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ButtonBlock button) {
            if (!state.getValue(ButtonBlock.POWERED)) button.press(state, level, pos, null);
        } else if (state.getBlock() instanceof BasePressurePlateBlock) {
            BlockState down = state.hasProperty(BlockStateProperties.POWERED)
                    ? state.setValue(BlockStateProperties.POWERED, true)
                    : state.hasProperty(BlockStateProperties.POWER) ? state.setValue(BlockStateProperties.POWER, 15) : state;
            if (down != state) {
                level.setBlock(pos, down, 2);
                level.updateNeighborsAt(pos, down.getBlock());
                level.updateNeighborsAt(pos.below(), down.getBlock());
            }
        }
    }

    /** Кнопка отожмётся сама по своему таймеру, плите надо напомнить пересчитать нажатие. */
    static void release(Level level, BlockPos pos) {
        if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof BasePressurePlateBlock plate)
            level.scheduleTick(pos, plate, 1);
    }

    private static void click(Level level, BlockPos pos, net.minecraft.sounds.SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.6f, 1);
    }
}
