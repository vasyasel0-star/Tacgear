package com.tacgear.core;

/**
 * Модели томагавка и метательного ножа. Ось Y вниз: остриё в -Y, лезвие смотрит в -Z.
 * Текстура misc/throw.png: слева дерево, справа сверху вниз сталь, заточка, окалина, кожа.
 */
public final class ThrowModels {
    private ThrowModels() {}

    /** Участок атласа {u0, v0, u1, v1}. */
    private static final float[] WOOD = {0, 0, 0.5f, 1}, STEEL = {0.5f, 0, 1, 0.375f},
            EDGE = {0.5f, 0.375f, 1, 0.625f}, FORGE = {0.5f, 0.625f, 1, 0.8125f}, LEATHER = {0.5f, 0.8125f, 1, 1};

    /** Четырёхугольник; uv заданы долями участка, нормаль смотрит от точки in. */
    private static void quad(Mesh m, float[] region, float[][] p, float[][] uv, float[] in) {
        float ux = p[2][0] - p[0][0], uy = p[2][1] - p[0][1], uz = p[2][2] - p[0][2];
        float vx = p[3][0] - p[1][0], vy = p[3][1] - p[1][1], vz = p[3][2] - p[1][2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1e-6f) return;
        float out = 0;
        for (float[] q : p) out += nx * (q[0] - in[0]) + ny * (q[1] - in[1]) + nz * (q[2] - in[2]);
        if (out < 0) len = -len;
        for (int i = 0; i < 4; i++)
            m.raw(p[i][0], p[i][1], p[i][2],
                    region[0] + (region[2] - region[0]) * (0.02f + 0.96f * uv[i][0]),
                    region[1] + (region[3] - region[1]) * (0.02f + 0.96f * uv[i][1]),
                    nx / len, ny / len, nz / len);
    }

