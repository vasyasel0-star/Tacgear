package com.tacgear;

import com.tacgear.client.MedkitRenderer;
import com.tacgear.core.MedkitAnim;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Аптечка: открыть, уколоться, убрать на ходу (около 5,5 секунды), потом 4 сердца и регенерация. */
public class MedkitItem extends Item {
    public static final int USE_TICKS = MedkitAnim.TICKS;

    public MedkitItem() {
        super(new Properties().stacksTo(8));
    }

    @Override
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity user) { return USE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.NONE; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getHealth() >= player.getMaxHealth()) return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (level.isClientSide) return;
        int used = USE_TICKS - left;
        SoundEvent sound = switch (used) {
            case MedkitAnim.S_TAKE -> ModSounds.MEDKIT_OPEN.get();
            case MedkitAnim.S_ZIP -> ModSounds.MEDKIT_ZIP.get();
            case MedkitAnim.S_CAP -> ModSounds.SYRINGE_CAP.get();
            case MedkitAnim.S_INJECT -> ModSounds.SYRINGE_INJECT.get();
            case MedkitAnim.S_TOSS -> ModSounds.SYRINGE_TOSS.get();
            case MedkitAnim.S_CLOSE -> ModSounds.MEDKIT_CLOSE.get();
            default -> null;
        };
        if (sound != null) level.playSound(null, user.blockPosition(), sound, SoundSource.PLAYERS, 0.8f, 1);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!level.isClientSide) {
            user.heal(8);
            user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            if (user instanceof Player p) {
                p.getCooldowns().addCooldown(this, 40);
                if (!p.getAbilities().instabuild) stack.shrink(1);
            }
        }
        return stack;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MedkitRenderer.EXTENSIONS);
    }
}
