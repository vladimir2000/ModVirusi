package ru.pandemic.client;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/** Клиентский кэш внешнего вида больных игроков (entityId -> цвета болезней). Без клиентских классов. */
public final class ClientLook {
    private ClientLook() {}

    private record Entry(int[] looks, long time) {}

    private static final Map<Integer, Entry> CACHE = new ConcurrentHashMap<>();

    public static void put(int entityId, int[] looks) {
        if (looks.length == 0) CACHE.remove(entityId);
        else CACHE.put(entityId, new Entry(looks, System.currentTimeMillis()));
    }

    /** Все entityId, о которых есть свежие данные. */
    public static java.util.Set<Integer> ids() {
        return CACHE.keySet();
    }

    /** null, если игрок здоров или данных давно не было. */
    public static int[] get(int entityId) {
        Entry e = CACHE.get(entityId);
        if (e == null) return null;
        if (System.currentTimeMillis() - e.time > 6000) {
            CACHE.remove(entityId);
            return null;
        }
        return e.looks;
    }
}
