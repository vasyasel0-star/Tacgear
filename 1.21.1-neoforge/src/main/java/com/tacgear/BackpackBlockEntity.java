package com.tacgear;

import net.minecraft.core.HolderLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BackpackBlockEntity extends BlockEntity {
    private ItemStack bag = new ItemStack(TacGear.BACKPACK.get());
    private BagContainer container;
    /** Игрок уже забрал рюкзак в инвентарь, на землю выбрасывать нечего. */
    boolean taken;

    public BackpackBlockEntity(BlockPos pos, BlockState state) {
        super(TacGear.BACKPACK_ENTITY.get(), pos, state);
    }

    public ItemStack bag() {
        return bag;
    }

    void setBag(ItemStack stack) {
        bag = stack;
        container = null;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    /** Один контейнер на всех открывших. */
    SimpleContainer container() {
        if (container == null) {
            container = new BagContainer(bag);
            container.addListener(c -> setChanged());
        }
        return container;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Bag", bag.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Bag")) {
            bag = ItemStack.parseOptional(registries, tag.getCompound("Bag"));
            container = null;
        }
    }

    /** Клиенту нужен только внешний вид, без содержимого. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        ItemStack look = new ItemStack(TacGear.BACKPACK.get());
        BackpackItem.setStyle(look, BackpackItem.camo(bag), BackpackItem.shape(bag));
        CompoundTag tag = new CompoundTag();
        tag.put("Bag", look.saveOptional(registries));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
