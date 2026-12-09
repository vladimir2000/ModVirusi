package ru.pandemic.disease;

import net.minecraft.ChatFormatting;

/**
 * Тип болезни. От типа зависит, каким лекарством её лечить.
 */
public enum Category {
    VIRUS("Вирус", "Куриный бульон", ChatFormatting.AQUA),
    BACTERIA("Бактерия", "Антибиотик", ChatFormatting.GREEN),
    STOMACH("Желудочная", "Активированный уголь", ChatFormatting.GOLD),
    MIND("Мозговая", "Шапочка из фольги", ChatFormatting.LIGHT_PURPLE),
    ANOMALY("Аномалия", "Аномальный антидот", ChatFormatting.RED),
    PRESSURE("Давление", "Тонометр", ChatFormatting.DARK_AQUA),
    SURGERY("Хирургическая", "Скальпель", ChatFormatting.DARK_RED);

    public final String title;
    public final String cureName;
    public final ChatFormatting color;

    Category(String title, String cureName, ChatFormatting color) {
        this.title = title;
        this.cureName = cureName;
        this.color = color;
    }

    /** Лечит ли лекарство этой категории даже хронические болезни (тонометр, скальпель). */
    public boolean curesChronic() {
        return this == PRESSURE || this == SURGERY;
    }
}
