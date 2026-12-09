package ru.pandemic.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;

/** Чихающий зомби: чихает на игроков и заражает вирусами. */
public class SneezyZombie extends Zombie {
    public SneezyZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tickCount % 100 == 0 && this.getRandom().nextFloat() < 0.5f) {
            Vec3 look = this.getLookAngle();
            level.sendParticles(ParticleTypes.SNEEZE, this.getX() + look.x, this.getEyeY(), this.getZ() + look.z,
                    15, 0.2, 0.2, 0.2, 0.1);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PANDA_SNEEZE, SoundSource.HOSTILE, 1.5f, 0.6f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(3))) {
                DiseaseEvents.tryInfect(p, Diseases.get("sneezles"), 0.35, "на вас чихнул зомби");
            }
            for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, this.getBoundingBox().inflate(3))) {
                ru.pandemic.disease.VillagerSickness.infect(v, Diseases.get("sneezles"), 0.35);
            }
        }
    }
}
