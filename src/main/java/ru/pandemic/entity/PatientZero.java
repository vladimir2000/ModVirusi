package ru.pandemic.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;

/** Нулевой пациент: огромный больной зомби-босс с аурой заразы. */
public class PatientZero extends Zombie {
    public PatientZero(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.xpReward = 100;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 100.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.NOXIOUS_GAS, this.getX(), this.getY() + 1.2, this.getZ(), 3, 1.0, 1.0, 1.0, 0.01);
        }
        if (this.tickCount % 60 == 0) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(6))) {
                DiseaseEvents.tryInfect(p, Diseases.randomContagious(this.getRandom()), 0.12, "аура Нулевого пациента");
            }
        }
    }
}
