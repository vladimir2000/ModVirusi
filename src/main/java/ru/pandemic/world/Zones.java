package ru.pandemic.world;

/** Зоны Желудка: каждая занимает квадраты 320x320 блоков. */
public final class Zones {
    private Zones() {}

    public static final int STOMACH = 0, SMALL = 1, COLON = 2;

    public static int of(int x, int z) {
        long a = Math.floorDiv(x, 320), b = Math.floorDiv(z, 320);
        long h = a * 73856093L ^ b * 19349663L ^ 0x2545F4914F6CDD1DL;
        h = (h ^ (h >>> 29)) * 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (int) Math.floorMod(h, 3L);
    }

    public static String title(int zone) {
        return switch (zone) {
            case STOMACH -> "Желудок: кислота и камеры";
            case SMALL -> "Тонкая кишка: ворсинки";
            default -> "Толстая кишка: метан";
        };
    }
}
