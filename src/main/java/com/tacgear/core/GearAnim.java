package com.tacgear.core;

/** Движения в руке: {x, y, z, поворот X, Y, Z}. Для правой руки. */
public final class GearAnim {
    private GearAnim() {}

    private static final float[] REST = {0, 0, 0, -20, -15, 10};
    private static final float[][][] COMBO = {
            {{0.18f, 0.22f, 0, -10, -30, -40}, {-0.65f, -0.1f, -0.2f, -70, 30, 80}},   // рез справа налево
            {{-0.55f, 0.18f, 0, -20, 40, 70}, {0.2f, -0.1f, -0.2f, -60, -40, -70}},    // обратный рез
            {{0.05f, 0.05f, 0.2f, -75, -5, 5}, {-0.35f, 0.14f, -0.55f, -88, 8, 0}}};   // выпад

    public static float[] knife(int combo, float swing) {
        float[][] c = COMBO[Math.floorMod(combo, COMBO.length)];
        if (swing <= 0 || swing >= 1) return REST.clone();
        if (swing < 0.2f) return mix(REST, c[0], swing / 0.2f);
        if (swing < 0.55f) return mix(c[0], c[1], (swing - 0.2f) / 0.35f);
        return mix(c[1], REST, (swing - 0.55f) / 0.45f);
    }

    /** t: 0 = в руке, 1 = у глаз. */
    public static float[] binoculars(float t) {
        return mix(new float[]{0.5f, -0.45f, -0.8f, 10, 12, 0}, new float[]{0, -0.12f, -0.5f, 0, 0, 0}, t);
    }

    private static float[] mix(float[] a, float[] b, float t) {
        t = Math.max(0, Math.min(1, t));
        t = t * t * (3 - 2 * t);
        float[] r = new float[6];
        for (int i = 0; i < 6; i++) r[i] = a[i] + (b[i] - a[i]) * t;
        return r;
    }
}
