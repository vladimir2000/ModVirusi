package ru.pandemic.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseData;
import ru.pandemic.disease.Diseases;

import java.util.List;

/** Опухоль после операции. Если съесть (ПКМ) — заразишься СЛУЧАЙНЫМ РАКОМ. */
public class TumorItem extends TooltipItem {
    public TumorItem(Properties props, String tooltip) { super(props, tooltip); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            List<Disease> cancers = Diseases.all().stream().filter(d -> d.id().startsWith("cancer_")).toList();
            if (!cancers.isEmpty()) {
                Disease cancer = cancers.get(sp.getRandom().nextInt(cancers.size()));
                DiseaseData.infect(sp, cancer, "вы съели опухоль", true);
            }
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
