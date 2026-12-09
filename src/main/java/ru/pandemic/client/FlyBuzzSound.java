package ru.pandemic.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import ru.pandemic.entity.Housefly;

/** Жужжание мухи: как у пчелы, только выше, громче и с противным «дрожанием». Звучит без перерыва. */
public class FlyBuzzSound extends AbstractTickableSoundInstance {
    private final Housefly fly;

    public FlyBuzzSound(Housefly fly) {
        super(SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.fly = fly;
        this.x = fly.getX();
        this.y = fly.getY();
        this.z = fly.getZ();
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0f;
        this.pitch = 1.8f;
    }

    @Override
    public void tick() {
        if (fly.isRemoved() || !fly.isAlive()) {
            this.stop();
            return;
        }
        this.x = fly.getX();
        this.y = fly.getY();
        this.z = fly.getZ();
        float t = fly.tickCount;
        float speed = (float) fly.getDeltaMovement().length();
        // высокий писк, который «плавает» туда-сюда и резко дёргается — очень раздражает
        this.pitch = Mth.clamp(1.75f + Mth.sin(t * 0.9f) * 0.15f + Mth.sin(t * 0.13f) * 0.1f + speed * 0.4f
                + (fly.getRandom().nextInt(12) == 0 ? 0.2f : 0f), 0.5f, 2.0f);
        this.volume = 1.1f + Mth.sin(t * 0.37f) * 0.25f;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return !fly.isSilent();
    }
}
