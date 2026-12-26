package com.tacgear.core;

/** Анимации топора и ножа от первого лица для правши, для левши X зеркалится. */
public final class ThrowAnim {
    private ThrowAnim() {}

    /** Длительности в тиках. RELEASE — тик, на котором оружие уходит из руки. */
    public static final float AXE_TICKS = 15, KNIFE_TICKS = 12, CHOP_TICKS = 12, DRAW_TICKS = 11;
    public static final int THROW_TICKS = 12, RELEASE = 4;
    /** Доля анимации, на которой клинок встречает цель. */
    public static final float IMPACT = 0.44f;
    /** Номер анимации рубки дерева (0..2 — боевые удары). */
    public static final int WOOD = 3;

    // ---------- поза: {кисть xyz, направление к лезвию xyz, куда смотрит кромка xyz} ----------

    private static final float[] AXE_REST = {0.44f, -0.44f, -0.76f, -0.05f, 0.90f, -0.43f, -0.24f, -0.43f, -0.87f};
    private static final float[] KNIFE_REST = {0.705f, -0.51f, -0.815f, -0.92f, 0.391f, 0.016f, 0.13f, 0.345f, -0.93f};

    /** Ключи ударов: покой, замах, взведён, попадание, проводка, возврат, покой. */
    private static final float[] TIME = {0, 0.20f, 0.32f, IMPACT, 0.58f, 0.78f, 1};

    private static final float[][][] AXE = {
            // 0: рубящий справа налево
            {AXE_REST,
                    {0.56f, -0.30f, -0.72f, 0.45f, 0.86f, -0.24f, -0.75f, 0.30f, -0.58f},
                    {0.60f, -0.24f, -0.68f, 0.80f, 0.55f, -0.22f, -0.45f, 0.35f, -0.82f},
                    {0.14f, -0.30f, -0.88f, -0.30f, 0.38f, -0.87f, -0.94f, -0.12f, 0.27f},
                    {-0.26f, -0.42f, -0.72f, -0.92f, 0.16f, -0.36f, -0.34f, -0.20f, 0.92f},
                    {0.02f, -0.50f, -0.74f, -0.70f, 0.55f, -0.45f, -0.60f, -0.20f, 0.77f},
                    AXE_REST},
            // 1: обратный диагональный снизу-слева вверх-вправо и сверху вниз
            {AXE_REST,
                    {0.10f, -0.34f, -0.74f, -0.72f, 0.66f, -0.22f, -0.20f, 0.10f, -0.97f},
                    {0.02f, -0.22f, -0.70f, -0.84f, 0.52f, 0.12f, 0.30f, 0.30f, -0.90f},
                    {0.26f, -0.30f, -0.90f, 0.10f, 0.46f, -0.88f, 0.90f, -0.40f, -0.12f},
                    {0.56f, -0.46f, -0.72f, 0.86f, 0.10f, -0.50f, 0.20f, -0.95f, 0.20f},
                    {0.56f, -0.48f, -0.74f, 0.50f, 0.70f, -0.50f, -0.60f, -0.30f, -0.74f},
                    AXE_REST},
            // 2: сокрушительный сверху вниз
            {AXE_REST,
                    {0.40f, -0.14f, -0.72f, 0.02f, 0.99f, 0.12f, -0.30f, 0.12f, -0.95f},
                    {0.36f, -0.12f, -0.72f, 0.04f, 0.86f, 0.50f, -0.20f, 0.50f, -0.84f},
                    {0.20f, -0.28f, -0.92f, -0.14f, 0.20f, -0.97f, -0.25f, -0.95f, -0.16f},
                    {0.20f, -0.54f, -0.80f, -0.18f, -0.36f, -0.91f, -0.20f, -0.90f, 0.39f},
                    {0.32f, -0.52f, -0.78f, -0.25f, 0.35f, -0.90f, -0.60f, -0.70f, -0.10f},
                    AXE_REST}};

