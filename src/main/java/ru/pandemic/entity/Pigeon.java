package ru.pandemic.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ru.pandemic.PandemicMod;

/** Голубь: мирная птица. Но рядом с ним можно подхватить пситтакоз, сальмонеллёз и птичий грипп. */
public class Pigeon extends Chicken {
    public Pigeon(EntityType<? extends Chicken> type, Level level) {
        super(type, level);
    }

    @Override
    public @Nullable Chicken getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return PandemicMod.PIGEON.get().create(level, EntitySpawnReason.BREEDING);
    }
}
