package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/** Бинокль и наручный прибор. */
public final class Gear {
    private Gear() {}

    /** Прибор на левом предплечье, экран смотрит в -Z. */
    public static void wrist(Mesh m) {
        m.box(1, 1.8f, 0, 2.45f, 0.45f, 2.45f, Paint.DARK);          // ремни
        m.box(1, 9, 0, 2.45f, 0.45f, 2.45f, Paint.DARK);
        m.box(1, 5.4f, -2.55f, 2.9f, 3.75f, 0.45f, Paint.CAMO);      // корпус
        m.box(1, 5.4f, -3.0f, 2.45f, 3.3f, 0.06f, Paint.DARK);       // экран
        for (int s = -1; s <= 1; s += 2)
            for (int e = -1; e <= 1; e += 2) m.blob(1 + s * 2.6f, 5.4f + e * 3.45f, -3.0f, 0.22f, 0.22f, 0.15f, 2, Paint.VISOR);
        m.blob(4, 7.5f, -2.5f, 0.45f, 0.55f, 0.45f, 2, Paint.VISOR);
        m.blob(4, 3.3f, -2.5f, 0.35f, 0.35f, 0.35f, 2, Paint.GLOW);
    }

    /** Призменный бинокль в коже: объективы в -Y, верх в -Z. Текстура misc/binoculars.png. */
    public static void binoculars(Mesh m) {
        m.lod = 1.5f;
        m.matte = true;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 4.6f, e = s * 1.9f;
            // объектив: чёрная оправа, серая труба, линза утоплена внутрь
            m.caps = false;
            m.tube(x, 0, -6.7f, -5.4f, 2.05f, 2.05f, 2.05f, 2.05f, 2, Paint.DARK);
            m.sweep(circle(x, -6.7f, 0, 1.88f), 0.17f, true, false, 8, Paint.DARK);
            m.blob(x, -6.15f, 0, 1.95f, 0.14f, 1.95f, 2, Paint.ACCENT);
            m.tube(x, 0, -5.4f, -2.8f, 1.9f, 1.9f, 1.9f, 1.9f, 2, Paint.GLOW);
            m.tube(x, 0, -2.8f, -2.4f, 2.05f, 2.05f, 2.05f, 2.05f, 2, Paint.DARK);

            // корпус призм: торцы из крашеного металла, между ними кожа с бортиками
            prism(m, s, -2.5f, -2.2f, 0.93f, 1, Paint.DARK);
            prism(m, s, -2.2f, -1.6f, 1, 1, Paint.DARK);
            prism(m, s, -1.6f, 3.5f, 1.025f, 1.025f, Paint.CAMO);
            prism(m, s, 3.5f, 4.1f, 1, 1, Paint.DARK);
            prism(m, s, 4.1f, 4.4f, 1, 0.93f, Paint.DARK);
            lid(m, s, -2.5f, -1);
            lid(m, s, 4.4f, 1);
            for (float y : new float[]{-1.6f, 3.5f}) m.sweep(edge(s, y, 1.035f), 0.13f, true, false, 6, Paint.DARK);

            // окуляр: ступенчатая шейка и наглазник
            m.tube(e, 0.1f, 4.4f, 5.1f, 1.1f, 1.1f, 1.1f, 1.1f, 2, Paint.GLOW);
            m.tube(e, 0.1f, 5.1f, 5.5f, 1.3f, 1.3f, 1.3f, 1.3f, 2, Paint.DARK);
            m.tube(e, 0.1f, 5.5f, 6.7f, 1.2f, 1.2f, 1.42f, 1.42f, 2, Paint.DARK);
            m.sweep(circle(e, 6.7f, 0.1f, 1.28f), 0.14f, true, false, 8, Paint.DARK);
            m.blob(e, 6.35f, 0.1f, 1.25f, 0.1f, 1.25f, 2, Paint.ACCENT);

            m.box(s * 6.85f, 2.6f, 0, 0.2f, 0.55f, 0.35f, Paint.VISOR);                  // ушко ремешка
        }
        m.caps = true;
        for (float y : new float[]{-1.3f, 3.2f}) {                                       // мостики шарнира
            m.box(0, y, -1.9f, 1.55f, 0.45f, 0.25f, Paint.DARK);
            rod(m, -1.9f, y - 0.6f, y + 0.6f, 0.75f, Paint.DARK);
        }
        rod(m, -1.9f, -2.3f, 4.6f, 0.5f, Paint.GLOW);            // ось
        rod(m, -1.9f, -2.7f, -2.3f, 0.65f, Paint.VISOR);
        rod(m, -1.9f, 4.6f, 5.3f, 0.95f, Paint.DARK);         // колесо фокусировки
        m.sweep(circle(0, 5.3f, -1.9f, 0.62f), 0.1f, true, false, 6, Paint.VISOR);
    }

    /** Круглая деталь шарнира вдоль Y. */
    private static void rod(Mesh m, float z, float y0, float y1, float r, Paint paint) {
        m.sweep(new float[][]{{0, y0, z}, {0, y1, z}}, r, false, true, 14, paint);
    }

    /** Сечение правой половины корпуса {x, z}: узко у шарнира, широкий округлый бок. */
    private static final float[][] SECTION = {{1.0f, -1.2f}, {1.5f, -1.8f}, {2.6f, -2.2f}, {4.4f, -2.25f}, {5.7f, -1.95f},
            {6.5f, -1.2f}, {6.8f, 0}, {6.55f, 1.15f}, {5.8f, 1.9f}, {4.6f, 2.2f}, {3.2f, 2.0f}, {1.9f, 1.4f}, {1.15f, 0.5f}};

    /** Точка сечения со стороной side и масштабом k относительно середины половины. */
    private static float[] section(int side, int i, float y, float k) {
        float[] p = SECTION[i % SECTION.length];
        return new float[]{side * (3.9f + (p[0] - 3.9f) * k), y, p[1] * k};
    }

    private static float[][] edge(int side, float y, float k) {
        float[][] r = new float[SECTION.length][];
        for (int i = 0; i < r.length; i++) r[i] = section(side, i, y, k);
        return r;
    }

    private static float[] normal(int side, int i) {
        int n = SECTION.length;
        float[] a = SECTION[(i + n - 1) % n], b = SECTION[(i + 1) % n];
        return new float[]{side * (b[1] - a[1]), a[0] - b[0]};
    }

    private static void prism(Mesh m, int side, float y0, float y1, float k0, float k1, Paint paint) {
        for (int i = 0; i < SECTION.length; i++) {
            int j = (i + 1) % SECTION.length;
            m.quad(wall(side, i, y0, k0), wall(side, j, y0, k0), wall(side, j, y1, k1), wall(side, i, y1, k1), paint);
        }
    }

    private static float[] wall(int side, int i, float y, float k) {
        float[] p = section(side, i, y, k), n = normal(side, i);
        return new float[]{p[0], p[1], p[2], n[0], 0, n[1]};
    }

    /** Торцевая крышка корпуса. */
    private static void lid(Mesh m, int side, float y, float dir) {
        float[] mid = {side * 3.9f, y, 0, 0, dir, 0};
        for (int i = 0; i < SECTION.length; i++) {
            float[] a = section(side, i, y, 0.93f), b = section(side, i + 1, y, 0.93f);
            m.quad(mid, new float[]{a[0], y, a[2], 0, dir, 0}, new float[]{b[0], y, b[2], 0, dir, 0}, mid, Paint.DARK);
        }
    }

    private static float[][] circle(float x, float y, float z, float r) {
        float[][] p = new float[24][];
        for (int i = 0; i < p.length; i++) {
            double a = Math.PI * 2 * i / p.length;
            p[i] = new float[]{x + (float) Math.cos(a) * r, y, z + (float) Math.sin(a) * r};
        }
        return p;
    }
}
