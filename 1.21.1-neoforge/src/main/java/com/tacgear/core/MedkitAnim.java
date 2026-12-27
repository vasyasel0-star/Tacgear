package com.tacgear.core;

/**
 * Лечение от первого лица, всё в тиках и в координатах камеры (x вправо, y вверх, -z вперёд).
 * Задано для правши; для левши X зеркалится при рисовании.
 */
public final class MedkitAnim {
    private MedkitAnim() {}

    public static final int TICKS = 107;
    /** Толщина руки, на которой стоит аптечка. */
    public static final float HOLDER_THICK = 1.3f;
    public static final float BAG_SCALE = 0.54f, SYRINGE_SCALE = 0.58f, LID_OPEN = 94;
    /** Моменты звуков (сервер). */
    public static final int S_TAKE = 1, S_ZIP = 10, S_CAP = 44, S_INJECT = 62, S_TOSS = 86, S_CLOSE = 89;

    public static final class Frame {
        /** Аптечка: позиция, направление модельной оси Y и Z. */
        public float[] bag, bagY, bagZ;
        public float lid, zip;
        /** Шприц: середина цилиндра и ось от иглы к поршню. */
        public float[] syringe, axis;
        public float push;
        public boolean syringeInBag, syringeVisible, capOn;
        /** Сорванный колпачок или null: {x, y, z, наклон в градусах}. */
        public float[] cap;
        /** Точки хвата кистей. */
        public float[] left, right;
        /** Плечи (за краем экрана) и локоть левой руки. */
        public float[] leftShoulder, leftElbow, rightShoulder;
    }

    // --- аптечка: {t, x, y, z, наклон назад в градусах, поворот в градусах} ---
    private static final float[][] BAG = {
            {0, -0.29f, -0.128f, -0.93f, 2, 10}, {8, -0.29f, -0.128f, -0.93f, 2, 10}, {20, -0.270f, -0.138f, -0.96f, 6, 16},
            {30, -0.280f, -0.108f, -0.95f, 18, 18}, {42, -0.290f, -0.118f, -0.95f, 18, 18},
            // рывок: колпачок цепляется за край, аптечка вздрагивает
            {44, -0.280f, -0.153f, -0.95f, 23, 17}, {47, -0.295f, -0.103f, -0.95f, 16, 19}, {51, -0.290f, -0.118f, -0.95f, 18, 18},
            {61, -0.300f, -0.128f, -0.95f, 18, 18}, {66, -0.300f, -0.136f, -0.95f, 20, 18}, {78, -0.300f, -0.128f, -0.95f, 18, 18},
            {83, -0.280f, -0.118f, -0.95f, 16, 18}, {94, -0.270f, -0.118f, -0.96f, 4, 14},
            {101, -0.29f, -0.128f, -0.93f, 2, 10}, {107, -0.29f, -0.128f, -0.93f, 2, 10}};

    // --- свободный шприц: {t, середина, ось от иглы к поршню}; укол делается ниже края экрана ---
    private static final float[][] HELD = {
            null, // место в аптечке, подставляется на лету
            {38, 0.04f, 0.04f, -0.80f, 0.05f, 0.98f, 0.15f},
            null, // колпачок подведён к краю аптечки
            null, // колпачок зацеплен за край
            null, // рывок вверх
            {52, 0.00f, -0.08f, -0.74f, 0.45f, 0.88f, 0.12f},
            null, // игла нацелена на предплечье
            null, // вошла
            null, // держим, пока давим на поршень
            null, // вынули
            {85, -0.08f, -0.08f, -0.76f, 0.10f, 0.98f, 0.15f},
            {86, 0.22f, -0.02f, -0.78f, 0.60f, 0.78f, 0.10f}};

    /** Ось шприца во время укола: от иглы к поршню. */
    private static final float[] STAB = unit(0.85f, 0.50f, 0.15f);
    /** Расстояние от середины шприца до кончика иглы. */
    private static final float TIP_AT = Medkit.TIP / 16 * SYRINGE_SCALE;

