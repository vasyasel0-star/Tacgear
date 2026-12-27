package com.tacgear.core;

/** Два удара дубинкой: сверху по диагонали и наотмашь. Позы для правши, для левши X зеркалится. */
public final class BatonAnim {
    private BatonAnim() {}

    public static final int CHOP = 0, BACKHAND = 1;
    /** Доля удара, на которой дубинка достигает цели. */
    public static final float IMPACT = 0.42f;
    /** На столько тиков дубинка «вязнет» в цели при попадании. */
    public static final float HIT_STOP = 1.5f;
    /** С этого тика можно начать следующий удар серии. */
    public static final int CHAIN_TICKS = 9;

    private static final float[] TIME = {0, 0.18f, 0.25f, 0.33f, IMPACT, 0.57f, 0.77f, 1};

    // ---------- от первого лица: {кисть x y z, направление к концу x y z, поворот вокруг оси} ----------

    public static final float[] REST = {0.40f, -0.40f, -0.70f, -0.14f, 0.82f, -0.55f, 35};

    private static final float[][][] HAND = {
            {REST,
                    {0.52f, -0.14f, -0.64f, 0.34f, 0.84f, 0.42f, 10},    // замах за правое плечо
                    {0.54f, -0.11f, -0.63f, 0.40f, 0.76f, 0.51f, 5},     // пружина
                    {0.38f, -0.13f, -0.82f, 0.08f, 0.86f, -0.50f, 30},   // разгон над головой
                    {0.10f, -0.28f, -0.92f, -0.42f, 0.10f, -0.90f, 55},  // удар перед прицелом
                    {-0.08f, -0.47f, -0.76f, -0.72f, -0.46f, -0.52f, 70},// проводка вниз-влево
                    {0.18f, -0.50f, -0.70f, -0.50f, 0.32f, -0.80f, 50},
                    REST},
            {REST,
                    {0.00f, -0.31f, -0.72f, -0.90f, 0.32f, 0.28f, -30},  // замах к левому боку
                    {-0.03f, -0.30f, -0.71f, -0.87f, 0.30f, 0.39f, -40},
                    {0.09f, -0.28f, -0.83f, -0.78f, 0.24f, -0.58f, -10},
                    {0.26f, -0.26f, -0.90f, 0.02f, 0.20f, -0.98f, 30},   // проход перед прицелом
                    {0.52f, -0.27f, -0.77f, 0.90f, 0.22f, -0.37f, 65},   // проводка вправо
                    {0.52f, -0.36f, -0.72f, 0.56f, 0.62f, -0.55f, 50},
                    REST}};

    // ---------- от третьего лица: {плечо xRot, yRot, zRot (радианы), наклон кисти (градусы)} ----------

    public static final float[] BODY_REST = {-0.30f, 0, 0.07f, 0};

    private static final float[][][] BODY = {
            {BODY_REST, {-2.70f, 0.10f, 0.25f, 25}, {-2.82f, 0.12f, 0.28f, 32}, {-2.10f, -0.15f, 0.15f, -5},
                    {-1.10f, -0.45f, 0, -55}, {-0.45f, -0.60f, 0, -45}, {-0.45f, -0.30f, 0.05f, -20}, BODY_REST},
            {BODY_REST, {-1.35f, -1.10f, 0, -45}, {-1.38f, -1.20f, 0, -45}, {-1.45f, -0.70f, 0, -60},
                    {-1.50f, -0.10f, 0, -70}, {-1.35f, 0.75f, 0.10f, -55}, {-0.90f, 0.45f, 0.08f, -30}, BODY_REST}};

    /** Длительность удара в тиках. */
    public static int ticks(int variant) {
        return variant == CHOP ? 13 : 12;
    }

    /** Поза кисти в момент t (0..1); from — поза, из которой начался удар, чтобы серия шла без рывков. */
    public static float[] hand(int variant, float t, float[] from) {
        return sample(HAND[variant], t, from);
    }

    public static float[] body(int variant, float t, float[] from) {
        return sample(BODY[variant], t, from);
    }

    private static float[] sample(float[][] keys, float t, float[] from) {
        float[][] k = keys.clone();
        if (from != null) k[0] = from;
        if (t <= 0) return k[0].clone();
        if (t >= 1) return k[k.length - 1].clone();
        return GearAnim.spline(k, TIME, t);
    }

    /**
     * Камера через ticks тиков после начала удара: {наклон, поворот, крен (градусы), поле зрения}.
     * Положительный наклон смотрит вниз, положительный поворот вправо.
     */
    public static float[] camera(int variant, float ticks, boolean hit) {
        float at = IMPACT * ticks(variant), windup = at * 0.7f;
        float[] r = new float[4];
        // замах: голова отклоняется вслед за рукой и плавно возвращается к моменту удара
        if (ticks < at) {
            float w = ticks < windup ? GearAnim.smooth(ticks / windup) : 1 - GearAnim.smooth((ticks - windup) / (at - windup));
            if (variant == CHOP) {
                r[0] = -1.8f * w;
                r[1] = 0.9f * w;
                r[2] = 1.6f * w;
                r[3] = 1.5f * w;
            } else {
                r[1] = -2.0f * w;
                r[2] = -2.2f * w;
                r[3] = w;
            }
        }
        // отдача: начинается чуть раньше контакта и затухает
        float after = ticks - at + 1;
        if (after <= 0) return r;
        float kick = GearAnim.smooth(after / 1.5f) * (float) Math.exp(-Math.max(0, after - 1.5f) * 0.5f)
                * GearAnim.smooth((9 - after) / 3) * (hit ? 1.6f : 1);
        float since = ticks - at;
        float shake = hit && since > 0 ? (float) (Math.sin(since * 3.8f) * Math.exp(-since * 0.6f))
                * GearAnim.smooth((7 - since) / 3) : 0;
        if (variant == CHOP) {
            r[0] += 2.6f * kick + 1.2f * shake;
            r[1] += -1.3f * kick;
            r[2] += -2.0f * kick + 1.0f * shake;
            r[3] += -3.5f * kick;
        } else {
            r[0] += 0.5f * kick + 0.6f * shake;
            r[1] += 2.8f * kick;
            r[2] += 3.0f * kick + 1.3f * shake;
            r[3] += -2.5f * kick;
        }
        return r;
    }
}
