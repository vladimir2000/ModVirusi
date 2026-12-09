package ru.pandemic.world;

/**
 * Геометрия «кишечника» в измерении Желудок: сеть извилистых мясных труб.
 * Трубы вдоль X идут каждые 96 блоков по Z, трубы вдоль Z — каждые 96 блоков по X (со сдвигом 48).
 * На трубах вдоль X иногда раздуваются большие «желудочные камеры».
 */
public final class Intestine {
    private Intestine() {}

    public static final int SPACING = 96;
    public static final int MIN_Y = 6, MAX_Y = 121;

    private static double h(int a, int b) {
        long x = a * 73856093L ^ b * 19349663L ^ 0x5DEECE66DL;
        x = (x ^ (x >>> 13)) * 0x9E3779B97F4A7C15L;
        return ((x >>> 11) & 0xFFFF) / 65535.0;
    }

    /** Центр трубы вдоль X с индексом k в точке x: {z, y}. */
    public static double tubeXz(int k, double x) {
        return SPACING * k + 14 * Math.sin(x / 27.0 + 1.3 * k) + 5 * Math.sin(x / 11.0 + k);
    }

    public static double tubeXy(int k, double x) {
        return 62 + 13 * Math.sin(x / 37.0 + 2.1 * k);
    }

    public static double tubeZx(int k, double z) {
        return SPACING * k + 48 + 14 * Math.sin(z / 29.0 + 0.7 * k) + 5 * Math.sin(z / 13.0 + 2 * k);
    }

    public static double tubeZy(int k, double z) {
        return 62 + 13 * Math.sin(z / 41.0 + 1.7 * k);
    }

    /** Радиус с «гаустрами» — кольцевыми складками кишки. */
    public static double radius(double along, int k) {
        double fold = Math.pow(Math.max(0, Math.sin(along * 2 * Math.PI / 9.0)), 6);
        return 6.0 + 1.3 * Math.sin(along / 19.0 + k) - 1.6 * fold;
    }

    /** Камера (желудок) на трубе k вдоль X рядом с x? Возвращает {cx, cy, cz, r} или null. */
    public static double[] chamber(int k, int cell) {
        if (h(k, cell) > 0.4) return null;
        double cx = SPACING * cell + 20;
        return new double[]{cx, tubeXy(k, cx), tubeXz(k, cx), 13 + 4 * h(cell, k)};
    }

    /**
     * Насколько точка внутри полости: значение < 0 — воздух, 0..1.6 — стенка (поверхность), иначе — мясо.
     */
    public static double depth(int x, int y, int z) {
        double best = 99;
        int k0 = Math.floorDiv(z, SPACING);
        for (int k = k0 - 1; k <= k0 + 1; k++) {
            double dz = z - tubeXz(k, x), dy = y - tubeXy(k, x);
            best = Math.min(best, Math.sqrt(dz * dz + dy * dy) - radius(x, k));
            int c0 = Math.floorDiv(x, SPACING);
            for (int c = c0 - 1; c <= c0 + 1; c++) {
                double[] ch = chamber(k, c);
                if (ch == null) continue;
                double ex = x - ch[0], ey = (y - ch[1]) * 1.4, ez = z - ch[2];
                best = Math.min(best, Math.sqrt(ex * ex + ey * ey + ez * ez) - ch[3]);
            }
        }
        int j0 = Math.floorDiv(x - 48, SPACING);
        for (int k = j0 - 1; k <= j0 + 1; k++) {
            double dx = x - tubeZx(k, z), dy = y - tubeZy(k, z);
            best = Math.min(best, Math.sqrt(dx * dx + dy * dy) - radius(z, k + 7));
        }
        return best;
    }

    public static double noise(int x, int y, int z) {
        return h(x * 31 + y, z * 17 - y * 7);
    }

    /** Центр ближайшей трубы вдоль X для точки (x, z): {x, y, z}. */
    public static double[] nearestCenter(double x, double z) {
        int k = (int) Math.round((z - 0) / SPACING);
        double bestD = Double.MAX_VALUE;
        int bestK = k;
        for (int kk = k - 1; kk <= k + 1; kk++) {
            double d = Math.abs(z - tubeXz(kk, x));
            if (d < bestD) { bestD = d; bestK = kk; }
        }
        return new double[]{x, tubeXy(bestK, x), tubeXz(bestK, x)};
    }
}
