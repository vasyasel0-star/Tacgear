package com.tacgear;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

/** Парашют: надевается в слот спины, расцветка выбирается как у рюкзака. */
public class ParachuteItem extends Item {
    /** Серый, расцветка по умолчанию. */
    public static final String GREY = "grey";

    /** Расцветки есть только у тех, кто прыгает с парашютом. */
    public static final List<String> STYLES = List.of(GREY, "pilot", "cosmonaut", "paratrooper", "vdv");

    public ParachuteItem() {
        super(new Properties().setId(TacGear.itemKey("parachute")).stacksTo(1));
    }

    public static String style(ItemStack stack) {
        String id = Tags.has(stack) ? Tags.get(stack).getStringOr("Style", "") : "";
        return STYLES.contains(id) ? id : GREY;
    }

    public static ItemStack styled(Item item, String style) {
        ItemStack stack = new ItemStack(item);
        Tags.edit(stack, t -> t.putString("Style", style));
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> lines, TooltipFlag flag) {
        String style = style(stack);
        lines.accept(Component.translatable(style.equals(GREY) ? "gui.tacgear.chute_grey" : "item.tacgear." + style + "_chestplate"));
        lines.accept(Component.translatable("tooltip.tacgear.parachute", Component.keybind("key.tacgear.chute")));
    }
}
