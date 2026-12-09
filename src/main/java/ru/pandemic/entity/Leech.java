package ru.pandemic.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidType;

/** Пиявка: живёт в воде, присасывается к игроку и заражает болезнями крови. */
public class Leech extends Monster {
    public Leech(EntityType<? extends Monster> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 1.5)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean canDrownInFluidType(FluidType type) { return false; }
    @Override public boolean canBreatheUnderwater() { return true; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide() && this.isInWater()) {
            Vec3 goal = this.getTarget() != null ? this.getTarget().position().add(0, 0.3, 0)
                    : this.position().add(Math.sin(this.tickCount * 0.05) * 3, Math.sin(this.tickCount * 0.03), Math.cos(this.tickCount * 0.05) * 3);
            Vec3 d = goal.subtract(this.position());
            if (d.lengthSqr() > 0.01) {
                Vec3 v = d.normalize().scale(0.06);
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(v.x, v.y + 0.02, v.z));
                this.setYRot((float) (Math.atan2(d.z, d.x) * 180.0 / Math.PI) - 90f);
                this.yBodyRot = this.getYRot();
            }
        }
    }

    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SLIME_HURT_SMALL; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH_SMALL; }
}
