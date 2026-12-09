package ru.pandemic.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import ru.pandemic.disease.BodyState;

/** Желудочная кислота: жжёт живых, портит броню, растворяет предметы. Помогает Антацид. */
public class AcidBlock extends Block {
    public AcidBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (level.isClientSide() || !(level instanceof ServerLevel sl)) return;
        if (entity instanceof ItemEntity) {
            entity.discard();
            return;
        }
        if (!(entity instanceof LivingEntity le) || le instanceof Monster) return;
        if (le instanceof ServerPlayer sp && BodyState.tag(sp).getLongOr("antacid_until", 0L) > sl.getGameTime()) return;
        if (le.tickCount % 10 != 0) return;
        le.hurtServer(sl, level.damageSources().generic(), 2.0f);
        sl.sendParticles(new DustParticleOptions(0x9ACD32, 1.0f), le.getX(), le.getY() + 0.5, le.getZ(), 6, 0.3, 0.3, 0.3, 0);
        if (le.tickCount % 40 == 0) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack st = le.getItemBySlot(slot);
                if (!st.isEmpty() && st.isDamageableItem()) st.hurtAndBreak(1, le, slot);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) == 0) {
            level.addParticle(new DustParticleOptions(0xB5E04A, 1.0f),
                    pos.getX() + random.nextDouble(), pos.getY() + 1.0, pos.getZ() + random.nextDouble(), 0, 0.05, 0);
        }
    }
}
