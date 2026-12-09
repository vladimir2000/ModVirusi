package ru.pandemic.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Летающий переносчик болезней на основе летучей мыши:
 * не висит вниз головой, а летит к ближайшему игроку и кусает его.
 * Сама болезнь передаётся в DiseaseEvents.onHurt (по классу атакующего).
 */
public abstract class FlyingPest extends Bat {
    private int biteCooldown;
    private Vec3 wanderTarget;

    protected FlyingPest(EntityType<? extends Bat> type, Level level) {
        super(type, level);
        this.setResting(false);
    }

    /** Радиус, в котором вредитель замечает игрока. */
    protected abstract double chaseRange();

    /** Урон от укуса. */
    protected abstract float biteDamage();

    /** Пауза между укусами в тиках. */
    protected int biteCooldownTicks() { return 60; }

    /** Скорость полёта. */
    protected double flySpeed() { return 0.5; }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        // Не вызываем super: летучая мышь умеет только висеть и летать случайно.
        if (this.isResting()) this.setResting(false);
        if (biteCooldown > 0) biteCooldown--;

        Player target = level.getNearestPlayer(this, chaseRange());
        if (target != null && (target.isCreative() || target.isSpectator())) target = null;

        Vec3 goal;
        if (target != null) {
            goal = target.position().add(0, target.getBbHeight() * 0.6, 0);
            if (biteCooldown == 0 && this.getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                target.hurtServer(level, this.damageSources().mobAttack(this), biteDamage());
                biteCooldown = biteCooldownTicks();
                // Отлетаем после укуса
                this.setDeltaMovement(this.getDeltaMovement().add(
                        (this.random.nextDouble() - 0.5) * 0.8, 0.4, (this.random.nextDouble() - 0.5) * 0.8));
            }
            if (biteCooldown > biteCooldownTicks() / 2) goal = goal.add(0, 2.0, 0); // кружим над жертвой
        } else {
            if (wanderTarget == null || this.random.nextInt(40) == 0 || wanderTarget.closerThan(this.position(), 2.0)
                    || !level.isEmptyBlock(net.minecraft.core.BlockPos.containing(wanderTarget))) {
                wanderTarget = new Vec3(
                        this.getX() + this.random.nextInt(9) - 4,
                        this.getY() + this.random.nextInt(5) - 2,
                        this.getZ() + this.random.nextInt(9) - 4);
            }
            goal = wanderTarget;
        }

        double dx = goal.x - this.getX();
        double dy = goal.y - this.getY();
        double dz = goal.z - this.getZ();
        double s = flySpeed();
        Vec3 m = this.getDeltaMovement();
        Vec3 n = m.add((Math.signum(dx) * s - m.x) * 0.1, (Math.signum(dy) * 0.7 - m.y) * 0.1, (Math.signum(dz) * s - m.z) * 0.1);
        this.setDeltaMovement(n);
        float yRot = (float) (Mth.atan2(n.z, n.x) * 180.0 / Math.PI) - 90.0f;
        this.zza = 0.5f;
        this.setYRot(this.getYRot() + Mth.wrapDegrees(yRot - this.getYRot()));
    }
}
