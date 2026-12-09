package ru.pandemic.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;

/** Летучая мышь-вампир: охотится на игроков и разносит бешенство, коронавирус, Эболу и Нипах. */
public class VampireBat extends FlyingPest {
    public VampireBat(EntityType<? extends Bat> type, Level level) {
        super(type, level);
    }

    @Override protected double chaseRange() { return 16.0; }
    @Override protected float biteDamage() { return 2.0f; }
    @Override protected int biteCooldownTicks() { return 60; }
    @Override protected double flySpeed() { return 0.55; }
}