    /*
     * Нож и рука двигаются как одно целое, поэтому нож не может выскользнуть из кулака.
     * Ключ: {сдвиг вправо, вверх, назад, поворот влево, наклон вверх, крен} от стойки, вокруг кулака.
     */
    private static final float[] HOLD = {0, 0, 0, 0, 0, 0};

    /** Где кулак относительно точки хвата: выставлено в редакторе. */
    public static float[] fist() {
        return new float[]{-0.085f, 0.03f, -0.055f};
    }

    /** Переводит сдвиг и поворот всей руки в позу ножа {кисть, направление, кромка}. */
    private static float[] rigid(float[] m) {
        float[] f = fist();
        float[] arm = turned(new float[]{-f[0], -f[1], -f[2]}, m);
        float[] d = turned(new float[]{KNIFE_REST[3], KNIFE_REST[4], KNIFE_REST[5]}, m);
        float[] e = turned(new float[]{KNIFE_REST[6], KNIFE_REST[7], KNIFE_REST[8]}, m);
        return new float[]{KNIFE_REST[0] + f[0] + m[0] + arm[0], KNIFE_REST[1] + f[1] + m[1] + arm[1],
                KNIFE_REST[2] + f[2] + m[2] + arm[2], d[0], d[1], d[2], e[0], e[1], e[2]};
    }

    /** Крен, потом наклон, потом поворот (градусы из m). */
    static float[] turned(float[] p, float[] m) {
        double yaw = Math.toRadians(m[3]), pitch = Math.toRadians(m[4]), roll = Math.toRadians(m[5]);
        double x = p[0] * Math.cos(roll) - p[1] * Math.sin(roll), y = p[0] * Math.sin(roll) + p[1] * Math.cos(roll);
        double y2 = y * Math.cos(pitch) - p[2] * Math.sin(pitch), z = y * Math.sin(pitch) + p[2] * Math.cos(pitch);
        return new float[]{(float) (x * Math.cos(yaw) + z * Math.sin(yaw)), (float) y2,
                (float) (z * Math.cos(yaw) - x * Math.sin(yaw))};
    }

    /** Рубка дерева: долгий замах из-за плеча, врезание, топор застревает, рывок назад. */
    private static final float[][] CHOP = {AXE_REST,
            {0.54f, -0.14f, -0.68f, 0.40f, 0.91f, 0.05f, -0.60f, 0.30f, -0.74f},
            {0.54f, -0.08f, -0.64f, 0.52f, 0.72f, 0.46f, -0.45f, 0.62f, -0.64f},
            {0.20f, -0.34f, -0.90f, -0.42f, 0.14f, -0.90f, -0.66f, -0.75f, 0.19f},
            {0.20f, -0.35f, -0.90f, -0.44f, 0.11f, -0.89f, -0.66f, -0.75f, 0.23f},
            {0.36f, -0.36f, -0.78f, -0.20f, 0.52f, -0.83f, -0.75f, -0.60f, -0.20f},
            AXE_REST};
    private static final float[] CHOP_TIME = {0, 0.18f, 0.30f, IMPACT, 0.64f, 0.82f, 1};

    private static final float[] AXE_AIM = {0.46f, -0.16f, -0.74f, 0.10f, 0.86f, 0.50f, -0.20f, 0.52f, -0.83f};
    private static final float[] KNIFE_AIM = {-0.04f, 0.20f, 0.08f, 6, 16, -10};

    public static float length(boolean axe, int variant) {
        return variant == WOOD ? CHOP_TICKS : axe ? AXE_TICKS : KNIFE_TICKS;
    }

    public static float[] rest(boolean axe) {
        return (axe ? AXE_REST : KNIFE_REST).clone();
    }

