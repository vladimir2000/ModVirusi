package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseData;
import ru.pandemic.disease.Diseases;

/** Обычная плоть (падает с жителей). Если съесть, можно заболеть Куру. */
public class FleshItem extends TooltipItem {
    public FleshItem(Properties props, String tooltip) { super(props, tooltip); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            sp.getFoodData().setFoodLevel(Math.min(20, sp.getFoodData().getFoodLevel() + 4));
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1.0f, 0.8f);
            Disease kuru = Diseases.get("kuru");
            if (kuru != null) DiseaseData.infect(sp, kuru, "съели обычную плоть", true);
            else sp.sendSystemMessage(Component.literal("Вкусно, но странно.").withStyle(ChatFormatting.GRAY));
            if (!sp.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
