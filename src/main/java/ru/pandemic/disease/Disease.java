package ru.pandemic.disease;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Описание одной болезни.
 *
 * @param id           внутреннее имя (для команд), латиницей
 * @param name         название на русском
 * @param description  статья из «Энциклопедии болезней»
 * @param category     тип болезни -> каким лекарством лечится
 * @param contagious   передаётся ли другим игрокам рядом
 * @param minSeconds   минимальная длительность
 * @param maxSeconds   максимальная длительность
 * @param symptom      вызывается раз в секунду, пока игрок болеет
 * @param onEnd        вызывается при выздоровлении (снять модификаторы и т.п.)
 * @param chat         если не null — меняет сообщения игрока в чате
 * @param permanent    хроническая: не проходит сама, не лечится смертью и обычными лекарствами (только SCP-500)
 */
public record Disease(
        String id,
        String name,
        String description,
        Category category,
        boolean contagious,
        int minSeconds,
        int maxSeconds,
        Consumer<ServerPlayer> symptom,
        Consumer<ServerPlayer> onEnd,
        UnaryOperator<String> chat,
        boolean permanent
) {
    /** Чем лечить — для подсказок. */
    public String cureText() {
        return permanent ? (category.curesChronic() ? category.cureName + " или SCP-500" : "только SCP-500 (хроническая)") : category.cureName;
    }

    /** Тип для подсказок, например «Вирус, заразная, хроническая». */
    public String typeText() {
        return category.title + (contagious ? ", заразная" : "") + (permanent ? ", хроническая" : "");
    }

    public MutableComponent displayName() {
        return Component.literal(name).withStyle(category.color);
    }
}
