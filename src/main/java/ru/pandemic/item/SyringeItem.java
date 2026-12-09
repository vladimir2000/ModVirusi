package ru.pandemic.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.DiseaseData;
import ru.pandemic.disease.Diseases;

/** Шприц с мутным штаммом: ПКМ — уколоть себя, удар — уколоть другого игрока. */
public class SyringeItem extends TooltipItem {
    public SyringeItem(Properties props) {
        super(props, "ПКМ — уколоть себя (зачем?)\nУдарить игрока — заразить его случайной болезнью\nОтличный розыгрыш для друзей!");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer sp) {
            DiseaseData.infect(sp, Diseases.random(sp.getRandom()), "вы укололи себя шприцем", true);
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 1.0f, 1.0f);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target instanceof ServerPlayer victim) {
            DiseaseData.infect(victim, Diseases.random(victim.getRandom()),
                    "вас уколол шприцем " + attacker.getName().getString(), true);
            victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 1.0f, 1.0f);
            stack.shrink(1);
        }
    }
}
