package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/** Полицейский щит, дубинка и купол парашюта. */
public final class PoliceGear {
    private PoliceGear() {}

    // ---------- щит (координаты ванильного щита: перед = -z, рукоять сзади) ----------

    private static final float[] COLUMNS = {-7, -5.75f, -4.5f, -3, -1.5f, 0, 1.5f, 3, 4.5f, 5.75f, 7};
    private static final float TOP = -12, BOTTOM = 13, WINDOW_TOP = -9.5f, WINDOW_BOTTOM = -5, WINDOW = 4.5f;
    private static final float THICK = 0.6f;

    /** Выпуклость: края загнуты назад, к бойцу. */
    private static float bend(float x) { return -2.2f + 1.9f * (x / 7) * (x / 7); }

    private static float[] at(float x, float y, float z, float side) {
        float slope = 3.8f * x / 49;
        float len = (float) Math.sqrt(slope * slope + 1);
        return new float[]{x, y, z, side * slope / len, 0, -side / len};
    }

    private static void sheet(Mesh m, float x0, float x1, float y0, float y1, Paint paint) {
        for (int side = -1; side <= 1; side += 2) {
            float d = side > 0 ? 0 : THICK; // side 1 = лицевая сторона, -1 = изнанка
            m.quad(at(x0, y0, bend(x0) + d, side), at(x1, y0, bend(x1) + d, side),
                    at(x1, y1, bend(x1) + d, side), at(x0, y1, bend(x0) + d, side), paint);
        }
    }

    public static void shield(Mesh m) {
        m.matte = true;
        for (int i = 0; i + 1 < COLUMNS.length; i++) {
            float x0 = COLUMNS[i], x1 = COLUMNS[i + 1];
            boolean window = Math.max(Math.abs(x0), Math.abs(x1)) <= WINDOW;
            if (window) {
                sheet(m, x0, x1, TOP, WINDOW_TOP, Paint.CAMO);
                sheet(m, x0, x1, WINDOW_TOP, WINDOW_BOTTOM, Paint.GLASS);
                sheet(m, x0, x1, WINDOW_BOTTOM, BOTTOM, Paint.CAMO);
            } else sheet(m, x0, x1, TOP, BOTTOM, Paint.CAMO);
        }
        // окантовка по краю и вокруг окна
        float[][] rim = new float[2 * COLUMNS.length][];
        for (int i = 0; i < COLUMNS.length; i++) {
            float x = COLUMNS[i], back = COLUMNS[COLUMNS.length - 1 - i];
            rim[i] = new float[]{x, TOP, bend(x) + 0.3f};
            rim[COLUMNS.length + i] = new float[]{back, BOTTOM, bend(back) + 0.3f};
        }
        m.sweep(rim, 0.45f, true, false, 8, Paint.DARK);
        for (float y : new float[]{WINDOW_TOP, WINDOW_BOTTOM}) {
            float[][] line = new float[7][];
            for (int i = 0; i < 7; i++) line[i] = new float[]{-4.5f + i * 1.5f, y, bend(-4.5f + i * 1.5f) - 0.1f};
            m.sweep(line, 0.3f, false, true, 6, Paint.DARK);
        }
        for (int i = -1; i <= 1; i += 2) {
            m.sweep(new float[][]{{i * WINDOW, WINDOW_TOP, bend(WINDOW) - 0.1f}, {i * WINDOW, WINDOW_BOTTOM, bend(WINDOW) - 0.1f}},
                    0.3f, false, true, 6, Paint.DARK);
            for (float y : new float[]{-10.8f, -3.8f, 2.5f, 11.4f})                       // заклёпки
                m.blob(i * 5.4f, y, bend(5.4f) - 0.1f, 0.34f, 0.34f, 0.2f, 2, Paint.VISOR);
        }
        // полоса с надписью
        plate(m, -6.2f, 6.2f, -2.9f, 0.5f, 0.06f, Paint.ACCENT);
        word(m, -2.4f);
        // рукоять, стойки и ремень предплечья
        m.box(0, 0, 2.6f, 0.8f, 3.0f, 0.8f, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) m.box(0, i * 3.0f, 0.3f, 0.8f, 0.55f, 2.3f, Paint.DARK);
        m.box(0, 7.0f, 0.2f, 3.0f, 0.8f, 0.35f, Paint.ACCENT);
        for (int i = -1; i <= 1; i += 2) m.box(i * 3.0f, 7.0f, -0.4f, 0.45f, 0.95f, 1.0f, Paint.DARK);
    }

    /** Накладка, повторяющая изгиб щита. */
    private static void plate(Mesh m, float x0, float x1, float y0, float y1, float lift, Paint paint) {
        int n = Math.max(1, (int) Math.ceil((x1 - x0) / 1.5f));
        for (int i = 0; i < n; i++) {
            float a = x0 + (x1 - x0) * i / n, b = x0 + (x1 - x0) * (i + 1) / n;
            m.quad(at(a, y0, bend(a) - lift, 1), at(b, y0, bend(b) - lift, 1), at(b, y1, bend(b) - lift, 1), at(a, y1, bend(a) - lift, 1), paint);
        }
    }

    /** Буквы 3x5: P O L I C E. */
    private static final String[] WORD = {
            "111101111100100", "111101101101111", "100100100100111",
            "111010010010111", "111100100100111", "111100111100111"};

