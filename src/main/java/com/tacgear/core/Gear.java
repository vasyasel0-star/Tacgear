package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/** Боевой нож и бинокль. */
public final class Gear {
    private Gear() {}

    /** Штык-нож остриём вверх (-Y); обух в -X, лезвие в +X; рукоять около y = 2. */
    public static void knife(Mesh m) {
        m.lod = 1.5f;
        m.matte = true;
        // {y, обух, спуск, режущая кромка, толщина}
        float[][] p = {{-1.5f, -1.15f, 0.35f, 1.25f, 0.26f}, {-5, -1.15f, 0.35f, 1.25f, 0.26f}, {-9.5f, -1.15f, 0.4f, 1.4f, 0.25f},
                {-11, -1.15f, 0.45f, 1.5f, 0.24f}, {-12.5f, -0.6f, 0.55f, 1.45f, 0.2f}, {-13.8f, -0.15f, 0.5f, 1.2f, 0.14f},
                {-14.8f, 0.15f, 0.55f, 0.85f, 0.08f}, {-15.7f, 0.5f, 0.52f, 0.54f, 0.01f}};
        for (int i = 0; i + 1 < p.length; i++) {
            float[] a = p[i], b = p[i + 1];
            for (int s = -1; s <= 1; s += 2) {
                float za = s * a[4], zb = s * b[4];
                m.face(a[1], a[0], za, a[2], a[0], za, b[2], b[0], zb, b[1], b[0], zb, Paint.VISOR);  // плоскость клинка
                m.face(a[2], a[0], za, a[3], a[0], 0, b[3], b[0], 0, b[2], b[0], zb, Paint.GLOW);     // спуск
            }
            m.face(a[1], a[0], -a[4], a[1], a[0], a[4], b[1], b[0], b[4], b[1], b[0], -b[4], Paint.VISOR);
        }
        for (int s = -1; s <= 1; s += 2) {
            m.box(-0.35f, -5.4f, s * 0.265f, 0.2f, 3.2f, 0.025f, Paint.DARK);                         // дол
            for (float y = -3; y > -7.6f; y -= 0.42f)                                                  // пила
                m.box(-1.02f, y, s * 0.27f, 0.13f, 0.11f, 0.03f, Paint.DARK);
            m.blob(0.15f, -12.3f, s * 0.21f, 0.42f, 0.68f, 0.05f, 2, Paint.DARK);                     // отверстие
        }
        m.caps = true;
        m.box(0.15f, -1.1f, 0, 1.75f, 0.42f, 0.55f, Paint.DARK);                                       // гарда
        m.blob(1.95f, -1.1f, 0, 0.45f, 0.5f, 0.5f, 3, Paint.DARK);
        for (int i = 0; i < 28; i++) {                                                                  // дульное кольцо
            double t = Math.PI * 2 * i / 28;
            m.blob(-2.45f + (float) Math.cos(t) * 0.95f, -1.1f + (float) Math.sin(t) * 0.95f, 0, 0.3f, 0.3f, 0.34f, 2, Paint.DARK);
        }
        m.tube(0, 0, -0.75f, 5.1f, 0.88f, 0.7f, 0.88f, 0.7f, 2.6f, Paint.CAMO);                        // рукоять
        for (float y = -0.55f; y < 4.6f; y += 1.03f) {                                                  // рёбра
            m.tube(0, 0, y, y + 0.18f, 0.93f, 0.74f, 1.12f, 0.9f, 2.6f, Paint.DARK);
            m.tube(0, 0, y + 0.18f, y + 0.66f, 1.12f, 0.9f, 1.12f, 0.9f, 2.6f, Paint.CAMO);
            m.tube(0, 0, y + 0.66f, y + 0.84f, 1.12f, 0.9f, 0.93f, 0.74f, 2.6f, Paint.DARK);
        }
        m.tube(0, 0, 5.1f, 6.6f, 1.15f, 0.92f, 1.15f, 0.92f, 3, Paint.DARK);                           // навершие
        m.box(0, 6.8f, 0, 0.8f, 0.25f, 0.7f, Paint.DARK);
        m.box(-1.2f, 5.9f, 0, 0.18f, 0.6f, 0.4f, Paint.DARK);                                          // защёлка
        for (int s = -1; s <= 1; s += 2) m.blob(0, 5.85f, s * 0.93f, 0.3f, 0.3f, 0.1f, 2, Paint.VISOR);
    }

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

    /** Чёрный призменный бинокль: объективы в -Y, верх в -Z. */
    public static void binoculars(Mesh m) {
        m.lod = 1.5f;
        m.caps = true;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 3.75f, e = s * 2.2f;
            m.tube(x, 0.3f, -6, -5.4f, 2.7f, 2.7f, 2.9f, 2.9f, 2, Paint.DARK);           // кромка объектива
            m.tube(x, 0.3f, -5.4f, -3.7f, 2.9f, 2.9f, 2.85f, 2.85f, 2, Paint.DARK);      // резиновое кольцо
            m.tube(x, 0.3f, -3.7f, -2.4f, 2.6f, 2.6f, 2.45f, 2.45f, 2, Paint.CAMO);
            m.tube(x, 0.3f, -2.4f, -0.4f, 2.45f, 2.45f, 1.9f, 1.9f, 2, Paint.CAMO);      // сужение к призме
            m.blob(x, -6.02f, 0.3f, 2.45f, 0.1f, 2.45f, 2, Paint.VISOR);
            m.blob(x, -6.08f, 0.3f, 2.3f, 0.12f, 2.3f, 2, Paint.ACCENT);                 // большая линза
            m.blob(s * 3.0f, 0.5f, -0.1f, 2.25f, 2.2f, 1.75f, 2.6f, Paint.CAMO);         // корпус призм
            m.blob(s * 2.8f, 0.7f, -1.55f, 1.65f, 1.75f, 0.55f, 3, Paint.DARK);          // горб крышки
            m.tube(e, -0.2f, 2.2f, 3.6f, 1.5f, 1.5f, 1.4f, 1.4f, 2, Paint.CAMO);
            m.tube(e, -0.2f, 3.6f, 4.2f, 1.65f, 1.65f, 1.65f, 1.65f, 2, Paint.DARK);
            m.tube(e, -0.2f, 4.2f, 5.6f, 1.55f, 1.55f, 1.85f, 1.85f, 2, Paint.DARK);     // наглазник
            m.blob(e, 5.6f, -0.2f, 1.2f, 0.1f, 1.2f, 2, Paint.ACCENT);
            m.box(s * 5.3f, 0.6f, 0, 0.22f, 0.5f, 0.3f, Paint.DARK);
        }
        m.box(0, -0.9f, -0.7f, 1.7f, 0.55f, 0.4f, Paint.CAMO);                           // мостик
        m.box(0, 2.3f, -0.7f, 1.4f, 0.55f, 0.4f, Paint.CAMO);
        m.tube(0, -0.5f, -2.2f, 3, 0.6f, 0.6f, 0.6f, 0.6f, 2, Paint.DARK);               // ось
        m.tube(0, -2.2f, -2.7f, -2.2f, 0.6f, 0.6f, 0.6f, 0.6f, 2, Paint.VISOR);
        for (float y = 0; y < 1.7f; y += 0.3f)                                           // колесо фокусировки
            m.tube(0, -1.55f, y, y + 0.22f, 1.1f, 1.1f, 1.1f, 1.1f, 2, Paint.DARK);
    }
}
