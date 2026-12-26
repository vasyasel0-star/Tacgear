package com.tacgear.core;

/** Анимации сапёрной лопаты. Позы заданы для правши, для левши X зеркалится. */
public final class ShovelAnim {
    private ShovelAnim() {}

    public static final int THRUST_TICKS = 13;
    /** Горизонтальный удар идёт на половине исходной скорости (8 тиков превращаются в 16). */
    public static final float BACKHAND_SPEED = 0.5f;
    public static final float BACKHAND_TICKS = 8 / BACKHAND_SPEED;
    public static final int DIG_TICKS = 20;

    // ---------- от первого лица: {кисть x y z, направление к лотку x y z, поворот лотка} ----------

    public static final float[] REST = {0.40f, -0.44f, -0.70f, -0.18f, 0.75f, -0.64f, 0};

    /** Удар 1, «штыковой»: отвести на себя и выбросить лоток вперёд. */
    private static final float[][] THRUST = {
            REST,
            {0.52f, -0.48f, -0.46f, -0.28f, 0.34f, -0.90f, 45},   // отвод к поясу
            {0.53f, -0.49f, -0.42f, -0.28f, 0.32f, -0.90f, 55},   // короткая пауза
            {0.19f, -0.29f, -0.94f, -0.20f, 0.28f, -0.94f, 70},   // выпад
            {0.19f, -0.29f, -0.92f, -0.19f, 0.26f, -0.95f, 72},   // укол в крайней точке
            {0.33f, -0.38f, -0.80f, -0.20f, 0.52f, -0.83f, 40},   // выдёргиваем
            REST};
    private static final float[] THRUST_TIME = {0, 0.18f, 0.26f, 0.36f, 0.58f, 0.78f, 1};

    /** Удар 2: обратный мах наотмашь слева направо. */
    private static final float[][] BACKHAND = {
            REST,
            {0.04f, -0.34f, -0.76f, -0.86f, 0.36f, -0.36f, -55},  // замах к левому боку
            {0.02f, -0.33f, -0.76f, -0.90f, 0.32f, -0.30f, -65},
            {0.24f, -0.27f, -0.86f, -0.10f, 0.40f, -0.91f, -70},  // лоток проходит перед прицелом
            {0.52f, -0.27f, -0.80f, 0.78f, 0.34f, -0.52f, -65},   // проводка вправо
            {0.54f, -0.33f, -0.74f, 0.66f, 0.48f, -0.58f, -40},
            REST};
    private static final float[] BACKHAND_TIME = {0, 0.18f, 0.28f, 0.40f, 0.54f, 0.76f, 1};

    /** Копание: прицелиться, вонзить, надавить на черенок, поднять грунт, отбросить. */
    private static final float[][] DIG = {
            {0.34f, -0.30f, -0.60f, -0.32f, 0.08f, -0.94f, 0},
            {0.38f, -0.24f, -0.52f, -0.34f, -0.04f, -0.94f, 0},   // отвод для толчка
            {0.22f, -0.32f, -0.72f, -0.30f, -0.34f, -0.89f, 0},   // лоток в грунте
            {0.24f, -0.40f, -0.66f, -0.32f, -0.10f, -0.94f, 0},   // рычаг вниз
            {0.30f, -0.22f, -0.66f, -0.40f, 0.36f, -0.84f, 10},   // подъём с грунтом
            {0.42f, -0.24f, -0.66f, 0.45f, 0.42f, -0.79f, 85},    // бросок в сторону
            {0.34f, -0.30f, -0.60f, -0.32f, 0.08f, -0.94f, 0}};
    private static final float[] DIG_TIME = {0, 0.16f, 0.36f, 0.52f, 0.68f, 0.82f, 1};

    public static float[] strike(int variant, float t) {
        return snap(variant == 0 ? THRUST : BACKHAND, variant == 0 ? THRUST_TIME : BACKHAND_TIME, clamp(t));
    }

    /** Длительность удара в тиках. */
    public static float strikeTicks(int variant) {
        return variant == 0 ? THRUST_TICKS : BACKHAND_TICKS;
    }

    public static float[] dig(float t) {
        return GearAnim.spline(DIG, DIG_TIME, clamp(t));
    }

    // ---------- от третьего лица: {плечо xRot, yRot, zRot (радианы), наклон кисти (градусы)} ----------

    public static final float[] BODY_REST = {-0.30f, 0, 0.07f, 0};

    private static final float[][] BODY_THRUST = {
            BODY_REST,
            {0.30f, -0.25f, 0.05f, 4}, {0.38f, -0.28f, 0.05f, 8},
            {-1.00f, -0.45f, 0, -67},
            {-1.08f, -0.47f, 0, -72}, {-0.70f, -0.30f, 0.03f, -42},
            BODY_REST};

    private static final float[][] BODY_BACKHAND = {
            BODY_REST,
            {-1.05f, -0.95f, 0, -62}, {-1.08f, -1.05f, 0, -64},
            {-1.15f, -0.15f, 0, -72},
            {-1.10f, 0.45f, 0.05f, -67}, {-0.90f, 0.35f, 0.05f, -48},
            BODY_REST};

    private static final float[][] BODY_DIG = {
            {-0.75f, -0.20f, 0, -105}, {-0.55f, -0.15f, 0.05f, -95}, {-0.85f, -0.30f, 0, -135},
            {-0.60f, -0.30f, 0, -110}, {-1.15f, -0.20f, 0, -90}, {-1.30f, 0.45f, 0.20f, -55},
            {-0.75f, -0.20f, 0, -105}};

