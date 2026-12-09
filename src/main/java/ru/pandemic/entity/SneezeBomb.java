package ru.pandemic.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import ru.pandemic.PandemicMod;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;

/** Чих-бомба: при попадании заражает всех игроков в радиусе 4 блоков случайной заразной болезнью. */
public class SneezeBomb extends ThrowableItemProjectile {
    public SneezeBomb(EntityType<? extends SneezeBomb> type, Level level) {
        super(type, level);
    }

    public SneezeBomb(Level level, LivingEntity owner, ItemStack stack) {
        super(PandemicMod.SNEEZE_BOMB_ENTITY.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return PandemicMod.SNEEZE_BOMB.get();
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SNEEZE, this.getX(), this.getY(), this.getZ(), 80, 2.0, 1.0, 2.0, 0.05);
            level.sendParticles(ParticleTypes.NOXIOUS_GAS_CLOUD, this.getX(), this.getY(), this.getZ(), 3, 1.0, 0.5, 1.0, 0.0);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PANDA_SNEEZE, SoundSource.PLAYERS, 2.0f, 0.5f);
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(4))) {
                DiseaseEvents.tryInfect(p, Diseases.randomContagious(this.getRandom()), 0.8, "чих-бомба");
            }
            for (var v : level.getEntitiesOfClass(net.minecraft.world.entity.npc.villager.Villager.class, this.getBoundingBox().inflate(4))) {
                ru.pandemic.disease.VillagerSickness.infect(v, Diseases.randomContagious(this.getRandom()), 0.8);
            }
            this.discard();
        }
    }
}
