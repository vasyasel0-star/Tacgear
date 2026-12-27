package com.tacgear;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Парашют: надевается в слот спины, расцветка выбирается как у рюкзака. */
public class ParachuteItem extends Item {
    /** Серый, расцветка по умолчанию. */
    public static final String GREY = "grey";

    /** Расцветки есть только у тех, кто прыгает с парашютом. */
    public static final List<String> STYLES = List.of(GREY, "pilot", "cosmonaut", "paratrooper", "vdv");

    public ParachuteItem() {
        super(new Properties().stacksTo(1));
    }

    public static String style(ItemStack stack) {
        String id = com.tacgear.Tags.has(stack) ? com.tacgear.Tags.get(stack).getString("Style") : "";
        return STYLES.contains(id) ? id : GREY;
    }

    public static ItemStack styled(Item item, String style) {
        ItemStack stack = new ItemStack(item);
        com.tacgear.Tags.edit(stack, t -> t.putString("Style", style));
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        String style = style(stack);
        lines.add(Component.translatable(style.equals(GREY) ? "gui.tacgear.chute_grey" : "item.tacgear." + style + "_chestplate"));
        lines.add(Component.translatable("tooltip.tacgear.parachute", Component.keybind("key.tacgear.chute")));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return com.tacgear.client.ParachuteRender.item();
            }
        });
    }
}
