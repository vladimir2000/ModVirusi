package ru.pandemic.entity;

import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import ru.pandemic.PandemicMod;

/** Огромный глист — босс Желудка. Призывает маленьких какашек, при смерти роняет Меч из глистов. */
public class GiantWorm extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), Component.translatable("entity.pandemic.giant_worm"),
            BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
    private int summonCooldown = 100;

    public GiantWorm(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 80;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 250.0)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.tickCount % 5 == 0) {
            level.sendParticles(new DustParticleOptions(0xE8A0A8, 1.6f), this.getX(), this.getY() + 1.0, this.getZ(), 3, 1.2, 0.6, 1.2, 0);
        }
        if (summonCooldown > 0) summonCooldown--;
        if (this.getTarget() instanceof Player && summonCooldown == 0) {
            summonCooldown = 160 + this.random.nextInt(80);
            int near = level.getEntitiesOfClass(Poop.class, this.getBoundingBox().inflate(24)).size();
            int n = Math.min(2 + this.random.nextInt(3), 8 - near);
            for (int i = 0; i < n; i++) {
                Poop p = PandemicMod.POOP.get().create(level, EntitySpawnReason.MOB_SUMMONED);
                if (p == null) continue;
                double a = this.random.nextDouble() * Math.PI * 2;
                p.snapTo(this.getX() + Math.cos(a) * 2.5, this.getY() + 0.5, this.getZ() + Math.sin(a) * 2.5, this.random.nextFloat() * 360f, 0f);
                p.setTarget(this.getTarget());
                level.addFreshEntity(p);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, p.getX(), p.getY() + 0.3, p.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            }
            if (n > 0) this.playSound(SoundEvents.SLIME_SQUISH, 2.0f, 0.4f);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public void setCustomName(net.minecraft.network.chat.@org.jspecify.annotations.Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return distSqr > 160 * 160;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.5f + this.random.nextFloat() * 0.2f; }
    @Override protected float getSoundVolume() { return 2.0f; }
}
