package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/**
 * Нейлоновая аптечка на молнии: задняя половина с начинкой и откидная крышка.
 * Ось Y вниз, перед смотрит в -Z, плоскость разъёма z = 0, петля по нижнему краю.
 * textures/misc/medkit.png: CAMO красный нейлон, DARK подкладка, ACCENT белый кант, VISOR металл, GLOW чёрная резинка.
 * textures/misc/medkit_items.png: CAMO бинт, DARK синие таблетки, ACCENT белый пластик, VISOR фольга, GLOW оранжевый флакон.
 * textures/misc/syringe.png: CAMO лекарство, DARK резина, ACCENT оранжевый колпачок, VISOR сталь, GLOW пластик.
 */
public final class Medkit {
    private Medkit() {}

    public static final float HALF_W = 7, HALF_H = 5, DEPTH = 1.7f, CORNER = 2.2f;
    /** Место шприца в открытой аптечке. */
    public static final float SLOT_X = 4.6f, SLOT_Y = 0, SLOT_Z = 0.45f;

    /** Контур скруглённого прямоугольника: {x, y, нормаль x, нормаль y}. Начинается справа вверху. */
    private static float[][] outline(float w, float h, float r) {
        int k = 7;
        float[][] p = new float[4 * k][];
        float[][] c = {{w - r, -h + r}, {w - r, h - r}, {-w + r, h - r}, {-w + r, -h + r}};
        for (int q = 0; q < 4; q++)
            for (int i = 0; i < k; i++) {
                double a = Math.toRadians(-90 + q * 90 + 90.0 * i / (k - 1));
                float x = (float) Math.cos(a), y = (float) Math.sin(a);
                p[q * k + i] = new float[]{c[q][0] + x * r, c[q][1] + y * r, x, y};
            }
        return p;
    }

    /** Половина сумки: выпуклая наружная стенка, борта и внутренняя подкладка. dir: +1 задняя, -1 крышка. */
    private static void half(Mesh m, int dir) {
        float[][] o = outline(HALF_W, HALF_H, CORNER);
        // борта и округлый переход к наружной плоскости: {масштаб контура, глубина, наклон нормали}
        float[][] prof = {{1, 0, 0}, {1.01f, 0.6f, 0.1f}, {0.985f, 1.15f, 0.55f}, {0.93f, 1.52f, 0.85f},
                {0.8f, DEPTH, 0.98f}, {0.45f, DEPTH + 0.22f, 1}, {0, DEPTH + 0.3f, 1}};
        for (int i = 0; i < o.length; i++) {
            float[] a = o[i], b = o[(i + 1) % o.length];
            for (int s = 0; s + 1 < prof.length; s++)
                m.quad(wall(a, prof[s], dir), wall(b, prof[s], dir), wall(b, prof[s + 1], dir), wall(a, prof[s + 1], dir), Paint.CAMO);
            // внутренняя сторона бортов и дно
            float[] ia = {a[0] * 0.9f, a[1] * 0.87f}, ib = {b[0] * 0.9f, b[1] * 0.87f};
            float z0 = dir * 0.02f, z1 = dir * 1.25f;
            m.quad(new float[]{ia[0], ia[1], z0, -a[2], -a[3], 0}, new float[]{ib[0], ib[1], z0, -b[2], -b[3], 0},
                    new float[]{ib[0], ib[1], z1, -b[2], -b[3], 0}, new float[]{ia[0], ia[1], z1, -a[2], -a[3], 0}, Paint.DARK);
            float[] mid = {0, 0, z1, 0, 0, -dir};
            m.quad(mid, new float[]{ia[0], ia[1], z1, 0, 0, -dir}, new float[]{ib[0], ib[1], z1, 0, 0, -dir}, mid, Paint.DARK);
            // торец борта
            m.quad(new float[]{a[0], a[1], z0, 0, 0, -dir}, new float[]{b[0], b[1], z0, 0, 0, -dir},
                    new float[]{ib[0], ib[1], z0, 0, 0, -dir}, new float[]{ia[0], ia[1], z0, 0, 0, -dir}, Paint.CAMO);
        }
        m.sweep(ring(1.012f, dir * 0.16f), 0.14f, true, false, 6, Paint.DARK);        // лента молнии
        m.sweep(ring(0.985f, dir * 1.2f), 0.2f, true, false, 6, Paint.ACCENT);        // белый кант
    }

    private static float[] wall(float[] p, float[] prof, int dir) {
        float k = prof[0], n = prof[2], side = (float) Math.sqrt(1 - n * n);
        return new float[]{p[0] * k, p[1] * k, dir * prof[1], p[2] * side, p[3] * side, dir * n};
    }

