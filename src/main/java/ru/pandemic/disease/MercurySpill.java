package ru.pandemic.disease;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Разлитая ртуть от разбитого градусника: облако отравления + болезнь «Отравление ртутью» рядом. */
public final class MercurySpill {
    private MercurySpill() {}

    private record Spill(ServerLevel level, Vec3 pos, long until) {}

    private static final List<Spill> SPILLS = new ArrayList<>();
    public static final int SECONDS = 90;

    public static void spill(ServerPlayer p) {
        ServerLevel level = p.level();
        Vec3 pos = p.position();
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.4f);
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
        cloud.setRadius(3.0f);
        cloud.setRadiusPerTick(0f);
        cloud.setDuration(SECONDS * 20);
        cloud.setWaitTime(10);
        cloud.setCustomParticle(new DustParticleOptions(0xC8C8D2, 1.2f));
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
        level.addFreshEntity(cloud);
        level.sendParticles(new DustParticleOptions(0xD8D8E0, 1.5f), pos.x, pos.y + 0.1, pos.z, 60, 1.2, 0.05, 1.2, 0.0);
        level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.5, pos.z, 15, 0.3, 0.2, 0.3, 0.1);
        SPILLS.add(new Spill(level, pos, level.getGameTime() + SECONDS * 20L));
        for (ServerPlayer o : level.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(16))) {
            o.sendSystemMessage(Component.literal("☣ " + p.getName().getString() + " разбил градусник! Ртуть разлилась — отойдите и проветрите!")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    /** Игрок рядом с разлитой ртутью (в пределах 4 блоков). */
    public static boolean near(ServerPlayer p) {
        long now = p.level().getGameTime();
        SPILLS.removeIf(s -> s.until < now || s.level.getServer() != p.level().getServer());
        for (Spill s : SPILLS) {
            if (s.level == p.level() && s.pos.distanceToSqr(p.position()) < 16) return true;
        }
        return false;
    }
}
