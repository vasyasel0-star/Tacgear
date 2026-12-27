package com.tacgear.core;

import com.tacgear.core.ArmorSet.Chest;
import com.tacgear.core.Mesh.Paint;

/** Лётчик, водолаз и десантник: все размеры в настоящих пикселях модели (голова -4..4). */
final class Kits {
    private Kits() {}

    static void head(Mesh m, ArmorSet s) {
        m.grow = 1;
        float detail = m.lod;
        m.lod = Math.max(detail, 1.1f * detail / 0.75f);   // купола касок крупные: грани гуще, углы головы не торчат
        if (s == ArmorSet.PILOT) pilotHead(m);
        else if (s == ArmorSet.DIVER) diverHead(m);
        else if (s == ArmorSet.COSMONAUT) spaceHead(m);
        else if (s == ArmorSet.VDV) beret(m);
        else paraHead(m);
        m.lod = detail;
    }

    // ---------- лётчик-истребитель ----------

    private static void pilotHead(Mesh m) {
        m.shell(0, -4, 0, 4.55f, 4.55f, 4.55f, 12, -90, 90, -5, 185, Paint.DARK);        // подшлемник
        m.shell(0, -4, 0, 4.2f, 4.2f, 4.2f, 18, -90, -30, -180, 180, Paint.DARK);
        m.shell(0, -4.9f, 0.1f, 5.25f, 4.65f, 5.4f, 4.6f, -90, -5, -180, 180, Paint.VISOR);
        m.shell(0, -4.9f, 0.1f, 5.25f, 4.65f, 5.4f, 4.6f, -5, 48, -15, 195, Paint.VISOR);  // затылок
        for (int i = -1; i <= 1; i += 2) {
            m.blob(i * 4.85f, -3.0f, 0.3f, 1.0f, 2.3f, 2.3f, 3, Paint.VISOR);            // наушники
            m.blob(i * 5.75f, -3.0f, 0.3f, 0.25f, 0.9f, 0.9f, 2, Paint.DARK);
            m.box(i * 4.5f, -5.0f, -3.6f, 0.45f, 0.8f, 0.55f, Paint.DARK);                // замки маски
            m.sweep(new float[][]{{i * 1.7f, -1.8f, -5.3f}, {i * 4.3f, -2.5f, -4.4f}, {i * 4.9f, -3.6f, -3.4f}},
                    0.28f, false, true, 6, Paint.DARK);
        }
        m.box(0, -9.45f, 0.4f, 0.8f, 0.18f, 3.6f, Paint.ACCENT);                          // полоса
        m.box(0, -7.55f, -5.0f, 3.4f, 0.75f, 0.45f, Paint.VISOR);                         // кожух забрала
        m.box(0, -7.55f, -5.48f, 0.5f, 0.35f, 0.1f, Paint.DARK);
        m.lens(5.15f, 5.3f, -146, -34, -5.0f, 1.55f, 0.6f, Paint.GLASS);                  // тёмное забрало
        m.lens(5.2f, 5.35f, -148, -32, -6.6f, 0.2f, 0, Paint.DARK);
        // кислородная маска
        m.blob(0, -1.7f, -4.75f, 2.0f, 1.7f, 1.15f, 3, Paint.DARK);
        m.blob(0, -2.9f, -4.8f, 1.0f, 0.9f, 0.85f, 3, Paint.DARK);
        m.blob(0, -1.3f, -5.85f, 0.85f, 0.85f, 0.35f, 2, Paint.ACCENT);                   // клапан
        m.sweep(new float[][]{{0, -0.4f, -5.3f}, {0.5f, 0.6f, -5.0f}, {1.2f, 1.3f, -4.2f}}, 0.6f, false, true, 8, Paint.DARK);
    }

