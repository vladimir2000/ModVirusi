package ru.pandemic.disease;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import ru.pandemic.Config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Хранит болезни игрока в его NBT (сохраняется вместе с миром).
 * Всё время — в секундах.
 */
public final class DiseaseData {
    private static final String ROOT = "pandemic";
    private static final String ACTIVE = "active";
    private static final String IMMUNE = "immune";
    private static final String VACCINE = "vaccine";

    private DiseaseData() {}

    /** Время у хронических болезней — «бесконечность». */
    public static final int FOREVER = -1;

    /**
     * Данные лежат в PlayerPersisted — Forge переносит этот тег после смерти,
     * поэтому хронические болезни остаются с игроком навсегда.
     */
    private static CompoundTag root(ServerPlayer p) {
        CompoundTag data = p.getPersistentData();
        if (!data.contains(ServerPlayer.PERSISTED_NBT_TAG)) data.put(ServerPlayer.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag persisted = data.getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        if (!persisted.contains(ROOT)) {
            // перенос со старой версии мода
            persisted.put(ROOT, data.contains(ROOT) ? data.getCompoundOrEmpty(ROOT) : new CompoundTag());
            data.remove(ROOT);
        }
        return persisted.getCompoundOrEmpty(ROOT);
    }

    private static CompoundTag sub(ServerPlayer p, String key) {
        CompoundTag root = root(p);
        if (!root.contains(key)) root.put(key, new CompoundTag());
        return root.getCompoundOrEmpty(key);
    }

    public static Map<Disease, Integer> active(ServerPlayer p) {
        Map<Disease, Integer> map = new LinkedHashMap<>();
        CompoundTag tag = sub(p, ACTIVE);
        for (String id : tag.keySet()) {
            Disease d = Diseases.get(id);
            if (d != null) map.put(d, tag.getIntOr(id, 0));
        }
        return map;
    }

    public static boolean has(ServerPlayer p, Disease d) {
        return sub(p, ACTIVE).contains(d.id());
    }

    public static int vaccineSeconds(ServerPlayer p) {
        return root(p).getIntOr(VACCINE, 0);
    }

    public static int immunitySeconds(ServerPlayer p, Disease d) {
        return sub(p, IMMUNE).getIntOr(d.id(), 0);
    }

    public static boolean isImmune(ServerPlayer p, Disease d) {
        return vaccineSeconds(p) > 0 || immunitySeconds(p, d) > 0;
    }

    /**
     * Заразить игрока. Возвращает true, если болезнь действительно прилипла.
     *
     * @param force игнорировать иммунитет (для команд)
     */
    public static boolean infect(ServerPlayer p, Disease d, String reason, boolean force) {
        if (p.isCreative() && !force) return false;
        if (p.isSpectator()) return false;
        if (has(p, d)) return false;
        if (!force && isImmune(p, d)) return false;
        if (!d.permanent() && temporaryCount(p) >= Config.maxDiseases && !force) return false;

        if (d.permanent()) {
            sub(p, ACTIVE).putInt(d.id(), FOREVER);
        } else {
            int seconds = d.minSeconds() + p.getRandom().nextInt(Math.max(1, d.maxSeconds() - d.minSeconds() + 1));
            sub(p, ACTIVE).putInt(d.id(), Math.max(1, (int) (seconds * Config.durationMultiplier)));
        }

        p.sendSystemMessage(Component.literal("☣ Вы заболели: ").withStyle(ChatFormatting.DARK_RED)
                .append(d.displayName())
                .append(Component.literal(" (" + reason + ")").withStyle(ChatFormatting.GRAY)));
        p.sendSystemMessage(Component.literal("   " + d.description()).withStyle(ChatFormatting.GRAY));
        if (d.permanent()) {
            p.sendSystemMessage(Component.literal("   Это ХРОНИЧЕСКАЯ болезнь: сама не пройдёт и останется даже после смерти. Вылечит: " + d.cureText() + ".")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        } else {
            p.sendSystemMessage(Component.literal("   Лечение: " + d.category().cureName + ", SCP-500 или просто подождать.")
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.4f, 1.6f);
        return true;
    }

    public static void cure(ServerPlayer p, Disease d, boolean giveImmunity) {
        if (!has(p, d)) return;
        sub(p, ACTIVE).remove(d.id());
        d.onEnd().accept(p);
        if (giveImmunity) sub(p, IMMUNE).putInt(d.id(), Config.immunitySeconds);
        p.sendSystemMessage(Component.literal("✚ Вы вылечились: ").withStyle(ChatFormatting.GREEN).append(d.displayName()));
    }

    public static int temporaryCount(ServerPlayer p) {
        return (int) active(p).keySet().stream().filter(d -> !d.permanent()).count();
    }

    /** Обычные лекарства хронические болезни не лечат. */
    public static int cureCategory(ServerPlayer p, Category category) {
        int n = 0;
        for (Disease d : active(p).keySet()) {
            if (d.category() == category && (!d.permanent() || category.curesChronic())) {
                cure(p, d, true);
                n++;
            }
        }
        return n;
    }

    public static int cureAll(ServerPlayer p, boolean giveImmunity) {
        int n = 0;
        for (Disease d : active(p).keySet()) {
            cure(p, d, giveImmunity);
            n++;
        }
        return n;
    }

    public static void vaccinate(ServerPlayer p, int seconds) {
        root(p).putInt(VACCINE, Math.max(vaccineSeconds(p), seconds));
    }

    /** Вызывается раз в секунду: уменьшает таймеры, запускает симптомы. */
    public static void tickSecond(ServerPlayer p) {
        CompoundTag root = root(p);
        int vac = root.getIntOr(VACCINE, 0);
        if (vac > 0) root.putInt(VACCINE, vac - 1);

        CompoundTag imm = sub(p, IMMUNE);
        for (String id : imm.keySet().toArray(new String[0])) {
            int left = imm.getIntOr(id, 0) - 1;
            if (left <= 0) imm.remove(id); else imm.putInt(id, left);
        }

        CompoundTag act = sub(p, ACTIVE);
        for (String id : act.keySet().toArray(new String[0])) {
            Disease d = Diseases.get(id);
            if (d == null) {
                act.remove(id);
                continue;
            }
            int stored = act.getIntOr(id, 0);
            if (d.permanent() || stored == FOREVER) {
                d.symptom().accept(p);
                continue;
            }
            int left = stored - 1;
            if (left <= 0) {
                cure(p, d, true);
                p.sendSystemMessage(Component.literal("   Организм справился сам. Молодец, организм!").withStyle(ChatFormatting.GRAY));
            } else {
                act.putInt(id, left);
                d.symptom().accept(p);
            }
        }
    }

    /** Смерть — лучшее лекарство. Но не от хронических болезней. Возвращает число вылеченных. */
    public static int clear(ServerPlayer p) {
        int n = 0;
        CompoundTag act = sub(p, ACTIVE);
        for (Disease d : active(p).keySet()) {
            if (!d.permanent()) {
                d.onEnd().accept(p);
                act.remove(d.id());
                n++;
            }
        }
        root(p).remove(IMMUNE);
        root(p).remove(VACCINE);
        return n;
    }

    public static String formatTime(int seconds) {
        if (seconds < 0) return "навсегда";
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private static final java.util.Set<String> HOT = java.util.Set.of("malaria", "dengue", "flu", "influenza", "heat_stroke", "dragon_flu",
            "sepsis", "ebola", "yellow_fever", "scarlet_fever", "typhoid", "plague", "meningitis", "covid", "marburg", "lassa",
            "pneumonia", "measles", "fire", "typhus", "encephalitis", "tick_encephalitis", "japanese_encephalitis", "cchf",
            "smallpox", "anthrax", "sars", "mers", "nipah", "rift_valley", "relapsing_fever", "q_fever", "brucellosis", "swine_flu", "bird_flu");

    /** Температура тела игрока (°C) — от количества и вида болезней. Выше 40.5 °C можно загореться! */
    public static double temperature(ServerPlayer p) {
        double t = 36.6;
        for (Disease d : active(p).keySet()) {
            t += switch (d.category()) {
                case VIRUS -> 1.2;
                case BACTERIA -> 1.0;
                case ANOMALY -> 0.8;
                case STOMACH -> 0.6;
                case SURGERY -> 0.4;
                case MIND, PRESSURE -> 0.3;
            };
            if (HOT.contains(d.id())) t += 3.0;
        }
        return Math.min(t, 44.0);
    }
}