    private static float[][] ring(float k, float z) {
        float[][] o = outline(HALF_W, HALF_H, CORNER), r = new float[o.length][];
        for (int i = 0; i < o.length; i++) r[i] = new float[]{o[i][0] * k, o[i][1] * k, z};
        return r;
    }

    private static float[][] line(float ax, float ay, float az, float bx, float by, float bz) {
        return new float[][]{{ax, ay, az}, {bx, by, bz}};
    }

    /** Задняя половина с ручкой. */
    public static void base(Mesh m) {
        m.matte = true;
        half(m, 1);
        float[][] handle = new float[13][];
        for (int i = 0; i < 13; i++) {
            double a = Math.PI * i / 12;
            float c = (float) Math.cos(a), s = (float) Math.sin(a);
            handle[i] = new float[]{-Math.signum(c) * (float) Math.pow(Math.abs(c), 0.6) * 2.7f,
                    -HALF_H - (float) Math.pow(s, 0.6) * 1.35f, 0.55f};
        }
        m.sweep(handle, 0.34f, false, true, 8, Paint.CAMO);
        for (int s = -1; s <= 1; s += 2) m.box(s * 2.7f, -HALF_H - 0.05f, 0.55f, 0.5f, 0.28f, 0.42f, Paint.DARK);
    }

    /** Начинка задней половины: бинты, блистер, флакон, марля, ножницы не кладём. Текстура medkit_items. */
    public static void contents(Mesh m) {
        m.matte = true;
        // два рулона бинта с видимой спиралью на торце
        for (float y : new float[]{-2.25f, 0.05f}) {
            m.sweep(line(-5.6f, y, 0.55f, -2.9f, y, 0.55f), 1.0f, false, true, 14, Paint.CAMO);
            for (int e = 0; e < 2; e++) {
                float x = e == 0 ? -5.64f : -2.86f;
                float[][] spiral = new float[34][];
                for (int i = 0; i < 34; i++) {
                    double a = i * 0.55;
                    float r = 0.12f + i * 0.023f;
                    spiral[i] = new float[]{x, y + (float) Math.cos(a) * r, 0.55f + (float) Math.sin(a) * r};
                }
                m.sweep(spiral, 0.05f, false, true, 4, Paint.VISOR);
            }
        }
        // пакеты стерильной марли
        m.box(-4.25f, 2.7f, 0.95f, 1.55f, 1.15f, 0.22f, Paint.ACCENT);
        m.box(-4.05f, 2.85f, 0.62f, 1.45f, 1.05f, 0.14f, Paint.ACCENT);
        m.box(-4.05f, 2.85f, 0.45f, 0.55f, 0.18f, 0.04f, Paint.DARK);
        m.box(-4.05f, 2.85f, 0.45f, 0.18f, 0.55f, 0.04f, Paint.DARK);
        // блистер с таблетками
        m.box(-0.45f, -1.75f, 0.98f, 1.75f, 2.0f, 0.12f, Paint.VISOR);
        for (int r = 0; r < 4; r++)
            for (int c = 0; c < 3; c++)
                m.blob(-1.45f + c, -3.15f + r * 0.93f, 0.8f, 0.36f, 0.36f, 0.24f, 2, c == 2 ? Paint.ACCENT : Paint.DARK);
        // оранжевый пузырёк с капсулами
        m.sweep(line(-0.55f, 0.95f, 0.45f, -0.55f, 3.45f, 0.45f), 0.85f, false, true, 14, Paint.GLOW);
        m.sweep(line(-0.55f, 0.25f, 0.45f, -0.55f, 0.95f, 0.45f), 0.68f, false, true, 14, Paint.ACCENT);
        m.box(-0.55f, 2.25f, -0.42f, 0.62f, 0.7f, 0.04f, Paint.ACCENT);
        // ампулы в ряд
        for (int i = 0; i < 2; i++) {
            float x = 1.65f + i * 0.95f;
            m.sweep(line(x, -2.7f, 0.65f, x, -0.4f, 0.65f), 0.34f, false, true, 8, Paint.GLOW);
            m.sweep(line(x, -3.4f, 0.65f, x, -2.7f, 0.65f), 0.16f, false, true, 8, Paint.ACCENT);
        }
        // тюбик мази
        m.sweep(line(1.35f, 2.35f, 0.7f, 3.0f, 2.35f, 0.7f), 0.6f, false, true, 10, Paint.ACCENT);
        m.box(3.25f, 2.35f, 0.7f, 0.2f, 0.75f, 0.12f, Paint.VISOR);
        m.sweep(line(0.8f, 2.35f, 0.7f, 1.35f, 2.35f, 0.7f), 0.3f, false, true, 8, Paint.DARK);
        m.box(2.2f, 2.35f, 0.1f, 0.35f, 0.62f, 0.03f, Paint.DARK);
    }