    /** Тело из эллиптических сечений {y, rx, rz, смещение z}; twist рисует витки намотки. */
    private static void loft(Mesh m, float[] region, float[][] rings, float twist) {
        int sides = 14;
        float top = rings[0][0], span = rings[rings.length - 1][0] - top;
        for (int i = 0; i + 1 < rings.length; i++)
            for (int j = 0; j < sides; j++) {
                float[][] p = new float[4][], uv = new float[4][];
                int[][] c = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}};
                for (int k = 0; k < 4; k++) {
                    float[] r = rings[c[k][0]];
                    double a = Math.PI * 2 * c[k][1] / sides;
                    float bump = 1 + twist * (float) Math.sin(a + r[0] * 5.2);
                    p[k] = new float[]{(float) Math.cos(a) * r[1] * bump, r[0], r[3] + (float) Math.sin(a) * r[2] * bump};
                    // развёртка отражается на половине круга, чтобы не было шва
                    uv[k] = new float[]{1 - Math.abs(c[k][1] * 2f / sides - 1), (r[0] - top) / span};
                }
                quad(m, region, p, uv, new float[]{0, (rings[i][0] + rings[i + 1][0]) / 2,
                        (rings[i][3] + rings[i + 1][3]) / 2});
            }
        for (int e = 0; e < 2; e++) { // торцы
            float[] r = rings[e * (rings.length - 1)];
            for (int j = 0; j < sides; j++) {
                double a = Math.PI * 2 * j / sides, b = Math.PI * 2 * (j + 1) / sides;
                float[] mid = {0, r[0], r[3]};
                quad(m, region, new float[][]{mid,
                                {(float) Math.cos(a) * r[1], r[0], r[3] + (float) Math.sin(a) * r[2]},
                                {(float) Math.cos(b) * r[1], r[0], r[3] + (float) Math.sin(b) * r[2]}, mid},
                        new float[][]{{0.5f, 0.5f}, {0, 0}, {0.3f, 0}, {0.5f, 0.5f}},
                        new float[]{0, r[0] + (e == 0 ? 1 : -1), r[3]});
            }
        }
    }

    /**
     * Клинок из продольных линий: line[k][i] = {y, z, половина толщины}.
     * Между линиями k и k+1 лежит участок paint[k]; крайняя последняя линия это режущая кромка.
     */
    private static void blade(Mesh m, float[][][] line, float[][] paint) {
        int n = line[0].length;
        for (int k = 0; k + 1 < line.length; k++)
            for (int i = 0; i + 1 < n; i++) {
                float[][] c = {line[k][i], line[k + 1][i], line[k + 1][i + 1], line[k][i + 1]};
                float u0 = (float) i / (n - 1), u1 = (float) (i + 1) / (n - 1);
                float[][] uv = {{u0, 0}, {u0, 1}, {u1, 1}, {u1, 0}};
                for (int side = -1; side <= 1; side += 2) {
                    float[][] p = new float[4][];
                    for (int q = 0; q < 4; q++) p[q] = new float[]{side * c[q][2], c[q][0], c[q][1]};
                    quad(m, paint[k], p, uv, new float[]{0, p[0][1], p[0][2]});
                }
            }
        // закрываем торцы клинка с обоих концов
        for (int end = 0; end < n; end += n - 1) {
            float[] in = line[1][end == 0 ? 1 : n - 2];
            for (int k = 0; k + 1 < line.length; k++) {
                float[] a = line[k][end], b = line[k + 1][end];
                quad(m, paint[k], new float[][]{{-a[2], a[0], a[1]}, {a[2], a[0], a[1]}, {b[2], b[0], b[1]},
                        {-b[2], b[0], b[1]}}, new float[][]{{0, 0}, {0.1f, 0}, {0.1f, 1}, {0, 1}},
                        new float[]{0, in[0], in[1]});
            }
        }
    }

    public static void tomahawk(Mesh m) {
        // топорище как из настоящей палки: изгиб, расширение к концу, сучок и неровности
        float[][] handle = new float[27][];
        for (int i = 0; i < handle.length; i++) {
            float y = -9.3f + i * 0.73f;
            float bend = y < 5.5f ? -0.6f * (float) Math.sin(Math.PI * Math.max(0, y + 6.8f) / 12.3f)
                    : 0.05f * (y - 5.5f) * (y - 5.5f);
            float flare = Math.max(0, y - 6.5f) * 0.09f;
            float knot = 0.2f * (float) Math.exp(-(y - 0.4f) * (y - 0.4f) * 2.5f);
            float rough = 0.022f * (float) (Math.sin(y * 2.9) + Math.sin(y * 5.3 + 1));
            handle[i] = new float[]{y, 0.52f + flare * 0.5f + knot * 0.6f + rough,
                    0.70f + flare + knot + rough, bend + knot * 0.5f};
        }
        loft(m, WOOD, handle, 0);
        // кожаная обмотка с витками
        float[][] wrap = new float[22][];
        for (int i = 0; i < wrap.length; i++) {
            float y = 3.4f + i * 0.2f, b = y < 5.5f
                    ? -0.6f * (float) Math.sin(Math.PI * (y + 6.8f) / 12.3f) : 0.05f * (y - 5.5f) * (y - 5.5f);
            float in = i == 0 || i == wrap.length - 1 ? -0.08f : 0;
            wrap[i] = new float[]{y, 0.66f + in, 0.84f + in, b};
        }
        loft(m, LEATHER, wrap, 0.07f);
        // проушина и расклиненный конец топорища
        loft(m, FORGE, new float[][]{{-8.5f, 0.82f, 1.05f, 0}, {-8.1f, 0.95f, 1.22f, 0},
                {-5.7f, 0.95f, 1.22f, 0}, {-5.2f, 0.74f, 0.98f, 0}}, 0);
        loft(m, STEEL, new float[][]{{-9.45f, 0.1f, 0.55f, 0}, {-9.25f, 0.12f, 0.6f, 0}}, 0);
        // лезвие с бородой: окалина у проушины, шлифованная щека, заточенная фаска
        float[][] top = {{-8.1f, -0.9f}, {-8.5f, -2.4f}, {-9.2f, -3.5f}, {-10.0f, -4.3f}};
        float[][] low = {{-5.6f, -0.9f}, {-5.2f, -2.3f}, {-4.0f, -3.0f}, {-2.3f, -3.7f}};
        float[] bulge = {0, -0.15f, -0.7f, -1.15f}, thick = {0.55f, 0.36f, 0.27f, 0.012f};
        float[][][] line = new float[4][11][];
        for (int k = 0; k < 4; k++)
            for (int i = 0; i < 11; i++) {
                float s = i / 10f;
                line[k][i] = new float[]{top[k][0] + (low[k][0] - top[k][0]) * s,
                        top[k][1] + (low[k][1] - top[k][1]) * s + bulge[k] * (float) Math.sin(Math.PI * s), thick[k]};
            }
        blade(m, line, new float[][]{FORGE, STEEL, EDGE});
        // клевец: гранёный шип, чуть загнутый вниз
        blade(m, new float[][][]{
                {{-7.9f, 1.0f, 0.03f}, {-7.3f, 2.6f, 0.02f}, {-6.5f, 4.4f, 0.005f}},
                {{-6.9f, 1.0f, 0.5f}, {-6.75f, 2.6f, 0.28f}, {-6.45f, 4.4f, 0.01f}},
                {{-5.9f, 1.0f, 0.03f}, {-6.2f, 2.6f, 0.02f}, {-6.4f, 4.4f, 0.005f}}},
                new float[][]{FORGE, FORGE});
    }

    public static void knife(Mesh m) {
        // клинок: обух со скосом, долы, спуски и бритвенная кромка
        float[] y = {0.6f, -1, -2.5f, -4, -5.2f, -6.3f, -7.4f, -8.6f};
        float[] spine = {0.72f, 0.74f, 0.76f, 0.78f, 0.76f, 0.46f, 0.16f, -0.28f};
        float[] edge = {-0.80f, -0.95f, -1.02f, -1.08f, -1.08f, -0.96f, -0.72f, -0.30f};
        float[][][] line = new float[3][y.length][];
        for (int i = 0; i < y.length; i++) {
            float t = i == y.length - 1 ? 0.03f : 0.2f;
            line[0][i] = new float[]{y[i], spine[i], t * 0.8f};
            line[1][i] = new float[]{y[i], spine[i] + (edge[i] - spine[i]) * 0.55f, t};
            line[2][i] = new float[]{y[i], edge[i], 0.008f};
        }
        blade(m, line, new float[][]{STEEL, EDGE});
        for (int side = -1; side <= 1; side += 2) // дол
            quad(m, FORGE, new float[][]{{side * 0.215f, 0.1f, 0.42f}, {side * 0.215f, 0.1f, 0.14f},
                            {side * 0.215f, -4.6f, 0.26f}, {side * 0.215f, -4.3f, 0.46f}},
                    new float[][]{{0, 0}, {0, 0.3f}, {1, 0.3f}, {1, 0}}, new float[]{0, -2, 0.3f});
        // гарда, деревянная рукоять с выемками под пальцы, навершие и заклёпки
        loft(m, FORGE, new float[][]{{0.45f, 0.38f, 1.25f, -0.1f}, {0.65f, 0.48f, 1.4f, -0.1f},
                {1.15f, 0.42f, 1.2f, -0.1f}}, 0);
        loft(m, WOOD, new float[][]{{1.15f, 0.48f, 0.78f, 0}, {1.8f, 0.54f, 0.70f, 0.04f}, {2.7f, 0.58f, 0.86f, 0},
                {3.5f, 0.57f, 0.76f, 0.05f}, {4.4f, 0.60f, 0.90f, 0}, {5.3f, 0.55f, 0.80f, 0},
                {5.9f, 0.58f, 0.92f, -0.04f}}, 0);
        loft(m, STEEL, new float[][]{{5.9f, 0.6f, 0.95f, -0.04f}, {6.5f, 0.6f, 0.92f, -0.04f},
                {6.85f, 0.35f, 0.55f, -0.04f}}, 0);
        for (int i = 0; i < 3; i++) {
            float at = 1.9f + i * 1.6f;
            for (int side = -1; side <= 1; side += 2)
                for (int j = 0; j < 10; j++) { // круглая шляпка заклёпки
                    double f = Math.PI * 2 * j / 10, g = Math.PI * 2 * (j + 1) / 10;
                    float[] mid = {side * 0.66f, at, 0};
                    quad(m, STEEL, new float[][]{mid,
                                    {side * 0.6f, at + 0.21f * (float) Math.sin(f), 0.21f * (float) Math.cos(f)},
                                    {side * 0.6f, at + 0.21f * (float) Math.sin(g), 0.21f * (float) Math.cos(g)}, mid},
                            new float[][]{{0.4f, 0.4f}, {0.3f, 0.3f}, {0.5f, 0.3f}, {0.4f, 0.4f}}, new float[]{0, at, 0});
                }
        }
    }
}
