package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/** Боевой нож и бинокль. */
public final class Gear {
    private Gear() {}

    /**
     * Штык-нож M9: остриё вверх (-Y), обух с пилой в -X, лезвие в +X, середина рукояти около y = 2.4.
     * Текстура textures/misc/knife.png: CAMO полимер, DARK воронёная сталь, ACCENT чёрные прорези,
     * VISOR плоскость клинка, GLOW заточенная кромка.
     */
    public static void knife(Mesh m) {
        m.lod = 1.5f;
        m.matte = true;
        // {y, обух, начало спуска, кромка, толщина}
        float[][] p = {{-1.3f, -1.2f, 0.55f, 1.25f, 0.34f}, {-2.6f, -1.45f, 0.55f, 1.7f, 0.33f},
                {-8.0f, -1.45f, 0.55f, 1.65f, 0.31f}, {-9.6f, -1.45f, 0.6f, 1.85f, 0.3f},
                {-10.8f, -1.05f, 0.65f, 1.82f, 0.27f}, {-11.9f, -0.5f, 0.7f, 1.55f, 0.22f},
                {-12.9f, 0.2f, 0.75f, 1.12f, 0.14f}, {-13.7f, 0.68f, 0.72f, 0.76f, 0.01f}};
        for (int i = 0; i + 1 < p.length; i++) {
            float[] a = p[i], b = p[i + 1];
            for (int s = -1; s <= 1; s += 2) {
                float za = s * a[4], zb = s * b[4];
                m.face(a[1], a[0], za, a[2], a[0], za, b[2], b[0], zb, b[1], b[0], zb, Paint.VISOR);  // плоскость клинка
                m.face(a[2], a[0], za, a[3], a[0], 0, b[3], b[0], 0, b[2], b[0], zb, Paint.GLOW);     // спуск
                if (i >= 3 && i < 6)                                                                  // скос обуха у острия
                    m.face(a[1], a[0], za * 1.04f, a[1] + 0.38f, a[0], za * 1.04f,
                            b[1] + 0.3f, b[0], zb * 1.04f, b[1], b[0], zb * 1.04f, Paint.GLOW);
            }
            m.face(a[1], a[0], -a[4], a[1], a[0], a[4], b[1], b[0], b[4], b[1], b[0], -b[4], Paint.DARK);
        }
        for (float y = -3.0f; y > -8.1f; y -= 0.72f)                                                   // зубья пилы
            for (int s = -1; s <= 1; s += 2) {
                m.face(-1.43f, y, s * 0.27f, -1.92f, y - 0.08f, s * 0.2f,
                        -1.92f, y - 0.34f, s * 0.2f, -1.43f, y - 0.56f, s * 0.27f, Paint.DARK);
                m.box(-1.18f, y - 0.62f, s * 0.31f, 0.24f, 0.07f, 0.02f, Paint.ACCENT);
            }
        for (int s = -1; s <= 1; s += 2) {
            m.box(-0.3f, -5.4f, s * 0.325f, 0.24f, 2.9f, 0.02f, Paint.ACCENT);                         // дол
            m.blob(0.15f, -10.35f, s * 0.29f, 0.45f, 0.8f, 0.06f, 2.6f, Paint.ACCENT);                 // прорезь под кусачки
        }
        m.caps = true;
        m.box(0.15f, -0.95f, 0, 2.0f, 0.38f, 0.72f, Paint.DARK);                                       // гарда
        m.blob(2.15f, -0.95f, 0, 0.42f, 0.5f, 0.68f, 3, Paint.DARK);
        for (int i = 0; i < 24; i++) {                                                                  // дульное кольцо
            double t = Math.PI * 2 * i / 24;
            m.blob(-2.65f + (float) Math.cos(t) * 0.95f, -1.0f + (float) Math.sin(t) * 0.95f, 0, 0.3f, 0.3f, 0.36f, 2.4f, Paint.DARK);
        }
        m.tube(0, 0, -0.6f, 0.1f, 1.15f, 0.95f, 0.98f, 0.82f, 2.6f, Paint.DARK);                      // муфта
        m.tube(0, 0, 0.1f, 5.3f, 0.92f, 0.76f, 0.92f, 0.76f, 2.6f, Paint.CAMO);                       // рукоять
        for (float y = 0.25f; y < 4.6f; y += 1.0f) {                                                    // накатка рядами
            m.tube(0, 0, y, y + 0.14f, 0.96f, 0.8f, 1.14f, 0.95f, 2.6f, Paint.CAMO);
            m.tube(0, 0, y + 0.14f, y + 0.66f, 1.14f, 0.95f, 1.14f, 0.95f, 2.6f, Paint.CAMO);
            m.tube(0, 0, y + 0.66f, y + 0.8f, 1.14f, 0.95f, 0.96f, 0.8f, 2.6f, Paint.CAMO);
            for (int s = -1; s <= 1; s += 2) m.box(0, y + 0.4f, s * 0.955f, 0.07f, 0.4f, 0.03f, Paint.ACCENT);
        }
        m.tube(0, 0, 5.3f, 6.7f, 1.16f, 0.96f, 1.16f, 0.96f, 3, Paint.DARK);                          // навершие
        m.tube(0, 0, 6.7f, 7.05f, 0.95f, 0.8f, 0.8f, 0.68f, 3, Paint.DARK);
        m.box(-1.22f, 6.0f, 0, 0.18f, 0.55f, 0.4f, Paint.DARK);                                        // защёлка
        for (int s = -1; s <= 1; s += 2) m.blob(0, 6.0f, s * 0.97f, 0.3f, 0.3f, 0.08f, 2, Paint.VISOR);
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