    private static final float RELEASE = 86, GRAB = 34;
    /** Расстояние от середины шприца до середины колпачка. */
    private static final float CAP_AT = 5.2f / 16 * SYRINGE_SCALE;

    /** Ключи шприца: срыв колпачка привязан к тому месту, где в этот момент край аптечки. */
    private static float[][] held(float[] slot, float[] slotAxis) {
        float[][] k = HELD.clone();
        k[0] = new float[]{GRAB, slot[0], slot[1], slot[2], slotAxis[0], slotAxis[1], slotAxis[2]};
        float[] rim = rim();
        float[] axis = unit(0.55f, 0.82f, 0.12f);
        k[2] = atRim(41.5f, rim, axis, 0.035f, 0.065f);
        k[3] = atRim(S_CAP, rim, axis, 0, 0);
        k[4] = atRim(46.5f, rim, unit(0.40f, 0.90f, 0.12f), 0.09f, 0.09f);
        float[] skin = injectionPoint();
        k[6] = atSkin(58, skin, 0.09f);
        k[7] = atSkin(S_INJECT, skin, -0.04f);
        k[8] = atSkin(80, skin, -0.045f);
        k[9] = atSkin(83, skin, 0.08f);
        return k;
    }

    private static float[] atRim(float t, float[] rim, float[] axis, float dx, float dy) {
        return new float[]{t, rim[0] + axis[0] * CAP_AT + dx, rim[1] + axis[1] * CAP_AT + dy, rim[2] + axis[2] * CAP_AT,
                axis[0], axis[1], axis[2]};
    }

    /** Шприц под углом к коже: gap - сколько от кончика иглы до руки (меньше нуля - игла внутри). */
    private static float[] atSkin(float t, float[] skin, float gap) {
        float d = TIP_AT + gap;
        return new float[]{t, skin[0] + STAB[0] * d, skin[1] + STAB[1] * d, skin[2] + STAB[2] * d, STAB[0], STAB[1], STAB[2]};
    }

    /** Плечо левой руки у самого тела: сюда входит игла. Точка ниже края экрана. */
    public static float[] injectionPoint() {
        float u = 0.10f;
        return new float[]{SHOULDER[0] + (ELBOW[0] - SHOULDER[0]) * u + 0.05f, SHOULDER[1] + (ELBOW[1] - SHOULDER[1]) * u,
                SHOULDER[2] + (ELBOW[2] - SHOULDER[2]) * u};
    }

    /** Левая рука идёт из нижнего угла вперёд с лёгким сгибом, аптечка стоит на ней сверху. */
    private static final float[] SHOULDER = {-0.27f, -0.88f, -0.55f}, ELBOW = {-0.29f, -0.63f, -0.76f},
            PALM = {-0.29f, -0.425f, -0.95f}, BAG_REST = {-0.29f, -0.128f, -0.93f};

    /** Точка левой руки, сдвинутая вместе с аптечкой (подъём, рывки, уборка). */
    private static float[] carried(float[] p, Frame f, float share) {
        return new float[]{p[0] + (f.bag[0] - BAG_REST[0]) * share, p[1] + (f.bag[1] - BAG_REST[1]) * share,
                p[2] + (f.bag[2] - BAG_REST[2]) * share};
    }

    /** Верхний правый угол аптечки в момент срыва. */
    private static float[] rim() {
        Frame f = new Frame();
        place(f, S_CAP);
        return bagToView(f, 6.2f, -4.5f, -0.9f);
    }

