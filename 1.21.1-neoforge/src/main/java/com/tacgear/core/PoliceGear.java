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

    // ---------- парашют-крыло (координаты туловища, y вниз) ----------

    private static final int CELLS = 9;
    /** Радиус дуги крыла и половина размаха в радианах. */
    private static final double ARC = 62, HALF = 0.76;
    private static final float[] CHORD = {0, 0.05f, 0.13f, 0.25f, 0.42f, 0.62f, 0.82f, 1};

    /** Купол, стропы и свободные концы. */
    public static void chute(Mesh m) {
        canopy(m);
        risers(m);
    }

    /** Купол и стропы без свободных концов: от первого лица широкие лямки лезли в кадр. */
    public static void canopy(Mesh m) {
        cloth(m);
        lines(m);
    }

    /** Только ткань купола: когда руки держат лямки, стропы рисует ChuteHands. */
    public static void cloth(Mesh m) {
        for (int cell = 0; cell < CELLS; cell++) {
            Paint top = cell % 2 == 0 ? Paint.CAMO : Paint.ACCENT;
            for (int k = 0; k < 4; k++) {
                float a = (cell + k / 4f) / CELLS, b = (cell + (k + 1) / 4f) / CELLS;
                for (int i = 0; i + 1 < CHORD.length; i++) {
                    panel(m, a, b, CHORD[i], CHORD[i + 1], true, top);
                    panel(m, a, b, CHORD[i], CHORD[i + 1], false, Paint.CAMO);
                }
                // открытый воздухозаборник спереди
                m.quad(wing(a, 0.07f, false), wing(b, 0.07f, false), wing(b, 0, true), wing(a, 0, true), Paint.DARK);
            }
        }
        // нервюры между секциями
        for (int cell = 0; cell <= CELLS; cell++) {
            float s = cell / (float) CELLS;
            for (int i = 0; i + 1 < CHORD.length; i++)
                m.quad(wing(s, CHORD[i], false), wing(s, CHORD[i + 1], false), wing(s, CHORD[i + 1], true), wing(s, CHORD[i], true), Paint.ACCENT);
        }
    }

    private static final float[] ROWS = {0.08f, 0.45f, 0.85f};

    /** Точки крепления строп на куполе с одной стороны (side -1 или 1), в пикселях модели. */
    public static float[][] anchors(int side) {
        java.util.List<float[]> out = new java.util.ArrayList<>();
        for (int cell = 0; cell <= CELLS; cell++) {
            float s = cell / (float) CELLS;
            if ((s < 0.5f ? -1 : 1) != side) continue;
            for (float row : ROWS) out.add(wing(s, row, false));
        }
        return out.toArray(new float[0][]);
    }

    private static void lines(Mesh m) {
        // стропы: по три ряда от нервюр к четырём свободным концам
        for (int cell = 0; cell <= CELLS; cell++) {
            float s = cell / (float) CELLS;
            for (int r = 0; r < ROWS.length; r++) {
                float[] p = wing(s, ROWS[r], false);
                float x = s < 0.5f ? -5 : 5, z = r == 0 ? -2 : 2.2f;
                m.sweep(new float[][]{{p[0], p[1], p[2]}, {x, -18, z}, {x * 0.9f, -13, z}}, 0.085f, false, false, 3, Paint.VISOR);
            }
        }
    }

    private static void risers(Mesh m) {
        for (int side = -1; side <= 1; side += 2)
            for (int end = -1; end <= 1; end += 2)
                m.sweep(new float[][]{{side * 3.0f, -0.4f, end * 1.3f}, {side * 4.5f, -13, end < 0 ? -2 : 2.2f}},
                        0.28f, false, false, 4, Paint.GLOW);
    }

    /** Слайдер: тканевый прямоугольник на стропах над головой. */
    public static void slider(Mesh m) {
        m.face(-5.4f, -18.4f, -2.6f, 5.4f, -18.4f, -2.6f, 5.4f, -17.6f, 2.8f, -5.4f, -17.6f, 2.8f, Paint.ACCENT);
        for (int i = -1; i <= 1; i += 2) m.box(i * 5.4f, -18, 0.1f, 0.25f, 0.25f, 2.9f, Paint.DARK);
    }

    private static void panel(Mesh m, float a, float b, float t0, float t1, boolean upper, Paint paint) {
        m.quad(wing(a, t0, upper), wing(b, t0, upper), wing(b, t1, upper), wing(a, t1, upper), paint);
    }

    /** Точка крыла: s по размаху 0..1, t по хорде от передней кромки. Возвращает {x, y, z, нормаль}. */
    private static float[] wing(float s, float t, boolean upper) {
        double angle = (s * 2 - 1) * HALF;
        double inCell = s * CELLS - Math.floor(s * CELLS + 1e-4);
        double puff = Math.sin(Math.PI * Math.max(0, inCell));
        double thick = upper ? (3.2 + 2.6 * Math.sin(Math.PI * Math.min(1, t * 1.7)) * 0.9) * (1 - Math.pow(t, 2.2)) + 0.2 + puff * 1.5 * (1 - t * 0.7)
                : -puff * 0.5 * (1 - t);
        double r = ARC + thick;
        // концы крыла чуть уже середины
        float chord = 30 - 6 * (float) Math.pow(Math.abs(s * 2 - 1), 3);
        float nx = (float) Math.sin(angle), ny = (float) -Math.cos(angle), k = upper ? 1 : -1;
        float tilt = (float) (Math.cos(Math.PI * Math.max(0, inCell)) * -0.45);
        return new float[]{(float) (r * Math.sin(angle)), (float) (-r * Math.cos(angle)), -14 + t * chord,
                k * (nx + tilt * -ny), k * (ny + tilt * nx), upper ? (t - 0.3f) * 0.5f : 0};
    }
}
