package com.tacgear.core;

/** Анимации сапёрной лопаты. Позы заданы для правши, для левши X зеркалится. */
public final class ShovelAnim {
    private ShovelAnim() {}

    public static final int STRIKE_TICKS = 12;
    public static final int DIG_TICKS = 18;

    // ---------- от первого лица: {кисть x y z, направление к лотку x y z, поворот лотка} ----------

    public static final float[] REST = {0.40f, -0.44f, -0.70f, -0.18f, 0.75f, -0.64f, 0};

    /** Удар 1: косой рубящий справа сверху налево вниз. */
    private static final float[][] SLASH = {
            REST,
            {0.50f, -0.36f, -0.82f, 0.30f, 0.86f, -0.40f, 35},    // замах к правому плечу
            {0.52f, -0.34f, -0.82f, 0.38f, 0.85f, -0.36f, 45},    // короткая пауза перед ударом
            {0.18f, -0.25f, -0.80f, -0.55f, 0.36f, -0.75f, 60},   // лоток проходит через центр ребром
            {-0.04f, -0.34f, -0.78f, -0.88f, -0.14f, -0.46f, 65}, // проводка влево вниз
            {0.08f, -0.40f, -0.76f, -0.80f, -0.08f, -0.58f, 45},
            REST};
    private static final float[] SLASH_TIME = {0, 0.22f, 0.29f, 0.43f, 0.58f, 0.70f, 1};

    /** Удар 2: рубящий сверху из-за головы. */
    private static final float[][] CHOP = {
            REST,
            {0.38f, -0.30f, -0.80f, 0.06f, 0.94f, -0.30f, 80},    // лопата поднята для удара
            {0.37f, -0.27f, -0.78f, 0.08f, 0.98f, -0.12f, 80},
            {0.22f, -0.20f, -0.78f, -0.22f, 0.22f, -0.95f, 65},   // выпад
            {0.18f, -0.30f, -0.76f, -0.28f, -0.24f, -0.93f, 55},  // лоток врезается
            {0.19f, -0.28f, -0.74f, -0.27f, -0.17f, -0.95f, 55},  // отдача
            REST};
    private static final float[] CHOP_TIME = {0, 0.24f, 0.31f, 0.45f, 0.56f, 0.68f, 1};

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
        return GearAnim.spline(variant == 0 ? SLASH : CHOP, variant == 0 ? SLASH_TIME : CHOP_TIME, clamp(t));
    }

    public static float[] dig(float t) {
        return GearAnim.spline(DIG, DIG_TIME, clamp(t));
    }

    // ---------- от третьего лица: {плечо xRot, yRot, zRot (радианы), наклон кисти (градусы)} ----------

    public static final float[] BODY_REST = {-0.30f, 0, 0.07f, 0};

    private static final float[][] BODY_SLASH = {
            BODY_REST,
            {-2.20f, 0.55f, 0.35f, 10}, {-2.30f, 0.60f, 0.38f, 14},
            {-1.30f, -0.20f, 0.05f, -65},
            {-0.55f, -0.70f, -0.20f, -75}, {-0.55f, -0.65f, -0.18f, -65},
            BODY_REST};

    private static final float[][] BODY_CHOP = {
            BODY_REST,
            {-2.80f, 0.05f, 0.18f, 20}, {-2.95f, 0.05f, 0.18f, 28},
            {-1.55f, -0.08f, 0.03f, -75},
            {-0.80f, -0.10f, 0.02f, -100}, {-0.90f, -0.10f, 0.02f, -92},
            BODY_REST};

    private static final float[][] BODY_DIG = {
            {-0.75f, -0.20f, 0, -105}, {-0.55f, -0.15f, 0.05f, -95}, {-0.85f, -0.30f, 0, -135},
            {-0.60f, -0.30f, 0, -110}, {-1.15f, -0.20f, 0, -90}, {-1.30f, 0.45f, 0.20f, -55},
            {-0.75f, -0.20f, 0, -105}};

    public static float[] bodyStrike(int variant, float t) {
        return GearAnim.spline(variant == 0 ? BODY_SLASH : BODY_CHOP, variant == 0 ? SLASH_TIME : CHOP_TIME, clamp(t));
    }

    public static float[] bodyDig(float t) {
        return GearAnim.spline(BODY_DIG, DIG_TIME, clamp(t));
    }

    private static float clamp(float t) {
        return Math.max(0, Math.min(1, t));
    }
}