    public static float[] strike(boolean axe, int variant, float t) {
        t = Math.max(0, Math.min(1, t));
        if (variant == WOOD) return GearAnim.spline(CHOP, CHOP_TIME, t);
        if (axe) return GearAnim.spline(AXE[variant], TIME, t);
        return variant == 0 ? KnifeStab.pose(t) : rigid(KnifeData.sample(KnifeData.MOVE[1], t));
    }

    /** Достаём из-за пояса: снизу с подкрутом кисти и перелётом. */
    public static float[] draw(boolean axe, float t) {
        float[] time = {0, 0.34f, 0.70f, 1};
        t = Math.max(0, Math.min(1, t));
        if (!axe) return rigid(GearAnim.spline(new float[][]{{0.10f, -0.65f, 0, -10, -25, -20},
                {0.03f, -0.22f, 0, -4, -8, -8}, {-0.02f, 0.04f, 0, 3, 4, 3}, HOLD}, time, t));
        float[] rest = AXE_REST;
        float[][] k = {
                {0.66f, -0.98f, -0.62f, 0.55f, -0.30f, -0.78f, 0.20f, -0.90f, 0.39f},
                {0.52f, -0.56f, -0.72f, 0.40f, 0.60f, -0.69f, 0.60f, -0.70f, -0.26f},
                {rest[0] - 0.02f, rest[1] + 0.07f, rest[2] - 0.02f, -0.40f, 0.90f, -0.17f, -0.90f, -0.40f, -0.10f},
                rest};
        return GearAnim.spline(k, time, t);
    }

    /** Замах для броска, aim 0..1. */
    public static float[] aim(boolean axe, float aim) {
        if (!axe) return rigid(mix(HOLD, KNIFE_AIM, GearAnim.smooth(aim)));
        return mix(AXE_REST, AXE_AIM, GearAnim.smooth(aim));
    }

    /** Сам бросок: из замаха хлёстко вперёд и вниз. ticks 0..THROW_TICKS. */
    public static float[] toss(boolean axe, float ticks) {
        if (!axe) {
            float[] out = {-0.28f, 0.14f, -0.28f, -22, 2, -6}, low = {-0.30f, -0.22f, -0.12f, -18, -20, -6};
            return rigid(flight(KNIFE_AIM, out, low, HOLD, ticks));
        }
        float[] ready = AXE_AIM, rest = AXE_REST;
        float[] out = {0.22f, -0.16f, -1.00f, -0.05f, 0.30f, -0.95f, -0.10f, -0.95f, -0.30f};
        float[] low = {0.02f, -0.60f, -0.74f, -0.25f, -0.50f, -0.83f, -0.10f, -0.80f, 0.59f};
        return flight(ready, out, low, rest, ticks);
    }

    private static float[] flight(float[] ready, float[] out, float[] low, float[] rest, float ticks) {
        if (ticks < RELEASE) {
            float u = ticks / RELEASE;
            return mix(ready, out, u * u);
        }
        float u = Math.min(1, (ticks - RELEASE) / (THROW_TICKS - RELEASE));
        return u < 0.4f ? mix(out, low, GearAnim.smooth(u / 0.4f)) : mix(low, rest, GearAnim.smooth((u - 0.4f) / 0.6f));
    }

    // ---------- камера: {наклон, поворот, крен, угол обзора} в градусах ----------

