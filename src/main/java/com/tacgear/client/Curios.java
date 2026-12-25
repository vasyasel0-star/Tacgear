package com.tacgear.client;

import com.tacgear.TacGear;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

/** Обращение к Curios через рефлексию: мод собирается и запускается без него. */
final class Curios {
    private Curios() {}

    private static Method inventory, find;
    private static boolean broken;

    static ItemStack backpack(LivingEntity entity) {
        if (broken || !ModList.get().isLoaded("curios")) return ItemStack.EMPTY;
        try {
            if (inventory == null) {
                Method method = Class.forName("top.theillusivec4.curios.api.CuriosApi")
                        .getMethod("getCuriosInventory", LivingEntity.class);
                find = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler")
                        .getMethod("findFirstCurio", Predicate.class);
                inventory = method;
            }
            Object handler = ((LazyOptional<?>) inventory.invoke(null, entity)).resolve().orElse(null);
            if (handler == null) return ItemStack.EMPTY;
            Predicate<ItemStack> isBackpack = stack -> stack.getItem() == TacGear.BACKPACK.get();
            Object found = ((Optional<?>) find.invoke(handler, isBackpack)).orElse(null);
            return found == null ? ItemStack.EMPTY : (ItemStack) found.getClass().getMethod("stack").invoke(found);
        } catch (ReflectiveOperationException | ClassCastException e) {
            broken = true;
            com.mojang.logging.LogUtils.getLogger().error("tacgear: не удалось прочитать слоты Curios", e);
            return ItemStack.EMPTY;
        }
    }
}