    private static void pilotBody(Mesh m) {
        coverall(m);
        m.box(0, 5.6f, -2.98f, 0.14f, 5.6f, 0.1f, Paint.DARK);                            // молния
        // разгрузка выживания: две полы с карманами
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 2.55f, 4.9f, -3.25f, 1.75f, 3.5f, 0.3f, Paint.ACCENT);
            m.box(i * 2.55f, 7.0f, -3.75f, 1.4f, 1.15f, 0.35f, Paint.CAMO);
            m.box(i * 2.55f, 5.95f, -4.15f, 1.45f, 0.22f, 0.1f, Paint.DARK);
            m.box(i * 3.0f, 3.6f, -3.7f, 0.85f, 1.0f, 0.3f, Paint.CAMO);
            m.box(i * 2.4f, 1.1f, -3.5f, 0.45f, 1.8f, 0.14f, Paint.DARK);                 // ремни подвесной системы
            m.box(i * 2.4f, -0.45f, 0, 0.5f, 0.22f, 3.4f, Paint.DARK);
        }
        m.box(0, 4.0f, -3.6f, 3.9f, 0.3f, 0.12f, Paint.DARK);
        m.box(0, 4.0f, -3.8f, 0.55f, 0.5f, 0.14f, Paint.VISOR);                           // пряжка
        m.box(-2.3f, 2.35f, -3.6f, 0.9f, 0.45f, 0.1f, Paint.GLOW);                        // нашивка с именем
        m.tube(0, 0, 9.2f, 10.2f, 5.05f, 3.1f, 5.05f, 3.1f, 6, Paint.DARK);
        // шланг маски уходит в разъём на груди
        m.sweep(new float[][]{{1.2f, 0.4f, -3.9f}, {2.2f, 2.4f, -4.1f}, {1.6f, 4.6f, -4.3f}}, 0.55f, false, true, 8, Paint.DARK);
        m.box(1.6f, 5.0f, -4.0f, 0.8f, 0.8f, 0.4f, Paint.VISOR);
    }

    private static void pilotLeg(Mesh m, int side) {
        legs(m, 2.65f);
        // противоперегрузочные штаны поверх комбинезона
        m.tube(0, 0, -0.2f, 4.7f, 2.82f, 2.88f, 2.76f, 2.78f, 3, Paint.ACCENT);
        m.tube(0, 0, 6.6f, 9.6f, 2.76f, 2.78f, 2.68f, 2.68f, 3, Paint.ACCENT);
        m.box(side * 2.85f, 2.2f, 0, 0.16f, 2.2f, 0.14f, Paint.DARK);                     // шнуровка
        m.box(side * 2.8f, 8.0f, 0, 0.16f, 1.5f, 0.14f, Paint.DARK);
        for (float y : new float[]{0.3f, 4.4f}) m.tube(0, 0, y, y + 0.35f, 2.92f, 2.98f, 2.92f, 2.98f, 3, Paint.DARK);
        m.box(0, 8.3f, -2.95f, 1.5f, 1.0f, 0.2f, Paint.CAMO);                             // карман на голени
        if (side < 0) {                                                                   // планшет на правом бедре
            m.box(-0.2f, 2.5f, -3.05f, 1.6f, 1.75f, 0.18f, Paint.DARK);
            m.box(-0.2f, 2.65f, -3.28f, 1.3f, 1.35f, 0.06f, Paint.GLOW);
            m.box(-0.2f, 1.1f, -3.36f, 0.6f, 0.25f, 0.1f, Paint.VISOR);
        }
    }

    // ---------- водолаз ----------

    private static void diverHead(Mesh m) {
        // неопреновый шлем с открытым лицом
        m.shell(0, -4.05f, 0.1f, 4.45f, 4.5f, 4.5f, 15, -90, 90, -48, 228, Paint.CAMO);
        m.shell(0, -4.05f, 0.1f, 4.45f, 4.5f, 4.5f, 15, -90, -42, -132, -48, Paint.CAMO);
        m.shell(0, -4.05f, 0.1f, 4.45f, 4.5f, 4.5f, 15, 30, 90, -132, -48, Paint.CAMO);
        // маска: стекло, оправа и ремешок
        m.lens(4.95f, 5.05f, -142, -38, -4.35f, 1.35f, 0.55f, Paint.GLASS);
        m.lens(5.0f, 5.1f, -144, -36, -5.8f, 0.24f, 0, Paint.ACCENT);
        m.lens(5.0f, 5.1f, -144, -98, -3.0f, 0.22f, 0, Paint.ACCENT);
        m.lens(5.0f, 5.1f, -82, -36, -3.0f, 0.22f, 0, Paint.ACCENT);
        m.box(0, -3.25f, -5.2f, 0.65f, 0.55f, 0.35f, Paint.ACCENT);                       // карман для носа
        for (int i = -1; i <= 1; i += 2) m.box(i * 4.0f, -4.4f, -4.1f, 0.3f, 1.5f, 0.55f, Paint.ACCENT);
        m.tube(0, 0.1f, -4.8f, -4.0f, 4.58f, 4.62f, 4.58f, 4.62f, 8, Paint.DARK);
        // регулятор во рту и шланг за спину
        m.blob(0, -1.35f, -4.85f, 1.25f, 1.0f, 0.85f, 3, Paint.DARK);
        m.blob(0, -1.35f, -5.7f, 0.7f, 0.7f, 0.2f, 2, Paint.VISOR);
        m.sweep(new float[][]{{1.0f, -1.3f, -5.0f}, {3.8f, -0.7f, -4.8f}, {5.0f, -0.4f, -2.0f}, {4.8f, 0, 1.6f}, {2.6f, 0.6f, 4.4f}},
                0.42f, false, true, 8, Paint.DARK);
        // трубка слева
        m.sweep(new float[][]{{-1.3f, -1.0f, -5.0f}, {-4.4f, -1.4f, -4.2f}, {-4.95f, -3.6f, -2.0f}, {-4.95f, -7.0f, -0.4f}, {-4.95f, -10.0f, 0.4f}},
                0.4f, false, true, 8, Paint.ACCENT);
        m.sweep(new float[][]{{-4.95f, -10.0f, 0.4f}, {-4.95f, -10.9f, 0.6f}}, 0.55f, false, true, 8, Paint.GLOW);
    }

    private static void diverBody(Mesh m) {
        m.tube(0, 0, -0.3f, 11.9f, 4.7f, 2.7f, 4.5f, 2.55f, 3.2f, Paint.CAMO);
        m.shell(0, -0.25f, 0, 4.6f, 0.6f, 2.6f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(0, 0, -0.7f, 0.5f, 2.3f, 2.3f, 2.5f, 2.5f, 4, Paint.CAMO);
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 4.62f, 6.2f, 0, 0.14f, 5.6f, 0.55f, Paint.ACCENT);                  // боковые лампасы
            m.box(i * 2.9f, 4.3f, -3.0f, 1.05f, 4.3f, 0.45f, Paint.DARK);                 // компенсатор плавучести
            m.box(i * 2.9f, -0.35f, 0, 0.95f, 0.3f, 3.3f, Paint.DARK);
            m.box(i * 2.9f, 6.9f, -3.6f, 1.15f, 1.3f, 0.35f, Paint.DARK);
            m.box(i * 2.9f, 6.3f, -4.0f, 1.0f, 0.12f, 0.1f, Paint.ACCENT);
        }
        m.box(0, 3.0f, -3.15f, 1.9f, 0.3f, 0.14f, Paint.DARK);
        m.box(0, 3.0f, -3.38f, 0.5f, 0.5f, 0.12f, Paint.VISOR);
        m.sweep(new float[][]{{-2.6f, -0.6f, -3.2f}, {-3.4f, 2.0f, -3.9f}, {-3.0f, 5.4f, -3.9f}}, 0.38f, false, true, 8, Paint.DARK); // инфлятор
        m.blob(-3.0f, 5.8f, -3.9f, 0.55f, 0.75f, 0.55f, 3, Paint.ACCENT);
        // грузовой пояс
        m.tube(0, 0, 9.3f, 10.5f, 4.95f, 3.0f, 4.95f, 3.0f, 6, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 3.2f, 9.9f, -3.2f, 0.8f, 0.85f, 0.4f, Paint.VISOR);
            m.box(i * 1.4f, 9.9f, -3.2f, 0.65f, 0.85f, 0.4f, Paint.VISOR);
        }
    }

    /** Спарка баллонов. */
    private static void tanks(Mesh m) {
        for (int i = -1; i <= 1; i += 2) {
            m.tube(i * 1.95f, 4.9f, 1.2f, 10.6f, 1.75f, 1.75f, 1.75f, 1.75f, 2, Paint.VISOR);
            m.blob(i * 1.95f, 1.2f, 4.9f, 1.75f, 1.1f, 1.75f, 2, Paint.VISOR);
            m.tube(i * 1.95f, 4.9f, 10.3f, 11.2f, 1.9f, 1.9f, 1.9f, 1.9f, 2, Paint.DARK);  // башмаки
            m.tube(i * 1.95f, 4.9f, -0.6f, 0.3f, 0.6f, 0.6f, 0.6f, 0.6f, 2, Paint.DARK);   // вентили
            m.blob(i * 3.0f, -0.3f, 4.9f, 0.55f, 0.55f, 0.55f, 2, Paint.DARK);
        }
        m.sweep(new float[][]{{-2.2f, -0.3f, 4.9f}, {0, -0.7f, 4.9f}, {2.2f, -0.3f, 4.9f}}, 0.38f, false, true, 8, Paint.DARK);
        for (float y : new float[]{2.8f, 8.0f}) m.box(0, y, 4.9f, 3.85f, 0.38f, 1.9f, Paint.DARK);
        m.box(0, 5.4f, 3.05f, 1.4f, 4.6f, 0.4f, Paint.DARK);                               // спинка
        m.box(0, 2.8f, 6.85f, 0.6f, 0.5f, 0.14f, Paint.ACCENT);
    }

    private static void diverArm(Mesh m, int side) {
        float x = side;
        m.shell(x, -0.75f, 0, 2.55f, 1.4f, 2.55f, 7, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 9.0f, 2.55f, 2.55f, 2.35f, 2.35f, 3.2f, Paint.CAMO);
        m.box(x + side * 2.55f, 2.6f, 0, 0.12f, 2.8f, 0.5f, Paint.ACCENT);
        m.tube(x, 0, 7.8f, 8.3f, 2.5f, 2.5f, 2.5f, 2.5f, 3.2f, Paint.DARK);
        m.blob(x, 9.5f, 0, 2.45f, 1.1f, 2.45f, 4, Paint.DARK);                             // перчатка
        if (side > 0) {                                                                    // декомпрессиметр
            m.box(x + 2.6f, 6.9f, 0, 0.4f, 1.0f, 1.0f, Paint.DARK);
            m.matte = false;
            m.box(x + 3.05f, 6.9f, 0, 0.07f, 0.65f, 0.65f, Paint.GLOW);
            m.matte = true;
        }
    }

    private static void diverLeg(Mesh m, int side) {
        legs(m, 2.45f);
        m.box(side * 2.52f, 4.6f, 0, 0.12f, 4.6f, 0.5f, Paint.ACCENT);
        m.blob(0, 5.9f, -2.45f, 1.7f, 1.6f, 0.55f, 4, Paint.DARK);
        if (side < 0) {                                                                    // водолазный нож на голени
            m.box(-2.75f, 8.0f, -0.4f, 0.35f, 1.45f, 0.6f, Paint.DARK);
            m.box(-2.8f, 6.1f, -0.4f, 0.25f, 0.55f, 0.35f, Paint.ACCENT);
            for (float y : new float[]{6.9f, 9.0f}) m.tube(0, 0, y, y + 0.35f, 2.6f, 2.6f, 2.6f, 2.6f, 3, Paint.DARK);
        }
    }

    /** Боты с ластами. Ласта узкая, чтобы правая и левая не наезжали друг на друга. */
    private static void diverBoot(Mesh m) {
        m.tube(0, 0, 8.6f, 11.6f, 2.6f, 2.6f, 2.55f, 2.55f, 3.5f, Paint.DARK);
        m.blob(0, 11.3f, -0.8f, 2.5f, 1.0f, 3.4f, 3.5f, Paint.DARK);
        m.tube(0, 0, 8.5f, 9.1f, 2.72f, 2.72f, 2.72f, 2.72f, 3.5f, Paint.ACCENT);
        m.box(0, 12.05f, -0.4f, 2.4f, 0.35f, 2.9f, Paint.DARK);                           // подошва
        m.box(0, 10.2f, 2.7f, 1.6f, 0.4f, 0.25f, Paint.DARK);                              // пяточный ремень
        m.box(0, 11.75f, -4.6f, 1.55f, 0.4f, 1.4f, Paint.DARK);
        m.box(0, 12.0f, -7.0f, 1.7f, 0.2f, 1.6f, Paint.ACCENT);
        m.box(0, 12.05f, -9.8f, 1.85f, 0.15f, 1.5f, Paint.ACCENT);
        for (int i = -1; i <= 1; i += 2) m.box(i * 1.6f, 11.8f, -7.8f, 0.2f, 0.28f, 3.4f, Paint.DARK);
    }

    // ---------- десантник ----------

    private static void paraHead(Mesh m) {
        m.shell(0, -4, 0, 4.2f, 4.2f, 4.2f, 18, -90, -12, -180, 180, Paint.DARK);        // подшлемник
        // каска М1
        m.shell(0, -5.0f, 0, 5.1f, 4.45f, 5.35f, 4.6f, -90, 0, -180, 180, Paint.VISOR);
        m.tube(0, 0, -5.0f, -4.2f, 5.1f, 5.35f, 5.55f, 5.9f, 4.6f, Paint.VISOR);
        // маскировочная сеть повторяет форму купола
        for (int k = 0; k < 4; k++) {
            float[][] arc = new float[13][];
            double lon = Math.PI * k / 4;
            for (int i = 0; i < 13; i++) arc[i] = dome((-90 + 90 * Math.abs(i - 6) / 6f), i < 6 ? lon : lon + Math.PI);
            m.sweep(arc, 0.09f, false, false, 4, Paint.ACCENT);
        }
        for (float lat : new float[]{-6, -28, -54}) {
            float[][] ring = new float[24][];
            for (int i = 0; i < 24; i++) ring[i] = dome(lat, Math.PI * 2 * i / 24);
            m.sweep(ring, 0.09f, true, false, 4, Paint.ACCENT);
        }
        // подбородочный ремень с чашкой
        for (int i = -1; i <= 1; i += 2)
            m.sweep(new float[][]{{i * 4.75f, -4.6f, -0.6f}, {i * 4.3f, -2.0f, -2.2f}, {i * 4.15f, -0.2f, -3.9f}, {i * 1.2f, 0.15f, -4.3f}},
                    0.22f, false, true, 6, Paint.DARK);
        m.box(0, 0.1f, -4.0f, 1.3f, 0.35f, 0.5f, Paint.DARK);
    }

    private static float[] dome(float lat, double lon) {
        double a = Math.toRadians(lat), e = 2 / 4.6;
        float x = sp(Math.cos(a), e) * sp(Math.cos(lon), e), y = sp(Math.sin(a), e), z = sp(Math.cos(a), e) * sp(Math.sin(lon), e);
        return new float[]{x * 5.18f, -5.0f + y * 4.53f, z * 5.43f};
    }

    private static float sp(double v, double e) { return (float) (Math.signum(v) * Math.pow(Math.abs(v), e)); }

    private static void paraBody(Mesh m) {
        coverall(m);
        m.box(0, 5.6f, -2.98f, 0.35f, 5.6f, 0.1f, Paint.CAMO);
        for (int i = 0; i < 4; i++) m.blob(0, 1.3f + i * 2.2f, -3.12f, 0.22f, 0.22f, 0.08f, 2, Paint.DARK);
        for (int i = -1; i <= 1; i += 2) {
            // четыре больших кармана прыжковой куртки
            m.box(i * 2.55f, 2.9f, -3.05f, 1.45f, 1.35f, 0.2f, Paint.CAMO);
            m.box(i * 2.55f, 1.6f, -3.2f, 1.55f, 0.36f, 0.16f, Paint.ACCENT);
            m.box(i * 2.6f, 10.4f, -3.0f, 1.55f, 1.25f, 0.25f, Paint.CAMO);
            // подвесная система парашюта
            m.box(i * 2.2f, 4.4f, -3.45f, 0.42f, 4.6f, 0.14f, Paint.ACCENT);
            m.box(i * 2.2f, -0.45f, 0, 0.48f, 0.25f, 3.45f, Paint.ACCENT);
            m.box(i * 2.2f, 2.4f, -3.65f, 0.55f, 0.45f, 0.12f, Paint.VISOR);
        }
        m.box(0, 3.9f, -3.55f, 2.6f, 0.38f, 0.14f, Paint.ACCENT);
        m.tube(0, 0, 8.3f, 9.3f, 5.1f, 3.15f, 5.1f, 3.15f, 6, Paint.ACCENT);
        // запасной парашют на животе
        m.box(0, 7.1f, -4.25f, 3.1f, 1.45f, 0.8f, Paint.ACCENT);
        for (int i = -1; i <= 1; i += 2) m.box(i * 1.5f, 7.1f, -5.1f, 0.25f, 1.5f, 0.1f, Paint.DARK);
        m.box(2.4f, 7.1f, -5.15f, 0.45f, 0.7f, 0.15f, Paint.VISOR);                       // вытяжное кольцо
    }

    private static void paraPack(Mesh m) {
        m.box(0, 5.2f, 4.3f, 3.7f, 4.7f, 1.35f, Paint.ACCENT);
        m.blob(0, 0.8f, 4.2f, 3.8f, 1.2f, 1.5f, 4, Paint.ACCENT);
        m.box(0, 5.4f, 5.75f, 2.8f, 3.5f, 0.18f, Paint.CAMO);                              // клапаны ранца
        for (float y : new float[]{3.0f, 7.8f}) m.box(0, y, 5.95f, 3.8f, 0.3f, 0.12f, Paint.DARK);
        m.box(0, 5.4f, 5.95f, 0.28f, 4.4f, 0.14f, Paint.DARK);
        m.blob(0, 10.6f, 4.0f, 3.2f, 1.1f, 1.2f, 3, Paint.CAMO);                           // подсумок-сидушка
    }

    private static void paraArm(Mesh m, int side) {
        float x = side;
        m.shell(x, -0.75f, 0, 2.75f, 1.6f, 2.75f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 8.9f, 2.75f, 2.75f, 2.55f, 2.55f, 3.2f, Paint.CAMO);
        m.tube(x, 0, 8.0f, 8.9f, 2.68f, 2.68f, 2.68f, 2.68f, 3.2f, Paint.ACCENT);
        m.blob(x, 4.8f, 2.3f, 1.8f, 1.9f, 0.55f, 4, Paint.ACCENT);                         // заплата на локте
        m.blob(x, 9.6f, 0, 2.45f, 1.0f, 2.45f, 4, Paint.DARK);                             // перчатка
    }

    private static void paraLeg(Mesh m, int side) {
        legs(m, 2.65f);
        m.box(side * 2.95f, 3.7f, 0, 0.5f, 2.3f, 1.85f, Paint.CAMO);                       // накладной карман
        m.box(side * 3.35f, 2.0f, 0, 0.2f, 0.55f, 1.95f, Paint.ACCENT);
        m.tube(0, 0, 0.4f, 1.0f, 2.85f, 2.9f, 2.85f, 2.9f, 3, Paint.ACCENT);               // ножные обхваты
        m.blob(0, 5.9f, -2.7f, 1.8f, 1.7f, 0.45f, 4, Paint.ACCENT);
        m.blob(0, 8.9f, 0, 2.95f, 0.9f, 2.95f, 4, Paint.CAMO);                             // напуск над ботинком
        if (side < 0) m.box(-2.9f, 7.0f, 0.3f, 0.3f, 1.5f, 0.55f, Paint.DARK);             // стропорез
    }

    static void paraBoot(Mesh m, Paint laces) {
        m.tube(0, 0, 8.4f, 11.5f, 2.75f, 2.75f, 2.68f, 2.68f, 3.5f, Paint.DARK);
        m.blob(0, 11.1f, -0.7f, 2.7f, 1.2f, 3.55f, 3.5f, Paint.DARK);
        m.box(0, 12.15f, -0.6f, 2.8f, 0.4f, 3.6f, Paint.DARK);
        for (int i = 0; i < 4; i++) m.box(0, 8.8f + i * 0.55f, -2.82f, 1.0f, 0.11f, 0.1f, laces);
        m.tube(0, 0, 8.3f, 8.8f, 2.86f, 2.86f, 2.86f, 2.86f, 3.5f, Paint.ACCENT);
    }

    // ---------- космонавт, по мотивам СК-1 ----------

    private static void spaceHead(Mesh m) {
        // большой белый гермошлем с открытым окном спереди
        float rx = 5.35f, ry = 5.1f, rz = 5.45f, cy = -4.4f, n = 5f;
        m.shell(0, cy, 0, rx, ry, rz, n, -90, 90, -42, 222, Paint.VISOR);
        m.shell(0, cy, 0, rx, ry, rz, n, -90, -34, -138, -42, Paint.VISOR);
        m.shell(0, cy, 0, rx, ry, rz, n, 34, 90, -138, -42, Paint.VISOR);
        m.lens(5.2f, 5.3f, -139, -41, -4.4f, 2.9f, 0.3f, Paint.GLASS);
        // шарниры забрала и металлическое кольцо на шее
        for (int i = -1; i <= 1; i += 2) m.blob(i * 5.3f, -4.4f, -1.2f, 0.45f, 1.0f, 1.0f, 2, Paint.ACCENT);
        m.tube(0, 0, -0.55f, 0.35f, 4.3f, 4.3f, 4.6f, 4.6f, 3, Paint.ACCENT);
    }

    private static void spaceBody(Mesh m) {
        coverall(m);
        m.tube(0, 0, -0.5f, 0.5f, 4.7f, 3.0f, 5.0f, 3.1f, 4, Paint.ACCENT);               // разъём шлема
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 2.6f, 3.2f, -3.05f, 1.4f, 1.2f, 0.2f, Paint.CAMO);                  // карманы
            m.box(i * 2.6f, 2.0f, -3.2f, 1.5f, 0.2f, 0.12f, Paint.DARK);
            m.box(i * 1.9f, 4.4f, -3.3f, 0.35f, 4.6f, 0.12f, Paint.DARK);                 // ремни подвесной системы
            m.box(i * 1.9f, -0.4f, 0, 0.4f, 0.22f, 3.3f, Paint.DARK);
        }
        m.box(0, 5.6f, -3.45f, 2.3f, 0.3f, 0.12f, Paint.DARK);
        m.box(0, 5.6f, -3.62f, 0.6f, 0.55f, 0.14f, Paint.ACCENT);                          // замок
        // шланги вентиляции
        m.sweep(new float[][]{{-2.6f, 7.4f, -3.3f}, {-3.6f, 8.6f, -3.9f}, {-4.9f, 9.0f, -2.2f}, {-5.1f, 8.4f, 1.0f}},
                0.5f, false, true, 8, Paint.ACCENT);
        m.box(-2.4f, 7.2f, -3.3f, 0.75f, 0.7f, 0.35f, Paint.ACCENT);
        m.box(2.4f, 7.2f, -3.3f, 0.95f, 0.8f, 0.35f, Paint.DARK);
        m.tube(0, 0, 9.2f, 10.3f, 5.05f, 3.1f, 5.05f, 3.1f, 6, Paint.DARK);
    }

    private static void spaceArm(Mesh m, int side) {
        float x = side;
        m.shell(x, -0.75f, 0, 2.8f, 1.65f, 2.8f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(x, 0, -0.8f, 8.9f, 2.8f, 2.8f, 2.6f, 2.6f, 3.2f, Paint.CAMO);
        m.tube(x, 0, 7.7f, 8.8f, 2.8f, 2.8f, 2.8f, 2.8f, 3.2f, Paint.ACCENT);             // кольцо перчатки
        m.blob(x, 9.6f, 0, 2.55f, 1.1f, 2.55f, 4, Paint.DARK);
        if (side > 0) m.box(x + 2.85f, 6.6f, 0, 0.15f, 0.9f, 0.9f, Paint.VISOR);          // зеркальце на рукаве
    }

    private static void spaceLeg(Mesh m, int side) {
        legs(m, 2.7f);
        m.box(side * 2.85f, 3.0f, 0, 0.35f, 1.7f, 1.6f, Paint.CAMO);
        m.blob(0, 5.9f, -2.7f, 1.8f, 1.6f, 0.45f, 4, Paint.CAMO);
        m.blob(0, 7.3f, 0, 2.95f, 0.8f, 2.95f, 4, Paint.CAMO);                            // напуск над ботинком
        m.tube(0, 0, 0.6f, 1.1f, 2.88f, 2.92f, 2.88f, 2.92f, 3, Paint.DARK);
    }

    private static void spaceBoot(Mesh m) {
        m.tube(0, 0, 7.6f, 11.5f, 2.8f, 2.8f, 2.72f, 2.72f, 3.5f, Paint.DARK);
        m.blob(0, 11.1f, -0.7f, 2.75f, 1.2f, 3.55f, 3.5f, Paint.DARK);
        m.box(0, 12.15f, -0.6f, 2.85f, 0.4f, 3.6f, Paint.DARK);
        for (int i = 0; i < 5; i++) m.box(0, 8.0f + i * 0.55f, -2.86f, 1.0f, 0.11f, 0.1f, Paint.VISOR);
    }

    // ---------- ВДВ: голубой берет и тельняшка ----------

    private static void beret(Mesh m) {
        // околыш, затем тулья: заломлена на правый бок, спереди приподнята под кокарду
        float[][] rows = { // y, радиус, сдвиг вбок, квадратность
                {-6.7f, 4.55f, 0, 10}, {-7.45f, 4.62f, 0, 10}, {-7.5f, 4.62f, 0, 10}, {-8.2f, 4.95f, -0.45f, 6},
                {-8.9f, 5.1f, -0.8f, 4}, {-9.55f, 4.5f, -0.8f, 3}, {-9.95f, 2.8f, -0.6f, 2.4f}, {-10.05f, 0.02f, -0.5f, 2}};
        int seg = 28;
        for (int i = 0; i + 1 < rows.length; i++)
            for (int j = 0; j < seg; j++)
                m.quad(beretPoint(rows, i, j, seg), beretPoint(rows, i, j + 1, seg), beretPoint(rows, i + 1, j + 1, seg),
                        beretPoint(rows, i + 1, j, seg), i == 0 ? Paint.DARK : Paint.VISOR);
        // кокарда: серебристый венок и красная звезда спереди
        m.blob(1.1f, -7.9f, -4.95f, 0.95f, 0.85f, 0.18f, 2, Paint.GLOW);
        m.red = true;
        m.star(1.1f, -7.9f, -5.17f, 0.65f, Paint.ACCENT);
        m.red = false;
    }

    private static float[] beretPoint(float[][] rows, int i, int j, int seg) {
        double a = Math.PI * 2 * j / seg;
        float[] r = rows[i];
        float e = 2 / r[3], x = sp(Math.cos(a), e), z = sp(Math.sin(a), e);
        float droop = i < 3 ? 0 : -x * 0.45f + z * 0.2f;       // правый бок и затылок ниже, перед выше
        float ny = i < 3 ? 0 : i == 3 ? -0.3f : (i - 3) * -0.45f;
        float side = i >= 6 ? 0.35f : 1;
        return new float[]{r[2] + x * r[1], r[0] + droop * Math.min(1, r[1] / 4), z * r[1], x * side, ny, z * side};
    }

    static void vdvBody(Mesh m) {
        coverall(m);
        // тельняшка в вырезе куртки
        for (int i = 0; i < 7; i++)
            m.box(0, -0.1f + i * 0.45f, -3.02f, 2.1f - i * 0.27f, 0.225f, 0.08f, i % 2 == 0 ? Paint.GLOW : Paint.VISOR);
        for (int i = -1; i <= 1; i += 2) {
            m.sweep(new float[][]{{i * 2.4f, -0.3f, -3.15f}, {i * 0.15f, 3.2f, -3.15f}}, 0.3f, false, true, 6, Paint.CAMO);  // лацканы
            m.box(i * 2.7f, 4.4f, -3.05f, 1.35f, 1.05f, 0.18f, Paint.CAMO);              // нагрудные карманы
            m.box(i * 2.7f, 3.35f, -3.22f, 1.45f, 0.3f, 0.12f, Paint.CAMO);
            // подвесная система парашюта
            m.box(i * 3.95f, 4.2f, -3.3f, 0.38f, 4.6f, 0.14f, Paint.ACCENT);
            m.box(i * 3.95f, -0.45f, 0, 0.45f, 0.25f, 3.45f, Paint.ACCENT);
            m.box(i * 3.95f, 2.2f, -3.5f, 0.52f, 0.42f, 0.12f, Paint.DARK);
        }
        m.box(0, 6.0f, -3.4f, 4.1f, 0.32f, 0.12f, Paint.ACCENT);                          // грудная перемычка
        m.box(0, 6.0f, -3.55f, 0.6f, 0.5f, 0.14f, Paint.GLOW);
        m.blob(-2.7f, 2.5f, -3.3f, 0.55f, 0.65f, 0.12f, 2, Paint.GLOW);                   // знак парашютиста
        m.tube(0, 0, 8.6f, 10.0f, 5.05f, 3.12f, 5.05f, 3.12f, 6, Paint.DARK);             // ремень
        m.box(0, 9.3f, -3.25f, 1.15f, 0.85f, 0.16f, Paint.GLOW);                          // бляха
        m.red = true;
        m.star(0, 9.3f, -3.45f, 0.65f, Paint.ACCENT);
        m.red = false;
    }

    // ---------- общее ----------

    private static void coverall(Mesh m) {
        m.tube(0, 0, -0.3f, 11.9f, 4.9f, 2.9f, 4.75f, 2.8f, 3.2f, Paint.CAMO);
        m.shell(0, -0.25f, 0, 4.85f, 0.75f, 2.85f, 9, -90, 0, -180, 180, Paint.CAMO);
        m.tube(0, 0, -0.8f, 0.4f, 2.5f, 2.5f, 2.7f, 2.7f, 4, Paint.CAMO);
        for (int i = -1; i <= 1; i += 2) m.box(i * 1.7f, 0.2f, -3.0f, 1.1f, 0.6f, 0.16f, Paint.CAMO);  // воротник
    }

    private static void legs(Mesh m, float r) {
        m.tube(0, 0, -0.2f, 5.5f, r, r + 0.05f, r - 0.1f, r - 0.1f, 3, Paint.CAMO);
        m.tube(0, 0, 5.5f, 10.2f, r - 0.05f, r - 0.05f, r - 0.15f, r - 0.15f, 3, Paint.CAMO);
    }

    static boolean has(Chest c) { return c == Chest.FLIGHT || c == Chest.DIVE || c == Chest.PARA || c == Chest.SPACE; }

    static void body(Mesh m, Chest c) {
        if (c == Chest.SPACE) spaceBody(m);
        else if (c == Chest.FLIGHT) pilotBody(m);
        else if (c == Chest.DIVE) diverBody(m);
        else paraBody(m);
    }

    /** Снаряжение на спине: прячется под надетым рюкзаком. */
    static void back(Mesh m, Chest c) {
        if (c == Chest.DIVE) tanks(m);
        else if (c == Chest.PARA || c == Chest.FLIGHT) paraPack(m);   // ранец парашюта
    }

    static void arm(Mesh m, Chest c, int side) {
        if (c == Chest.SPACE) spaceArm(m, side);
        else if (c == Chest.DIVE) diverArm(m, side);
        else if (c == Chest.PARA) paraArm(m, side);
        else {
            float x = side;
            m.shell(x, -0.75f, 0, 2.75f, 1.6f, 2.75f, 9, -90, 0, -180, 180, Paint.CAMO);
            m.tube(x, 0, -0.8f, 8.9f, 2.75f, 2.75f, 2.55f, 2.55f, 3.2f, Paint.CAMO);
            m.tube(x, 0, 8.1f, 8.9f, 2.68f, 2.68f, 2.68f, 2.68f, 3.2f, Paint.ACCENT);
            m.box(x + side * 2.75f, 2.2f, 0, 0.16f, 1.2f, 1.3f, Paint.CAMO);
            m.box(x + side * 2.95f, 1.6f, 0, 0.06f, 0.55f, 0.9f, Paint.GLOW);              // шеврон эскадрильи
            m.blob(x, 9.55f, 0, 2.5f, 1.05f, 2.5f, 4, Paint.DARK);
        }
    }

    static void leg(Mesh m, Chest c, int side) {
        if (c == Chest.SPACE) spaceLeg(m, side);
        else if (c == Chest.FLIGHT) pilotLeg(m, side);
        else if (c == Chest.DIVE) diverLeg(m, side);
        else paraLeg(m, side);
    }

    static boolean boot(Mesh m, Chest c) {
        if (c == Chest.SPACE) spaceBoot(m);
        else if (c == Chest.DIVE) diverBoot(m);
        else if (c == Chest.PARA) paraBoot(m, Paint.VISOR);
        else return false;
        return true;
    }
}
