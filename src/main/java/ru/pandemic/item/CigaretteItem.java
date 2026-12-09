package ru.pandemic.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.NewContent;

/** Сигарета: сила и скорость на минуту, тошнота на секунду, и рак. */
public class CigaretteItem extends TooltipItem {
    /** Шанс получить случайный рак от одной сигареты (1.0 = всегда). */
    public static final double CANCER_CHANCE = 0.5;

    public CigaretteItem(Properties props, String tooltip) { super(props, tooltip); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (sp.getCooldowns().isOnCooldown(stack)) return InteractionResult.PASS;
            sp.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1200, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.SPEED, 1200, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20, 0));
            sp.level().sendParticles(ParticleTypes.SMOKE, sp.getX(), sp.getEyeY(), sp.getZ(), 12, 0.2, 0.1, 0.2, 0.02);
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 0.6f, 1.4f);
            if (sp.getRandom().nextDouble() < CANCER_CHANCE) NewContent.giveRandomCancer(sp, "курение");
            if (!sp.getAbilities().instabuild) stack.shrink(1);
            sp.getCooldowns().addCooldown(stack, 40);
        }
        return InteractionResult.SUCCESS;
    }
}
