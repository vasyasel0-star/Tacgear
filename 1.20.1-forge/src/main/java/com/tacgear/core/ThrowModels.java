package com.tacgear.core;

/**
 * Гладкие модели топора и штык-ножа. Ось Y вниз: остриё в -Y, лезвие смотрит в -Z.
 * Текстура misc/throw.png: слева дерево, справа сверху вниз сталь, заточка, воронёный металл, полимер.
 */
public final class ThrowModels {
    private ThrowModels() {}

    private static final float[] WOOD = {0, 0, 0.5f, 1}, STEEL = {0.5f, 0, 1, 0.375f},
            EDGE = {0.5f, 0.375f, 1, 0.625f}, DARK = {0.5f, 0.625f, 1, 0.8125f}, GRIP = {0.5f, 0.8125f, 1, 1};

    private interface Surface {
        /** Точка поверхности при i, j в долях 0..1. */
        float[] at(float i, float j);
    }

    private interface Inside {
        float[] of(float[] point);
    }

    /** Сетка со сглаженными нормалями; нормаль смотрит от точки inside. */
    private static void grid(Mesh m, float[] region, int ni, int nj, Surface s, Inside inside) {
        // подробность: в руке 60% сетки, вдали 30%, полная только для иконок
        float k = m.lod >= 0.9f ? 1 : m.lod < 0.5f ? 0.3f : 0.6f;
        ni = Math.max(Math.min(ni, 2), Math.round(ni * k));
        nj = Math.max(Math.min(nj, 8), Math.round(nj * k));
        float[][][] p = new float[ni + 1][nj + 1][];
        for (int i = 0; i <= ni; i++)
            for (int j = 0; j <= nj; j++) p[i][j] = s.at((float) i / ni, (float) j / nj);
        for (int i = 0; i < ni; i++)
            for (int j = 0; j < nj; j++)
                for (int[] c : new int[][]{{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}}) {
                    int a = c[0], b = c[1];
                    float[] at = p[a][b];
                    float[] u = sub(p[Math.min(ni, a + 1)][b], p[Math.max(0, a - 1)][b]);
                    float[] v = sub(p[a][Math.min(nj, b + 1)], p[a][Math.max(0, b - 1)]);
                    float[] n = {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
                    float[] out = sub(at, inside.of(at));
                    float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
                    if (len < 1e-6f) { // вырожденная точка (полюс): берём направление наружу
                        n = out;
                        len = (float) Math.max(1e-6, Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]));
                    }
                    if (n[0] * out[0] + n[1] * out[1] + n[2] * out[2] < 0) len = -len;
                    m.raw(at[0], at[1], at[2],
                            region[0] + (region[2] - region[0]) * (0.01f + 0.98f * b / nj),
                            region[1] + (region[3] - region[1]) * (0.01f + 0.98f * a / ni),
                            n[0] / len, n[1] / len, n[2] / len);
                }
    }

    private static float[] sub(float[] a, float[] b) {
        return new float[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    /** Плавная кривая по узлам {y, значение}. */
    private static float curve(float[][] k, float y) {
        int i = 0;
        while (i < k.length - 2 && y > k[i + 1][0]) i++;
        float[] a = k[Math.max(0, i - 1)], b = k[i], c = k[i + 1], d = k[Math.min(k.length - 1, i + 2)];
        float span = c[0] - b[0], u = Math.max(0, Math.min(1, (y - b[0]) / span)), u2 = u * u, u3 = u2 * u;
        float m0 = (c[1] - a[1]) / (c[0] - a[0]) * span, m1 = (d[1] - b[1]) / (d[0] - b[0]) * span;
        return (2 * u3 - 3 * u2 + 1) * b[1] + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * c[1] + (u3 - u2) * m1;
    }

    private static float pow(double v, double e) {
        return (float) (Math.signum(v) * Math.pow(Math.abs(v), e));
    }

    private interface Profile {
        /** {полуширина по X, полуширина по Z, центр по Z} на высоте y. */
        float[] at(float y);
    }

    /** Тело вдоль Y с сечением-суперэллипсом (2 круглое, 5 почти прямоугольное) и закрытыми торцами. */
    private static void body(Mesh m, float[] region, float y0, float y1, int rings, float power, Profile f) {
        Inside axis = q -> new float[]{0, q[1], f.at(q[1])[2]};
        grid(m, region, rings, 32, (i, j) -> ring(f, y0 + (y1 - y0) * i, j, 1, power), axis);
        for (float y : new float[]{y0, y1}) {
            float out = y == y0 ? 1 : -1;
            grid(m, region, 2, 32, (i, j) -> ring(f, y, j, i, power), q -> new float[]{q[0], q[1] + out, q[2]});
        }
    }

    private static float[] ring(Profile f, float y, float j, float size, float power) {
        float[] r = f.at(y);
        double a = Math.PI * 2 * j;
        return new float[]{pow(Math.cos(a), 2 / power) * r[0] * size, y, r[2] + pow(Math.sin(a), 2 / power) * r[1] * size};
    }

    /** Кольцо под ствол: лежит поперёк клинка, в плоскости XZ. */
    private static void torus(Mesh m, float[] region, float cy, float cz, float big, float small) {
        grid(m, region, 40, 16, (i, j) -> {
            double a = Math.PI * 2 * i, b = Math.PI * 2 * j;
            double r = big + small * Math.cos(b);
            return new float[]{(float) (r * Math.sin(a)), cy + small * (float) Math.sin(b), cz + (float) (r * Math.cos(a))};
        }, q -> {
            double a = Math.atan2(q[0], q[2] - cz);
            return new float[]{big * (float) Math.sin(a), cy, cz + big * (float) Math.cos(a)};
        });
    }

    // ---------- топор ----------

    /** Топорище прямое, только у самого конца чуть отогнуто, чтобы не выскальзывало. */
    private static float bend(float y) {
        float s = Math.max(0, y - 6) / 4;
        return 0.45f * s * s;
    }

    public static void tomahawk(Mesh m) {
        float[][] wide = {{-9.6f, 0.70f}, {-5, 0.64f}, {0, 0.60f}, {4, 0.64f}, {7.5f, 0.74f}, {9.3f, 0.98f}, {10, 0.82f}};
        body(m, WOOD, -9.6f, 10, 48, 2.2f, y -> new float[]{curve(wide, y) * 1.05f, curve(wide, y) * 1.45f, bend(y)}); // толстое топорище
        // проушина и плоский обух
        body(m, DARK, -9.0f, -5.3f, 10, 5, y -> {
            float end = y < -8.7f || y > -5.6f ? 0.9f : 1;
            return new float[]{0.86f * end, 1.25f * end, 0};
        });
        body(m, DARK, -8.8f, -5.7f, 8, 6, y -> new float[]{0.74f, 0.65f, 1.6f});
        body(m, STEEL, -8.65f, -5.85f, 4, 6, y -> new float[]{0.64f, 0.12f, 2.28f});
        // полотно: плавные обводы, щёки сходятся к кромке, снизу борода
        float[][] top = {{0, -8.75f}, {1.8f, -8.85f}, {3.2f, -9.2f}, {4.2f, -9.6f}};
        float[][] low = {{0, -5.5f}, {1.3f, -4.9f}, {2.6f, -3.3f}, {4.2f, -1.5f}};
        for (int side = -1; side <= 1; side += 2) {
            int sign = side;
            head(m, DARK, top, low, sign, 0, 0.74f, 10);
            head(m, EDGE, top, low, sign, 0.74f, 1, 5);
        }
        // верх и низ полотна, чтобы не было щелей
        for (float[][] line : new float[][][]{top, low})
            grid(m, DARK, 2, 20, (i, j) -> {
                float[] p = bit(top, low, 1, j, line == top ? 0 : 1);
                p[0] *= 1 - 2 * i;
                return p;
            }, q -> new float[]{q[0], -7, q[2]});
    }

    /** Точка щеки: s от проушины (0) к кромке (1), v сверху (0) вниз (1). */
    private static float[] bit(float[][] top, float[][] low, int side, float s, float v) {
        float reach = 1.0f + 3.9f * s + 0.55f * s * (float) Math.sin(Math.PI * v);
        float along = Math.min(4.2f, 4.2f * s);
        float y0 = curve(top, along), y1 = curve(low, along);
        float t = s < 0.74f ? 0.62f - 0.42f * (float) Math.sin(s / 0.74f * Math.PI / 2) : 0.2f * (1 - s) / 0.26f + 0.008f;
        return new float[]{side * t, y0 + (y1 - y0) * v, -reach};
    }

    private static void head(Mesh m, float[] region, float[][] top, float[][] low, int side, float from, float to, int steps) {
        grid(m, region, 16, steps, (v, s) -> bit(top, low, side, from + (to - from) * s, v),
                q -> new float[]{0, q[1], q[2]});
    }

    // ---------- штык-нож ----------

    private static final float[][] SPINE = {{-10, -0.15f}, {-9.2f, 0.12f}, {-8.2f, 0.34f}, {-7.0f, 0.72f}, {-5, 0.80f},
            {0.6f, 0.80f}};
    private static final float[][] CUT = {{-10, -0.15f}, {-9.2f, -0.68f}, {-8, -1.04f}, {-6.3f, -1.14f}, {-3, -1.0f},
            {0.6f, -0.86f}};

    /** Три полосы клинка: плоскость, фаска и заточка. d: 0 обух, 1 кромка. */
    private static float[] steel(int side, float y, float d) {
        float spine = curve(SPINE, y), edge = curve(CUT, y);
        float thick = d <= 0.55f ? 0.2f : 0.2f - (d - 0.55f) / 0.45f * 0.19f;
        float tip = Math.min(1, (y + 10) / 1.4f); // к острию клинок сходится
        return new float[]{side * (thick * tip + 0.006f), y, spine + (edge - spine) * d};
    }

    public static void knife(Mesh m) {
        float[][] strips = {{0, 0.55f}, {0.55f, 0.82f}, {0.82f, 1}};
        float[][] paint = {STEEL, DARK, EDGE};
        for (int side = -1; side <= 1; side += 2) {
            int s = side;
            for (int k = 0; k < 3; k++) {
                float from = strips[k][0], to = strips[k][1];
                grid(m, k == 1 ? STEEL : paint[k], 40, 2, (i, j) -> steel(s, -10 + 10.6f * i, from + (to - from) * j),
                        q -> new float[]{0, q[1], q[2]});
            }
            // дол: узкая тёмная канавка с закруглёнными концами
            grid(m, DARK, 24, 4, (i, j) -> {
                float y = -6 + 5.6f * i, half = 0.17f * pow(Math.sin(Math.PI * (0.02 + 0.96 * i)), 0.35);
                return new float[]{s * 0.212f, y, 0.28f - half + 2 * half * j};
            }, q -> new float[]{0, q[1], q[2]});
            // овальное отверстие под кусачки
            grid(m, GRIP, 2, 24, (i, j) -> {
                double a = Math.PI * 2 * j;
                return new float[]{s * 0.214f, -7.15f + (float) (Math.cos(a) * 0.5 * i), -0.12f + (float) (Math.sin(a) * 0.2 * i)};
            }, q -> new float[]{0, q[1], q[2]});
        }
        grid(m, DARK, 40, 1, (i, j) -> { // спинка обуха
            float[] p = steel(1, -10 + 10.6f * i, 0);
            p[0] *= 1 - 2 * j;
            return p;
        }, q -> new float[]{0, q[1], q[2] - 1});
        for (int i = 0; i < 9; i++) { // пила на обухе
            float at = -0.8f - i * 0.42f;
            for (int side = -1; side <= 1; side += 2) {
                int s = side;
                grid(m, STEEL, 1, 1, (a, b) -> new float[]{s * 0.19f * (1 - 0.8f * b), at - 0.38f * a * (1 - b) - 0.3f * b,
                        0.79f + 0.36f * b}, q -> new float[]{0, q[1], q[2]});
            }
        }
        // гарда и круглое кольцо под ствол
        body(m, DARK, 0.45f, 1.15f, 6, 4, y -> {
            float end = y < 0.6f || y > 1.0f ? 0.88f : 1;
            return new float[]{0.52f * end, 1.38f * end, -0.15f};
        });
        torus(m, DARK, 0.8f, 1.66f, 0.46f, 0.17f);
        // рукоять с мягкими кольцевыми канавками
        body(m, GRIP, 1.15f, 5.3f, 64, 2.3f, y -> {
            float u = (y - 1.15f) / 4.15f, belly = (float) Math.sin(Math.PI * u) * 0.11f;
            float groove = u > 0.06f && u < 0.94f ? (float) Math.pow(Math.max(0, Math.sin(y * 8.4)), 4) * 0.09f : 0;
            return new float[]{0.50f + belly - groove, 0.72f + belly - groove, 0};
        });
        // навершие с защёлками
        body(m, DARK, 5.3f, 6.5f, 10, 4, y -> {
            float end = y > 6.2f ? 1 - (y - 6.2f) : 1;
            return new float[]{0.66f * end, 0.94f * end, 0};
        });
        body(m, STEEL, 5.65f, 6.0f, 2, 4, y -> new float[]{0.72f, 0.26f, 0});
        body(m, DARK, 5.3f, 6.3f, 4, 3, y -> new float[]{0.26f, 0.2f, 1.04f});
    }

    /** Где пальцы держат нож за клинок перед броском. */
    public static final float BLADE_GRIP = -6.8f;

    /** Высота хвата на рукояти и смещение её оси по Z. */
    public static float gripY(boolean axe) {
        return axe ? 8.3f : 5.3f;
    }

    public static float gripZ(boolean axe) {
        return axe ? bend(8.3f) : 0;
    }
}
