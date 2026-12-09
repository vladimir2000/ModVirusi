package ru.pandemic.world;

/** Вспомогательная геометрия камер Желудка. */
public final class StomachFeatures {
    private StomachFeatures() {}

    /** Если точка внутри камеры — {значение, y центра камеры}, иначе null. */
    public static double[] chamber(int x, int y, int z) {
        double best = 99, cy = 0;
        int k0 = Math.floorDiv(z, Intestine.SPACING);
        int c0 = Math.floorDiv(x, Intestine.SPACING);
        for (int k = k0 - 1; k <= k0 + 1; k++) {
            for (int c = c0 - 1; c <= c0 + 1; c++) {
                double[] ch = Intestine.chamber(k, c);
                if (ch == null) continue;
                double ex = x - ch[0], ey = (y - ch[1]) * 1.4, ez = z - ch[2];
                double v = Math.sqrt(ex * ex + ey * ey + ez * ez) - ch[3];
                if (v < best) { best = v; cy = ch[1]; }
            }
        }
        return best < 0 ? new double[]{best, cy} : null;
    }
}
