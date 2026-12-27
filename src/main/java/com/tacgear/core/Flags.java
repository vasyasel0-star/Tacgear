package com.tacgear.core;

/** Нарукавные флаги: только там, где их носят в жизни. Текстура misc/flags.png, строки в порядке ROWS. */
public final class Flags {
    private Flags() {}

    private static final ArmorSet[][] ROWS = {{ArmorSet.RU_EMR, ArmorSet.RU_FORMA, ArmorSet.VDV}, {ArmorSet.UA_MM14},
            {ArmorSet.GERMAN}, {ArmorSet.BRITISH}, {ArmorSet.FRENCH},
            {ArmorSet.USSR_1941, ArmorSet.USSR_PILOTKA, ArmorSet.USSR_AFGHAN}, {ArmorSet.WEHR_FIELD, ArmorSet.WEHR_OFFICER},
            {ArmorSet.NATO}, {ArmorSet.US_MARINE, ArmorSet.PARATROOPER}};

    private static int row(ArmorSet set) {
        for (int i = 0; i < ROWS.length; i++)
            for (ArmorSet s : ROWS[i]) if (s == set) return i;
        return -1;
    }

    /** side: 1 левый рукав, -1 правый. Немцы носят флаг на обоих. */
    public static boolean has(ArmorSet set, int side) {
        return row(set) >= 0 && (side > 0 || set == ArmorSet.GERMAN);
    }

    /** Вершины в формате {@link Geometry}, в координатах руки. */
    public static float[] mesh(ArmorSet set, int side) {
        float x = (side + side * 3.22f) / 16f;
        float v0 = row(set) / (float) ROWS.length, v1 = (row(set) + 1) / (float) ROWS.length;
        float front = -1.25f / 16f * side, back = -front; // u растёт слева направо для смотрящего
        float top = 0.25f / 16f, bottom = 1.85f / 16f;
        return new float[]{
                x, top, front, 0, v0, side, 0, 0, 0,
                x, top, back, 1, v0, side, 0, 0, 0,
                x, bottom, back, 1, v1, side, 0, 0, 0,
                x, bottom, front, 0, v1, side, 0, 0, 0};
    }
}
