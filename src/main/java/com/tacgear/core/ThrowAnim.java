package com.tacgear.core;

/** Анимации томагавка и ножа для правши, для левши X зеркалится. */
public final class ThrowAnim {
    private ThrowAnim() {}

    /** Длительность удара и броска в тиках; RELEASE — тик, на котором оружие уходит из руки. */
    public static final float AXE_TICKS = 11, KNIFE_TICKS = 7;
    public static final int THROW_TICKS = 10, RELEASE = 4;

    // ---------- первое лицо: {кисть xyz, направление к лезвию xyz, куда смотрит кромка xyz} ----------

    private static final float[] AXE_REST = {0.42f, -0.42f, -0.68f, -0.15f, 0.85f, -0.50f, -0.2f, -0.5f, -0.85f};
    private static final float[] KNIFE_REST = {0.38f, -0.38f, -0.66f, -0.25f, 0.60f, -0.76f, -0.4f, -0.7f, -0.6f};

    /** Топор: горизонтальный рубящий справа налево. */
    private static final float[][] AXE_SLASH = {AXE_REST,
            {0.42f, -0.30f, -0.80f, 0.55f, 0.60f, -0.58f, -0.45f, 0, -0.9f},
            {0.22f, -0.27f, -0.84f, -0.05f, 0.35f, -0.93f, -1, 0, 0},
            {-0.08f, -0.32f, -0.76f, -0.88f, 0.20f, -0.42f, -0.4f, -0.1f, 0.9f},
            AXE_REST};
    /** Топор: удар сверху вниз. */
    private static final float[][] AXE_CHOP = {AXE_REST,
            {0.36f, -0.24f, -0.86f, 0.05f, 0.88f, 0.46f, 0, 0.6f, -0.8f},
            {0.24f, -0.28f, -0.86f, -0.06f, 0.15f, -0.98f, 0, -1, 0},
            {0.24f, -0.46f, -0.74f, -0.06f, -0.50f, -0.86f, 0, -0.86f, 0.5f},
            AXE_REST};
    /** Нож: укол. */
    private static final float[][] KNIFE_STAB = {KNIFE_REST,
            {0.46f, -0.36f, -0.50f, -0.15f, 0.15f, -0.98f, 0, -1, 0},
            {0.18f, -0.24f, -0.94f, -0.15f, 0.12f, -0.98f, 0, -1, 0},
            {0.28f, -0.32f, -0.80f, -0.20f, 0.35f, -0.90f, -0.2f, -0.9f, -0.3f},
            KNIFE_REST};
    /** Нож: косой порез. */
    private static final float[][] KNIFE_SLASH = {KNIFE_REST,
            {0.52f, -0.20f, -0.66f, 0.45f, 0.75f, -0.50f, -0.7f, -0.5f, -0.5f},
            {0.18f, -0.28f, -0.82f, -0.40f, 0.30f, -0.87f, -0.7f, -0.7f, 0},
            {-0.05f, -0.42f, -0.72f, -0.90f, -0.08f, -0.43f, -0.3f, -0.9f, 0.3f},
            KNIFE_REST};
    private static final float[] STRIKE_TIME = {0, 0.28f, 0.48f, 0.70f, 1};

    private static final float[] AXE_AIM = {0.36f, -0.27f, -0.86f, 0.06f, 0.90f, 0.42f, -0.35f, 0.35f, -0.87f};
    private static final float[] KNIFE_AIM = {0.36f, -0.22f, -0.78f, -0.05f, 0.86f, 0.50f, -0.35f, 0.45f, -0.82f};

    public static float[] rest(boolean axe) {
        return (axe ? AXE_REST : KNIFE_REST).clone();
    }

    public static float[] strike(boolean axe, int variant, float t) {
        float[][] k = axe ? (variant == 0 ? AXE_SLASH : AXE_CHOP) : (variant == 0 ? KNIFE_STAB : KNIFE_SLASH);
        return GearAnim.spline(k, STRIKE_TIME, Math.max(0, Math.min(1, t)));
    }

    /** Замах для броска, aim 0..1. */
    public static float[] aim(boolean axe, float aim) {
        return mix(axe ? AXE_REST : KNIFE_REST, axe ? AXE_AIM : KNIFE_AIM, GearAnim.smooth(aim));
    }

    /** Сам бросок: из замаха резко вперёд и вниз. ticks 0..THROW_TICKS. */
    public static float[] toss(boolean axe, float ticks) {
        float[] ready = axe ? AXE_AIM : KNIFE_AIM, rest = axe ? AXE_REST : KNIFE_REST;
        float[] out = {0.24f, -0.20f, -0.92f, -0.05f, 0.25f, -0.97f, 0, -1, -0.2f};
        float[] low = {0.20f, -0.58f, -0.74f, -0.10f, -0.45f, -0.89f, 0, -0.9f, 0.45f};
        if (ticks < RELEASE) {
            float u = ticks / RELEASE;
            return mix(ready, out, u * u);
        }
        float u = (ticks - RELEASE) / (THROW_TICKS - RELEASE);
        return u < 0.4f ? mix(out, low, GearAnim.smooth(u / 0.4f)) : mix(low, rest, GearAnim.smooth((u - 0.4f) / 0.6f));
    }

    // ---------- третье лицо: {плечо xRot, yRot, zRot} ----------

    public static float[] bodyStrike(boolean axe, int variant, float t) {
        float[] rest = {-0.35f, 0, 0};
        float[][] k = axe
                ? (variant == 0
                ? new float[][]{rest, {-1.2f, 0.9f, 0}, {-1.45f, 0, 0}, {-1.1f, -0.8f, 0}, rest}
                : new float[][]{rest, {-2.9f, 0.1f, 0}, {-1.3f, -0.1f, 0}, {-0.45f, -0.1f, 0}, rest})
                : (variant == 0
                ? new float[][]{rest, {0.35f, 0, 0}, {-1.55f, -0.15f, 0}, {-1.1f, -0.1f, 0}, rest}
                : new float[][]{rest, {-2.0f, 0.7f, 0}, {-1.3f, -0.2f, 0}, {-0.7f, -0.7f, 0}, rest});
        return GearAnim.spline(k, STRIKE_TIME, Math.max(0, Math.min(1, t)));
    }

    /** Угол руки при замахе и броске. */
    public static float bodyThrow(float aim, float ticks) {
        float back = -3.5f;
        if (ticks < 0) return -0.35f + (back + 0.35f) * GearAnim.smooth(aim);
        if (ticks < RELEASE + 2) return back + (-1.0f - back) * GearAnim.smooth(ticks / (RELEASE + 2));
        return -1.0f + 0.65f * GearAnim.smooth((ticks - RELEASE - 2) / (THROW_TICKS - RELEASE - 2));
    }

    private static float[] mix(float[] a, float[] b, float t) {
        float[] r = new float[a.length];
        for (int i = 0; i < r.length; i++) r[i] = a[i] + (b[i] - a[i]) * t;
        return r;
    }
}
