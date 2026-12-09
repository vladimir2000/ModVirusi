package ru.pandemic.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.pandemic.PandemicMod;

/** Метан: невидимый газ в толстой кишке. Взрывается от огня. */
public class MethaneBlock extends Block {
    public MethaneBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!level.isClientSide() && entity.isOnFire()) explode(level, pos);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.addParticle(new DustParticleOptions(0x9ACD32, 0.8f),
                    pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0, 0.01, 0);
        }
    }

    /** Цепной взрыв: весь газ рядом сгорает с одним большим взрывом. */
    public static void explode(Level level, BlockPos origin) {
        if (!(level instanceof ServerLevel sl)) return;
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(origin.offset(-4, -3, -4), origin.offset(4, 3, 4))) {
            if (sl.getBlockState(q).is(PandemicMod.METHANE.get())) {
                sl.setBlock(q, PandemicMod.CAVITY.get().defaultBlockState(), 3);
                n++;
            }
        }
        if (n == 0) return;
        sl.sendParticles(ParticleTypes.FLAME, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, 30, 1.5, 1.0, 1.5, 0.05);
        sl.explode(null, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, Math.min(5.0f, 1.5f + n * 0.15f), Level.ExplosionInteraction.NONE);
    }
}
