package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseData;

import java.util.List;

/** Бинт: лечит переломы и ожоги. ПКМ — на себе, ПКМ по игроку — на нём. */
public class BandageItem extends TooltipItem {
    public BandageItem(Properties props, String tooltip) { super(props, tooltip); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) apply(sp, sp, hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player instanceof ServerPlayer doctor && target instanceof ServerPlayer patient) {
            apply(doctor, patient, hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static boolean treatable(Disease d) {
        String id = d.id();
        return id.startsWith("broken_") || id.startsWith("burn_") || id.contains("fracture");
    }

    private void apply(ServerPlayer doctor, ServerPlayer patient, InteractionHand hand) {
        ItemStack stack = doctor.getItemInHand(hand);
        if (doctor.getCooldowns().isOnCooldown(stack)) return;
        List<Disease> found = DiseaseData.active(patient).keySet().stream().filter(BandageItem::treatable).toList();
        if (found.isEmpty()) {
            doctor.sendSystemMessage(Component.literal("Бинтовать нечего: ни переломов, ни ожогов.").withStyle(ChatFormatting.GRAY));
            return;
        }
        for (Disease d : found) DiseaseData.cure(patient, d, true);
        doctor.level().playSound(null, patient.getX(), patient.getY(), patient.getZ(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0f, 1.0f);
        doctor.sendSystemMessage(Component.literal("✚ Перевязано, вылечено болезней: " + found.size()).withStyle(ChatFormatting.GREEN));
        if (!doctor.getAbilities().instabuild) stack.shrink(1);
        doctor.getCooldowns().addCooldown(stack, 20);
    }
}
