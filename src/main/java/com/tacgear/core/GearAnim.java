package com.tacgear.core;

/** Анимации от первого лица. Все позы заданы для правши, для левши X зеркалится. */
public final class GearAnim {
    private GearAnim() {}

    /** Нож: {кисть xyz, направление руки xyz, клинок xyz, насколько опущена левая рука 0..1}. */
    private static final float[] REST = {0.36f, -0.31f, -0.76f, -0.42f, 0.36f, -0.83f, -0.72f, 0.56f, -0.42f, 0};

    /** Длительность каждого удара в тиках. */
    private static final int[] TICKS = {11, 11, 13};
    /** Моменты ключевых кадров, доли удара. Первый и последний кадр добавляются сами. */
    private static final float[][] TIMES = {
            {0.14f, 0.34f, 0.68f, 0.82f},
            {0.14f, 0.28f, 0.48f, 0.64f, 0.80f},
            {0.16f, 0.30f, 0.42f, 0.54f, 0.72f, 0.86f}};

    private static final float[][][] KEYS = {
            { // 1. прямой выпад: кисть уходит вниз, выстреливает в центр и задерживается
                    {0.30f, -0.56f, -0.66f, -0.30f, 0.62f, -0.72f, -0.20f, 0.90f, -0.38f, 1},
                    {0.08f, -0.19f, -1.02f, -0.24f, 0.36f, -0.90f, -0.16f, 0.42f, -0.89f, 1},
                    {0.06f, -0.18f, -1.04f, -0.22f, 0.35f, -0.91f, -0.14f, 0.40f, -0.90f, 1},
                    {0.25f, -0.33f, -0.88f, -0.45f, 0.35f, -0.82f, -0.35f, 0.60f, -0.72f, 0.8f}},
            { // 2. режущий сбоку: предплечье горизонтально, клинок вверх, дуга справа к центру
                    {0.40f, -0.58f, -0.70f, -0.70f, 0.45f, -0.55f, -0.10f, 0.95f, -0.30f, 1},
                    {0.42f, -0.27f, -0.82f, -0.97f, 0.12f, -0.21f, -0.02f, 0.97f, -0.24f, 1},
                    {0.03f, -0.17f, -0.88f, -0.82f, 0.30f, -0.49f, -0.18f, 0.93f, -0.32f, 1},
                    {0.22f, -0.27f, -0.84f, -0.90f, 0.20f, -0.39f, 0.05f, 0.55f, -0.83f, 1},
                    {0.40f, -0.36f, -0.76f, -0.85f, 0.30f, -0.43f, -0.15f, 0.93f, -0.33f, 0.7f}},
            { // 3. колющий сверху: замах вправо, рука вверх, удар вперёд с задержкой, уход вправо-вверх
                    {0.42f, -0.30f, -0.72f, -0.55f, 0.30f, -0.78f, -0.95f, 0.15f, -0.28f, 1},
                    {0.54f, -0.06f, -0.70f, -0.30f, 0.72f, -0.62f, -0.45f, -0.75f, -0.48f, 1},
                    {0.42f, 0.24f, -0.82f, -0.10f, 0.90f, -0.42f, -0.35f, -0.20f, -0.91f, 1},
                    {0.10f, -0.05f, -0.98f, -0.04f, 0.80f, -0.60f, -0.05f, -0.45f, -0.89f, 1},
                    {0.11f, -0.07f, -0.99f, -0.04f, 0.78f, -0.62f, -0.05f, -0.50f, -0.86f, 1},
                    {0.64f, 0.02f, -0.74f, -0.20f, 0.82f, -0.54f, -0.60f, 0.10f, -0.79f, 1}}};

    public static int knifeTicks(int combo) {
        return TICKS[Math.floorMod(combo, TICKS.length)];
    }

    public static float[] knifeRest() {
        return REST.clone();
    }

    /** from = поза в начале удара, чтобы быстрые клики не давали рывка. */
    public static float[] knife(int combo, float t, float[] from) {
        if (t <= 0) return from.clone();
        if (t >= 1) return REST.clone();
        int c = Math.floorMod(combo, KEYS.length);
        int n = KEYS[c].length + 2;
        float[][] k = new float[n][];
        float[] time = new float[n];
        k[0] = from;
        k[n - 1] = REST;
        time[n - 1] = 1;
        for (int i = 0; i < KEYS[c].length; i++) {
            k[i + 1] = KEYS[c][i];
            time[i + 1] = TIMES[c][i];
        }
        return spline(k, time, t);
    }

