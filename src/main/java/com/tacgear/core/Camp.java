package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/**
 * Лагерное снаряжение. Ось Y вниз.
 * misc/tools.png: CAMO дерево, DARK чёрный металл, ACCENT стёртая кромка, VISOR сталь, GLOW зелёный огонёк.
 * misc/camp.png: CAMO брезент, DARK копоть, ACCENT верёвка, VISOR металл, GLOW огонь.
 */
public final class Camp {
    private Camp() {}

    private static float[][] line(float ax, float ay, float az, float bx, float by, float bz) {
        return new float[][]{{ax, ay, az}, {bx, by, bz}};
    }

    private static void rod(Mesh m, float ax, float ay, float az, float bx, float by, float bz, float r, Paint p) {
        m.sweep(line(ax, ay, az, bx, by, bz), r, false, true, 10, p);
    }

    private static float[][] ring(float cx, float y, float cz, float r) {
        float[][] p = new float[20][];
        for (int i = 0; i < p.length; i++) {
            double a = Math.PI * 2 * i / p.length;
            p[i] = new float[]{cx + (float) Math.cos(a) * r, y, cz + (float) Math.sin(a) * r};
        }
        return p;
    }

    /** Малая пехотная лопата: лоток в -Y, конец черенка в +Y. */
    public static void shovel(Mesh m) {
        m.matte = true;
        // пятиугольный лоток с лёгким желобком
        float[][] o = {{-3.4f, -5}, {-3.4f, -10}, {0, -13.5f}, {3.4f, -10}, {3.4f, -5}};
        for (int face = -1; face <= 1; face += 2)
            for (int i = 0; i < o.length; i++) {
                float[] a = o[i], b = o[(i + 1) % o.length];
                float[] mid = {0, -8.5f, 0.45f + face * 0.16f, 0, 0, face};
                m.quad(mid, new float[]{a[0], a[1], face * 0.16f, 0, 0, face},
                        new float[]{b[0], b[1], face * 0.16f, 0, 0, face}, mid, Paint.DARK);
            }
        for (int i = 0; i < o.length; i++) {
            float[] a = o[i], b = o[(i + 1) % o.length];
            rod(m, a[0], a[1], 0, b[0], b[1], 0, 0.2f, i >= 1 && i <= 2 ? Paint.ACCENT : Paint.DARK);
        }
        rod(m, 0, -8, 0.4f, 0, -3, 0, 0.55f, Paint.DARK);               // тулейка
        rod(m, 0, -3.6f, 0, 0, -2.4f, 0, 0.85f, Paint.VISOR);           // кольцо
        rod(m, 0, -2.4f, 0, 0, 9.5f, 0, 0.68f, Paint.CAMO);             // черенок
        rod(m, 0, 9.5f, 0, 0, 11, 0, 0.82f, Paint.CAMO);
        rod(m, 0, 11, 0, 0, 12.2f, 0, 0.98f, Paint.CAMO);
    }

    /** Переносная рация. Перед смотрит в -Z. */
    public static void radio(Mesh m) {
        m.matte = true;
        m.box(0, 1.5f, 0, 3, 5.5f, 1.5f, Paint.DARK);
        for (int i = 0; i < 5; i++) m.box(0, 2.4f + i * 0.8f, -1.55f, 2.1f, 0.18f, 0.12f, Paint.VISOR);
        m.box(0, -1.4f, -1.55f, 2.2f, 1.5f, 0.1f, Paint.VISOR);
        m.box(0, -1.4f, -1.68f, 1.8f, 1.1f, 0.06f, Paint.GLOW);
        rod(m, -1.8f, -4, 0, -1.8f, -10, 0, 0.45f, Paint.DARK);          // антенна
        rod(m, -1.8f, -4, 0, -1.8f, -5, 0, 0.75f, Paint.VISOR);
        rod(m, 1.5f, -4, 0, 1.5f, -5.4f, 0, 0.8f, Paint.VISOR);          // ручка каналов
        m.box(-3.15f, 0, 0, 0.25f, 1.9f, 0.8f, Paint.ACCENT);            // тангента
        m.box(0, 1.5f, 1.75f, 1.2f, 3.2f, 0.25f, Paint.VISOR);           // клипса
    }

