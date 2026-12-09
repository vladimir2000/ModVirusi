package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.PandemicMod;
import ru.pandemic.disease.Category;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseData;

import java.util.List;

/** Многоразовый медицинский инструмент (тонометр, скальпель). Скальпель теперь роняет Опухоль при вырезании рака. */
public class MedicalToolItem extends TooltipItem {
    private final Category category;
    private final boolean surgery;

    public MedicalToolItem(Properties props, Category category, boolean surgery, String tooltip) {
        super(props, tooltip);
        this.category = category;
        this.surgery = surgery;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) treat(sp, sp, hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player instanceof ServerPlayer doctor && target instanceof ServerPlayer patient) {
            treat(doctor, patient, hand);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private void treat(ServerPlayer doctor, ServerPlayer patient, InteractionHand hand) {
        ItemStack stack = doctor.getItemInHand(hand);
        if (doctor.getCooldowns().isOnCooldown(stack)) return;
        List<Disease> found = DiseaseData.active(patient).keySet().stream().filter(d -> d.category() == category).toList();
        String who = doctor == patient ? "" : " (пациент: " + patient.getName().getString() + ")";
        if (surgery) {
            if (found.isEmpty()) {
                doctor.sendSystemMessage(Component.literal("✚ Резать нечего" + who + ". Хирург расстроен.").withStyle(ChatFormatting.GRAY));
                return;
            }
            sound(doctor, SoundEvents.SHEEP_SHEAR, 1.0f);
            patient.level().sendParticles(ParticleTypes.DAMAGE_INDICATOR, patient.getX(), patient.getY() + 1, patient.getZ(), 8, 0.3, 0.3, 0.3, 0.1);
            float dmg = Math.min(4.0f, Math.max(0f, patient.getHealth() - 1.0f));
            if (dmg > 0) patient.hurtServer(patient.level(), patient.damageSources().generic(), dmg);

            boolean removedCancer = found.stream().anyMatch(d -> d.id().startsWith("cancer_"));
            int n = DiseaseData.cureCategory(patient, category);
            doctor.sendSystemMessage(Component.literal("✚ Операция прошла успешно" + who + "! Удалено: " + names(found) + " (" + n + ")")
                    .withStyle(ChatFormatting.GREEN));
            if (doctor != patient) patient.sendSystemMessage(Component.literal("✚ Вас прооперировал " + doctor.getName().getString()
                    + ". Удалено: " + names(found)).withStyle(ChatFormatting.GREEN));
            if (removedCancer) {
                ru.pandemic.entity.TumorMob t = PandemicMod.TUMOR_MOB.get().create(patient.level(), net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                if (t != null) {
                    t.snapTo(patient.getX() + 1.0, patient.getY(), patient.getZ(), patient.getYRot(), 0f);
                    t.setTarget(patient);
                    patient.level().addFreshEntity(t);
                }
                doctor.sendSystemMessage(Component.literal("✚ Из пациента выпала Опухоль, и она в ярости!").withStyle(ChatFormatting.GOLD));
            }
            doctor.getCooldowns().addCooldown(stack, 60);
        } else {
            sound(doctor, SoundEvents.BOOK_PAGE_TURN, 1.4f);
            int sys = 120, dia = 80;
            for (Disease d : found) {
                if (d.id().contains("hypo") || d.id().contains("orthostatic") || d.id().contains("faint") || d.id().contains("brady")) {
                    sys -= 25; dia -= 15;
                } else { sys += 35; dia += 20; }
            }
            sys += doctor.getRandom().nextInt(7) - 3;
            dia += doctor.getRandom().nextInt(5) - 2;
            ChatFormatting col = found.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.RED;
            doctor.sendSystemMessage(Component.literal("💉 Давление" + who + ": " + sys + "/" + dia + " мм рт. ст., пульс "
                    + (60 + doctor.getRandom().nextInt(40) + found.size() * 15)).withStyle(col));
            if (found.isEmpty()) {
                doctor.sendSystemMessage(Component.literal("   Как у космонавта.").withStyle(ChatFormatting.GRAY));
            } else {
                int n = DiseaseData.cureCategory(patient, category);
                doctor.sendSystemMessage(Component.literal("   Давление нормализовано! Вылечено: " + names(found) + " (" + n + ")")
                        .withStyle(ChatFormatting.GREEN));
            }
            doctor.getCooldowns().addCooldown(stack, 40);
        }
        if (!doctor.getAbilities().instabuild) stack.hurtAndBreak(1, doctor, hand);
    }

    private static String names(List<Disease> list) {
        StringBuilder b = new StringBuilder();
        for (Disease d : list) { if (!b.isEmpty()) b.append(", "); b.append(d.name()); }
        return b.toString();
    }

    private static void sound(ServerPlayer p, SoundEvent s, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundSource.PLAYERS, 1.0f, pitch);
    }
}