    /** Резинки-держатели поверх начинки. Текстура medkit. */
    public static void straps(Mesh m) {
        m.matte = true;
        for (float y : new float[]{-1.9f, 1.9f})
            m.box(SLOT_X, y, -0.28f, 1.0f, 0.34f, 0.1f, Paint.GLOW);
        m.box(2.1f, -1.3f, 0.2f, 1.2f, 0.3f, 0.08f, Paint.GLOW);
        m.box(-4.25f, -1.1f, -0.52f, 1.8f, 0.28f, 0.08f, Paint.GLOW);
    }

    /** Крышка: крест снаружи, сетчатый карман с пластырями внутри. Начало координат общее с корпусом. */
    public static void lid(Mesh m) {
        m.matte = true;
        half(m, -1);
        // белый плюс с равными концами, чуть над выпуклой стенкой
        float z = -DEPTH - 0.4f;
        m.box(0, 0, z, 0.7f, 2.1f, 0.1f, Paint.ACCENT);
        for (int s = -1; s <= 1; s += 2) m.box(s * 1.4f, 0, z, 0.7f, 0.7f, 0.1f, Paint.ACCENT);
        // карман изнутри
        for (float x = -5.4f; x <= 5.5f; x += 0.9f) m.box(x, 1.3f, -0.95f, 0.035f, 2.35f, 0.03f, Paint.GLOW);
        for (float y = -0.9f; y <= 3.6f; y += 0.9f) m.box(0, y, -0.95f, 5.5f, 0.035f, 0.03f, Paint.GLOW);
        m.box(0, -1.15f, -0.9f, 5.6f, 0.22f, 0.1f, Paint.ACCENT);
        for (int i = 0; i < 3; i++) m.box(-3.3f + i * 3.3f, 1.5f, -1.12f, 1.3f, 1.7f, 0.08f, i == 1 ? Paint.VISOR : Paint.ACCENT);
    }

    /** Собачка молнии, начало координат в точке крепления. */
    public static void slider(Mesh m) {
        m.matte = true;
        m.box(0, 0, 0, 0.42f, 0.34f, 0.45f, Paint.VISOR);
        m.sweep(new float[][]{{0, 0.1f, -0.45f}, {-0.28f, 0.95f, -0.62f}, {0, 1.55f, -0.7f}, {0.28f, 0.95f, -0.62f}},
                0.13f, true, false, 6, Paint.VISOR);
    }

    /** Точка на молнии: s = 0 слева внизу, дальше вверх, по верху и вниз справа (s = 1). */
    public static float[] zipPoint(float s) {
        float[][] path = {{-HALF_W, 3}, {-HALF_W, -2.8f}, {-5.9f, -4.3f}, {-4.6f, -HALF_H}, {4.6f, -HALF_H},
                {5.9f, -4.3f}, {HALF_W, -2.8f}, {HALF_W, 3}};
        float total = 0;
        for (int i = 1; i < path.length; i++) total += (float) Math.hypot(path[i][0] - path[i - 1][0], path[i][1] - path[i - 1][1]);
        float left = Math.max(0, Math.min(1, s)) * total;
        for (int i = 1; i < path.length; i++) {
            float len = (float) Math.hypot(path[i][0] - path[i - 1][0], path[i][1] - path[i - 1][1]);
            if (left <= len || i == path.length - 1) {
                float u = Math.min(1, left / len);
                return new float[]{path[i - 1][0] + (path[i][0] - path[i - 1][0]) * u,
                        path[i - 1][1] + (path[i][1] - path[i - 1][1]) * u, -0.1f};
            }
            left -= len;
        }
        return new float[]{HALF_W, 3, -0.1f};
    }

    // ---------- шприц: ось Y, игла в -Y, середина цилиндра в начале координат ----------

    /** Длина от середины шприца до кончика иглы. */
    public static final float TIP = 6.6f;

