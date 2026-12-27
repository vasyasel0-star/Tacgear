package com.tacgear.core;

import com.tacgear.core.ArmorSet.Chest;
import com.tacgear.core.ArmorSet.Head;
import com.tacgear.core.Mesh.Paint;

/** Внешний вид всех комплектов. Правьте числа, чтобы менять формы. */
public final class Designs {
    private Designs() {}

    /** Комплекты с очками или ПНВ с тепловизором. */
    public static boolean hasThermal(ArmorSet s) {
        return s.head == Head.NVG || s == ArmorSet.DESERT || s == ArmorSet.URBAN;
    }

    /** Шлемы с противогазом или дыхательной маской. */
    public static boolean hasMask(ArmorSet s) {
        return switch (s) {
            case ZONE_WANDERER, TUNNEL_RANGER, CHEM_LAB, RAD_SUIT, FIREFIGHTER, PILOT, DIVER, COSMONAUT -> true;
            default -> false;
        };
    }

    /** Шлемы со встроенным фонарём. */
    public static boolean hasLamp(ArmorSet s) {
        return switch (s) {
            case FIREFIGHTER, TUNNEL_RANGER, ZONE_WANDERER, EOD, RAD_SUIT, SWAT -> true;
            default -> false;
        };
    }

    /** Фонарь сбоку шлема; выключенный не светится. */
    public static void lamp(Mesh m, ArmorSet s, boolean on) {
        m.caps = true;
        m.grow = 1;
        float x = switch (s) { case EOD -> 7.0f; case FIREFIGHTER -> 6.5f; case RAD_SUIT -> 6.3f; case SWAT -> 6.2f; default -> 5.9f; };
        float y = -6.4f, z = -1.8f;
        m.box(-x + 0.35f, y, z + 0.4f, 0.5f, 0.5f, 0.8f, Paint.DARK);          // кронштейн
        m.box(-x - 0.15f, y, z, 0.65f, 0.8f, 1.4f, Paint.DARK);                // корпус
        m.matte = !on;
        m.blob(-x - 0.15f, y, z - 1.45f, 0.55f, 0.65f, 0.25f, 2, Paint.GLOW);  // линза
        m.matte = false;
    }

    /** Подвижная часть шлема. */
    public static void gear(Mesh m, ArmorSet s) {
        m.caps = false;
        m.grow = 1.16f;
        if (s.head == Head.NVG) {
            m.box(0, -8.8f, -6.2f, 2.4f, 0.4f, 0.4f, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) {
                m.blob(i * 1.3f, -8.6f, -6.9f, 0.8f, 0.8f, 1.6f, 4, Paint.DARK);
                m.blob(i * 3.1f, -8.4f, -6.6f, 0.7f, 0.7f, 1.3f, 4, Paint.DARK);
                m.blob(i * 1.3f, -8.6f, -8.5f, 0.55f, 0.55f, 0.15f, 2, Paint.VISOR);
                m.blob(i * 3.1f, -8.4f, -7.9f, 0.45f, 0.45f, 0.15f, 2, Paint.VISOR);
            }
        } else if (s == ArmorSet.DESERT) {
            goggles(m, 5.75f, 5.95f, -6.6f, 1.25f);
        } else if (s == ArmorSet.URBAN) {
            goggles(m, 5.05f, 5.15f, -4, 1.1f);
        }
    }

    /** Глубина нагрудника за спиной: по ней прижимается рюкзак. */
    public static float backDepth(ArmorSet s) {
        return switch (s.chest) {
            case CARRIER -> 5.0f;
            case FIRE -> 6.8f;
            case ZONE -> 4.3f;
            case TUNNEL -> 4.0f;
            case JUGG -> 4.9f;
            case EOD -> 5.7f;
            case CHEM, RAD -> 3.45f;
            case GHILLIE -> 3.4f;
            case FLIGHT, DIVE, PARA, SPACE -> 3.4f;
            default -> 3.3f;
        };
    }

    // {x, y, z, доля груди}: 0 = точка движется с головой, 1 = с туловищем
    private static final float[][] PILOT_HOSE = {{0, -0.4f, -5.3f, 0}, {0.5f, 0.7f, -5.0f, 0.1f}, {1.3f, 1.5f, -4.5f, 0.45f},
            {2.2f, 2.5f, -4.1f, 0.85f}, {2.0f, 3.6f, -4.3f, 1}, {1.6f, 4.8f, -4.2f, 1}};
    private static final float[][] DIVE_HOSE = {{1.0f, -1.3f, -5.0f, 0}, {3.8f, -0.7f, -4.8f, 0.05f}, {5.0f, -0.4f, -2.0f, 0.3f},
            {4.8f, 0, 1.6f, 0.7f}, {2.6f, 0.6f, 4.4f, 1}, {2.2f, -0.3f, 4.9f, 1}};

    public static boolean hasHose(ArmorSet s) {
        return s.chest == Chest.FLIGHT || s.chest == Chest.DIVE;
    }

    /** Гибкий шланг от маски к костюму: цельный при любом повороте головы. Координаты туловища. */
    public static void hose(Mesh m, ArmorSet s, java.util.function.UnaryOperator<float[]> headToBody) {
        float[][] base = s.chest == Chest.FLIGHT ? PILOT_HOSE : DIVE_HOSE;
        float[][] p = new float[base.length][];
        for (int i = 0; i < p.length; i++) {
            float[] body = {base[i][0], base[i][1], base[i][2]};
            float[] head = headToBody.apply(body.clone());
            float w = base[i][3];
            p[i] = new float[3];
            for (int k = 0; k < 3; k++) p[i][k] = head[k] + (body[k] - head[k]) * w;
        }
        // сглаживание Катмулла — Рома
        int steps = 4;
        float[][] curve = new float[(p.length - 1) * steps + 1][3];
        for (int i = 0; i < curve.length; i++) {
            int seg = Math.min(i / steps, p.length - 2);
            float t = i / (float) steps - seg;
            float[] a = p[Math.max(0, seg - 1)], b = p[seg], c = p[seg + 1], d = p[Math.min(p.length - 1, seg + 2)];
            for (int k = 0; k < 3; k++)
                curve[i][k] = 0.5f * (2 * b[k] + (c[k] - a[k]) * t + (2 * a[k] - 5 * b[k] + 4 * c[k] - d[k]) * t * t
                        + (3 * b[k] - a[k] - 3 * c[k] + d[k]) * t * t * t);
        }
        m.sweep(curve, s.chest == Chest.FLIGHT ? 0.55f : 0.42f, false, true, 8, Paint.DARK);
    }

    /** Ранец парашюта из слота спины. */
    public static void chutePack(Mesh m) {
        m.matte = true;
        m.caps = true;
        Kits.paraPack(m);
    }

    /** Отдельный рюкзак. back = расстояние от центра тела до спины. */
    public static void pack(Mesh m, float back, int shape) {
        m.caps = true;
        m.back = back;
        ruck(m, 4.6f, -0.8f, 11.6f, 2.7f, Paint.CAMO);
    }

    /** Лоскуты маскхалата поверх рюкзака: рисуются только когда рюкзак надет. */
    public static void packCover(Mesh m, float back) {
        m.caps = true;
        cloak(m, 0, back + 2.6f, -2.2f, 8.5f, 5.0f, 3.0f, 6, 26, 2.8f);
    }

    private static boolean sealed(ArmorSet s) { return s.chest == Chest.CHEM || s.chest == Chest.RAD; }

    private static void hood(Mesh m, float r, float h, Paint p) {
        m.shell(0, -4.3f, 0.2f, r, h, r + 0.2f, 3.5f, -90, 75, -48, 228, p);
        m.shell(0, -4.3f, 0.2f, r, h, r + 0.2f, 3.5f, -90, -36, -132, -48, p);
        m.shell(0, -4.3f, 0.2f, r, h, r + 0.2f, 3.5f, 25, 80, -134, -46, p);
    }

    private static void glassWindow(Mesh m, float rx, float rz, float y, float half) {
        m.lens(rx, rz, -142, -38, y, half, 0, Paint.GLASS);
        for (int i = -1; i <= 1; i += 2) {
            m.lens(rx + 0.05f, rz + 0.05f, -142, -38, y + i * half, 0.25f, 0, Paint.DARK);
            m.lens(rx + 0.05f, rz + 0.05f, i < 0 ? -146 : -40, i < 0 ? -140 : -34, y, half + 0.2f, 0, Paint.DARK);
        }
    }

    private static void roundHood(Mesh m, float r, float open) {
        m.dome(-4, r, open, 180, Paint.CAMO);
        m.dome(-4, r - 0.05f, 0, open, Paint.GLASS);
        m.dome(-4, r + 0.12f, open - 2, open + 5, Paint.DARK);
    }

    private static void gasMask(Mesh m) {
        m.blob(0, -1.7f, -5.3f, 2.3f, 1.8f, 1.2f, 2, Paint.DARK);
        m.blob(0, -0.9f, -6.6f, 1.8f, 1.8f, 1.2f, 2, Paint.DARK);
        m.blob(0, -0.9f, -7.7f, 1.35f, 1.35f, 0.3f, 2, Paint.VISOR);
        m.blob(0, -0.9f, -7.95f, 0.7f, 0.7f, 0.2f, 2, Paint.DARK);
    }

    private static void newHead(Mesh m, ArmorSet s) {
        if (Kits.has(s.chest)) {
            Kits.head(m, s);
        } else if (s.head == Head.FIRE) {
            m.shell(0, -5, 0, 5.3f, 4.9f, 5.5f, 2.8f, -90, 2, -180, 180, Paint.VISOR);
            m.tube(0, 0, -5.1f, -4.3f, 5.45f, 5.65f, 5.45f, 5.65f, 2.8f, Paint.VISOR);
            m.box(0, -9.9f, 0, 0.45f, 0.45f, 3.8f, Paint.VISOR);
            m.box(0, -6.8f, -5.6f, 1.1f, 1.1f, 0.25f, Paint.GLOW);
            m.box(0, -1.9f, 4.7f, 4.7f, 2.5f, 0.45f, Paint.CAMO);
            for (int i = -1; i <= 1; i += 2) m.box(i * 4.7f, -2, 0.8f, 0.45f, 2.4f, 3.6f, Paint.CAMO);
            glassWindow(m, 5.0f, 5.1f, -2.9f, 1.3f);
            gasMask(m);
        } else if (s.head == Head.EOD) {
            roundHood(m, 5.8f, 42);
            for (int i = -1; i <= 1; i += 2) m.blob(i * 5.8f, -4.5f, 0, 0.8f, 1.6f, 1.6f, 2, Paint.ACCENT);
        } else if (s.head == Head.CHEM || s.head == Head.RAD) {
            m.grow = 1.07f;
            roundHood(m, 5.6f, 43);
            gasMask(m);
        } else if (s.head == Head.ZONE) {
            zoneHead(m);
        } else if (s.head == Head.TUNNEL) {
            tunnelHead(m);
        }
    }