    private static void word(Mesh m, float top) {
        float cell = 0.48f, left = -(WORD.length * 4 - 1) * cell / 2;
        for (int letter = 0; letter < WORD.length; letter++)
            for (int k = 0; k < 15; k++) {
                if (WORD[letter].charAt(k) != '1') continue;
                float x = left + (letter * 4 + k % 3) * cell, y = top + k / 3 * cell;
                m.quad(at(x, y, bend(x) - 0.14f, 1), at(x + cell, y, bend(x + cell) - 0.14f, 1),
                        at(x + cell, y + cell, bend(x + cell) - 0.14f, 1), at(x, y + cell, bend(x) - 0.14f, 1), Paint.GLOW);
            }
    }

    // ---------- дубинка-тонфа (вдоль y, конец вверху, хват у y = 7, боковая рукоять в сторону -x) ----------

    public static final float BATON_GRIP = 7;

    public static void baton(Mesh m) {
        m.matte = true;
        m.caps = true;
        m.tube(0, 0, -11.2f, 4.5f, 0.75f, 0.75f, 0.82f, 0.82f, 2, Paint.DARK);            // резиновый ствол
        m.blob(0, -11.2f, 0, 0.75f, 0.75f, 0.75f, 2, Paint.DARK);
        m.tube(0, 0, 4.5f, 10.0f, 0.82f, 0.82f, 0.82f, 0.82f, 2, Paint.ACCENT);           // основная рукоять
        for (int i = 0; i < 6; i++) m.tube(0, 0, 4.9f + i * 0.82f, 5.3f + i * 0.82f, 0.98f, 0.98f, 0.98f, 0.98f, 2, Paint.ACCENT);
        m.tube(0, 0, 10.0f, 10.7f, 1.1f, 1.1f, 1.1f, 1.1f, 2, Paint.DARK);                 // навершие
        // боковая рукоять под прямым углом
        m.tube(0, 0, 2.6f, 4.4f, 0.98f, 0.98f, 0.98f, 0.98f, 2, Paint.DARK);               // муфта
        side(m, -0.6f, -2.2f, 0.72f, Paint.DARK);
        side(m, -2.2f, -5.6f, 0.78f, Paint.ACCENT);
        for (int i = 0; i < 4; i++) side(m, -2.5f - i * 0.78f, -2.9f - i * 0.78f, 0.94f, Paint.ACCENT);
        side(m, -5.6f, -6.3f, 1.08f, Paint.DARK);
        // маленькое кольцо темляка
        m.sweep(new float[][]{{0, 10.6f, 0}, {0.55f, 11.1f, 0}, {0.45f, 11.75f, 0}, {0, 11.95f, 0},
                {-0.45f, 11.75f, 0}, {-0.55f, 11.1f, 0}}, 0.16f, true, false, 6, Paint.DARK);
    }

    /** Отрезок боковой рукояти вдоль оси x. */
    private static void side(Mesh m, float x0, float x1, float r, Paint paint) {
        int n = 12;
        float y = 3.5f;
        for (int i = 0; i < n; i++) {
            float[][] q = new float[4][];
            for (int k = 0; k < 2; k++) {
                double a = Math.PI * 2 * (i + k) / n;
                float c = (float) Math.cos(a), s = (float) Math.sin(a);
                q[k] = new float[]{x0, y + c * r, s * r, 0, c, s};
                q[3 - k] = new float[]{x1, y + c * r, s * r, 0, c, s};
            }
            m.quad(q[0], q[1], q[2], q[3], paint);
        }
        for (int e = 0; e < 2; e++) { // торцы
            float x = e == 0 ? x0 : x1, nx = e == 0 ? Math.signum(x0 - x1) : Math.signum(x1 - x0);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
                m.quad(new float[]{x, y, 0, nx, 0, 0}, new float[]{x, y + (float) Math.cos(a) * r, (float) Math.sin(a) * r, nx, 0, 0},
                        new float[]{x, y + (float) Math.cos(b) * r, (float) Math.sin(b) * r, nx, 0, 0}, new float[]{x, y, 0, nx, 0, 0}, paint);
            }
        }
    }

    // ---------- купол парашюта (координаты туловища, y вниз) ----------

    public static void chute(Mesh m) {
        int gores = 16, rows = 5;
        float cy = -34, radius = 24, height = 12;
        for (int i = 0; i < gores; i++) {
            Paint paint = i % 2 == 0 ? Paint.CAMO : Paint.ACCENT;
            for (int k = 0; k < rows; k++)
                m.quad(canopy(i, k, gores, rows, cy, radius, height), canopy(i + 1, k, gores, rows, cy, radius, height),
                        canopy(i + 1, k + 1, gores, rows, cy, radius, height), canopy(i, k + 1, gores, rows, cy, radius, height), paint);
        }
        // стропы к плечам
        for (int i = 0; i < gores; i += 2) {
            float[] rim = canopy(i, 0, gores, rows, cy, radius, height);
            float shoulder = Math.signum(rim[0]) * 3.0f;
            if (shoulder == 0) shoulder = rim[2] > 0 ? 3.0f : -3.0f;
            m.sweep(new float[][]{{rim[0], rim[1], rim[2]}, {shoulder, -0.4f, 1.5f}}, 0.12f, false, false, 4, Paint.VISOR);
        }
    }

    private static float[] canopy(int gore, int row, int gores, int rows, float cy, float radius, float height) {
        double a = Math.PI * 2 * gore / gores, t = Math.PI / 2 * row / rows * 0.96;
        float c = (float) Math.cos(t), s = (float) Math.sin(t);
        float x = (float) Math.cos(a) * c, z = (float) Math.sin(a) * c;
        return new float[]{x * radius, cy - s * height, z * radius, x, -s * 2, z};
    }
}
