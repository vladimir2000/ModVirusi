package ru.pandemic.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;

/** Комар: пищит, кусает и разносит малярию, денге, Зику и жёлтую лихорадку. */
public class Mosquito extends FlyingPest {
    public Mosquito(EntityType<? extends Bat> type, Level level) {
        super(type, level);
    }

    @Override protected double chaseRange() { return 12.0; }
    @Override protected float biteDamage() { return 1.0f; }
    @Override protected int biteCooldownTicks() { return 80; }
    @Override protected double flySpeed() { return 0.45; }
}
