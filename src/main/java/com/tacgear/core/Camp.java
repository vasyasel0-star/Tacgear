package com.tacgear.core;

import com.tacgear.core.Mesh.Paint;

/**
 * Лагерное снаряжение. Ось Y вниз.
 * misc/tools.png: CAMO дерево, DARK чёрный металл, ACCENT стёртая кромка, VISOR сталь, GLOW зелёный огонёк.
 * misc/camp.png: CAMO брезент, DARK копоть, ACCENT верёвка, VISOR металл, GLOW не используется.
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
        float[][] o = {{-4.4f, -5}, {-4.4f, -12}, {0, -17}, {4.4f, -12}, {4.4f, -5}};
        for (int face = -1; face <= 1; face += 2)
            for (int i = 0; i < o.length; i++) {
                float[] a = o[i], b = o[(i + 1) % o.length];
                float[] mid = {0, -10, 0.55f + face * 0.2f, 0, 0, face};
                m.quad(mid, new float[]{a[0], a[1], face * 0.2f, 0, 0, face},
                        new float[]{b[0], b[1], face * 0.2f, 0, 0, face}, mid, Paint.DARK);
            }
        for (int i = 0; i < o.length; i++) {
            float[] a = o[i], b = o[(i + 1) % o.length];
            rod(m, a[0], a[1], 0, b[0], b[1], 0, 0.26f, i >= 1 && i <= 2 ? Paint.ACCENT : Paint.DARK);
        }
        rod(m, 0, -9.5f, 0.5f, 0, -3, 0, 0.68f, Paint.DARK);            // тулейка
        rod(m, 0, -3.8f, 0, 0, -2.4f, 0, 1.0f, Paint.VISOR);            // кольцо
        rod(m, 0, -2.4f, 0, 0, 14.5f, 0, 0.76f, Paint.CAMO);            // черенок
        rod(m, 0, 14.5f, 0, 0, 16, 0, 0.92f, Paint.CAMO);
        rod(m, 0, 16, 0, 0, 17.4f, 0, 1.1f, Paint.CAMO);
    }

    /** Переносная рация. Перед смотрит в -Z. */
    public static void radio(Mesh m) {
        m.matte = true;
        m.box(0, 1.5f, 0, 3, 5.5f, 1.35f, Paint.DARK);                   // корпус
        m.box(0, 1.6f, -1.38f, 2.75f, 5.1f, 0.14f, Paint.DARK);          // лицевая панель
        m.box(0, -3.9f, 0, 3.08f, 0.3f, 1.45f, Paint.VISOR);             // верхний кант
        m.box(0, 4.3f, 0, 3.06f, 0.07f, 1.42f, Paint.VISOR);             // шов аккумулятора
        // антенна: основание, гибкий штырь в два колена, наконечник
        rod(m, -1.8f, -4, 0, -1.8f, -5.2f, 0, 0.78f, Paint.VISOR);
        rod(m, -1.8f, -5.2f, 0, -1.8f, -5.6f, 0, 0.66f, Paint.DARK);
        rod(m, -1.8f, -5.6f, 0, -1.8f, -8.4f, 0, 0.52f, Paint.DARK);
        rod(m, -1.8f, -8.4f, 0, -1.8f, -11.6f, 0, 0.36f, Paint.DARK);
        m.blob(-1.8f, -11.7f, 0, 0.46f, 0.46f, 0.46f, 2, Paint.DARK);
        // ручка громкости с насечкой, переключатель и тревожная кнопка
        rod(m, 1.7f, -4, 0, 1.7f, -5.5f, 0, 0.72f, Paint.DARK);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            m.box(1.7f + 0.74f * (float) Math.cos(a), -4.85f, 0.74f * (float) Math.sin(a), 0.11f, 0.55f, 0.11f, Paint.VISOR);
        }
        m.box(1.7f, -5.56f, -0.3f, 0.09f, 0.06f, 0.35f, Paint.ACCENT);
        rod(m, 0.1f, -4, 0, 0.1f, -4.75f, 0, 0.42f, Paint.CAMO);
        // экран в рамке: уровень сигнала и две строки
        m.box(0, -1.8f, -1.56f, 2.3f, 1.5f, 0.1f, Paint.VISOR);
        m.box(0, -1.8f, -1.68f, 1.95f, 1.18f, 0.05f, Paint.GLOW);
        for (int i = 0; i < 4; i++)
            m.box(-1.55f + i * 0.3f, -2.4f - i * 0.08f, -1.75f, 0.09f, 0.1f + i * 0.08f, 0.02f, Paint.DARK);
        m.box(0.2f, -1.65f, -1.75f, 1.25f, 0.13f, 0.02f, Paint.DARK);
        m.box(-0.4f, -1.1f, -1.75f, 0.75f, 0.09f, 0.02f, Paint.DARK);
        // клавиатура 3 на 4
        for (int row = 0; row < 4; row++)
            for (int col = -1; col <= 1; col++) {
                float x = col * 1.6f, y = 0.45f + row * 0.85f;
                m.box(x, y, -1.64f, 0.6f, 0.29f, 0.14f, Paint.VISOR);
                m.box(x, y, -1.8f, 0.17f, 0.07f, 0.02f, Paint.ACCENT);
            }
        for (int i = 0; i < 4; i++) m.box(0, 4.75f + i * 0.5f, -1.56f, 2 - i * 0.2f, 0.1f, 0.06f, Paint.VISOR); // динамик
        // тангента и две боковые кнопки
        m.box(-3.14f, -0.9f, 0, 0.22f, 1.7f, 0.75f, Paint.CAMO);
        for (int i = 0; i < 2; i++) m.box(-3.1f, 1.7f + i * 1.1f, 0, 0.18f, 0.38f, 0.55f, Paint.VISOR);
        m.box(3.08f, -0.2f, 0, 0.14f, 2, 0.75f, Paint.VISOR);            // заглушка гарнитуры
        // клипса на ремень, отстоит от спинки
        m.box(0, -1.7f, 1.65f, 1, 0.4f, 0.35f, Paint.VISOR);
        m.box(0, 1.2f, 2.05f, 1.1f, 3.2f, 0.16f, Paint.VISOR);
        m.box(0, 4.3f, 1.95f, 1.1f, 0.2f, 0.3f, Paint.VISOR);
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
            rod(m, (float) Math.cos(a) * 7.9f, 0, (float) Math.sin(a) * 7.9f, 0, -20.5f, 0, 0.4f, Paint.VISOR);
        }
        rod(m, 0, -20.5f, 0, 0, -13.2f, 0, 0.14f, Paint.VISOR);             // цепочка
        // пузатый котелок: кольца {y, радиус}
        float[][] p = {{-5, 0.05f}, {-5.3f, 2.4f}, {-6.3f, 3.4f}, {-8, 3.75f}, {-9.6f, 3.5f}, {-10.2f, 3.15f}};
        for (int s = 0; s + 1 < p.length; s++)
            for (int i = 0; i < 18; i++) {
                double a = Math.PI * 2 * i / 18, b = Math.PI * 2 * (i + 1) / 18;
                m.quad(turn(p[s], a), turn(p[s], b), turn(p[s + 1], b), turn(p[s + 1], a), Paint.DARK);
            }
        m.sweep(ring(0, -10.2f, 0, 3.23f), 0.28f, true, false, 8, Paint.VISOR);
        m.blob(0, -9.4f, 0, 3.15f, 0.2f, 3.15f, 2, Paint.ACCENT);          // похлёбка
        float[][] bail = new float[11][];
        for (int i = 0; i < 11; i++) {
            double a = Math.PI * i / 10;
            bail[i] = new float[]{(float) Math.cos(a) * 3.3f, -10.2f - (float) Math.sin(a) * 3.2f, 0};
        }
        m.sweep(bail, 0.18f, false, true, 6, Paint.VISOR);
    }

    private static float[] turn(float[] p, double a) {
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        return new float[]{c * p[1], p[0], s * p[1], c, p[0] > -7 ? 0.6f : 0, s};
    }

    /** Двускатная палатка: вход в -Z, изголовье в +Z, ширина 28, высота 21, длина 38. */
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
        m.box(0, -1.3f, -1, 5.5f, 0.9f, 15, Paint.CAMO);                  // спальник по центру
        m.blob(0, -2.5f, 11, 4, 1.1f, 2.6f, 4, Paint.ACCENT);             // подушка в изголовье
    }
}
