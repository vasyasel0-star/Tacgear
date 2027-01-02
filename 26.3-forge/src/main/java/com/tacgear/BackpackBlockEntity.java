package com.tacgear;

import net.minecraft.core.HolderLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
            BagContainer created = new BagContainer(bag);
            created.onChange = this::setChanged;
            container = created;
        }
        return container;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (!bag.isEmpty()) out.store("Bag", ItemStack.CODEC, bag);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        in.read("Bag", ItemStack.CODEC).ifPresent(stack -> {
            bag = stack;
            container = null;
        });
    }

    /** Клиенту нужен только внешний вид, без содержимого. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        ItemStack look = new ItemStack(TacGear.BACKPACK.get());
        BackpackItem.setStyle(look, BackpackItem.camo(bag), BackpackItem.shape(bag));
        CompoundTag tag = new CompoundTag();
        ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), look)
                .result().ifPresent(t -> tag.put("Bag", t));
        return tag;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !taken) net.minecraft.world.level.block.Block.popResource(level, pos, bag);
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
