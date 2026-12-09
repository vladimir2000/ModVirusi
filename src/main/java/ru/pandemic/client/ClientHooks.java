package ru.pandemic.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ru.pandemic.disease.Disease;
import ru.pandemic.disease.Diseases;

import java.util.ArrayList;
import java.util.List;

/** Код, который работает только на клиенте (открытие книги). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openEncyclopedia() {
        List<Component> pages = new ArrayList<>();
        pages.add(Component.literal("SCP-1025\n").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                .append(Component.literal("Энциклопедия распространённых заболеваний\n\n").withStyle(ChatFormatting.BLACK))
                .append(Component.literal("Издательство: █████ Press\n\n").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal("Осторожно: Читая эту книгу, вы заражаетесь случайной болезнью.\n").withStyle(ChatFormatting.DARK_RED))
                .append(Component.literal("Статей: " + Diseases.all().size()).withStyle(ChatFormatting.DARK_GRAY)));

        int n = 1;
        for (Disease d : Diseases.all()) {
            MutableComponent page = Component.literal("№" + n++ + ". " + d.name() + "\n").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            page.append(Component.literal("Тип: " + d.typeText() + "\n\n").withStyle(ChatFormatting.DARK_GRAY));
            String cure = "Лечение: " + d.cureText();
            int size = d.name().length() + d.description().length() + cure.length() + 40;
            if (size <= 185) {
                page.append(Component.literal(d.description() + "\n\n").withStyle(ChatFormatting.BLACK));
                page.append(Component.literal(cure).withStyle(ChatFormatting.DARK_GREEN));
                pages.add(page);
            } else {
                // Длинная статья: делим на страницы по словам, чтобы текст не обрезался
                List<String> chunks = new ArrayList<>();
                StringBuilder cur = new StringBuilder();
                int limit = 200 - d.name().length() - 40;
                for (String w : d.description().split(" ")) {
                    if (cur.length() + w.length() + 1 > limit && cur.length() > 0) {
                        chunks.add(cur.toString());
                        cur.setLength(0);
                        limit = 210;
                    }
                    if (cur.length() > 0) cur.append(' ');
                    cur.append(w);
                }
                chunks.add(cur.toString());
                page.append(Component.literal(chunks.get(0)).withStyle(ChatFormatting.BLACK));
                pages.add(page);
                for (int i = 1; i < chunks.size(); i++) {
                    pages.add(Component.literal(chunks.get(i)).withStyle(ChatFormatting.BLACK));
                }
                pages.add(Component.literal(d.name() + "\n\n").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)
                        .append(Component.literal(cure).withStyle(ChatFormatting.DARK_GREEN)));
            }
        }
        Minecraft.getInstance().gui.setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
}