    /** Бродяга: тактический шлем с рельсами и военный противогаз. */
    private static void zoneHead(Mesh m) {
        m.grow = 1;
        m.shell(0, -4, 0, 4.55f, 4.55f, 4.55f, 10, -30, 90, -180, 180, Paint.DARK);      // подшлемник
        // шлем с высоким вырезом над ушами
        m.shell(0, -5.3f, 0, 5.35f, 3.9f, 5.6f, 3.2f, -90, 0, -180, 180, Paint.VISOR);
        m.tube(0, 0, -5.35f, -4.95f, 5.4f, 5.65f, 5.4f, 5.65f, 3.2f, Paint.DARK);
        m.box(0, -7.4f, -5.45f, 1.1f, 0.9f, 0.3f, Paint.DARK);                            // крепление ПНВ
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 5.4f, -6.0f, 0.2f, 0.25f, 0.45f, 3.0f, Paint.DARK);                 // боковые рельсы
            m.box(i * 4.9f, -3.2f, 0.4f, 0.55f, 1.5f, 1.3f, Paint.DARK);                  // наушники
            m.box(i * 4.8f, -1.4f, -2.2f, 0.2f, 0.35f, 2.2f, Paint.ACCENT);
        }
        // резиновая маска с двумя круглыми стёклами
        m.shell(0, -3.4f, -0.2f, 4.5f, 3.6f, 4.55f, 6, -55, 80, -148, -32, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            m.blob(i * 1.85f, -4.25f, -4.75f, 1.45f, 1.3f, 0.35f, 2, Paint.VISOR);
            m.blob(i * 1.85f, -4.25f, -5.05f, 1.12f, 1.0f, 0.2f, 2, Paint.DARK);
            m.box(i * 2.2f, -4.65f, -5.27f, 0.3f, 0.15f, 0.03f, Paint.VISOR);
        }
        m.blob(0, -1.5f, -5.0f, 1.35f, 1.4f, 0.9f, 3, Paint.DARK);
        m.blob(0, -0.8f, -5.8f, 0.7f, 0.7f, 0.45f, 2, Paint.VISOR);                       // клапан
        m.blob(-2.9f, -0.9f, -4.9f, 1.55f, 1.55f, 1.15f, 4, Paint.ACCENT);                // фильтр сбоку
        m.blob(-2.9f, -0.9f, -6.05f, 1.0f, 1.0f, 0.18f, 2, Paint.DARK);
    }

    private static void zoneBody(Mesh m) {
        m.tube(0, 0, -0.3f, 11.9f, 4.95f, 3.0f, 4.75f, 2.85f, 4, Paint.CAMO);
        m.tube(0, 0, -1.2f, 0.4f, 2.9f, 2.8f, 3.8f, 3.3f, 3, Paint.CAMO);
        // кожаный бронежилет
        m.box(0, 4.8f, -3.3f, 3.6f, 3.9f, 0.45f, Paint.ACCENT);
        m.box(0, 4.6f, 3.3f, 3.6f, 3.8f, 0.45f, Paint.ACCENT);
        for (float y : new float[]{2.6f, 4.4f}) m.box(0, y, -3.8f, 3.3f, 0.12f, 0.08f, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 2.7f, 1.0f, -3.55f, 0.5f, 2.0f, 0.22f, Paint.DARK);                 // лямки
            m.box(i * 2.7f, -0.45f, 0, 0.55f, 0.3f, 3.6f, Paint.DARK);
            m.box(i * 2.7f, 2.0f, -3.85f, 0.65f, 0.4f, 0.12f, Paint.VISOR);
            m.box(i * 4.55f, 7.2f, 0, 0.45f, 1.1f, 3.2f, Paint.DARK);
        }
        for (int i = -1; i <= 1; i++) pouch(m, i * 2.2f, 7.2f, -4.15f, 0.95f, 1.6f, 0.55f, Paint.DARK);
        m.box(1.9f, 3.4f, -3.95f, 0.9f, 1.2f, 0.35f, Paint.DARK);
        m.blob(1.9f, 1.9f, -3.95f, 0.18f, 0.6f, 0.18f, 2, Paint.VISOR);
        // пояс и подсумки
        m.tube(0, 0, 9.6f, 10.8f, 5.05f, 3.15f, 5.05f, 3.15f, 5, Paint.DARK);
        m.box(0, 10.2f, -3.3f, 0.85f, 0.7f, 0.15f, Paint.VISOR);
        pouch(m, 3.4f, 11.5f, -3.4f, 1.15f, 1.35f, 0.65f, Paint.ACCENT);
        pouch(m, -3.4f, 11.3f, -3.4f, 1.0f, 1.2f, 0.6f, Paint.ACCENT);
        roll(m, 11.2f, 3.6f, 3.6f, Paint.DARK);
    }

    private static void zoneArm(Mesh m, int side) {
        float x = side;
        m.shell(x, -0.75f, 0, 2.8f, 1.65f, 2.8f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 8.9f, 2.72f, 2.72f, 2.55f, 2.55f, 3.2f, Paint.CAMO);
        m.tube(x, 0, 1.2f, 1.9f, 2.82f, 2.82f, 2.82f, 2.82f, 3.2f, Paint.DARK);
        m.tube(x, 0, 5.0f, 8.4f, 2.82f, 2.82f, 2.72f, 2.72f, 3.2f, Paint.DARK);      // краги
        for (float y : new float[]{5.5f, 7.4f}) m.tube(x, 0, y, y + 0.45f, 2.92f, 2.92f, 2.9f, 2.9f, 3.2f, Paint.ACCENT);
        m.blob(x, 9.5f, 0, 2.6f, 1.15f, 2.6f, 4, Paint.DARK);
        m.box(x + side * 2.85f, 3.3f, 0, 0.25f, 1.2f, 1.3f, Paint.ACCENT);
    }

    private static void zoneLeg(Mesh m, int side) {
        m.tube(0, 0, -0.2f, 5.5f, 2.72f, 2.78f, 2.6f, 2.6f, 3, Paint.CAMO);
        m.tube(0, 0, 5.5f, 10.2f, 2.65f, 2.65f, 2.55f, 2.55f, 3, Paint.CAMO);
        pouch(m, side * 2.85f, 3.2f, 0, 0.6f, 1.6f, 1.5f, Paint.DARK);
        m.tube(0, 0, 2.0f, 2.5f, 2.82f, 2.86f, 2.82f, 2.86f, 3, Paint.DARK);
        m.blob(0, 5.9f, -2.7f, 1.9f, 1.8f, 0.7f, 4, Paint.DARK);
        m.blob(0, 5.9f, -3.3f, 1.1f, 1.0f, 0.25f, 3, Paint.VISOR);
        for (float y : new float[]{4.5f, 7.0f}) m.tube(0, 0, y, y + 0.4f, 2.8f, 2.8f, 2.8f, 2.8f, 3, Paint.ACCENT);
    }

    private static void zoneBoot(Mesh m) {
        m.tube(0, 0, 7.2f, 11.5f, 2.82f, 2.82f, 2.72f, 2.72f, 3.5f, Paint.ACCENT);
        m.blob(0, 11.1f, -0.8f, 2.8f, 1.25f, 3.65f, 3.5f, Paint.ACCENT);
        m.box(0, 12.15f, -0.6f, 2.85f, 0.4f, 3.65f, Paint.DARK);
        for (int i = 0; i < 4; i++) m.box(0, 7.8f + i * 0.7f, -2.95f, 1.2f, 0.15f, 0.12f, Paint.DARK);
        m.tube(0, 0, 7.0f, 7.7f, 2.98f, 2.98f, 2.98f, 2.98f, 3.5f, Paint.DARK);
    }

    /** Дозорный: глубокий капюшон и противогаз с панорамным стеклом. */
    private static void tunnelHead(Mesh m) {
        m.grow = 1;
        m.shell(0, -4, 0, 4.55f, 4.55f, 4.55f, 10, -90, 90, -180, 180, Paint.DARK);      // балаклава
        m.shell(0, -3.7f, -0.2f, 4.5f, 4.0f, 4.55f, 7, -75, 80, -146, -34, Paint.DARK);  // корпус маски
        m.lens(4.95f, 5.0f, -137, -43, -4.3f, 1.45f, 0, Paint.GLASS);
        m.lens(4.93f, 4.98f, -141, -39, -5.85f, 0.2f, 0, Paint.VISOR);
        m.lens(4.93f, 4.98f, -141, -39, -2.75f, 0.2f, 0, Paint.VISOR);
        m.box(0, -1.7f, -5.0f, 1.6f, 0.9f, 0.7f, Paint.DARK);
        m.blob(0, -0.9f, -6.1f, 1.6f, 1.6f, 0.9f, 4, Paint.VISOR);                       // фильтр
        m.blob(0, -0.9f, -7.0f, 1.05f, 1.05f, 0.18f, 2, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            m.blob(i * 2.5f, -1.5f, -4.8f, 0.7f, 0.7f, 0.5f, 2, Paint.VISOR);
            m.box(i * 4.4f, -3.6f, -2.6f, 0.25f, 0.3f, 1.8f, Paint.ACCENT);
        }
        // капюшон с отворотом
        m.dome(-4.1f, 5.45f, 58, 180, 5, Paint.CAMO);
        m.dome(-4.1f, 5.55f, 55, 63, 5, Paint.ACCENT);
    }

    private static void tunnelBody(Mesh m) {
        m.tube(0, 0, -0.3f, 11.9f, 5.05f, 3.05f, 4.85f, 2.9f, 4, Paint.CAMO);            // штормовка
        m.tube(0, 0, 10.5f, 14.6f, 4.95f, 3.05f, 5.35f, 3.55f, 4, Paint.CAMO);
        m.tube(0, 0.3f, -1.3f, 1.3f, 3.2f, 3.0f, 5.1f, 3.8f, 3, Paint.CAMO);             // пелерина капюшона
        // нагрудные накладки
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 2.15f, 3.6f, -3.35f, 1.8f, 1.9f, 0.4f, Paint.ACCENT);
            m.box(i * 2.15f, 6.7f, -3.3f, 1.6f, 0.95f, 0.35f, Paint.ACCENT);
            m.box(i * 3.0f, 1.1f, -3.45f, 0.5f, 1.3f, 0.22f, Paint.DARK);
            m.box(i * 3.0f, -0.35f, 0, 0.55f, 0.3f, 3.6f, Paint.DARK);
        }
        m.box(0, 3.6f, -3.7f, 0.45f, 0.35f, 0.15f, Paint.VISOR);
        m.box(0, 4.6f, 3.3f, 3.3f, 3.6f, 0.45f, Paint.ACCENT);
        m.tube(0, 0, 9.4f, 10.8f, 5.15f, 3.4f, 5.15f, 3.4f, 5, Paint.DARK);
        m.box(0, 10.1f, -3.55f, 1.0f, 0.85f, 0.15f, Paint.VISOR);
        // фонарь на поясе
        m.box(-3.7f, 11.2f, -3.95f, 0.7f, 0.2f, 0.7f, Paint.DARK);
        m.box(-3.7f, 12.2f, -3.95f, 0.5f, 0.8f, 0.5f, Paint.VISOR);
        m.matte = false;
        m.box(-3.7f, 12.2f, -4.48f, 0.3f, 0.55f, 0.06f, Paint.GLOW);
        m.matte = true;
        pouch(m, 3.0f, 11.6f, -3.75f, 1.3f, 1.4f, 0.65f, Paint.DARK);
        pouch(m, 0.5f, 11.4f, -3.65f, 0.9f, 1.15f, 0.55f, Paint.DARK);
    }

    private static void tunnelArm(Mesh m, int side) {
        float x = side;
        m.shell(x, -0.75f, 0, 2.85f, 1.7f, 2.85f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 8.9f, 2.8f, 2.8f, 2.6f, 2.6f, 3.2f, Paint.CAMO);
        for (int i = 0; i < 2; i++) // наплечники из покрышки
            m.shell(x + side * (0.3f + i * 0.2f), -0.1f + i * 1.5f, 0, 3.2f, 2.0f, 3.25f, 4, -90, -5, -180, 180, Paint.DARK);
        m.tube(x, 0, 5.0f, 8.0f, 2.9f, 2.9f, 2.8f, 2.8f, 4, Paint.VISOR);
        m.tube(x, 0, 8.1f, 9.1f, 2.85f, 2.85f, 2.85f, 2.85f, 3.2f, Paint.ACCENT);
        m.blob(x, 9.6f, 0, 2.65f, 1.15f, 2.65f, 4, Paint.DARK);
    }

    private static void tunnelLeg(Mesh m, int side) {
        m.tube(0, 0, -0.2f, 5.5f, 2.75f, 2.8f, 2.62f, 2.62f, 3, Paint.CAMO);
        m.tube(0, 0, 5.5f, 10.2f, 2.68f, 2.68f, 2.58f, 2.58f, 3, Paint.CAMO);
        pouch(m, side * 2.85f, 3.0f, 0, 0.6f, 1.6f, 1.5f, Paint.DARK);
        m.blob(0, 5.9f, -2.75f, 1.9f, 1.7f, 0.7f, 4, Paint.ACCENT);
        for (float y : new float[]{4.6f, 7.0f}) m.tube(0, 0, y, y + 0.4f, 2.82f, 2.82f, 2.82f, 2.82f, 3, Paint.DARK);
    }

    private static void tunnelBoot(Mesh m) {
        m.tube(0, 0, 6.8f, 11.5f, 2.85f, 2.85f, 2.72f, 2.72f, 3.5f, Paint.DARK);
        m.blob(0, 11.1f, -0.8f, 2.8f, 1.3f, 3.7f, 3.5f, Paint.DARK);
        m.box(0, 12.15f, -0.6f, 2.85f, 0.4f, 3.65f, Paint.DARK);
        for (int i = 0; i < 4; i++) m.box(0, 7.5f + i * 0.75f, -2.98f, 1.2f, 0.14f, 0.12f, Paint.ACCENT);
        m.tube(0, 0, 6.6f, 7.3f, 3.0f, 3.0f, 3.0f, 3.0f, 3.5f, Paint.ACCENT);
    }

    private static void newBody(Mesh m, ArmorSet s) {
        if (Kits.has(s.chest)) {
            if (s == ArmorSet.VDV) Kits.vdvBody(m);
            else Kits.body(m, s.chest);
            return;
        }
        if (s.chest == Chest.EOD) {
            m.tube(0, 0, 0, 11.8f, 5.8f, 4, 5.3f, 3.7f, 5, Paint.CAMO);
            for (int i = 0; i < 2; i++) m.tube(0, 0.8f, -3.6f + i * 1.8f, -1.6f + i * 1.8f, 6 + i * 0.5f, 5.4f, 6.4f + i * 0.5f, 5.6f, 4, Paint.CAMO);
            m.box(0, 4.3f, -4.5f, 4.4f, 3.6f, 0.9f, Paint.CAMO);
            m.box(0, 2.3f, -5.5f, 2.6f, 1.1f, 0.3f, Paint.ACCENT);
            m.tube(0, 0, 8.6f, 9.8f, 5.9f, 4.2f, 5.9f, 4.2f, 6, Paint.DARK);
            m.box(0, 13, -4, 3, 3.6f, 0.8f, Paint.CAMO);
            m.box(0, 4.5f, 4.8f, 3.6f, 3.8f, 1.2f, Paint.ACCENT);
            return;
        }
        if (s.chest == Chest.ZONE) {
            zoneBody(m);
            return;
        }
        if (s.chest == Chest.TUNNEL) {
            tunnelBody(m);
            return;
        }
        if (s.chest == Chest.FIRE) {
            m.tube(0, 0, -0.3f, 11.9f, 5.2f, 3.3f, 5.0f, 3.2f, 4, Paint.CAMO);
            collar(m, 1.6f);
            for (float y : new float[]{3.4f, 9.2f}) {
                m.tube(0, 0, y, y + 1.1f, 5.3f, 3.45f, 5.3f, 3.45f, 4, Paint.ACCENT);
                m.matte = false;                                        // светоотражающая полоса пожарного
                m.tube(0, 0, y + 0.4f, y + 0.7f, 5.34f, 3.49f, 5.34f, 3.49f, 4, Paint.GLOW);
                m.matte = true;
            }
            m.box(0, 6.5f, -3.4f, 0.2f, 4.5f, 0.15f, Paint.DARK);
            m.box(0, 5.5f, 3.5f, 3.6f, 4.8f, 0.3f, Paint.DARK);
            m.caps = true;
            m.tube(0, 5.0f, 0.8f, 10.2f, 1.8f, 1.7f, 1.8f, 1.7f, 2, Paint.VISOR);
            m.tube(0, 5.0f, 10.2f, 11.3f, 0.6f, 0.6f, 0.6f, 0.6f, 2, Paint.DARK);
            m.caps = false;
            for (int i = -1; i <= 1; i += 2) m.box(i * 2.6f, 3.5f, -3.55f, 0.55f, 3.6f, 0.2f, Paint.DARK);
            return;
        }
        boolean air = sealed(s);
        float w = air ? 5.4f : 5.1f;
        m.tube(0, 0, -0.3f, 11.9f, w, 3.3f, w - 0.2f, 3.1f, 4, Paint.CAMO);
        if (s.chest == Chest.CHEM) {
            m.box(0, 5.5f, -3.4f, 0.25f, 5.5f, 0.15f, Paint.DARK);
            m.tube(0, 0, 8.8f, 9.6f, 5.3f, 3.4f, 5.3f, 3.4f, 5, Paint.ACCENT);
        } else if (s.chest == Chest.RAD) {
            m.box(0, 5.8f, -3.42f, 0.35f, 5.8f, 0.12f, Paint.ACCENT);
            for (int i = -1; i <= 1; i += 2) { m.box(i * 5.35f, 6, 0, 0.12f, 6, 0.35f, Paint.ACCENT); m.box(i * 3, -0.45f, 0, 0.35f, 0.15f, 3.3f, Paint.ACCENT); }
        } else {
            plates(m, 4.3f, 1.2f, 8.5f, Paint.DARK); shoulders(m); collar(m, 1.8f);
            for (int i = -1; i <= 1; i++) pouch(m, i * 2.8f, 9, -4.2f, 1.2f, 1.6f, 0.9f, Paint.ACCENT);
            m.box(-2.4f, 3.5f, -4.4f, 0.5f, 1.3f, 0.5f, Paint.GLOW);
        }
    }

    private static void ruck(Mesh m, float w, float top, float bot, float d, Paint p) {
        float y = (top + bot) / 2, h = (bot - top) / 2, z = m.back + d - 0.25f, rear = z + d;
        m.box(0, y, z, w, h, d, p);
        m.blob(0, top, z + 0.2f, w * 1.06f, 1.5f, d * 1.1f, 5, p);
        m.blob(0, bot + 0.6f, z, w * 1.05f, 1.4f, 1.5f, 3, Paint.ACCENT);
        m.box(0, y + h * 0.45f, rear + 0.6f, w * 0.75f, h * 0.38f, 0.8f, p);
        for (int k = 0; k < 3; k++) m.box(0, y - h * 0.55f + k * 1.4f, rear + 0.05f, w * 0.8f, 0.18f, 0.12f, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * (w + 0.8f), y + h * 0.35f, z, 1, h * 0.48f, d * 0.75f, p);
            m.box(i * (w + 0.8f), y - h * 0.12f, z, 1.08f, 0.3f, d * 0.8f, Paint.ACCENT);
            m.box(i * w * 0.5f, y - h * 0.3f, rear + 0.2f, 0.3f, h * 0.7f, 0.15f, Paint.DARK);
            m.box(i * w * 0.5f, y - h * 0.1f, rear + 0.4f, 0.5f, 0.4f, 0.15f, Paint.ACCENT);
            m.box(i * 3, 3.2f, -m.back - 0.1f, 0.6f, 3.4f, 0.2f, Paint.DARK);
            m.box(i * 3, -0.25f, 0, 0.6f, 0.25f, m.back + 0.4f, Paint.DARK);
        }
    }

    private static void lid(Mesh m, float y, float rx, float rz, float n) {
        m.caps = true;
        m.tube(0, 0, y - 0.05f, y, rx, rz, rx, rz, n, Paint.DARK);
        m.caps = false;
    }

    public static void head(Mesh m, ArmorSet s) {
        m.matte = true;
        m.caps = false;
        Head h = s.head;
        m.grow = 1.16f;
        if (h == Head.COMBAT || h == Head.NVG || h == Head.RATNIK || h == Head.RIOT || h == Head.TUNNEL)
            m.shell(0, -4, 0, 3.66f, 3.78f, 3.76f, 16, -12, 90, -8, 188, Paint.DARK);
        if (h == Head.SSH || h == Head.STAHL || h == Head.COMBAT || h == Head.NVG || h == Head.RATNIK || h == Head.RIOT || h == Head.TUNNEL || h == Head.TANKER)
            m.shell(0, -4, 0, 3.53f, 3.53f, 3.53f, 14, -90, -9, -180, 180, Paint.DARK);
        if (h == Head.CAP) lid(m, -6.2f, 4.6f, 4.65f, 5);
        if (h == Head.PEAKED) lid(m, -6.1f, 4.5f, 4.55f, 5);
        if (h == Head.TANKER) lid(m, -4.6f, 4.8f, 4.9f, 4);
        if (h == Head.SSH) lid(m, -5, 5.1f, 5.3f, 2.6f);
        if (h == Head.STAHL) lid(m, -5.1f, 5, 5.2f, 3);
        if (h == Head.COMBAT || h == Head.NVG) lid(m, -4.9f, 4.9f, 5.1f, 3.8f);
        if (h == Head.RATNIK) lid(m, -4.8f, 5.1f, 5.3f, 3.2f);
        if (h == Head.EOD || h.compareTo(Head.EOD) > 0) {
            newHead(m, s);
        } else if (h == Head.SSH) {
            m.shell(0, -5, 0, 5.1f, 4.9f, 5.3f, 2.6f, -90, 0, -180, 180, Paint.VISOR);
            m.tube(0, 0, -5, -3.9f, 5.1f, 5.3f, 5.8f, 6, 2.6f, Paint.VISOR);
            m.star(0, -6.9f, -5.05f, 1.15f, Paint.GLOW);
            for (int i = -1; i <= 1; i += 2) m.box(i * 4.55f, -2.4f, -1, 0.12f, 2.6f, 0.3f, Paint.ACCENT);
        } else if (h == Head.STAHL) {
            m.shell(0, -5.1f, 0, 5, 4.6f, 5.2f, 3, -90, 0, -180, 180, Paint.VISOR);
            m.tube(0, 0, -5.1f, -3.6f, 5, 5.2f, 5.7f, 6.1f, 3, Paint.VISOR);
            m.shell(0, -3.75f, 0, 5.68f, 2.6f, 6.08f, 3, 0, 75, -5, 185, Paint.VISOR);
            for (int i = -1; i <= 1; i += 2) {
                m.blob(i * 5.15f, -5.6f, -1, 0.4f, 0.4f, 0.4f, 2, Paint.DARK);
                m.box(i * 4.55f, -2.45f, -1, 0.12f, 2.65f, 0.3f, Paint.ACCENT);
            }
        } else if (h == Head.PILOTKA) {
            section(m, -5.2f, 0.5f, 0.2f, -9.4f, -4.0f, 3.8f, 1.4f, -10.3f);
            section(m, -4.0f, 3.8f, 1.4f, -10.3f, -1.0f, 4.5f, 1.7f, -9.9f);
            section(m, -1.0f, 4.5f, 1.7f, -9.9f, 2.0f, 4.5f, 1.7f, -10.1f);
            section(m, 2.0f, 4.5f, 1.7f, -10.1f, 4.2f, 3.8f, 1.3f, -10.9f);
            section(m, 4.2f, 3.8f, 1.3f, -10.9f, 5.4f, 0.5f, 0.2f, -9.6f);
            m.star(0, -8.1f, -5.05f, 1.1f, Paint.GLOW);
        } else if (h == Head.PEAKED) {
            if (s == ArmorSet.POLICE) m.blob(0, -8.7f, -5.15f, 0.75f, 0.9f, 0.2f, 2.5f, Paint.GLOW);
            m.tube(0, 0, -7.8f, -6.1f, 4.5f, 4.55f, 4.5f, 4.55f, 5, Paint.VISOR);
            m.tube(0, 0, -10, -7.8f, 5.6f, 5.8f, 4.5f, 4.55f, 3, Paint.CAMO);
            m.shell(0, -10, 0, 5.6f, 0.7f, 5.8f, 3, -90, 0, -180, 180, Paint.CAMO);
            m.box(0, -5.9f, -5.4f, 3.6f, 0.2f, 1.4f, Paint.DARK);
            m.box(0, -6.5f, -4.7f, 3.6f, 0.2f, 0.15f, Paint.GLOW);
            m.blob(0, -8.7f, -5.1f, 0.6f, 0.6f, 0.2f, 2, Paint.GLOW);
        } else if (h == Head.JUGG) {
            m.shell(0, -5, 0, 5.6f, 5.2f, 5.8f, 2.8f, -90, 8, -180, 180, Paint.CAMO);
            m.tube(0, 0, -5.2f, -4.3f, 6, 6.2f, 6.1f, 6.3f, 3, Paint.DARK);
            m.box(0, -2, -5.3f, 4.3f, 2.5f, 0.6f, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) m.box(i * 4.55f, -2, -2.4f, 0.55f, 2.5f, 3.1f, Paint.CAMO);
            for (int i = -3; i <= 3; i++) m.box(i * 1.15f, -2, -6, 0.32f, 2.2f, 0.18f, Paint.VISOR);
            m.blob(0, -0.8f, 0.8f, 5, 2.8f, 5, 5, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) m.box(i * 5.6f, -3, 0, 0.9f, 2.4f, 2.2f, Paint.ACCENT);
            m.box(3.8f, -9.4f, -1, 0.9f, 0.8f, 1.6f, Paint.DARK);
        } else if (h == Head.CAP) {
            m.tube(0, 0, -8.6f, -6.2f, 4.45f, 4.5f, 4.6f, 4.65f, 5, Paint.CAMO);
            m.shell(0, -8.6f, 0, 4.45f, 0.8f, 4.5f, 5, -90, 0, -180, 180, Paint.CAMO);
            m.box(0, -6.3f, -5.6f, 3.4f, 0.22f, 1.5f, Paint.CAMO);
            m.tube(0, 0, -6.7f, -6.2f, 4.65f, 4.7f, 4.65f, 4.7f, 5, Paint.ACCENT);
            m.blob(0, -7.6f, -4.65f, 0.55f, 0.55f, 0.15f, 2, Paint.DARK);
        } else if (h == Head.COMBAT || h == Head.NVG) {
            m.shell(0, -4.9f, 0, 4.9f, 4.3f, 5.1f, 3.8f, -90, 0, -180, 180, Paint.CAMO);
            m.shell(0, -4.9f, 0, 4.9f, 3.4f, 5.1f, 3.8f, 0, 50, 35, 145, Paint.CAMO);
            m.tube(0, 0, -5.05f, -4.65f, 5, 5.2f, 5, 5.2f, 3.8f, Paint.DARK);
            m.box(0, -7.4f, -4.9f, 0.9f, 0.8f, 0.35f, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) {
                m.box(i * 4.95f, -5.6f, 0, 0.25f, 0.45f, 3, Paint.DARK);
                m.box(i * 4.7f, -3.3f, 0.2f, 0.8f, 1.7f, 1.4f, Paint.ACCENT);
                m.box(i * 5.45f, -3.3f, 0.2f, 0.25f, 1.1f, 0.9f, Paint.DARK);
                m.tube(i * 4.4f, -1.15f, -3, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 2, Paint.DARK);
                m.box(i * 2.2f, -9, 0, 0.7f, 0.25f, 2.4f, Paint.ACCENT);
            }
            // штанга микрофона идёт от наушника, а не висит отдельно
            m.sweep(new float[][]{{4.75f, -2.2f, -0.9f}, {4.65f, -0.8f, -2}, {4.6f, -0.8f, -4.6f}}, 0.2f, false, true, 6, Paint.DARK);
            m.box(0, -0.2f, 0, 4.2f, 0.3f, 1, Paint.DARK);
            m.box(0, -5.6f, 5.2f, 2, 1.2f, 0.6f, Paint.ACCENT);
            if (h == Head.NVG) m.box(0, -8.2f, -5.5f, 0.5f, 1, 0.5f, Paint.DARK);
        } else if (h == Head.RATNIK) {
            m.shell(0, -4.8f, 0, 5.1f, 4.7f, 5.3f, 3.2f, -90, 0, -180, 180, Paint.CAMO);
            m.shell(0, -4.8f, 0, 5.1f, 4.2f, 5.3f, 3.2f, 0, 40, -10, 190, Paint.CAMO);
            m.tube(0, 0, -5, -4.55f, 5.2f, 5.4f, 5.25f, 5.45f, 3.2f, Paint.ACCENT);
            for (int i = -1; i <= 1; i += 2) {
                m.box(i * 4.65f, -2.2f, -1.2f, 0.2f, 2.2f, 0.35f, Paint.DARK);
            }
            m.box(0, -0.05f, -1.2f, 4.75f, 0.3f, 0.45f, Paint.DARK);
        } else if (h == Head.TANKER) {
            m.shell(0, -4.6f, 0, 4.8f, 4.6f, 4.9f, 4, -90, 0, -180, 180, Paint.CAMO);
            for (int i = -2; i <= 2; i++) m.box(i * 1.8f, -8.8f - (2 - Math.abs(i)) * 0.15f, 0, 0.6f, 0.55f, 4, Paint.ACCENT);
            for (int i = -1; i <= 1; i += 2) {
                m.blob(i * 4.8f, -3.4f, 0, 1.1f, 2.4f, 2.1f, 4, Paint.DARK);
                m.blob(i * 5.75f, -3.4f, 0, 0.3f, 1.4f, 1.3f, 3, Paint.ACCENT);
            }
            m.shell(0, -4.6f, 0, 4.8f, 4.2f, 4.9f, 4, 0, 45, 0, 180, Paint.CAMO);
            m.box(3, -0.8f, -4.8f, 0.7f, 0.5f, 0.5f, Paint.ACCENT);
            m.sweep(new float[][]{{4.9f, -2.2f, -0.8f}, {4.7f, -0.8f, -3.6f}, {3.4f, -0.8f, -4.8f}}, 0.17f, false, true, 6, Paint.DARK);
        } else if (h == Head.HOOD) {
            m.grow = 1;
            m.dome(-4, 5.05f, 50, 180, 7, Paint.CAMO);
            m.dome(-4, 5.12f, 48, 54, 7, Paint.ACCENT);
            m.shell(0, -4, 0, 4.62f, 4.62f, 4.62f, 12, 10, 75, -145, -35, Paint.CAMO); // лицевая сетка
            if (s.chest == Chest.GHILLIE) {
                cloak(m, 0, 0.1f, -9.4f, -8.6f, 2.6f, 2.6f, 2, 12, 2.0f, 2);
                cloak(m, 0, 0, -8.6f, -1.2f, 5.1f, 5.1f, 6, 26, 2.4f, 6);
            }
        } else if (h == Head.RIOT) {
            m.shell(0, -4.6f, 0, 5.1f, 4.9f, 5.2f, 3.5f, -90, -18, -180, 180, Paint.CAMO);
            m.shell(0, -4.6f, 0, 5.1f, 4.9f, 5.2f, 3.5f, -18, 25, -5, 185, Paint.CAMO);
            m.lens(5.7f, 5.95f, -150, -30, -3.9f, 2.5f, 0, Paint.GLASS);
            m.lens(5.75f, 6, -150, -30, -1.4f, 0.18f, 0, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) m.box(i * 5.0f, -3.6f, -3.55f, 0.22f, 2.3f, 0.3f, Paint.DARK); // боковины рамки
            m.tube(0, 0, -6.1f, -5.4f, 5.4f, 5.5f, 5.4f, 5.5f, 3.5f, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) m.blob(i * 5.3f, -5.7f, 0, 0.5f, 0.8f, 0.8f, 2, Paint.DARK);
        } else if (h == Head.MASK) {
            m.shell(0, -4, 0, 4.4f, 4.4f, 4.4f, 9, -90, -15, -180, 180, Paint.DARK);
            m.shell(0, -4, 0, 4.4f, 4.4f, 4.4f, 9, 15, 90, -180, 180, Paint.DARK);
            m.shell(0, -4, 0, 4.4f, 4.4f, 4.4f, 9, -15, 15, -55, 235, Paint.DARK);
            m.blob(0, -1.7f, -4.4f, 1.9f, 1.4f, 0.8f, 3, Paint.ACCENT);
            for (int i = -1; i <= 1; i += 2) m.blob(i * 2.1f, -1.2f, -4.6f, 1, 1, 0.8f, 2.5f, Paint.DARK);
            m.box(4.7f, -3.8f, 0, 0.6f, 1.5f, 1.3f, Paint.DARK);
        } else if (h == Head.AGENT) {
            for (int i = -1; i <= 1; i += 2) {
                m.lens(4.45f, 4.55f, i < 0 ? -128 : -86, i < 0 ? -94 : -52, -4, 0.75f, 0, Paint.VISOR);
                m.lens(4.38f, 4.48f, i < 0 ? -130 : -88, i < 0 ? -92 : -50, -4, 0.92f, 0, Paint.DARK);
                m.box(i * 4.2f, -4.3f, -2, 0.12f, 0.18f, 2.4f, Paint.DARK);
            }
            m.box(0, -4.4f, -4.35f, 0.6f, 0.12f, 0.12f, Paint.DARK);
            m.blob(4.3f, -3.4f, 0.3f, 0.4f, 0.5f, 0.5f, 2, Paint.DARK);
            m.tube(4.2f, 1, -3, 0.5f, 0.12f, 0.12f, 0.12f, 0.12f, 2, Paint.DARK);
        }
        armyHelmet(m, s);
    }

    public static void body(Mesh m, ArmorSet s) {
        m.matte = true;
        m.caps = true;
        Chest c = s.chest;
        m.back = s.chest == Chest.CARRIER ? 4.8f : c == Chest.ZONE || c == Chest.TUNNEL ? 4.3f : c == Chest.JUGG ? 4.5f : 3;
        if (s == ArmorSet.POLICE) {
            for (int i = -1; i <= 1; i += 2) m.box(0, 5, i * 3.35f, 3.9f, 3.9f, 0.45f, Paint.DARK);
            m.box(-2.3f, 2.7f, -3.9f, 0.7f, 0.75f, 0.15f, Paint.GLOW);
            m.blob(-2.3f, 3.5f, -3.9f, 0.5f, 0.5f, 0.15f, 2, Paint.GLOW);
            m.box(2.3f, 2.3f, -3.9f, 1.1f, 0.22f, 0.1f, Paint.GLOW);
            m.tube(0, 0, 9.4f, 10.8f, 5.15f, 3.35f, 5.15f, 3.35f, 5, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) m.box(i * 2.3f, 10.2f, -3.7f, 0.8f, 1, 0.45f, Paint.DARK);
            m.box(-5.2f, 11.4f, 0, 0.7f, 1.7f, 1.2f, Paint.DARK);
            m.box(3.2f, 1, -4.1f, 0.7f, 1.1f, 0.45f, Paint.ACCENT);
        }
        if (c == Chest.EOD || c.compareTo(Chest.EOD) > 0) { newBody(m, s); return; }
        m.tube(0, 0, -0.3f, 4.5f, 4.85f, 2.85f, 4.95f, 2.95f, 3.2f, Paint.CAMO);
        m.tube(0, 0, 4.5f, 11.9f, 4.95f, 2.95f, 4.7f, 2.75f, 3.2f, Paint.CAMO);
        m.shell(0, -0.25f, 0, 4.85f, 0.75f, 2.85f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(0, 0, -0.6f, 0.6f, 2.2f, 2.2f, 2.4f, 2.4f, 4, Paint.CAMO);
        if (c == Chest.RKKA || c == Chest.WEHR) {
            boolean ger = c == Chest.WEHR;
            m.tube(0, 0, -1.2f, 0.2f, 2.6f, 2.6f, 2.8f, 2.7f, 4, ger ? Paint.VISOR : Paint.CAMO);
            for (int i = 0; i < 5; i++) m.blob(0, 1 + i * 1.6f, -3.1f, 0.25f, 0.25f, 0.15f, 2, ger ? Paint.GLOW : Paint.DARK);
            for (int i = -1; i <= 1; i += 2) {
                m.box(i * 2.4f, 2.9f, -3.05f, 1.35f, 1.25f, 0.18f, Paint.CAMO);
                m.box(i * 2.4f, 1.7f, -3.2f, 1.45f, 0.4f, 0.2f, Paint.CAMO);
                m.box(i * 3.2f, -0.45f, 0, 1.4f, 0.2f, 0.75f, ger ? Paint.VISOR : Paint.GLOW);
                m.box(i * 1.4f, -0.1f, -2.9f, 0.7f, 0.45f, 0.25f, ger ? Paint.GLOW : Paint.VISOR);
                m.box(i * 2.9f, 4.4f, -3.25f, 0.35f, 4.4f, 0.12f, Paint.ACCENT);
                m.box(i * 2.9f, 4.4f, 3.25f, 0.35f, 4.4f, 0.12f, Paint.ACCENT);
                if (ger) for (int k = 0; k < 3; k++) m.box(i * (1.5f + k * 1.15f), 8.5f, -3.55f, 0.5f, 1.05f, 0.55f, Paint.DARK);
                else m.box(i * 2.8f, 8.9f, -3.55f, 1.2f, 1, 0.6f, Paint.ACCENT);
            }
            m.tube(0, 0, 8.9f, 10.1f, 5.1f, 3.1f, 5.1f, 3.1f, 9, Paint.ACCENT);
            m.box(0, 9.5f, -3.3f, 0.9f, 0.7f, 0.2f, Paint.GLOW);
            if (ger) {
                m.tube(2.5f, 3.9f, 6.5f, 11, 1.1f, 1.1f, 1.1f, 1.1f, 2, Paint.VISOR);
                m.box(-2.2f, 9.6f, 3.9f, 1.8f, 1.6f, 0.9f, Paint.CAMO);
            } else {
                m.blob(3, 9.8f, 3.6f, 1.4f, 1.7f, 0.9f, 3, Paint.VISOR);
            }
        } else if (c == Chest.UNIFORM) {
            m.box(0, 5.6f, -3, 0.45f, 5.6f, 0.12f, Paint.CAMO);
            for (int i = 0; i < 5; i++) m.blob(0, 1.6f + i * 2.1f, -3.16f, 0.22f, 0.22f, 0.08f, 2, Paint.DARK);
            for (int i = -1; i <= 1; i += 2) {
                m.box(i * 2.4f, 4.1f, -3, 1.45f, 1.5f, 0.14f, Paint.CAMO);
                m.box(i * 2.4f, 2.6f, -3.12f, 1.55f, 0.42f, 0.16f, Paint.CAMO);
                m.box(i * 2.4f, 3.05f, -3.2f, 1.55f, 0.07f, 0.08f, Paint.ACCENT);
                m.box(i * 2.5f, 9.4f, -2.95f, 1.6f, 1.4f, 0.14f, Paint.CAMO);
                m.box(i * 2.5f, 8.05f, -3.06f, 1.7f, 0.38f, 0.15f, Paint.CAMO);
                m.box(i * 2.5f, 8.5f, -3.14f, 1.7f, 0.07f, 0.08f, Paint.ACCENT);
                m.box(i * 1.5f, 0.35f, -3.05f, 1.15f, 0.55f, 0.2f, Paint.CAMO);
                m.box(i * 3.4f, -0.45f, 0, 1.3f, 0.18f, 0.8f, Paint.CAMO);
            }
            m.tube(0, 0, -1.3f, 0.1f, 2.7f, 2.6f, 2.5f, 2.4f, 4, Paint.CAMO);
            m.tube(0, 0, 11.2f, 11.9f, 4.8f, 2.85f, 4.8f, 2.85f, 3.2f, Paint.ACCENT);
            if (m.lod > 0.6f) {
                m.box(0, 11.55f, -3.0f, 0.75f, 0.5f, 0.14f, Paint.DARK);                   // пряжка ремня
                m.box(0, 11.55f, -3.17f, 0.4f, 0.22f, 0.05f, Paint.ACCENT);
                for (int i = -1; i <= 1; i += 2) m.blob(i * 2.4f, 2.7f, -3.34f, 0.2f, 0.2f, 0.09f, 2, Paint.DARK);
            }
        } else if (c == Chest.CARRIER) {
            m.sx = 1.08f; m.sz = 1.13f; vest(m, s); m.sx = 1; m.sz = 1;
            if (m.lod > 0.6f) carrierDetails(m);
        } else if (c == Chest.GHILLIE) {
            cloak(m, 0, 0, -0.8f, 1, 5.4f, 3.25f, 3, 34, 3.6f);
            cloak(m, 0, 0, 1, 10.5f, 5.0f, 3.2f, 9, 30, 3.0f);
            cloak(m, 0, 0, 7.4f, 11, 4.9f, 3.15f, 3, 26, 3.2f);
        } else if (c == Chest.SUIT) {
            m.out = 0.55f;
            m.box(0, 2.8f, -2.4f, 1.4f, 2.8f, 0.1f, Paint.GLOW);
            m.blob(0, 0.8f, -2.65f, 0.5f, 0.5f, 0.18f, 3, Paint.ACCENT);
            m.box(0, 4, -2.6f, 0.42f, 2.7f, 0.12f, Paint.ACCENT);
            for (int i = -1; i <= 1; i += 2) {
                m.box(i * 1.6f, 2.2f, -2.55f, 0.45f, 2.3f, 0.2f, Paint.CAMO);
                m.box(i * 2.6f, 9, -2.45f, 0.9f, 0.15f, 0.12f, Paint.DARK);
            }
            for (int i = 0; i < 2; i++) m.blob(0, 7.6f + i * 1.8f, -2.45f, 0.28f, 0.28f, 0.15f, 2, Paint.DARK);
            m.out = 0;
        } else {
            heavyBody(m, c == Chest.JUGG);
        }
    }

    /** Снаряжение на спине отдельной частью: под надетым рюкзаком оно не рисуется. */
    public static void back(Mesh m, ArmorSet s) {
        m.matte = true;
        m.caps = true;
        if (Kits.has(s.chest)) {
            Kits.back(m, s.chest);
        } else if (s.chest == Chest.CARRIER) {
            m.back = 4.8f;
            m.sx = 1.08f; m.sz = 1.13f; armyBack(m, s); m.sx = 1; m.sz = 1;
        }
    }

    /** Спина и пояс: по ним армии различаются с первого взгляда. */
    private static void armyBack(Mesh m, ArmorSet s) {
        switch (s) {
            case NATO -> {                                               // гидратор со шлангом и рация с антенной
                pouch(m, 1.2f, 4.6f, 5.2f, 2.2f, 3.8f, 0.7f, Paint.CAMO);
                m.sweep(new float[][]{{2.2f, 1, 5.6f}, {3, -0.9f, 2}, {3, -0.9f, -2}, {2.6f, 1.5f, -4.8f}}, 0.22f, false, true, 6, Paint.DARK);
                pouch(m, -2.8f, 4, 5.2f, 1.2f, 2.6f, 0.8f, Paint.DARK);
                m.sweep(new float[][]{{-3, 1.5f, 5.6f}, {-3.4f, -3, 6}, {-3.6f, -7, 6.4f}}, 0.2f, false, true, 6, Paint.DARK);
            }
            case US_MARINE -> {                                          // штурмовой рюкзак и сумка сброса
                pouch(m, 0, 5, 5.9f, 3.6f, 4.3f, 1.4f, Paint.CAMO);
                for (int i = 0; i < 3; i++) m.box(0, 4 + i * 1.7f, 7.35f, 3.1f, 0.3f, 0.12f, Paint.ACCENT);
                m.blob(4, 11, 4.4f, 1.4f, 2, 1.2f, 3, Paint.ACCENT);
            }
            case BRITISH -> {                                            // два высоких боковых подсумка
                for (int i = -1; i <= 1; i += 2) pouch(m, i * 2.5f, 5.8f, 5.5f, 1.6f, 3.8f, 1.1f, Paint.CAMO);
                for (int i = -1; i <= 1; i += 2) pouch(m, i * 5.4f, 10.4f, 1, 0.8f, 1.5f, 1.6f, Paint.ACCENT);
            }
            case GERMAN -> {                                             // широкий плоский ранец со скаткой сверху
                pouch(m, 0, 5.4f, 5.4f, 4.2f, 3.4f, 0.9f, Paint.CAMO);
                roll(m, 0.9f, 5.6f, 4, Paint.ACCENT);
                for (int i = -1; i <= 1; i += 2) m.box(i * 2.2f, 5.4f, 6.35f, 0.3f, 3.5f, 0.1f, Paint.DARK);
            }
            case FRENCH -> {                                             // блок связи и скатка на пояснице
                pouch(m, 0, 3.4f, 5.3f, 2.2f, 2.2f, 0.7f, Paint.DARK);
                roll(m, 9.8f, 5.6f, 4, Paint.CAMO);
            }
            case RU_EMR -> {                                             // сухарная сумка, фляга и лопатка
                pouch(m, 0.8f, 10, 5.4f, 2.8f, 1.9f, 1.2f, Paint.CAMO);
                m.blob(-3.4f, 10.4f, 5, 1.2f, 1.8f, 1, 3, Paint.ACCENT);
                m.box(-3, 5, 4.9f, 1.1f, 2.2f, 0.35f, Paint.DARK);
            }
            case UA_MM14 -> roll(m, 10.8f, 5.6f, 4.6f, Paint.ACCENT);     // коврик
            default -> { }
        }
    }

    private static void armyHelmet(Mesh m, ArmorSet s) {
        switch (s) {
            case NATO -> m.box(0, -9.5f, 1.6f, 0.8f, 0.35f, 1, Paint.ACCENT);             // маячок на макушке
            case BRITISH -> cloak(m, 0, 0, -8.3f, -6.6f, 4.45f, 4.65f, 1, 22, 1.5f, 3.8f); // лоскуты маскировки
            case GERMAN -> m.tube(0, 0, -6.9f, -6.2f, 5.25f, 5.45f, 5.25f, 5.45f, 3.2f, Paint.ACCENT);
            case FRENCH -> {
                m.box(5.6f, -6, -1.2f, 0.55f, 0.75f, 1.4f, Paint.DARK);                  // боковой фонарь
                m.box(0, -7, -5.45f, 2.9f, 0.75f, 0.3f, Paint.VISOR);                    // очки на каске
            }
            case RU_EMR -> {                                             // ленты чехла, прижаты к куполу
                for (int i = -1; i <= 1; i += 2) coverBand(m, i * 2.1f, true);
                coverBand(m, 0, false);
            }
            case UA_MM14 -> {
                for (int i = -1; i <= 1; i += 2) m.blob(i * 5.5f, -3.2f, 0.2f, 0.8f, 1.9f, 1.7f, 3, Paint.DARK); // активные наушники
            }
            default -> { }
        }
    }

    /** Тонкая лента по поверхности каски «Ратника»: along = спереди назад, at = смещение вбок или вперёд. */
    private static void coverBand(Mesh m, float at, boolean along) {
        float rx = 5.1f, ry = 4.7f, rz = 5.3f, n = 3.2f;
        float side = (float) Math.pow(Math.abs(at) / (along ? rx : rz), n);
        float end = (along ? rz : rx) * (float) Math.pow(1 - side, 1 / n);
        float[][] points = new float[25][];
        for (int i = 0; i < points.length; i++) {
            float t = (float) -Math.cos(Math.PI * i / (points.length - 1));       // у краёв точки гуще
            float run = t * end * 0.995f;
            float rest = 1 - side - (float) Math.pow(Math.abs(run) / (along ? rz : rx), n);
            float y = -4.8f - ry * (float) Math.pow(Math.max(0, rest), 1 / n) - 0.02f;
            points[i] = along ? new float[]{at, y, run} : new float[]{run, y, at};
        }
        m.sweep(points, 0.13f, false, true, 6, Paint.CAMO);
    }

    /** Трубка гидратора и поясной подсумок. */
    private static void carrierDetails(Mesh m) {
        m.sweep(new float[][]{{2.6f, 0.6f, 4.2f}, {3.1f, -1.0f, 0}, {3.5f, 0.6f, -4.3f}, {4.4f, 5.5f, -4.4f}},
                0.22f, false, true, 6, Paint.DARK);
        m.box(3.6f, 1.4f, -4.55f, 0.35f, 0.3f, 0.2f, Paint.ACCENT);                          // зажим трубки
        m.box(-5.5f, 10.4f, -0.2f, 0.55f, 1.2f, 1.2f, Paint.CAMO);
        m.box(-5.7f, 9.5f, -0.2f, 0.55f, 0.35f, 1.3f, Paint.ACCENT);
    }

    private static void vest(Mesh m, ArmorSet s) {
        if (s == ArmorSet.NATO) {
            plates(m, 4.4f, 0.8f, 9, Paint.ACCENT); mags(m, 3, 7, 1.9f); radio(m, -1); straps(m, 1);
        } else if (s == ArmorSet.RU_EMR) {
            plates(m, 5, 0.4f, 10.4f, Paint.CAMO); collar(m, 2.2f); shoulders(m); mags(m, 2, 6.6f, 2.3f);
            m.blob(-3.9f, 8, -4.7f, 1.2f, 1.5f, 1, 3, Paint.CAMO); m.blob(3.9f, 8, -4.7f, 1.2f, 1.5f, 1, 3, Paint.CAMO); flap(m, 3);
        } else if (s == ArmorSet.UA_MM14) {
            plates(m, 4.6f, 1, 9.8f, Paint.CAMO); mags(m, 4, 7.2f, 1.8f); shoulders(m); straps(m, 1);
            m.box(0, 2.6f, -4.5f, 2.6f, 1, 0.35f, Paint.CAMO); m.box(4.4f, 3.5f, -3.9f, 0.7f, 1.4f, 0.7f, Paint.DARK);
            m.box(-3.2f, 2, -4.9f, 1.4f, 0.55f, 0.5f, Paint.DARK);                        // турникет
            m.box(-3.2f, 2, -5.45f, 0.25f, 0.75f, 0.1f, Paint.GLOW);
        } else if (s == ArmorSet.US_MARINE) {
            plates(m, 4.8f, 0.6f, 10.2f, Paint.CAMO); collar(m, 1.2f); mags(m, 3, 6.4f, 1.7f); flap(m, 2.2f); straps(m, 1.2f);
            for (int i = -1; i <= 1; i += 2) m.blob(i * 3.2f, 9.6f, -4.6f, 1, 1.2f, 0.9f, 3, Paint.ACCENT);
        } else if (s == ArmorSet.BRITISH) {
            plates(m, 4.1f, 1.2f, 8.8f, Paint.CAMO); straps(m, 1.3f); mags(m, 2, 7.4f, 2);
            m.box(-4, 8.2f, -4.4f, 1, 2, 0.9f, Paint.ACCENT); m.box(4, 8.2f, -4.4f, 1, 2, 0.9f, Paint.ACCENT);
            m.tube(0, 0, 9.6f, 11, 5.4f, 3.5f, 5.4f, 3.5f, 9, Paint.ACCENT);
        } else if (s == ArmorSet.GERMAN) {
            plates(m, 4.7f, 0.5f, 9.6f, Paint.CAMO); collar(m, 1.6f); shoulders(m);
            for (int i = -1; i <= 1; i += 2) { m.box(i * 2.2f, 4, -4.6f, 1.6f, 1.6f, 0.6f, Paint.CAMO); m.box(i * 2.4f, 8, -4.6f, 1.9f, 1.7f, 0.7f, Paint.CAMO); }
        } else if (s == ArmorSet.FRENCH) {
            plates(m, 4.5f, 0.8f, 10, Paint.CAMO); flap(m, 2.6f); shoulders(m);
            for (int i = 0; i < 3; i++) m.box(-3 + i * 1.5f, 7.4f - i * 0.5f, -4.6f, 0.65f, 1.9f, 0.6f, Paint.ACCENT);
            m.box(3, 5, -4.5f, 1.3f, 2, 0.6f, Paint.CAMO);
        } else if (s == ArmorSet.FINN_SNIPER) {
            m.box(0, 6.2f, -3.5f, 4.6f, 2.2f, 0.6f, Paint.CAMO); straps(m, 0.8f);
            for (int i = 0; i < 5; i++) m.blob(-3.6f + i * 1.8f, 7.2f, -4.4f, 0.75f, 1.3f, 0.6f, 3, Paint.ACCENT);
        } else if (s == ArmorSet.FOREST) {
            straps(m, 0.9f); m.tube(0, 0, 8.4f, 9.8f, 5.3f, 3.4f, 5.3f, 3.4f, 9, Paint.ACCENT);
            for (int i = -2; i <= 2; i++) if (i != 0) m.blob(i * 2.1f, 8.6f, -4.2f, 0.95f, 1.6f, 0.9f, 3, Paint.CAMO);
        } else if (s == ArmorSet.DESERT) {
            plates(m, 4.3f, 1, 9.4f, Paint.ACCENT); straps(m, 1);
            for (int i = -3; i <= 3; i++) m.blob(i * 1.15f, 6.8f, -4.4f, 0.5f, 1.8f, 0.5f, 4, Paint.CAMO);
            m.tube(3.8f, -4.3f, 1.5f, 4.5f, 0.7f, 0.7f, 0.7f, 0.7f, 2, Paint.DARK);
        } else if (s == ArmorSet.ARCTIC) {
            plates(m, 4.6f, 1, 10, Paint.CAMO); collar(m, 2.6f); mags(m, 2, 7, 2); flap(m, 1.6f);
            m.box(0, 3, -4.5f, 3.2f, 1.1f, 0.5f, Paint.CAMO);
        } else if (s == ArmorSet.BLACK_MULTICAM) {
            plates(m, 3.9f, 1.4f, 8.4f, Paint.CAMO); mags(m, 3, 6.6f, 1.5f); radio(m, 1); radio(m, -1);
        } else if (s == ArmorSet.SWAT) {
            plates(m, 4.8f, 0.6f, 10, Paint.CAMO); collar(m, 1.8f); shoulders(m); flap(m, 2.4f);
            m.box(0, 3, -4.35f, 3.4f, 0.9f, 0.25f, Paint.GLOW); mags(m, 3, 7.4f, 1.6f);
        } else if (s == ArmorSet.URBAN) {
            plates(m, 3.6f, 1.8f, 8, Paint.DARK); m.box(1.6f, 6.6f, -4.4f, 1.6f, 1.1f, 0.6f, Paint.CAMO);
            m.box(-2, 4, -4.3f, 0.7f, 2.4f, 0.5f, Paint.ACCENT);
        } else if (s == ArmorSet.NIGHT_OPS) {
            straps(m, 1.1f); m.box(0, 6, -3.6f, 4.3f, 2.8f, 0.7f, Paint.CAMO);
            for (int i = -1; i <= 1; i += 2) { mags(m, 1, 6.2f, 2.1f); m.box(i * 3.1f, 6.4f, -4.7f, 1, 1.8f, 0.7f, Paint.DARK); }
        } else {
            plates(m, 4.2f, 1, 8.6f, Paint.CAMO); collar(m, 1); radio(m, -1);
            m.box(0, 6.6f, -4.5f, 2.8f, 1.7f, 0.6f, Paint.ACCENT);
        }
    }

    private static void plates(Mesh m, float w, float top, float bot, Paint p) {
        float y = (top + bot) / 2, h = (bot - top) / 2;
        for (int i = -1; i <= 1; i += 2) {
            m.box(0, y, i * 3.5f, w * 1.06f, h * 1.05f, 0.95f, p);
            m.box(0, y, i * 3.3f, w * 1.13f, h * 1.11f, 0.8f, Paint.DARK); // тёмный кант под плитой
            m.box(i * 4.9f, bot - 1.2f, 0, 0.55f, 0.7f, 3.9f, Paint.DARK);
            m.box(i * 5.05f, bot - 2, 0, 0.6f, 1.8f, 3.2f, p);
            m.box(i * 2.8f, -0.1f, 0, 1, 0.55f, 3.9f, p);
        }
    }

    private static void mags(Mesh m, int n, float y, float h) {
        for (int i = 0; i < n; i++) {
            float x = (i - (n - 1) / 2f) * 2.2f;
            m.box(x, y, -4.9f, 1, h, 0.8f, Paint.CAMO);
            m.box(x, y, -4.45f, 1.09f, h + 0.18f, 0.4f, Paint.DARK);
            m.box(x, y - h - 0.4f, -4.85f, 0.65f, 0.6f, 0.45f, Paint.DARK);
            m.box(x, y - h * 0.5f, -5.75f, 0.3f, h * 0.7f, 0.1f, Paint.ACCENT);
        }
    }

    private static void collar(Mesh m, float h) { m.tube(0, 0.2f, -h, 0.4f, 3.6f, 3.4f, 4.4f, 3.8f, 3, Paint.CAMO); }

    private static void shoulders(Mesh m) {
        for (int i = -1; i <= 1; i += 2) m.blob(i * 4.5f, -0.3f, 0, 2.2f, 1, 3.4f, 4, Paint.CAMO);
    }

    private static void straps(Mesh m, float w) {
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 2.7f, 3, -3.25f, w * 0.7f, 3.4f, 0.3f, Paint.ACCENT);
            m.box(i * 2.7f, -0.2f, 0, w * 0.7f, 0.45f, 3.5f, Paint.ACCENT);
        }
    }

    private static void flap(Mesh m, float h) { m.box(0, 11 + h / 2, -3.7f, 2.4f, h, 0.55f, Paint.CAMO); }

    private static void radio(Mesh m, int side) {
        m.box(side * 4.3f, 4.6f, -3.9f, 0.85f, 1.8f, 0.8f, Paint.DARK);
        m.tube(side * 4.6f, -3.7f, -2.5f, 3, 0.16f, 0.16f, 0.16f, 0.16f, 2, Paint.DARK);
    }

    private static void roll(Mesh m, float y, float z, float w, Paint p) {
        m.blob(0, y, z, w, 1.4f, 1.4f, 3, p);
        for (int i = -1; i <= 1; i += 2) m.box(i * w * 0.55f, y, z, 0.3f, 1.5f, 1.5f, Paint.DARK);
    }

    private static void pouch(Mesh m, float x, float y, float z, float w, float h, float d, Paint p) {
        m.box(x, y, z, w, h, d, p);
        m.box(x, y, z - Math.signum(z) * d * 0.6f, w * 1.14f, h * 1.1f, d * 0.45f, Paint.DARK);
        m.box(x, y - h * 0.6f, z, w * 1.08f, h * 0.18f, d * 1.08f, Paint.ACCENT);
    }

    private static void heavyBody(Mesh m, boolean jug) {
        float k = jug ? 1.1f : 1;
        m.tube(0, 0, 0, 12, 6.1f * k, 4.2f * k, 5.6f * k, 3.9f * k, 4, Paint.CAMO);
        m.tube(0, 0.6f, -4.2f, 0.6f, 5.2f * k, 4.6f * k, 6.6f * k, 5 * k, 3, Paint.CAMO);
        m.tube(0, 0.6f, -4.5f, -3.9f, 5.4f * k, 4.8f * k, 5.4f * k, 4.8f * k, 3, Paint.DARK);
        m.box(0, 4, -4.4f * k, 4.8f, 3.4f, 0.9f, Paint.CAMO);
        m.box(0, 13, -3.8f * k, 3.4f, 3.4f, 0.9f, Paint.CAMO);
        m.tube(0, 0, 8.6f, 10.6f, 6.3f * k, 4.5f * k, 6.3f * k, 4.5f * k, 6, Paint.ACCENT);
        for (int i = -2; i <= 2; i++) {
            if (jug) {
                pouch(m, i * 2.4f, 6.2f, -6, 1.1f, 1.9f, 0.8f, Paint.CAMO);
                pouch(m, i * 2.5f, 10.2f, -5.6f, 1.1f, 1.5f, 1, Paint.ACCENT);
            } else m.box(0, 4 + i * 1.2f, -5.45f, 4.2f, 0.18f, 0.15f, Paint.ACCENT);
        }
        if (jug) { radio(m, -1); radio(m, 1); }
    }

    /** Отрезок пилотки между двумя поперечными сечениями, с ложбинкой сверху. */
    private static void section(Mesh m, float z0, float w0, float t0, float y0, float z1, float w1, float t1, float y1) {
        for (int i = -1; i <= 1; i += 2) {
            m.face(i * w0, -6.8f, z0, i * w1, -6.8f, z1, i * w1 * 0.93f, -8.3f, z1, i * w0 * 0.93f, -8.3f, z0, Paint.CAMO);
            m.face(i * w0 * 0.93f, -8.3f, z0, i * w1 * 0.93f, -8.3f, z1, i * t1, y1, z1, i * t0, y0, z0, Paint.CAMO);
            m.face(i * t0, y0, z0, i * t1, y1, z1, 0, y1 + 1, z1, 0, y0 + 1, z0, Paint.CAMO);
            m.face(i * (w0 * 0.95f + 0.06f), -8.35f, z0, i * (w1 * 0.95f + 0.06f), -8.35f, z1, i * (w1 * 0.93f + 0.06f), -8.0f, z1, i * (w0 * 0.93f + 0.06f), -8.0f, z0, Paint.ACCENT);
        }
    }

    /** side: -1 правая рука, 1 левая. */
    public static void arm(Mesh m, ArmorSet s, int side) {
        m.matte = true;
        m.caps = true;
        float x = side;
        if (s == ArmorSet.ZONE_WANDERER && side > 0) {                        // наручный прибор
            m.box(x + 3.05f, 6.5f, 0, 0.45f, 1.5f, 1.35f, Paint.VISOR);
            m.matte = false;                                                    // экран прибора
            m.box(x + 3.52f, 6.3f, 0, 0.06f, 0.85f, 0.95f, Paint.GLOW);
            m.matte = true;
        }
        if (s == ArmorSet.POLICE) {
            m.box(x, -2.5f, 0, 2.1f, 0.22f, 1.1f, Paint.ACCENT);
            m.blob(x - side * 1.2f, -2.8f, 0, 0.3f, 0.2f, 0.3f, 2, Paint.GLOW);
            m.blob(x + side * 2.8f, 1.6f, 0, 0.15f, 1.5f, 1.3f, 2.5f, Paint.GLOW);
            m.blob(x + side * 2.9f, 1.6f, 0, 0.15f, 1.2f, 1.05f, 2.5f, Paint.VISOR);
        }
        if (s.chest == Chest.EOD || s.chest == Chest.JUGG) {
            float k = s.chest == Chest.JUGG ? 1.12f : 1;
            float cx = x + side * 1.2f;
            m.blob(cx, 0.3f, 0, 4.2f * k, 3.4f * k, 4.3f * k, 3, Paint.CAMO);
            m.tube(cx, 0, 1, 8.6f, 3.4f * k, 3.5f * k, 3.1f * k, 3.2f * k, 4, Paint.CAMO);
            m.tube(cx, 0, 4.2f, 5.6f, 3.8f * k, 3.9f * k, 3.7f * k, 3.8f * k, 4, Paint.ACCENT);
            m.blob(x + side * 0.5f, 9.7f, 0, 2.7f, 1.4f, 2.8f, 4, Paint.DARK);
            if (s.chest == Chest.JUGG) m.box(cx + side * 3.8f, 0.5f, 0, 0.9f, 2.6f, 3, Paint.ACCENT);
            return;
        }
        if (Kits.has(s.chest)) {
            Kits.arm(m, s.chest, side);
            return;
        }
        if (s.chest == Chest.ZONE) {
            zoneArm(m, side);
            return;
        }
        if (s.chest == Chest.TUNNEL) {
            tunnelArm(m, side);
            return;
        }
        if (sealed(s)) {
            m.blob(x, -0.4f, 0, 3, 2, 3, 3, Paint.CAMO);
            m.tube(x, 0, -0.6f, 9, 3, 3, 2.75f, 2.75f, 3, Paint.CAMO);
            m.tube(x, 0, 8, 8.8f, 3, 3, 3, 3, 3, Paint.ACCENT);
            m.blob(x, 9.8f, 0, 2.6f, 1.5f, 2.7f, 3, s.chest == Chest.RAD ? Paint.ACCENT : Paint.DARK);
            if (s.chest == Chest.RAD) m.box(x + side * 2.95f, 4, 0, 0.12f, 4.4f, 0.35f, Paint.ACCENT);
            return;
        }
        m.shell(x, -0.75f, 0, 2.75f, 1.6f, 2.75f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 4, 2.75f, 2.75f, 2.6f, 2.6f, 3.2f, Paint.CAMO);
        m.tube(x, 0, 4, 8.8f, 2.7f, 2.7f, 2.55f, 2.55f, 3.2f, Paint.CAMO);
        if (s.chest == Chest.SUIT) {
            m.tube(x, 0, 8.2f, 8.9f, 2.65f, 2.65f, 2.65f, 2.65f, 3.2f, Paint.GLOW);
            return;
        }
        if (s.chest == Chest.UNIFORM || s.chest == Chest.RKKA || s.chest == Chest.WEHR) {
            m.tube(x, 0, 8.1f, 8.9f, 2.7f, 2.7f, 2.7f, 2.7f, 3.2f, Paint.CAMO);
            m.box(x + side * 2.75f, 2, 0, 0.14f, 1.2f, 1.3f, Paint.CAMO);
            m.box(x + side * 2.92f, 1.2f, 0, 0.06f, 0.55f, 0.9f, Paint.ACCENT);
            return;
        }
        m.tube(x, 0, 8.5f, 9.3f, 2.65f, 2.65f, 2.65f, 2.65f, 3.5f, Paint.ACCENT);
        m.blob(x, 9.5f, 0, 2.6f, 1.1f, 2.6f, 4, Paint.DARK);
        m.box(x + side * 2.75f, 1.5f, 0, 0.25f, 1.5f, 1.5f, Paint.CAMO);
        m.box(x + side * 3.05f, 1.2f, 0, 0.1f, 0.6f, 0.95f, Paint.ACCENT);
        m.blob(x, 4.6f, 2.25f, 1.7f, 1.6f, 1.0f, 4, Paint.DARK);                  // налокотник
        if (s.chest == Chest.CARRIER) m.tube(x, 0, 5.4f, 6, 2.72f, 2.72f, 2.72f, 2.72f, 3.2f, Paint.DARK);
        if (s == ArmorSet.US_MARINE || s == ArmorSet.FRENCH)     // щитки на плечах
            m.shell(x + side * 0.45f, -0.3f, 0, 3.15f, 2.4f, 3.15f, 5, -80, 15, -180, 180, s == ArmorSet.FRENCH ? Paint.ACCENT : Paint.CAMO);
        if (s.chest == Chest.JUGG) {
            m.shell(x + side * 0.3f, 0, 0, 3.6f, 3.2f, 3.5f, 5, -90, 20, -180, 180, Paint.CAMO);
            m.tube(x, 0, 5.5f, 9, 3, 3, 2.8f, 2.8f, 6, Paint.CAMO);
        }
        if (s.chest == Chest.GHILLIE) cloak(m, x, 0, -2.4f, 8, 2.7f, 2.7f, 8, 14, 3.2f);
    }

    /** Пояс поножей. */
    public static void hips(Mesh m) {
        m.tube(0, 0, 9.5f, 12.3f, 4.35f, 2.4f, 4.35f, 2.4f, 6, Paint.DARK);
    }

    public static void legging(Mesh m, ArmorSet s, int side) {
        m.matte = true;
        m.caps = true;
        if (s.chest == Chest.EOD || s.chest == Chest.JUGG) {
            float k = s.chest == Chest.JUGG ? 1.1f : 1;
            m.tube(side * 0.9f, 0, -0.5f, 10.2f, 3.3f * k, 3.6f * k, 3.1f * k, 3.3f * k, 4, Paint.CAMO);
            m.box(side * 0.9f, 3, -3.7f * k, 2.5f, 2.4f, 0.7f, Paint.CAMO);
            m.blob(side * 0.9f, 6.8f, -3.6f * k, 2.6f, 2, 1.2f, 4, Paint.ACCENT);
            if (s.chest == Chest.JUGG) pouch(m, side * 4.8f, 3, 0, 1.1f, 2.4f, 2.2f, Paint.CAMO);
            return;
        }
        if (Kits.has(s.chest)) { Kits.leg(m, s.chest, side); return; }
        if (s.chest == Chest.TUNNEL) { tunnelLeg(m, side); return; }
        if (s.chest == Chest.ZONE) { zoneLeg(m, side); return; }
        if (sealed(s)) { m.tube(0, 0, -0.2f, 10, 3, 3.05f, 2.85f, 2.95f, 3, Paint.CAMO); if (s.chest == Chest.RAD) m.box(side * 3, 5, 0, 0.12f, 5, 0.35f, Paint.ACCENT); return; }
        m.tube(0, 0, -0.2f, 5.5f, 2.7f, 2.75f, 2.6f, 2.6f, 3, Paint.CAMO);
        m.tube(0, 0, 5.5f, 10.2f, 2.65f, 2.65f, 2.55f, 2.55f, 3, Paint.CAMO);
        if (s.chest == Chest.SUIT) {
            m.box(0, 5, -2.3f, 0.12f, 4.8f, 0.08f, Paint.DARK);
            return;
        }
        if (s.chest == Chest.RKKA || s.chest == Chest.WEHR) {
            m.blob(side * 0.7f, 2.8f, 0, 3.1f, 3.3f, 2.9f, 3.5f, Paint.CAMO);
            return;
        }
        if (s.chest == Chest.UNIFORM) {
            m.box(side * 2.72f, 4.2f, 0, 0.22f, 1.6f, 1.5f, Paint.CAMO);
            m.box(side * 2.9f, 2.7f, 0, 0.18f, 0.35f, 1.6f, Paint.CAMO);
            m.box(0, 4.8f, -2.75f, 0.08f, 4.8f, 0.06f, Paint.ACCENT);
            m.tube(0, 0, 8.6f, 9.6f, 2.85f, 2.85f, 2.7f, 2.7f, 3, Paint.CAMO);
            return;
        }
        m.box(side * 2.75f, 3.6f, 0, 0.55f, 1.8f, 1.5f, Paint.CAMO);
        m.box(side * 3.35f, 2.3f, 0, 0.12f, 0.4f, 1.55f, Paint.ACCENT);
        m.blob(0, 5.9f, -2.75f, 1.7f, 1.5f, 0.65f, 4, Paint.DARK);
        m.blob(0, 5.9f, -3.3f, 1.15f, 0.95f, 0.3f, 4, Paint.ACCENT);
        if (m.lod > 0.6f) {
            for (int i = -1; i <= 1; i += 2) m.blob(i * 0.75f, 5.9f, -3.6f, 0.17f, 0.17f, 0.1f, 2, Paint.DARK); // заклёпки
            m.box(side * 2.95f, 5.9f, -0.6f, 0.15f, 0.4f, 0.5f, Paint.DARK);                 // пряжка наколенника
        }
        m.tube(0, 0, 6.8f, 7.2f, 2.78f, 2.78f, 2.78f, 2.78f, 3, Paint.DARK);
        if (s.chest == Chest.CARRIER && side < 0) {               // кобура с пистолетом на правом бедре
            m.box(-3.55f, 3.9f, -0.2f, 0.55f, 1.9f, 0.95f, Paint.DARK);
            m.box(-3.6f, 1.7f, 0.5f, 0.4f, 0.75f, 0.5f, Paint.VISOR);
            m.tube(0, 0, 2.2f, 2.6f, 2.95f, 2.95f, 2.95f, 2.95f, 3, Paint.DARK);
        }
        m.tube(0, 0, 5.6f, 6.2f, 2.8f, 2.8f, 2.8f, 2.8f, 3, Paint.ACCENT);
        m.tube(0, 0, -0.1f, 0.9f, 2.85f, 2.9f, 2.85f, 2.9f, 3, Paint.ACCENT);
        m.box(side * 2.95f, 1.2f, -1, 0.5f, 1.3f, 0.9f, side < 0 ? Paint.DARK : Paint.ACCENT);
        m.tube(0, 0, 3.2f, 3.6f, 2.82f, 2.82f, 2.82f, 2.82f, 3, Paint.DARK);
        if (s.chest == Chest.JUGG) m.blob(0, 3.5f, -2.3f, 2.4f, 3.2f, 1, 5, Paint.CAMO);
        if (s.chest == Chest.GHILLIE) cloak(m, 0, 0, 0, 9, 2.65f, 2.65f, 7, 14, 2.8f);
    }

    public static void boot(Mesh m, ArmorSet s) {
        m.matte = true;
        m.caps = true;
        boolean suit = s.chest == Chest.SUIT;
        if (s == ArmorSet.VDV) { Kits.paraBoot(m, Paint.ACCENT); return; }   // синий на берцах ни к чему
        if (Kits.boot(m, s.chest)) return;
        if (s.chest == Chest.TUNNEL) { tunnelBoot(m); return; }
        if (s.chest == Chest.ZONE) { zoneBoot(m); return; }
        if (sealed(s)) {
            m.tube(0, 0, 7.6f, 11.4f, 3, 3.1f, 2.9f, 3, 4, s.chest == Chest.RAD ? Paint.CAMO : Paint.DARK);
            m.blob(0, 11.1f, -0.9f, 2.9f, 1.4f, 3.9f, 4, s.chest == Chest.RAD ? Paint.CAMO : Paint.DARK);
            m.tube(0, 0, 7.4f, 8.2f, 3.15f, 3.25f, 3.15f, 3.25f, 4, Paint.ACCENT);
            return;
        }
        if (s.chest == Chest.EOD || s.chest == Chest.JUGG) {
            m.tube(0, 0, 6.8f, 11.4f, 3.3f, 3.6f, 3.2f, 3.4f, 4, Paint.CAMO);
            m.blob(0, 11.3f, -1.2f, 3.2f, 1.5f, 4.6f, 4, Paint.ACCENT);
            m.box(0, 12.3f, -1, 3.3f, 0.45f, 4.5f, Paint.DARK);
            return;
        }
        if (s.chest == Chest.RKKA || s.chest == Chest.WEHR) {
            m.tube(0, 0, 5.2f, 11.4f, 2.9f, 2.9f, 2.75f, 2.75f, 4, Paint.DARK);
            m.tube(0, 0, 5, 5.6f, 3.05f, 3.05f, 3.05f, 3.05f, 4, Paint.DARK);
            m.blob(0, 11.2f, -0.8f, 2.8f, 1.2f, 3.6f, 4, Paint.DARK);
            m.box(0, 12.2f, -0.6f, 2.85f, 0.35f, 3.6f, Paint.DARK);
            return;
        }
        Paint p = suit || s.chest == Chest.UNIFORM || s.chest == Chest.FLIGHT ? Paint.DARK : Paint.ACCENT;
        m.tube(0, 0, suit ? 9.8f : 7.8f, 11.5f, 2.7f, 2.7f, 2.65f, 2.65f, 3.5f, p);
        m.blob(0, 11.1f, -0.7f, 2.7f, 1.2f, 3.6f, 3.5f, p);
        m.box(0, 12.15f, -0.6f, 2.75f, 0.4f, 3.6f, Paint.DARK);
        if (suit) return;
        m.blob(0, 11.3f, -3.4f, 2.45f, 0.95f, 1.15f, 3.5f, Paint.DARK);
        m.box(0, 10.6f, 2.55f, 1.9f, 1.1f, 0.3f, Paint.DARK);
        for (int i = 0; i < 4; i++) m.box(0, 8.2f + i * 0.6f, -2.8f, 1.1f, 0.13f, 0.12f, Paint.DARK);
        m.tube(0, 0, 7.6f, 8, 2.82f, 2.82f, 2.82f, 2.82f, 3.5f, Paint.DARK);
        if (m.lod > 0.6f) {
            for (int i = 0; i < 3; i++) m.blob(0, 8.2f + i * 0.6f, -2.96f, 0.22f, 0.2f, 0.1f, 2, Paint.ACCENT); // узлы шнурков
            m.box(0, 7.5f, 2.9f, 0.45f, 0.6f, 0.15f, Paint.DARK);                            // петля на пятке
            for (int i = 0; i < 4; i++) m.box(0, 12.5f, -3.2f + i * 1.6f, 2.85f, 0.14f, 0.3f, Paint.DARK); // протектор
        }
    }

    private static void goggles(Mesh m, float rx, float rz, float y, float half) {
        m.lens(rx - 0.12f, rz - 0.12f, -152, -28, y, half + 0.3f, 0.55f, Paint.DARK);
        m.lens(rx + 0.12f, rz + 0.12f, -142, -38, y, half - 0.1f, 0.6f, Paint.VISOR);
        m.caps = true; m.tube(0, 0, y - 0.3f, y + 0.3f, rx - 0.2f, rz - 0.2f, rx - 0.2f, rz - 0.2f, 3.4f, Paint.DARK); m.caps = false;
        m.tube(0, 0, y - 0.35f, y + 0.35f, rx - 0.2f, rz - 0.2f, rx - 0.2f, rz - 0.2f, 4, Paint.ACCENT);
    }

    /** Слои лоскутов по кругу; лицо остаётся открытым, на спине лоскуты прижаты. */
    private static void cloak(Mesh m, float cx, float cz, float y0, float y1, float rx, float rz, int rows, int per, float len) {
        cloak(m, cx, cz, y0, y1, rx, rz, rows, per, len, 2);
    }

    /** n: 2 = круглое сечение, больше = по форме кубической головы. */
    private static void cloak(Mesh m, float cx, float cz, float y0, float y1, float rx, float rz, int rows, int per, float len, float n) {
        for (int r = 0; r < rows; r++) for (int i = 0; i < per; i++) {
            int h = (r * 31 + i * 17) % 23;
            double a = Math.PI * 2 * (i + (r % 2) * 0.5f + h / 60f) / per;
            float dx = (float) Math.cos(a), dz = (float) Math.sin(a);
            float px = (float) (Math.signum(dx) * Math.pow(Math.abs(dx), 2 / n));
            float pz = (float) (Math.signum(dz) * Math.pow(Math.abs(dz), 2 / n));
            float y = y0 + (y1 - y0) * r / rows + h / 30f;
            if (n > 2 && y > -8.4f && dz < -0.5f) continue;
            boolean rear = dz > 0.35f;
            m.leaf(cx + px * rx, y, cz + pz * rz * (rear ? 1.02f : 1), dx, rear ? dz * 0.3f : dz,
                    len * (0.6f + h / 30f) * (rear ? 0.75f : 1), 0.25f + (h % 5) * 0.07f, (h - 11) / (rear ? 90f : 30f),
                    h % 4 == 0 ? Paint.ACCENT : Paint.CAMO);
        }
    }
}
