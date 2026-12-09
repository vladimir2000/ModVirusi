package ru.pandemic.disease;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Долгие «фантомные» звуки, которые слышит только больной: звон в ушах, шум, свист.
 * Звук повторяется много раз подряд в течение нескольких секунд и звучит сразу в несколько слоёв — громко.
 */
public final class Ringing {
    private Ringing() {}

    private static final class Ring {
        final SoundEvent sound;
        final float pitch;
        final int interval;
        final int layers;
        int ticksLeft;

        Ring(SoundEvent sound, float pitch, int ticks, int interval, int layers) {
            this.sound = sound; this.pitch = pitch; this.ticksLeft = ticks; this.interval = interval; this.layers = layers;
        }
    }

    private static final Map<UUID, Ring> ACTIVE = new ConcurrentHashMap<>();

    /** Запустить звон: звук каждые interval тиков в течение ticks тиков, layers копий одновременно. */
    public static void start(ServerPlayer p, SoundEvent sound, float pitch, int ticks, int interval, int layers) {
        ACTIVE.put(p.getUUID(), new Ring(sound, pitch, ticks, Math.max(1, interval), Math.max(1, layers)));
    }

    public static boolean active(ServerPlayer p) {
        return ACTIVE.containsKey(p.getUUID());
    }

    /** Вызывается каждый тик игрока. */
    public static void tick(ServerPlayer p) {
        Ring r = ACTIVE.get(p.getUUID());
        if (r == null) return;
        if (r.ticksLeft-- <= 0 || !p.isAlive()) {
            ACTIVE.remove(p.getUUID());
            return;
        }
        if (r.ticksLeft % r.interval != 0) return;
        for (int i = 0; i < r.layers; i++) {
            // каждый слой чуть в другом месте вокруг головы — звук «заполняет» голову
            double a = (p.tickCount * 0.7 + i * 2.1);
            p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(r.sound), SoundSource.MASTER,
                    p.getX() + Math.cos(a) * 0.5, p.getEyeY(), p.getZ() + Math.sin(a) * 0.5, 1.0f, r.pitch, p.getRandom().nextLong()));
        }
    }
}
