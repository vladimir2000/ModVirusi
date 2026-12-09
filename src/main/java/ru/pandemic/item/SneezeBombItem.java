package ru.pandemic.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.entity.SneezeBomb;

/** Чих-бомба: бросается как снежок. */
public class SneezeBombItem extends TooltipItem {
    public SneezeBombItem(Properties props) {
        super(props, "Бросьте в толпу друзей.\nВсе в радиусе 4 блоков подхватят заразу.");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f);
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(SneezeBomb::new, serverLevel, stack, player, 0.0f, 1.5f, 1.0f);
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
