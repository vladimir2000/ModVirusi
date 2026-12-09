package ru.pandemic.disease;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import ru.pandemic.entity.ResidentCentipede;

/** Укусы Жительской многоножки заражают сразу несколькими болезнями. */
public final class CentipedeEvents {
    private CentipedeEvents() {}

    public static void register() {
        LivingHurtEvent.BUS.addListener(CentipedeEvents::onHurt);
    }

    private static Disease pick(RandomSource r, String... ids) {
        return Diseases.get(ids[r.nextInt(ids.length)]);
    }

    private static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!(event.getSource().getEntity() instanceof ResidentCentipede)) return;
        RandomSource r = p.getRandom();
        DiseaseEvents.tryInfect(p, Diseases.random(r), 0.8, "укус Жительской многоножки");
        DiseaseEvents.tryInfect(p, Diseases.randomOf(r, Category.BACTERIA), 0.5, "укус Жительской многоножки");
        DiseaseEvents.tryInfect(p, pick(r, "zombification", "food_poisoning", "dysentery", "cholera", "typhoid", "e_coli", "salmonellosis", "shit_syndrome"), 0.5, "укус Жительской многоножки");
    }
}
