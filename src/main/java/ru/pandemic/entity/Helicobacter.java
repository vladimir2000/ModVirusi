package ru.pandemic.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import ru.pandemic.disease.BodyState;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;

/** Хеликобактер — второй босс Желудка. Плюётся кислотой, вызывает язву и устраивает кислотный дождь. */
public class Helicobacter extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(java.util.UUID.randomUUID(), Component.translatable("entity.pandemic.helicobacter"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
    private int spitCooldown = 80;
    private int rainCooldown = 300;

    public Helicobacter(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 90;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 180.0)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 40.0);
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

    private static boolean protectedBy(ServerPlayer p, long now) {
        return BodyState.tag(p).getLongOr("antacid_until", 0L) > now;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        boolean rage = this.getHealth() < this.getMaxHealth() * 0.5f;
        if (this.tickCount % 5 == 0) {
            level.sendParticles(new DustParticleOptions(0x9ACD32, 1.6f), this.getX(), this.getY() + 1.2, this.getZ(), 3, 1.4, 0.8, 1.4, 0);
        }
        if (spitCooldown > 0) spitCooldown--;
        if (rainCooldown > 0) rainCooldown--;
        if (this.getTarget() instanceof ServerPlayer t && spitCooldown == 0) {
            spitCooldown = (rage ? 60 : 100) + this.random.nextInt(60);
            spit(level, t, rage);
        }
        if (rainCooldown == 0 && this.getTarget() != null) {
            rainCooldown = 400;
            for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(20))) {
                level.sendParticles(new DustParticleOptions(0xB5E04A, 1.4f), sp.getX(), sp.getY() + 2.5, sp.getZ(), 40, 1.5, 0.5, 1.5, 0);
                if (!protectedBy(sp, level.getGameTime())) {
                    sp.hurtServer(level, this.damageSources().mobAttack(this), 3.0f);
                    sp.sendSystemMessage(Component.literal("☣ Кислотный дождь! Нужен Антацид."));
                }
            }
        }
    }

    private void spit(ServerLevel level, ServerPlayer t, boolean rage) {
        Vec3 from = this.position().add(0, this.getBbHeight() * 0.6, 0).add(this.getLookAngle().scale(2.0));
        Vec3 to = t.position().add(0, t.getBbHeight() * 0.6, 0);
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.1) return;
        Vec3 step = d.scale(1.0 / len);
        for (double i = 0; i < len; i += 0.6) {
            Vec3 q = from.add(step.scale(i));
            level.sendParticles(new DustParticleOptions(0x9ACD32, 1.4f), q.x, q.y, q.z, 2, 0.05, 0.05, 0.05, 0);
        }
        this.playSound(SoundEvents.SLIME_SQUISH, 2.0f, 0.5f);
        boolean prot = protectedBy(t, level.getGameTime());
        t.hurtServer(level, this.damageSources().mobAttack(this), prot ? 2.0f : (rage ? 7.0f : 5.0f));
        if (!prot) t.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        if (!prot && this.random.nextFloat() < 0.3f) DiseaseEvents.tryInfect(t, Diseases.get("ulcer"), 1.0, "кислотный плевок Хеликобактера");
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
