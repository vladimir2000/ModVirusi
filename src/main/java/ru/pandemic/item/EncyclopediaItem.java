package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.pandemic.client.ClientHooks;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.DiseaseData;
import ru.pandemic.disease.Diseases;

/**
 * SCP-1025 «Энциклопедия распространённых заболеваний».
 * Открывает книгу со всеми болезнями мода... и заражает читателя той, про которую он «прочитал».
 */
public class EncyclopediaItem extends TooltipItem {
    public EncyclopediaItem(Properties props) {
        super(props, "SCP-1025. Класс объекта: Безопасный.\nУ читателей проявляются симптомы болезней,\nо которых они читали.\nЧитать на свой страх и риск.");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            ClientHooks.openEncyclopedia();
        } else if (player instanceof ServerPlayer sp) {
            float roll = sp.getRandom().nextFloat();
            java.util.List<Disease> cancers = Diseases.all().stream().filter(x -> x.id().startsWith("cancer_")).toList();
            Disease d = roll < 0.02f ? cancers.get(sp.getRandom().nextInt(cancers.size()))
                    : roll < 0.06f ? Diseases.randomPermanent(sp.getRandom()) : Diseases.random(sp.getRandom());
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 1.0f);
            boolean got = DiseaseData.infect(sp, d, "вы прочитали статью в SCP-1025", false);
            if (!got) {
                sp.sendSystemMessage(Component.literal("Вы прочитали статью «" + d.name() + "», но ваш иммунитет выдержал.")
                        .withStyle(ChatFormatting.GRAY));
            }
            player.getCooldowns().addCooldown(stack, 200);
        }
        return InteractionResult.SUCCESS;
    }
}
