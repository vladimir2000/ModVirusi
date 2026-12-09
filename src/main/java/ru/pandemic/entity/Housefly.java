package ru.pandemic.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;

/** Муха: садится на вас и разносит дизентерию, холеру и тиф. */
public class Housefly extends FlyingPest {
    public Housefly(EntityType<? extends Bat> type, Level level) {
        super(type, level);
    }

    @Override protected double chaseRange() { return 10.0; }
    @Override protected float biteDamage() { return 0.5f; }
    @Override protected int biteCooldownTicks() { return 100; }
    @Override protected double flySpeed() { return 0.5; }
}
