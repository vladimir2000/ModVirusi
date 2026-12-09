package ru.pandemic.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.PandemicMod;
import ru.pandemic.entity.FriendlyWorm;

/** Лук из глистов: выпускает дружелюбного глиста, который атакует только враждебных мобов. */
public class WormBowItem extends Item {
    public WormBowItem(Properties props) { super(props); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            FriendlyWorm worm = PandemicMod.FRIENDLY_WORM.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (worm != null) {
                worm.snapTo(player.getX(), player.getEyeY() - 0.2, player.getZ(), player.getYRot(), 0.0F);
                worm.setDeltaMovement(player.getLookAngle().scale(0.9).add(0.0, 0.18, 0.0));
                level.addFreshEntity(worm);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0F, 1.4F);
            }
            if (!player.getAbilities().instabuild) stack.hurtAndBreak(1, player, hand);
            player.getCooldowns().addCooldown(stack, 15);
        }
        return InteractionResult.SUCCESS;
    }
}
