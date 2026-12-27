package com.tacgear.core;

/**
 * Рука из двух частей с локтем (первое лицо, координаты камеры).
 * Сечения в плече, локте и кисти общие для соседних частей, поэтому на сгибе нет щели.
 * Точки задаются в пикселях модели руки: x и z поперёк от оси, y вдоль от -2 (плечо) до 10 (кисть).
 */
public final class ArmRig {
    public static final float ELBOW_Y = 4;
    /** Толщина: пиксель модели в единицах камеры. */
    private static final float PX = 0.6f / 16;
    /** Насколько кисть выступает за точку хвата. */
    private static final float TIP = 2.1f * PX;

    public final float[] shoulder, elbow, end;
    /** Во сколько раз рука толще обычной. */
    public float thick = 1;
    private final float[][] ax = new float[3][], az = new float[3][];

    /**
     * @param from  плечо (за краем экрана), сдвигается само, если до кисти слишком далеко или близко
     * @param hand  точка хвата
     * @param pole  куда смотрит локоть
     * @param upper длина плеча
     * @param fore  длина предплечья до точки хвата
     */
    public ArmRig(float[] from, float[] hand, float[] pole, float upper, float fore) {
        float[] to = sub(hand, from);
        float far = length(to), d = Math.max(0.62f * (upper + fore), Math.min(0.998f * (upper + fore), far));
        float[] n = unit(to);
        shoulder = add(hand, n, -d);
        float along = (upper * upper - fore * fore + d * d) / (2 * d);
        float out = (float) Math.sqrt(Math.max(0, upper * upper - along * along));
        float[] side = unit(add(pole, n, -dot(pole, n)));
        elbow = add(add(shoulder, n, along), side, out);
        float[] d1 = unit(sub(elbow, shoulder)), d2 = unit(sub(hand, elbow));
        end = add(hand, d2, TIP);

        // сечение предплечья: «спина» запястья смотрит от игрока вниз
        float[] back = {0, -0.3f, -1};
        float[] z = unit(add(back, d2, -dot(back, d2)));
        float[] x = cross(d2, z);
        // сечение плеча: то же самое, повёрнутое вместе с локтем
        float[] x1 = rotate(x, d2, d1), z1 = rotate(z, d2, d1);
        float[] miter = unit(add(d1, d2, 1));
        ax[0] = x1;
        az[0] = z1;
        ax[1] = add(x1, d1, -dot(x1, miter) / dot(d1, miter));
        az[1] = add(z1, d1, -dot(z1, miter) / dot(d1, miter));
        ax[2] = x;
        az[2] = z;
    }

    /** Рука по трём заданным точкам: плечо, локоть, хват. */
    public static ArmRig through(float[] shoulder, float[] elbow, float[] hand) {
        float[] a = sub(elbow, shoulder);
        return new ArmRig(shoulder, hand, a, length(a), length(sub(hand, elbow)));
    }

    /** Переводит точку модели руки в координаты камеры. */
    public float[] point(float x, float y, float z) {
        int i = y <= ELBOW_Y ? 0 : 1;
        float u = i == 0 ? (y + 2) / (ELBOW_Y + 2) : (y - ELBOW_Y) / (10 - ELBOW_Y);
        float[] a = i == 0 ? shoulder : elbow, b = i == 0 ? elbow : end;
        float[] r = new float[3];
        for (int k = 0; k < 3; k++)
            r[k] = a[k] + (b[k] - a[k]) * u
                    + (ax[i][k] + (ax[i + 1][k] - ax[i][k]) * u) * x * PX * thick
                    + (az[i][k] + (az[i + 1][k] - az[i][k]) * u) * z * PX * thick;
        return r;
    }

    /** Нормаль для детали, надетой на руку (брони). */
    public float[] normal(float y, float nx, float ny, float nz) {
        int i = y <= ELBOW_Y ? 0 : 1;
        float[] d = unit(sub(i == 0 ? elbow : end, i == 0 ? shoulder : elbow));
        float[] x = ax[i == 0 ? 0 : 2], z = az[i == 0 ? 0 : 2];
        return unit(new float[]{x[0] * nx + d[0] * ny + z[0] * nz, x[1] * nx + d[1] * ny + z[1] * nz,
                x[2] * nx + d[2] * ny + z[2] * nz});
    }

    /** Поворот вектора v так же, как направление from переходит в to. */
    private static float[] rotate(float[] v, float[] from, float[] to) {
        float[] k = cross(from, to);
        float c = dot(from, to);
        return add(add(mul(v, c), cross(k, v), 1), k, dot(k, v) / Math.max(0.05f, 1 + c));
    }

    private static float[] add(float[] a, float[] b, float s) {
        return new float[]{a[0] + b[0] * s, a[1] + b[1] * s, a[2] + b[2] * s};
    }

    private static float[] sub(float[] a, float[] b) {
        return add(a, b, -1);
    }

    private static float[] mul(float[] a, float s) {
        return new float[]{a[0] * s, a[1] * s, a[2] * s};
    }

    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float length(float[] a) {
        return (float) Math.sqrt(dot(a, a));
    }

    private static float[] unit(float[] a) {
        return mul(a, 1 / Math.max(1e-6f, length(a)));
    }
}
