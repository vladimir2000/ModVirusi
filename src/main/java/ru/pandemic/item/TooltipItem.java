package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Обычный предмет с подсказкой. */
public class TooltipItem extends Item {
    private final String tooltip;

    public TooltipItem(Properties props, String tooltip) {
        super(props);
        this.tooltip = tooltip;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        for (String line : tooltip.split("\n")) {
            builder.accept(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }
}
