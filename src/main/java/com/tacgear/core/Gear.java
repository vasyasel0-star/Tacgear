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
