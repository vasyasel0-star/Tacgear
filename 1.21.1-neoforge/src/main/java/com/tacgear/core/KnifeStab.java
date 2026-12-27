package com.tacgear.core;

/** Укол с локтем: нож и суставы руки задаются отдельно (правша, координаты камеры). */
public final class KnifeStab {
    private KnifeStab() {}

    /** Рука в стойке {плечо, локоть, кисть}: прямая и совпадает с обычной. */
    public static final float[] REST_ARM = {0.648f, -0.480f, -0.061f, 0.634f, -0.480f, -0.458f, 0.620f, -0.480f, -0.855f};

    private static final float[] TIME = {0, 0.27f, 0.44f, 0.58f, 0.80f, 1};

    /** {кулак xyz, поворот клинка, наклон клинка, плечо xyz, локоть xyz} */
    private static final float[][] KEYS = {
            {0.620f, -0.480f, -0.870f, 0, 0, 0.648f, -0.480f, -0.061f, 0.634f, -0.480f, -0.458f},
            {0.38f, -0.31f, -0.86f, -56, 10, 0.80f, -0.85f, -0.36f, 0.70f, -0.43f, -0.80f},   // локоть согнут, клинок вперёд
            {0.17f, -0.24f, -1.30f, -60, 10, 0.66f, -0.60f, -0.34f, 0.46f, -0.47f, -0.82f},  // рука выпрямилась
            {0.18f, -0.25f, -1.27f, -59, 10, 0.66f, -0.60f, -0.33f, 0.46f, -0.47f, -0.81f},
            {0.44f, -0.36f, -0.94f, -28, 4, 0.78f, -0.78f, -0.32f, 0.72f, -0.47f, -0.80f},  // возврат через согнутый локоть
            {0.620f, -0.480f, -0.870f, 0, 0, 0.648f, -0.480f, -0.061f, 0.634f, -0.480f, -0.458f}};

    /** 18 чисел: поза ножа {кисть, направление, кромка} и суставы {плечо, локоть, кисть}. */
    public static float[] pose(float t) {
        t = Math.max(0, Math.min(1, t));
        int i = 0;
        while (i < TIME.length - 2 && t > TIME[i + 1]) i++;
        float u = (t - TIME[i]) / (TIME[i + 1] - TIME[i]);
        u = i == 1 ? u * u * (1.6f - 0.6f * u) : GearAnim.smooth(u); // сам укол разгоняется до удара
        float[] k = new float[11];
        for (int j = 0; j < k.length; j++) k[j] = KEYS[i][j] + (KEYS[i + 1][j] - KEYS[i][j]) * u;
        float[] rest = ThrowAnim.rest(false);
        float[] turn = {0, 0, 0, k[3], k[4], 0};
        float[] d = ThrowAnim.turned(new float[]{rest[3], rest[4], rest[5]}, turn);
        float[] e = ThrowAnim.turned(new float[]{rest[6], rest[7], rest[8]}, turn);
        return new float[]{k[0] - 0.092f * d[0], k[1] - 0.092f * d[1], k[2] - 0.092f * d[2], d[0], d[1], d[2],
                e[0], e[1], e[2], k[5], k[6], k[7], k[8], k[9], k[10], k[0], k[1], k[2] + 0.015f};
    }
}