    /** Прибор: {кисть xyz, направление руки xyz, «спина» запястья xyz}. Экран смотрит против последнего вектора. */
    private static final float[][] WRIST = {
            {-0.50f, -0.82f, -0.52f, 0.05f, 0.50f, -0.86f, 0.80f, 0.35f, 0.50f},    // рука опущена, прибор отвёрнут
            {-0.34f, -0.50f, -0.76f, 0.30f, 0.55f, -0.78f, 0.95f, -0.05f, 0.30f},   // локоть сгибается
            {-0.02f, -0.27f, -0.82f, 0.74f, 0.48f, -0.46f, 0.55f, -0.45f, -0.55f},  // предплечье идёт поперёк, кисть поворачивается
            {0.29f, -0.17f, -0.75f, 0.94f, 0.27f, -0.21f, -0.12f, -0.22f, -1.00f},  // доворот с перелётом
            {0.25f, -0.19f, -0.76f, 0.92f, 0.30f, -0.25f, 0.00f, -0.25f, -1.00f}};
    private static final float[] WRIST_TIME = {0, 0.28f, 0.56f, 0.82f, 1};

    public static float[] wrist(float t) {
        if (t <= 0) return WRIST[0].clone();
        if (t >= 1) return WRIST[WRIST.length - 1].clone();
        return spline(WRIST, WRIST_TIME, t);
    }

    /** Зажигалка: {середина хвата xyz, направление руки xyz, угол крышки, высота пламени, искры}. */
    public static float[] lighter(float age, float use) {
        float up = smooth(age / 6);
        float[] r = {lerp(0.50f, 0.29f, up), lerp(-0.74f, -0.26f, up), -0.70f, -0.50f, 0.66f, -0.56f, 0, 0, 0};
        // крышка откидывается с лёгким отскоком на 5..9 тике
        float open = clamp((age - 5) / 3);
        float bounce = age > 8 && age < 11 ? (float) Math.sin((age - 8) / 3 * Math.PI) * 9 : 0;
        r[6] = 102 * open * open - bounce;
        if (age > 5 && age < 8) r[0] += (float) Math.sin((age - 5) / 3 * Math.PI) * 0.025f; // щелчок крышкой
        // большой палец крутит колёсико на 10..12 тике
        float strike = age > 9.5f && age < 12.5f ? (float) Math.sin((age - 9.5f) / 3 * Math.PI) : 0;
        r[1] -= strike * 0.012f;
        r[8] = strike;
        r[7] = smooth((age - 11) / 4);
        if (use > 0 && use < 1) { // поднести огонь к цели и вернуть
            float push = (float) Math.sin(Math.PI * Math.min(1, use * 1.15f));
            r[0] -= push * 0.27f;
            r[1] += push * 0.14f;
            r[2] -= push * 0.22f;
            r[3] += push * 0.12f;
            r[4] -= push * 0.22f;
        }
        return r;
    }

    /** Catmull-Rom по неравномерным ключевым кадрам: движение без остановок на стыках. */
    private static float[] spline(float[][] k, float[] time, float t) {
        int i = 0;
        while (i < k.length - 2 && t > time[i + 1]) i++;
        float span = time[i + 1] - time[i];
        float u = (t - time[i]) / span, u2 = u * u, u3 = u2 * u;
        int a = Math.max(0, i - 1), d = Math.min(k.length - 1, i + 2);
        float[] r = new float[k[i].length];
        for (int j = 0; j < r.length; j++) {
            float p = k[i][j], q = k[i + 1][j];
            float m0 = i == 0 ? 0 : (q - k[a][j]) / (time[i + 1] - time[a]) * span * 0.6f;
            float m1 = i + 2 >= k.length ? 0 : (k[d][j] - p) / (time[d] - time[i]) * span * 0.6f;
            r[j] = (2 * u3 - 3 * u2 + 1) * p + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * q + (u3 - u2) * m1;
        }
        return r;
    }

    private static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Плавный переход 0..1. */
    public static float smooth(float t) {
        t = clamp(t);
        return t * t * (3 - 2 * t);
    }
}