    /** Котелок на треноге над кострищем. Ширина блока 16, земля y = 0. */
    public static void kazanok(Mesh m) {
        m.matte = true;
        for (int i = 0; i < 9; i++) {                                    // камни
            double a = Math.PI * 2 * i / 9;
            m.blob((float) Math.cos(a) * 6, -0.8f, (float) Math.sin(a) * 6, 1.6f, 1, 1.6f, 2.6f, Paint.VISOR);
        }
        for (int i = 0; i < 3; i++) {                                    // поленья
            double a = Math.PI * i / 3 + 0.3;
            float x = (float) Math.cos(a) * 5, z = (float) Math.sin(a) * 5;
            rod(m, -x, -0.9f - i * 0.35f, -z, x, -0.9f - i * 0.35f, z, 0.75f, Paint.DARK);
        }
        for (int i = 0; i < 3; i++) {                                    // тренога
            double a = Math.PI * 2 * i / 3 - Math.PI / 2 + Math.PI;
            rod(m, (float) Math.cos(a) * 7.4f, 0, (float) Math.sin(a) * 7.4f, 0, -19, 0, 0.4f, Paint.VISOR);
        }
        rod(m, 0, -19, 0, 0, -13.2f, 0, 0.14f, Paint.VISOR);             // цепочка
        // пузатый котелок: кольца {y, радиус}
        float[][] p = {{-5, 0.3f}, {-5.3f, 2.8f}, {-6.3f, 4}, {-8, 4.4f}, {-9.6f, 4.1f}, {-10.2f, 3.7f}};
        for (int s = 0; s + 1 < p.length; s++)
            for (int i = 0; i < 18; i++) {
                double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + 1) / 18;
                m.quad(turn(p[s], a), turn(p[s], b), turn(p[s + 1], b), turn(p[s + 1], a), Paint.DARK);
            }
        m.sweep(ring(0, -10.2f, 0, 3.8f), 0.28f, true, false, 8, Paint.VISOR);
        m.blob(0, -9.4f, 0, 3.7f, 0.2f, 3.7f, 2, Paint.ACCENT);          // похлёбка
        float[][] bail = new float[11][];
        for (int i = 0; i < 11; i++) {
            double a = Math.PI * i / 10;
            bail[i] = new float[]{(float) Math.cos(a) * 3.9f, -10.2f - (float) Math.sin(a) * 3.2f, 0};
        }
        m.sweep(bail, 0.18f, false, true, 6, Paint.VISOR);
    }

    private static float[] turn(float[] p, double a) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[]{c * p[1], p[0], s * p[1], c, p[0] > -7 ? 0.6f : 0, s};
    }

    /** Языки пламени; включаются только у горящего костра. */
    public static void fire(Mesh m) {
        float[][] f = {{0, 0, 4.2f}, {2.2f, 1, 3}, {-2, 1.4f, 2.8f}, {0.6f, -2.2f, 3.2f}, {-1.6f, -1.4f, 2.4f}};
        for (float[] t : f) {
            m.tube(t[0], t[1], -1.5f - t[2] * 0.45f, -1.5f, 0.6f, 0.6f, 1.2f, 1.2f, 2, Paint.GLOW);
            m.tube(t[0], t[1], -1.5f - t[2], -1.5f - t[2] * 0.45f, 0.02f, 0.02f, 0.6f, 0.6f, 2, Paint.GLOW);
        }
    }

    /** Двускатная палатка: вход в -Z, ширина 28, высота 21, длина 38. */
    public static void tent(Mesh m) {
        m.matte = true;
        float w = 14, h = -21, d = 19;
        for (int s = -1; s <= 1; s += 2) {
            // скат из полос, чтобы брезент не тянулся
            for (int i = 0; i < 4; i++) {
                float z0 = -d + i * d / 2, z1 = z0 + d / 2;
                m.face(0, h, z0, 0, h, z1, s * w, -0.4f, z1, s * w, -0.4f, z0, Paint.CAMO);
            }
            // передние клапаны, отвёрнутые в стороны, и глухая задняя стенка
            m.face(0, h, -d, s * w, -0.4f, -d, s * 7, -0.4f, -d, s * 1.2f, h + 3, -d, Paint.CAMO);
            m.face(0, h, d, s * w, -0.4f, d, 0, -0.4f, d, 0, h, d, Paint.CAMO);
            rod(m, 0, h, -d, s * w, -0.4f, -d, 0.3f, Paint.ACCENT);
            rod(m, 0, h, d, s * w, -0.4f, d, 0.3f, Paint.ACCENT);
            for (int e = -1; e <= 1; e += 2) {                            // растяжки и колышки
                rod(m, s * w * 0.55f, h * 0.46f, e * d, s * (w + 4), 0, e * (d + 4), 0.1f, Paint.ACCENT);
                rod(m, s * (w + 4), 0, e * (d + 4), s * (w + 4.6f), -2, e * (d + 4.6f), 0.35f, Paint.VISOR);
            }
        }
        for (int e = -1; e <= 1; e += 2) rod(m, 0, 0, e * d, 0, h - 1, e * d, 0.45f, Paint.VISOR);
        rod(m, 0, h, -d - 0.5f, 0, h, d + 0.5f, 0.4f, Paint.VISOR);
        m.box(0, -0.25f, 0, w - 0.3f, 0.25f, d - 0.3f, Paint.DARK);        // пол
        m.box(-5, -1.3f, 3, 3.6f, 0.9f, 12, Paint.CAMO);                  // спальник
        m.blob(-5, -2.4f, 12, 3, 1.2f, 2.4f, 4, Paint.ACCENT);
    }
}