    public static void syringe(Mesh m) {
        m.matte = true;
        // игла: тонкая трубка со скошенным кончиком
        lathe(m, new float[][]{{-TIP, 0.004f}, {-TIP + 0.45f, 0.075f}, {-4.45f, 0.075f}}, 8, Paint.VISOR);
        // оранжевая канюля: юбка, конус и рёбра
        lathe(m, new float[][]{{-4.5f, 0.14f}, {-4.35f, 0.24f}, {-3.75f, 0.3f}, {-3.5f, 0.46f}, {-3.05f, 0.46f}}, 14, Paint.ACCENT);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * i;
            m.box((float) Math.cos(a) * 0.34f, -3.95f, (float) Math.sin(a) * 0.34f, 0.05f, 0.38f, 0.05f, Paint.ACCENT);
        }
        // носик цилиндра и его плечо
        lathe(m, new float[][]{{-3.1f, 0.34f}, {-2.85f, 0.36f}, {-2.72f, 0.82f}, {-2.55f, 0.87f}}, 16, Paint.GLOW);
        // задний буртик и упоры для пальцев с закруглёнными краями
        lathe(m, new float[][]{{2.45f, 0.86f}, {2.6f, 0.95f}, {2.9f, 0.95f}}, 16, Paint.GLOW);
        m.box(0, 2.75f, 0, 1.25f, 0.13f, 0.55f, Paint.GLOW);
        for (int s = -1; s <= 1; s += 2) m.sweep(line(s * 1.25f, 2.62f, 0, s * 1.25f, 2.88f, 0), 0.55f, false, true, 12, Paint.GLOW);
        // шкала нарисована по стеклу: длинные деления через одно и продольная черта
        for (int i = 0; i <= 14; i++) {
            float y = -2.1f + i * 0.3f;
            int arc = i % 5 == 0 ? 7 : 4;
            float[][] tick = new float[arc][];
            for (int k = 0; k < arc; k++) {
                double a = -Math.PI / 2 - 0.5 + k * 0.17;
                tick[k] = new float[]{(float) Math.cos(a) * 0.835f, y, (float) Math.sin(a) * 0.835f};
            }
            m.sweep(tick, 0.028f, false, true, 4, Paint.DARK);
        }
        double a = -Math.PI / 2 - 0.5;
        float x = (float) Math.cos(a) * 0.835f, z = (float) Math.sin(a) * 0.835f;
        m.sweep(line(x, -2.1f, z, x, 2.1f, z), 0.022f, false, true, 4, Paint.DARK);
    }

    /** Тело вращения вокруг оси Y: точки {y, радиус}. */
    private static void lathe(Mesh m, float[][] p, int sides, Paint paint) {
        for (int s = 0; s + 1 < p.length; s++) {
            float dy = p[s + 1][0] - p[s][0], dr = p[s + 1][1] - p[s][1];
            float len = (float) Math.max(1e-5, Math.hypot(dy, dr)), nr = dy / len, ny = -dr / len;
            for (int i = 0; i < sides; i++) {
                double a = 2 * Math.PI * i / sides, b = 2 * Math.PI * (i + 1) / sides;
                m.quad(turn(p[s], a, nr, ny), turn(p[s], b, nr, ny), turn(p[s + 1], b, nr, ny), turn(p[s + 1], a, nr, ny), paint);
            }
        }
    }

    private static float[] turn(float[] p, double a, float nr, float ny) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[]{c * p[1], p[0], s * p[1], c * nr, ny, s * nr};
    }

    /** Прозрачный цилиндр (стеклянный проход). */
    public static void barrel(Mesh m) {
        m.sweep(line(0, -2.6f, 0, 0, 2.7f, 0), 0.82f, false, false, 14, Paint.GLASS);
    }

    /** Лекарство: столбик от y = -1 до 0, растягивается по Y. */
    public static void liquid(Mesh m) {
        m.sweep(line(0, -1, 0, 0, 0, 0), 0.66f, false, true, 12, Paint.CAMO);
    }

    /** Поршень: y = 0 у уплотнителя, растёт в сторону большого пальца. */
    public static void plunger(Mesh m) {
        m.matte = true;
        // резиновый уплотнитель с двумя кольцами
        lathe(m, new float[][]{{-0.14f, 0.05f}, {0, 0.7f}, {0.1f, 0.77f}, {0.2f, 0.66f}, {0.42f, 0.66f}, {0.52f, 0.77f},
                {0.62f, 0.7f}, {0.64f, 0.1f}}, 16, Paint.DARK);
        // шток крестом в сечении
        m.box(0, 2.9f, 0, 0.5f, 2.3f, 0.09f, Paint.GLOW);
        m.box(0, 2.9f, 0, 0.09f, 2.3f, 0.5f, Paint.GLOW);
        lathe(m, new float[][]{{5.1f, 0.2f}, {5.2f, 0.92f}, {5.45f, 1.0f}, {5.55f, 0.9f}, {5.56f, 0.02f}}, 18, Paint.GLOW);
    }

    public static void cap(Mesh m) {
        m.matte = true;
        lathe(m, new float[][]{{-TIP - 0.4f, 0.02f}, {-TIP - 0.3f, 0.26f}, {-4.5f, 0.36f}, {-4.4f, 0.46f}, {-3.6f, 0.46f}}, 14,
                Paint.ACCENT);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i;
            m.box((float) Math.cos(a) * 0.47f, -4.0f, (float) Math.sin(a) * 0.47f, 0.045f, 0.38f, 0.045f, Paint.ACCENT);
        }
    }
}
