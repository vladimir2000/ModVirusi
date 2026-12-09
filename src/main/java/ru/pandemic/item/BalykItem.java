package ru.pandemic.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Балык — аномальная рыба. Пока лежит в инвентаре, вы ничего не видите. */
public class BalykItem extends TooltipItem {
    public BalykItem(Properties props) {
        super(props, "Почувствуй себя Аей");
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (owner instanceof LivingEntity living) {
            MobEffectInstance cur = living.getEffect(MobEffects.BLINDNESS);
            if (cur == null || cur.getDuration() < 30) {
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, true, false, true));
            }
        }
    }
}
