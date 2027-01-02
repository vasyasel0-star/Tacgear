package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Optional;

/** Четыре порции, готовятся по рецептам обычного костра. */
public class KazanokBlockEntity extends BlockEntity {
    public final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
    private final int[] time = new int[4];

    public KazanokBlockEntity(BlockPos pos, BlockState state) {
        super(TacGear.KAZANOK_ENTITY.get(), pos, state);
    }

    public Optional<CampfireCookingRecipe> recipe(ItemStack stack) {
        if (!(level instanceof ServerLevel sl) || stack.isEmpty()) return Optional.empty();
        return sl.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), sl)
                .map(RecipeHolder::value);
    }

    boolean put(ItemStack held, boolean creative) {
        for (int i = 0; i < items.size(); i++) {
            if (!items.get(i).isEmpty()) continue;
            items.set(i, held.copyWithCount(1));
            time[i] = 0;
            if (!creative) held.shrink(1);
            changed();
            return true;
        }
        return false;
    }

    static void cook(Level level, BlockPos pos, BlockState state, KazanokBlockEntity be) {
        if (!state.getValue(KazanokBlock.LIT)) return;
        boolean cooking = false;
        for (int i = 0; i < be.items.size(); i++) {
            ItemStack raw = be.items.get(i);
            if (raw.isEmpty()) continue;
            cooking = true;
            var recipe = be.recipe(raw);
            if (recipe.isPresent() && ++be.time[i] < recipe.get().cookingTime()) continue;
            ItemStack done = recipe.map(r -> r.assemble(new SingleRecipeInput(raw))).orElse(raw);
            Containers.dropItemStack(level, pos.getX(), pos.getY() + 0.8, pos.getZ(), done);
            be.items.set(i, ItemStack.EMPTY);
            be.changed();
        }
        if (cooking) be.setChanged();
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        items.clear();
        ContainerHelper.loadAllItems(in, items);
        in.getIntArray("time").ifPresent(saved -> System.arraycopy(saved, 0, time, 0, Math.min(saved.length, time.length)));
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        ContainerHelper.saveAllItems(out, items, true);
        out.putIntArray("time", time);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) Containers.dropContents(level, pos, items);
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
