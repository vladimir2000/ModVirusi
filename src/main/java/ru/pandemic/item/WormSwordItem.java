package ru.pandemic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import ru.pandemic.disease.DiseaseEvents;
import ru.pandemic.disease.Diseases;

import java.util.function.Consumer;

/** Меч из глистов: трофей Огромного глиста. 10 урона, заражает игроков глистами. Скрафтить нельзя. */
public class WormSwordItem extends Item {
    private static final String[] WORMS = {"worms", "ascariasis", "pinworms", "tapeworm", "toxocariasis", "diphyllobothriasis"};

    public WormSwordItem(Properties props) {
        super(props);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity mob, LivingEntity attacker) {
        super.hurtEnemy(stack, mob, attacker);
        if (mob instanceof ServerPlayer p && attacker != p) {
            String id = WORMS[p.getRandom().nextInt(WORMS.length)];
            DiseaseEvents.tryInfect(p, Diseases.get(id) != null ? Diseases.get(id) : Diseases.get("worms"), 0.6, "удар Мечом из глистов");
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.literal("Трофей Огромного глиста. Шевелится.").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.literal("Заражает игроков глистами").withStyle(ChatFormatting.DARK_GREEN));
    }
}
