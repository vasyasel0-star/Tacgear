package com.tacgear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.Tags;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Rotations;

/** Летящий томагавк или нож: втыкается в блоки и тела, подбирается обратно. */
public class ThrownWeapon extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> ITEM =
            SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.ITEM_STACK);
    /** Номер существа, в котором торчит оружие, или -1. */
    private static final EntityDataAccessor<Integer> STUCK =
            SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Rotations> OFFSET =
            SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.ROTATIONS);
    private static final EntityDataAccessor<Float> YAW =
            SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> PITCH =
            SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.FLOAT);
    /** Сколько лежит, пока не исчезнет: 10 минут. */
    private static final int LIFETIME = 12000;

    /** Уже в кого-то попал: повторно урон не наносит. */
    private boolean spent;
    /** Уже отскочил: второй раз не отскакивает. */
    private boolean bounced;
    private int slot = -1, age;
    /** Кнопка или плита, которую оружие держит нажатой. */
    BlockPos held;

    private void release() {
        if (held == null) return;
        WeaponTriggers.release(this.level, held);
        held = null;
    }

    /** Подобрали или исчезло: отпускаем. При выгрузке чанка ничего не трогаем. */
    @Override
    public void remove(RemovalReason reason) {
        if (!this.level.isClientSide && reason.shouldDestroy()) release();
        super.remove(reason);
    }

    public ThrownWeapon(EntityType<? extends ThrownWeapon> type, Level level) {
        super(type, level);
    }

    public ThrownWeapon(Level level, LivingEntity owner, ItemStack stack, int slot) {
        super(TacGear.THROWN.get(), owner, level);
        entityData.set(ITEM, net.minecraftforge.items.ItemHandlerHelper.copyStackWithSize(stack, 1));
        this.slot = slot;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ITEM, ItemStack.EMPTY);
        entityData.define(STUCK, -1);
        entityData.define(OFFSET, new Rotations(0, 0, 0));
        entityData.define(YAW, 0f);
        entityData.define(PITCH, 0f);
    }

    public boolean axe() {
        return entityData.get(ITEM).getItem() instanceof ThrowingItem item && item.axe;
    }

    /** Торчит в блоке или в теле, то есть уже не крутится. */
    public boolean landed() {
        return inGround || entityData.get(STUCK) >= 0;
    }

    @Override
    public void tick() {
        int id = entityData.get(STUCK);
        if (id >= 0) {
            follow(id);
            return;
        }
        super.tick();
        if (!this.level.isClientSide && held != null) {
            if (inGround) WeaponTriggers.hold(this.level, held);
            else release();
        }
        // топор тяжелее и падает круче стрелы
        if (!inGround && axe()) setDeltaMovement(getDeltaMovement().add(0, -0.015, 0));
    }

    /** Сквозь другие брошенные ножи и топоры пролетаем: в одну точку можно всадить хоть все. */
    @Override
    protected boolean canHitEntity(Entity entity) {
        return !spent && !(entity instanceof ThrownWeapon) && super.canHitEntity(entity);
    }

    /** Двигается вместе с телом, в котором торчит. Цель умерла или пропала: падает на землю. */
    private void follow(int id) {
        baseTick();
        Entity target = this.level.getEntity(id);
        if (target == null || !target.isAlive()) {
            if (!this.level.isClientSide) {
                entityData.set(STUCK, -1);
                setDeltaMovement(0, 0.1, 0);
            }
            return;
        }
        float body = target instanceof LivingEntity living ? living.yBodyRot : target.getYRot();
        Vec3 at = target.position().add(new Vec3(entityData.get(OFFSET).getX(), entityData.get(OFFSET).getY(), entityData.get(OFFSET).getZ()).yRot((float) Math.toRadians(-body)));
        setPos(at.x, at.y, at.z);
        yRotO = getYRot();
        xRotO = getXRot();
        setYRot(entityData.get(YAW) - body);
        setXRot(entityData.get(PITCH));
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        if (entityData.get(STUCK) < 0) super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
    }

    /** Оружие летит и втыкается молча: слышно только замах и бросок. */
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        // удары и втыкания беззвучны
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        BlockPos pos = result.getBlockPos();
        BlockState block = this.level.getBlockState(pos);
        // топор разбивает стекло и летит дальше
        if (axe() && (block.is(Tags.Blocks.GLASS) || block.is(Tags.Blocks.GLASS_PANES))
                && getOwner() instanceof Player player && player.mayBuild()) {
            if (this.level.isClientSide) return;
            if (this.level.mayInteract(player, pos)) {
                this.level.destroyBlock(pos, false, player);
                Vec3 motion = getDeltaMovement().scale(0.8);
                // если сразу за стеклом стена, не проскакиваем сквозь неё
                BlockHitResult next = this.level.clip(new ClipContext(position(), position().add(motion),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (next.getType() != HitResult.Type.MISS)
                    motion = next.getLocation().subtract(position()).scale(0.9);
                setDeltaMovement(motion);
                return;
            }
        }
        // брошенное в упор не успевает провернуться и отлетает
        if (!bounced && tickCount <= 2) {
            bounced = true;
            Vec3 motion = getDeltaMovement();
            Direction.Axis side = result.getDirection().getAxis();
            setDeltaMovement(new Vec3(side == Direction.Axis.X ? -motion.x : motion.x,
                    side == Direction.Axis.Y ? -motion.y : motion.y,
                    side == Direction.Axis.Z ? -motion.z : motion.z).scale(0.25).add(0, 0.1, 0));
            return;
        }
        super.onHitBlock(result);
        if (!this.level.isClientSide && getOwner() instanceof Player player) WeaponTriggers.hit(this, result, player);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level.isClientSide) return;
        Entity target = result.getEntity();
        Vec3 from = position(), motion = getDeltaMovement();
        Vec3 point = target.getBoundingBox().inflate(0.3).clip(from, from.add(motion)).orElse(from);
        boolean head = target instanceof LivingEntity && target.getBbHeight() > 1 && point.y >= target.getEyeY() - 0.25;
        float damage = entityData.get(ITEM).getItem() instanceof ThrowingItem item ? item.throwDamage() : 0;
        Entity owner = getOwner();
        spent = true;
        // второй клинок вдогонку не должен отскакивать из-за секундной неуязвимости после первого
        target.invulnerableTime = 0;
        if (!target.hurt(net.minecraft.world.damagesource.DamageSource.trident(this, owner == null ? this : owner), head ? damage * 3 : damage)) {
            setDeltaMovement(motion.scale(-0.1)); // отскочил от щита или неуязвимой цели
            return;
        }
        playSound(ModSounds.HIT_FLESH.get(), 1, axe() ? 0.85f : 1.15f);
        if (!(target instanceof LivingEntity living) || !living.isAlive()) {
            setDeltaMovement(motion.scale(0.08));
            return;
        }
        // остаётся торчать: точку попадания запоминаем относительно корпуса цели
        Vec3 offset = point.add(motion.normalize().scale(0.15)).subtract(target.position())
                .yRot((float) Math.toRadians(living.yBodyRot));
        entityData.set(OFFSET, new Rotations((float) offset.x, (float) offset.y, (float) offset.z));
        entityData.set(YAW, getYRot() + living.yBodyRot);
        entityData.set(PITCH, getXRot());
        entityData.set(STUCK, target.getId());
        setDeltaMovement(Vec3.ZERO);
        shakeTime = 7;
    }

    /** Подбирается проходом рядом. Из живой цели выдёргивается только вприсядку вплотную. */
    @Override
    public void playerTouch(Player player) {
        if (this.level.isClientSide) return;
        boolean stuck = entityData.get(STUCK) >= 0;
        if (stuck ? !player.isCrouching() || tickCount < 20 : !(inGround || isNoPhysics()) || shakeTime > 0) return;
        if (tryPickup(player)) {
            this.level.playSound(null, player.blockPosition(), ModSounds.WEAPON_PICKUP.get(), SoundSource.PLAYERS, 0.8f, 1);
            player.take(this, 1);
            discard();
        }
    }

    /** Застрявшее высоко можно достать правой кнопкой. */
    @Override
    public boolean isPickable() {
        return !isRemoved() && inGround;
    }

    @Override
    public InteractionResult interact(Player player, net.minecraft.world.InteractionHand hand) {
        if (!inGround) return InteractionResult.PASS;
        playerTouch(player);
        return InteractionResult.sidedSuccess(this.level.isClientSide);
    }

    /** Возвращается в тот же слот хотбара, из которого брошен, если тот свободен. */
    @Override
    protected boolean tryPickup(Player player) {
        if (pickup == Pickup.ALLOWED && slot >= 0 && slot < 9 && player == getOwner()
                && player.getInventory().getItem(slot).isEmpty()) {
            player.getInventory().setItem(slot, getPickupItem());
            return true;
        }
        return super.tryPickup(player);
    }

    @Override
    protected ItemStack getPickupItem() {
        return entityData.get(ITEM).copy();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return ModSounds.HIT_WOOD.get();
    }

    @Override
    protected void tickDespawn() {
        if (++age >= LIFETIME) discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Weapon", entityData.get(ITEM).save(new CompoundTag()));
        tag.putBoolean("Spent", spent);
        tag.putInt("Slot", slot);
        tag.putInt("Age", age);
        if (held != null) tag.putLong("Held", held.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ITEM, ItemStack.of(tag.getCompound("Weapon")));
        spent = tag.getBoolean("Spent");
        slot = tag.getInt("Slot");
        age = tag.getInt("Age");
        held = tag.contains("Held") ? BlockPos.of(tag.getLong("Held")) : null;
    }
}
