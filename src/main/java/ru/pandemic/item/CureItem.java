package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * Универсальное лекарство: при использовании (ПКМ) выполняет действие над игроком.
 * action возвращает true, если предмет нужно потратить.
 */
public class CureItem extends Item {
    private final BiFunction<ServerPlayer, ItemStack, Boolean> action;
    private final String tooltip;
    private final SoundEvent sound;

    public CureItem(Properties props, String tooltip, SoundEvent sound, BiFunction<ServerPlayer, ItemStack, Boolean> action) {
        super(props);
        this.action = action;
        this.tooltip = tooltip;
        this.sound = sound;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            if (action.apply(sp, stack)) {
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), sound, SoundSource.PLAYERS, 1.0f, 1.0f);
                stack.consume(1, player);
                player.getCooldowns().addCooldown(stack, 20);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        for (String line : tooltip.split("\n")) {
            builder.accept(Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }
}
