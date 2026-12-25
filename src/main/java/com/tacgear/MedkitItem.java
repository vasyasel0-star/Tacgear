package com.tacgear;

import com.tacgear.client.MedkitAnimation;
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
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Аптечка: 3 секунды перевязки, потом 4 сердца и регенерация. */
public class MedkitItem extends Item {
    public static final int USE_TICKS = 60;

    public MedkitItem() {
        super(new Properties().stacksTo(8));
    }

    @Override
    public int getUseDuration(ItemStack stack) { return USE_TICKS; }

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
        if (left == USE_TICKS - 1)
            level.playSound(null, user.blockPosition(), ModSounds.MEDKIT_OPEN.get(), SoundSource.PLAYERS, 0.8f, 1);
        else if (left == 40 || left == 18)
            level.playSound(null, user.blockPosition(), ModSounds.BANDAGE.get(), SoundSource.PLAYERS, 0.8f, 1);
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
        consumer.accept(MedkitAnimation.EXTENSIONS);
    }
}
