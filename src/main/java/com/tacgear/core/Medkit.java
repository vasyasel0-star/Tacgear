package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/** Округлая тканевая аптечка. Ось Y вниз, перед смотрит в -Z. */
public final class Medkit {
    private Medkit() {}

    public static void build(Mesh m) {
        m.lod = 2;
        m.matte = true;
        m.blob(0, 0, 0, 6, 4.5f, 2.8f, 3.5f, Paint.CAMO);                 // сумка
        m.blob(0, 0, 0, 6.12f, 4.62f, 0.32f, 3.5f, Paint.DARK);           // молния
        for (int s = -1; s <= 1; s += 2)
            m.blob(s * 3.6f, 0, 0, 0.55f, 4.42f, 2.8f, 3.5f, Paint.DARK); // ремни
        m.blob(0, 0, -2.5f, 3.1f, 2.8f, 0.85f, 3.5f, Paint.ACCENT);    // карман
        m.blob(0, 0, -3.32f, 0.55f, 1.7f, 0.18f, 6, Paint.GLOW);       // крест
        m.blob(0, 0, -3.33f, 1.7f, 0.55f, 0.18f, 6, Paint.GLOW);
        for (int i = 0; i <= 20; i++) {                                   // ручка
            double a = Math.PI * i / 20;
            m.blob((float) Math.cos(a) * 2.3f, -4.2f - (float) Math.sin(a) * 1.5f, 0, 0.45f, 0.45f, 0.55f, 2, Paint.DARK);
        }
        m.blob(5.95f, -1.1f, -0.25f, 0.22f, 0.8f, 0.2f, 2, Paint.VISOR);  // бегунок
    }
}
