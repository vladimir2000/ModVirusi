package ru.pandemic.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jspecify.annotations.Nullable;

/** Заразный скелет: без лука, бьёт костлявыми руками и заражает анорексией. Весь в зелёной слизи. */
public class InfectedSkeleton extends Skeleton {
    public InfectedSkeleton(EntityType<? extends Skeleton> type, Level level) {
        super(type, level);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        // никакого лука — только руки
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.setCanPickUpLoot(false);
        this.reassessWeaponGoal();
        return data;
    }

    @Override
    public void startFreezeConversion(int time) {
        // в зимогора не превращается
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.tickCount % 10 == 0) {
            level.sendParticles(new DustParticleOptions(0x6EC83C, 1.0f), this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.25, 0.5, 0.25, 0);
        }
    }
}
