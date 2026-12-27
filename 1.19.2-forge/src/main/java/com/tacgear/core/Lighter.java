package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/**
 * Армейская бензиновая зажигалка. Единицы = пиксели, ось Y вниз, верх корпуса на y = 0.
 * Крышка строится отдельно, её начало координат — ось петли.
 * CAMO = шлифованная сталь, DARK = тёмный металл, ACCENT = латунь, VISOR = полированная сталь.
 */
public final class Lighter {
    private Lighter() {}

    public static final float HINGE_X = -3;
    public static final float WHEEL_X = 1.95f, WHEEL_Y = -2.75f;
    public static final float WICK_X = -0.25f, WICK_Y = -3.55f;

    public static void body(Mesh m) {
        m.lod = 1.5f;
        m.caps = true;
        m.box(0, 3.1f, 0, 3, 3.1f, 1.15f, Paint.CAMO);                                  // корпус
        m.box(0, 0.08f, 0, 2.85f, 0.12f, 1.0f, Paint.VISOR);                             // кромка горловины
        m.box(0, 0.2f, 0, 2.6f, 0.05f, 0.8f, Paint.DARK);
        // ветрозащитный экран: две стенки с отверстиями
        for (int s = -1; s <= 1; s += 2) {
            m.box(-0.35f, -1.65f, s * 0.82f, 1.65f, 1.65f, 0.1f, Paint.VISOR);
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < (row == 1 ? 2 : 3); col++)
                    m.blob(-1.35f + col * 0.95f + (row == 1 ? 0.48f : 0), -2.55f + row * 0.82f, s * 0.93f,
                            0.27f, 0.27f, 0.04f, 2, Paint.DARK);
        }
        m.box(-1.95f, -1.65f, 0, 0.1f, 1.65f, 0.82f, Paint.VISOR);
        m.box(1.25f, -0.8f, 0, 0.1f, 0.8f, 0.82f, Paint.VISOR);
        // фитиль с оплёткой
        m.tube(WICK_X, 0, -3.05f, 0, 0.27f, 0.27f, 0.27f, 0.27f, 2, Paint.ACCENT);
        m.tube(WICK_X, 0, WICK_Y, -3.05f, 0.14f, 0.14f, 0.25f, 0.25f, 2, Paint.DARK);
        // стойка колёсика и кремнёвая трубка
        for (int s = -1; s <= 1; s += 2) m.box(WHEEL_X, -1.4f, s * 0.68f, 0.42f, 1.45f, 0.09f, Paint.VISOR);
        m.tube(WHEEL_X, 0, -1.7f, 0, 0.34f, 0.34f, 0.34f, 0.34f, 2, Paint.ACCENT);
        // петля
        for (float y = -0.55f; y < 0.6f; y += 0.45f)
            m.blob(HINGE_X - 0.12f, y, 0, 0.3f, 0.2f, 0.55f, 2.5f, Paint.VISOR);
        // кулачок, прижимающий крышку
        m.box(-2.35f, -0.45f, 0, 0.25f, 0.55f, 0.35f, Paint.VISOR);
    }

    /** Зубчатое колёсико, ось вдоль Z, центр в начале координат. */
    public static void wheel(Mesh m) {
        m.lod = 1.5f;
        for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2 * i / 18;
            float x = (float) Math.cos(a), y = (float) Math.sin(a);
            m.blob(x * 0.68f, y * 0.68f, 0, 0.17f, 0.17f, 0.48f, 4, Paint.DARK);
        }
        m.blob(0, 0, 0, 0.66f, 0.66f, 0.44f, 4, Paint.DARK);
        for (int s = -1; s <= 1; s += 2) m.blob(0, 0, s * 0.8f, 0.24f, 0.24f, 0.1f, 2, Paint.ACCENT);
    }

    /** Крышка: от петли вправо и вверх. Полая, чтобы внутри был виден тёмный металл. */
    public static void lid(Mesh m) {
        m.lod = 1.5f;
        m.box(3, -3.95f, 0, 3, 0.18f, 1.15f, Paint.CAMO);                                 // верх
        for (int s = -1; s <= 1; s += 2) {
            m.box(3, -1.9f, s * 1.05f, 3, 1.9f, 0.1f, Paint.CAMO);                        // передняя и задняя стенки
            m.box(3, -1.9f, s * 0.93f, 2.82f, 1.85f, 0.015f, Paint.DARK);                 // изнанка
        }
        m.box(0.1f, -1.9f, 0, 0.1f, 1.9f, 1.05f, Paint.CAMO);
        m.box(5.9f, -1.9f, 0, 0.1f, 1.9f, 1.05f, Paint.CAMO);
        m.box(3, -3.74f, 0, 2.82f, 0.015f, 0.93f, Paint.DARK);
        for (float y = -0.5f; y < 0; y += 0.45f) m.blob(-0.12f, y, 0, 0.28f, 0.2f, 0.55f, 2.5f, Paint.VISOR);
    }
}