    private static void place(Frame f, float t) {
        float[] b = track(BAG, t);
        f.bag = new float[]{b[0], b[1], b[2]};
        double pitch = Math.toRadians(b[3]), yaw = Math.toRadians(b[4]);
        float cp = (float) Math.cos(pitch), sp = (float) Math.sin(pitch), cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw);
        f.bagY = new float[]{sp * sy, -cp, sp * cy};                 // низ сумки, верх уходит от игрока
        f.bagZ = new float[]{-cp * sy, -sp, -cp * cy};
    }

    /** Матрица аптечки: переводит точку модели (пиксели) в координаты камеры. */
    public static float[] bagToView(Frame f, float x, float y, float z) {
        float[] by = unit(f.bagY[0], f.bagY[1], f.bagY[2]);
        float d = by[0] * f.bagZ[0] + by[1] * f.bagZ[1] + by[2] * f.bagZ[2];
        float[] bz = unit(f.bagZ[0] - by[0] * d, f.bagZ[1] - by[1] * d, f.bagZ[2] - by[2] * d);
        float[] bx = {by[1] * bz[2] - by[2] * bz[1], by[2] * bz[0] - by[0] * bz[2], by[0] * bz[1] - by[1] * bz[0]};
        float k = BAG_SCALE / 16f;
        return new float[]{f.bag[0] + (bx[0] * x + by[0] * y + bz[0] * z) * k,
                f.bag[1] + (bx[1] * x + by[1] * y + bz[1] * z) * k,
                f.bag[2] + (bx[2] * x + by[2] * y + bz[2] * z) * k};
    }

    public static Frame frame(float t) {
        t = Math.max(0, Math.min(TICKS, t));
        Frame f = new Frame();
        place(f, t);

        // молния расстёгивается, крышка откидывается с отскоком, в конце захлопывается с ускорением
        f.zip = GearAnim.smooth((t - 11) / 9) - GearAnim.smooth((t - 94) / 7);
        float open = GearAnim.smooth((t - 20) / 8);
        float bounce = t > 28 && t < 34 ? (float) (Math.sin((t - 28) / 6 * Math.PI * 2) * 5 * (1 - (t - 28) / 6)) : 0;
        float shut = Math.max(0, Math.min(1, (t - 88) / 5));
        f.lid = LID_OPEN * open * (1 - shut * shut) - bounce;

        f.push = GearAnim.smooth((t - 61) / 17);
        f.capOn = t < S_CAP;
        f.syringeInBag = t < GRAB;
        f.syringeVisible = t < 97;

        float[] slot = bagToView(f, Medkit.SLOT_X, Medkit.SLOT_Y, Medkit.SLOT_Z);
        float[] slotAxis = {-f.bagY[0], -f.bagY[1], -f.bagY[2]};
        if (t < GRAB) {
            f.syringe = slot;
            f.axis = slotAxis;
        } else {
            float[][] k = held(slot, slotAxis);
            float[] p = track(k, Math.min(t, RELEASE));
            f.syringe = new float[]{p[0], p[1], p[2]};
            f.axis = unit(p[3], p[4], p[5]);
            if (t > RELEASE) { // бросок: летит по дуге и кувыркается
                float d = t - RELEASE;
                f.syringe = new float[]{p[0] + 0.10f * d, p[1] + 0.028f * d - 0.0085f * d * d, p[2] - 0.035f * d};
                double a = Math.atan2(p[4], p[3]) - d * 0.75;
                f.axis = unit((float) Math.cos(a), (float) Math.sin(a), 0.15f);
            }
        }
        // колпачок остаётся на краю аптечки и падает вниз, за экран
        if (t >= S_CAP && t < S_CAP + 16) {
            float d = t - S_CAP;
            float[] r = rim();
            float tilt = (float) Math.toDegrees(Math.atan2(-0.55, 0.82));
            f.cap = new float[]{r[0] + 0.008f * d, r[1] + 0.012f * d - 0.0065f * d * d, r[2] + 0.004f * d, tilt - d * 34};
        }

        // ладонь несёт аптечку; локоть и плечо смещаются меньше, поэтому рука гнётся вместе с движением
        f.left = carried(PALM, f, 1);
        f.left[1] -= 0.040f * f.lid / LID_OPEN; // крышка откидывается вниз, ладонь уходит под неё
        f.leftElbow = carried(ELBOW, f, 0.5f);
        f.leftShoulder = carried(SHOULDER, f, 0.3f);
        f.right = right(t, f);
        f.rightShoulder = new float[]{0.66f, -0.84f, -0.36f};
        return f;
    }

    private static float[] frameSyringeAt(float t) {
        float[] p = track(held(new float[]{0, 0, -0.8f}, new float[]{0, 1, 0}), t);
        float[] a = unit(p[3], p[4], p[5]);
        return new float[]{p[0] - a[0] * 0.12f, p[1] - a[1] * 0.12f, p[2] - a[2] * 0.12f, a[0], a[1], a[2]};
    }

    /** Большой палец на поршне: кисть чуть позади шприца и опускается вместе с нажимом. */
    private static float[] grip(float[] at, float[] axis, float push) {
        float along = 0.245f - 0.125f * push;
        return new float[]{at[0] + axis[0] * along + 0.04f, at[1] + axis[1] * along + 0.012f, at[2] + axis[2] * along - 0.055f};
    }

    /** Правая рука тянет молнию, берёт шприц, держит его и бросает, потом захлопывает крышку. */
    private static float[] right(float t, Frame f) {
        float[] z = Medkit.zipPoint(f.zip);
        float[] slider = bagToView(f, z[0], z[1], z[2] - 0.8f);
        float[] zipHand = {slider[0] + 0.035f, slider[1] - 0.01f, slider[2] + 0.02f};
        float[] onSyringe = grip(f.syringe, f.axis, f.push);
        float[] rest = {0.38f, -0.38f, -0.64f};
        float[] low = {0.45f, -1.05f, -0.80f};
        if (t < 3) return low;
        if (t < 10) return mix(low, zipHand, (t - 3) / 7);
        if (t < 20) return zipHand;
        if (t < 27) return mix(zipHand, rest, (t - 20) / 7);
        if (t < GRAB) return mix(rest, onSyringe, (t - 27) / (GRAB - 27));
        if (t <= RELEASE) return onSyringe;
        float[] flung = {0.50f, -0.08f, -0.86f};
        float[] p = frameSyringeAt(RELEASE);
        float[] from = grip(new float[]{p[0] + p[3] * 0.12f, p[1] + p[4] * 0.12f, p[2] + p[5] * 0.12f}, new float[]{p[3], p[4], p[5]}, 1);
        if (t < 88) return mix(from, flung, (t - RELEASE) / 2);
        if (t < 90) return mix(flung, lidHand(f), (t - 88) / 2);
        if (t < 93) return lidHand(f);
        if (t < 95) return mix(lidHand(f), zipHand, (t - 93) / 2);
        if (t < 101) return zipHand;
        return mix(zipHand, low, (t - 101) / 5);
    }

    /** Кисть на краю крышки, пока та закрывается. */
    private static float[] lidHand(Frame f) {
        double a = Math.toRadians(f.lid);
        float h = -2 * Medkit.HALF_H, depth = -1.9f;
        float y = Medkit.HALF_H + (float) (h * Math.cos(a) - depth * Math.sin(a));
        float z = (float) (h * Math.sin(a) + depth * Math.cos(a));
        float[] p = bagToView(f, 3.5f, y, z);
        return new float[]{p[0] + 0.04f, p[1], p[2] + 0.03f};
    }

    private static float[] mix(float[] a, float[] b, float t) {
        float u = GearAnim.smooth(t);
        float[] r = new float[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i] + (b[i] - a[i]) * u;
        return r;
    }

    /** Ключи вида {t, значения...}. */
    private static float[] track(float[][] keys, float t) {
        float[][] v = new float[keys.length][];
        float[] time = new float[keys.length];
        for (int i = 0; i < keys.length; i++) {
            time[i] = keys[i][0];
            v[i] = java.util.Arrays.copyOfRange(keys[i], 1, keys[i].length);
        }
        if (t <= time[0]) return v[0];
        if (t >= time[keys.length - 1]) return v[keys.length - 1];
        return GearAnim.spline(v, time, t);
    }

    private static float[] unit(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return new float[]{x / l, y / l, z / l};
    }
}