    private static final float[] STILL = {0, 0, 0, 0};
    private static final float[][][] AXE_CAM = {
            {STILL, {-0.8f, 2.0f, 1.6f, 1}, {-1.2f, 3.0f, 2.6f, 2}, {0.8f, -2.4f, -3.2f, -4}, {1.2f, -3.6f, -4.0f, -2}, {0.3f, -1.0f, -1.0f, 0}, STILL},
            {STILL, {0.6f, -2.0f, -1.6f, 1}, {0.4f, -3.0f, -2.6f, 2}, {0.6f, 2.0f, 3.0f, -4}, {1.8f, 3.4f, 4.0f, -2}, {0.4f, 1.0f, 1.0f, 0}, STILL},
            {STILL, {-2.4f, 0.4f, 0.8f, 2}, {-3.8f, 0.6f, 1.4f, 4}, {3.6f, -0.4f, -1.8f, -6}, {4.6f, -0.6f, -2.2f, -3}, {1.0f, 0, -0.4f, 0}, STILL}};
    private static final float[][] CHOP_CAM = {STILL, {-2.2f, 1.6f, 1.6f, 2}, {-3.4f, 2.4f, 2.6f, 3},
            {3.0f, -1.2f, -2.4f, -4}, {2.6f, -1.0f, -2.0f, -2}, {0.2f, 0.2f, 0.4f, 0}, STILL};

    public static float[] camera(boolean axe, int variant, float t) {
        t = Math.max(0, Math.min(1, t));
        if (variant == WOOD) return GearAnim.spline(CHOP_CAM, CHOP_TIME, t);
        if (!axe) { // камера только слегка отзывается на удар
            float pulse = (float) Math.exp(-Math.pow((t - 0.46f) / 0.12f, 2)) - (float) Math.exp(-Math.pow(0.46f / 0.12f, 2));
            if (variant == 0) return new float[]{0.35f * pulse, 0, 0, -1.2f * pulse};
            float[] c = KnifeData.sample(KnifeData.CAMERA[1], t);
            return new float[]{c[0] * 0.25f, c[1] * 0.25f, c[2] * 0.25f, 0};
        }
        return GearAnim.spline(AXE_CAM[variant], TIME, t);
    }

    /** Камера при броске: отклонились назад и нырнули вслед за оружием. */
    public static float[] tossCamera(float ticks) {
        float[][] k = {{-1.6f, 1.2f, 1.6f, -4}, {2.8f, -1.4f, -2.4f, 5}, {1.6f, -0.8f, -1.0f, 2}, STILL};
        return GearAnim.spline(k, new float[]{0, 0.4f, 0.65f, 1}, Math.max(0, Math.min(1, ticks / THROW_TICKS)));
    }

    // ---------- третье лицо: {плечо xRot, yRot, zRot} ----------

    public static float[] bodyStrike(boolean axe, int variant, float t) {
        if (!axe && variant == 1) variant = 2; // обратный взмах: та же дуга, что и раньше слева направо
        else if (!axe) variant = 0;
        float[] r = {-0.35f, 0, 0};
        float[][] high = {r, {-2.6f, 0.2f, 0}, {-3.0f, 0.2f, 0}, {-1.3f, -0.1f, 0}, {-0.4f, -0.15f, 0}, {-0.4f, 0, 0}, r};
        float[][] k = variant == WOOD || axe && variant == 2 ? high
                : variant == 1 ? new float[][]{r, {-1.6f, 0.8f, 0}, {-1.9f, 1.0f, 0}, {-1.3f, -0.2f, 0}, {-0.8f, -0.8f, 0}, {-0.6f, -0.4f, 0}, r}
                : variant == 2 ? new float[][]{r, {-1.3f, -0.9f, 0}, {-1.5f, -1.0f, 0}, {-1.5f, 0, 0}, {-1.3f, 0.8f, 0}, {-0.8f, 0.4f, 0}, r}
                : axe ? new float[][]{r, {-1.4f, 1.0f, 0}, {-1.6f, 1.2f, 0}, {-1.4f, -0.1f, 0}, {-1.0f, -0.9f, 0}, {-0.6f, -0.4f, 0}, r}
                : new float[][]{r, {0.25f, 0.1f, 0}, {0.4f, 0.1f, 0}, {-1.6f, -0.15f, 0}, {-1.5f, -0.15f, 0}, {-0.8f, 0, 0}, r};
        return GearAnim.spline(k, variant == WOOD ? CHOP_TIME : TIME, Math.max(0, Math.min(1, t)));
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