    public static float[] bodyStrike(int variant, float t) {
        return snap(variant == 0 ? BODY_THRUST : BODY_BACKHAND,
                variant == 0 ? THRUST_TIME : BACKHAND_TIME, clamp(t));
    }

    public static float[] bodyDig(float t) {
        return GearAnim.spline(BODY_DIG, DIG_TIME, clamp(t));
    }

    /**
     * Ритм удара по отрезкам между ключами: быстрый отвод, почти остановка, разгон в удар,
     * резкое торможение в крайней точке, спокойный возврат.
     */
    private static float[] snap(float[][] k, float[] time, float t) {
        int i = 0;
        while (i < k.length - 2 && t > time[i + 1]) i++;
        float u = clamp((t - time[i]) / (time[i + 1] - time[i]));
        float v = 1 - u;
        float e = i == 2 ? u * u                  // разгон
                : i == 0 || i == 3 ? 1 - v * v    // торможение
                : u * u * (3 - 2 * u);
        float[] r = new float[k[i].length];
        for (int j = 0; j < r.length; j++) r[j] = k[i][j] + (k[i + 1][j] - k[i][j]) * e;
        return r;
    }

    /** Тик, на котором лоток достигает цели. */
    public static float impactTick(int variant) {
        return variant == 0 ? 0.36f * THRUST_TICKS : 0.40f * BACKHAND_TICKS;
    }

    /** На столько тиков лопата «застревает» в цели при попадании. */
    public static final float HIT_STOP = 1.5f;

    /**
     * Толчок камеры через ticks тиков после начала удара: {наклон, поворот, крен (градусы), поле зрения}.
     * Положительный наклон смотрит вниз, положительный поворот вправо.
     */
    public static float[] camera(int variant, float ticks, boolean hit) {
        float at = impactTick(variant), after = ticks - at;
        float[] r = new float[4];
        if (after < 0) { // замах: камера чуть уходит в обратную сторону
            float w = (float) Math.sin(Math.PI * clamp(ticks / at));
            if (variant == 0) {
                r[0] = -0.8f * w;
                r[3] = 2 * w;
            } else {
                r[1] = -1.6f * w;
                r[2] = -1.5f * w;
            }
            return r;
        }
        if (variant == 1) after *= BACKHAND_SPEED; // отдача затухает в том же темпе, что и мах
        float fade = (float) Math.exp(-after * 0.65f) * clamp((10 - after) / 3);
        float kick = fade * clamp(0.5f + after) * (hit ? 1.8f : 1);
        float shake = hit ? (float) Math.sin(after * 4.2f) * fade : 0;
        if (variant == 0) {
            r[0] = 2.2f * kick + 0.9f * shake;
            r[2] = 1.2f * shake;
            r[3] = -5.5f * kick;
        } else {
            r[0] = 0.6f * kick + 0.5f * shake;
            r[1] = 3.2f * kick;
            r[2] = 3.5f * kick + 1.4f * shake;
            r[3] = -2.5f * kick;
        }
        return r;
    }

    /** Насколько вторая рука держит черенок во время удара (0..1). */
    public static float support(int variant, float t) {
        return GearAnim.smooth(t / 0.16f) * (1 - GearAnim.smooth((t - 0.78f) / 0.22f));
    }

    /**
     * Вторая рука от третьего лица тянется к черенку: offset пикселей от кулака первой в сторону лотка.
     * На входе поза руки с лопатой, на выходе {xRot, yRot, сдвиг плеча x, сдвиг плеча z} для правши.
     */
    public static float[] supportArm(float[] pose, float offset) {
        double tilt = Math.toRadians(pose[3] + 15);
        double[] hand = turn(pose, -1, 8, 0), along = turn(pose, 0, -Math.sin(tilt), -Math.cos(tilt));
        // от левого плеча (5, 2, 0) до точки на черенке, правое плечо в (-5, 2, 0)
        double x = hand[0] - 10 + along[0] * offset, y = hand[1] + along[1] * offset, z = hand[2] + along[2] * offset;
        double length = Math.sqrt(x * x + y * y + z * z);
        // если руки не хватает, плечо немного подаётся за ней (корпус разворачивается)
        double reach = Math.max(0, Math.min(1.5, length - 9)) / length;
        double sx = x * reach, sz = z * reach;
        x -= sx;
        z -= sz;
        length = Math.sqrt(x * x + y * y + z * z);
        return new float[]{(float) -Math.acos(y / length), (float) Math.atan2(-x, -z), (float) sx, (float) sz};
    }

    /** Поворот точки вместе с рукой: сначала по X, потом по Y и Z, как у частей модели. */
    private static double[] turn(float[] pose, double x, double y, double z) {
        double y1 = y * Math.cos(pose[0]) - z * Math.sin(pose[0]), z1 = y * Math.sin(pose[0]) + z * Math.cos(pose[0]);
        double x2 = x * Math.cos(pose[1]) + z1 * Math.sin(pose[1]), z2 = z1 * Math.cos(pose[1]) - x * Math.sin(pose[1]);
        double x3 = x2 * Math.cos(pose[2]) - y1 * Math.sin(pose[2]), y3 = x2 * Math.sin(pose[2]) + y1 * Math.cos(pose[2]);
        return new double[]{x3, y3, z2};
    }

    private static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }
}
