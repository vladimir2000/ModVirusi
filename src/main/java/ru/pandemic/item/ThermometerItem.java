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
import ru.pandemic.disease.Diseases;

import java.util.Map;

/** Градусник: показывает, чем болеет игрок. ПКМ — себя, ПКМ по другому игроку — его. */
public class ThermometerItem extends TooltipItem {
    public ThermometerItem(Properties props) {
        super(props, "ПКМ — проверить себя\nПКМ по игроку — проверить его\nСтеклянный! Выдержит 20 измерений,\nпотом разобьётся, и разольётся ртуть");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) {
            report(sp, sp);
            wear(sp, hand);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player instanceof ServerPlayer doctor && target instanceof ServerPlayer patient) {
            report(doctor, patient);
            wear(doctor, hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /** Тратит прочность; если градусник разбился — разливается ртуть. */
    private static void wear(ServerPlayer p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (p.getAbilities().instabuild) return;
        stack.hurtAndBreak(1, p, hand);
        if (stack.isEmpty()) {
            ru.pandemic.disease.MercurySpill.spill(p);
        } else {
            p.getCooldowns().addCooldown(stack, 10);
        }
    }

    public static void report(ServerPlayer doctor, ServerPlayer patient) {
        doctor.level().playSound(null, doctor.getX(), doctor.getY(), doctor.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 2.0f);
        Map<Disease, Integer> active = DiseaseData.active(patient);
        double temp = DiseaseData.temperature(patient) + patient.getRandom().nextDouble() * 0.3;
        doctor.sendSystemMessage(Component.literal("🌡 Диагноз: " + patient.getName().getString() + " — " + String.format("%.1f", temp) + "°C")
                .withStyle(ChatFormatting.YELLOW));
        if (temp >= 40.5) {
            doctor.sendSystemMessage(Component.literal("   🔥 ОПАСНЫЙ ЖАР! Можно загореться — держитесь ближе к воде!").withStyle(ChatFormatting.GOLD));
        } else if (temp >= 39.0) {
            doctor.sendSystemMessage(Component.literal("   Высокая температура. Ещё чуть-чуть — и задымится.").withStyle(ChatFormatting.GOLD));
        }
        if (active.isEmpty()) {
            doctor.sendSystemMessage(Component.literal("   Здоров как бык. Подозрительно здоров.").withStyle(ChatFormatting.GREEN));
        }
        for (Map.Entry<Disease, Integer> e : active.entrySet()) {
            Disease d = e.getKey();
            doctor.sendSystemMessage(Component.literal("   • ").append(d.displayName())
                    .append(Component.literal(" [" + d.category().title + "] " + (d.permanent() ? "навсегда" : "ещё " + DiseaseData.formatTime(e.getValue()))
                            + " — лечить: " + d.cureText()).withStyle(ChatFormatting.GRAY)));
        }
        int vac = DiseaseData.vaccineSeconds(patient);
        if (vac > 0) {
            doctor.sendSystemMessage(Component.literal("   Привит вакциной ещё " + DiseaseData.formatTime(vac)).withStyle(ChatFormatting.AQUA));
        }
        StringBuilder imm = new StringBuilder();
        for (Disease d : Diseases.all()) {
            if (DiseaseData.immunitySeconds(patient, d) > 0) {
                if (!imm.isEmpty()) imm.append(", ");
                imm.append(d.name());
            }
        }
        if (!imm.isEmpty()) {
            doctor.sendSystemMessage(Component.literal("   Иммунитет: " + imm).withStyle(ChatFormatting.DARK_AQUA));
        }
    }
}
