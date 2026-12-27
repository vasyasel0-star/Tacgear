package com.tacgear.core;

/** Генератор гладких полигональных форм. Единицы = пиксели модели, ось Y направлена вниз. */
public final class Mesh {
    public interface Sink { void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, boolean glow); }

    /** Участки атласа текстуры. */
    public enum Paint { CAMO, DARK, ACCENT, VISOR, GLOW, GLASS }

    private final Sink sink;
    public Mesh(Sink sink) { this.sink = sink; }

    private static float pow(float v, float e) { return (float) (Math.signum(v) * Math.pow(Math.abs(v), e)); }

    /** Вершина с готовой развёрткой, для моделей со своей текстурой. */
    public void raw(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        sink.vertex(x, y, z, u, v, nx, ny, nz, false);
    }

    private final float[][] quad = new float[4][];
    private int count;
    /** Доля от полной детализации. */
    public float lod = 0.75f;
    private int detail(int full, int min) { return Math.max(min, Math.round(full * lod)); }
    /** Отодвигает детали снаряжения от тела вперёд и назад. */
    public float out;
    /** Увеличивает головные уборы, чтобы углы головы не пробивали их. */
    public float grow = 1;
    /** Детали цвета GLOW без свечения: мех, верёвка. */
    public boolean matte;
    /** Красные детали (звезда, флажок): берутся из узкой полоски атласа. */
    public boolean red;
    /** Стекло рисуется отдельным полупрозрачным проходом. */
    public boolean glassPass;
    /** Закрывает торцы труб, чтобы в броне не было дыр. */
    public boolean caps;
    /** Расстояние от центра тела до поверхности спины. */
    public float back = 3;
    /** Расширяет бронежилет по ширине и толщине. */
    public float sx = 1, sz = 1;

    /** Правый край камуфляжа в атласе: дальше лежит полупрозрачная полоска стекла. */
    private static final float CAMO_U = 0.665f;

    /** Камуфляж накладывается в одном масштабе на все детали: 24 пикселя модели = вся текстура. */
    private void put(float[] p, float s, float t, Paint paint) {
        float len = (float) Math.sqrt(p[3] * p[3] + p[4] * p[4] + p[5] * p[5]);
        if (len < 1e-5f) len = 1;
        quad[count++] = new float[]{p[0] * grow * sx, (p[1] + 4) * grow - 4, (p[2] + Math.signum(p[2]) * out) * grow * sz, p[3] / len, p[4] / len, p[5] / len, s, t};
        if (count < 4) return;
        count = 0;
        float cx = 0, cy = 0, cz = 0, nx = 0, ny = 0, nz = 0;
        for (float[] q : quad) {
            cx += q[0] / 4; cy += q[1] / 4; cz += q[2] / 4;
            nx += Math.abs(q[3]); ny += Math.abs(q[4]); nz += Math.abs(q[5]);
        }
        int ui = nx > nz && nx > ny ? 2 : 0, vi = ny > nx && ny > nz ? 2 : 1;
        float[] c = {cx, cy, cz};
        if ((paint == Paint.GLASS) != glassPass) return;
        // грань камуфляжа целиком сдвигается внутрь своего участка: иначе на крупных гранях
        // координаты уходят за край и захватывают соседние цвета атласа (белые клинья на аптечке)
        float du = 0, dv = 0;
        if (paint == Paint.CAMO) {
            du = inside(c[ui], ui);
            dv = inside(c[vi], vi);
        }
        for (float[] q : quad) {
            float u, v;
            if (paint == Paint.GLASS) {
                u = 0.69f + q[6] * 0.04f;
                v = 0.05f + q[7] * 0.9f;
            } else if (paint == Paint.CAMO) {
                float a = c[ui] / 24f, b = c[vi] / 24f;
                u = CAMO_U * (0.15f + 0.7f * (a - (float) Math.floor(a)) + (q[ui] - c[ui]) / 24f + du);
                v = 0.15f + 0.7f * (b - (float) Math.floor(b)) + (q[vi] - c[vi]) / 24f + dv;
            } else if (red) {
                u = 0.742f;
                v = 0.5f;
            } else {
                u = 0.76f + q[6] * 0.22f;
                v = (paint.ordinal() - 1) * 0.25f + 0.01f + q[7] * 0.23f;
            }
            sink.vertex(q[0], q[1], q[2], u, v, q[3], q[4], q[5], paint == Paint.GLOW && !matte);
        }
    }
    /** На сколько сдвинуть грань по оси axis, чтобы все её точки остались внутри 0..1. */
    private float inside(float center, int axis) {
        float a = center / 24f, base = 0.15f + 0.7f * (a - (float) Math.floor(a));
        float lo = base, hi = base;
        for (float[] q : quad) {
            float t = base + (q[axis] - center) / 24f;
            lo = Math.min(lo, t);
            hi = Math.max(hi, t);
        }
        if (lo < 0.005f) return 0.005f - lo;
        return hi > 0.995f ? 0.995f - hi : 0;
    }
    /**
     * Суперэллипсоид: n=2 шар, n=6 скруглённый корпус.
     * lat: -90 верх, 90 низ. lon: -90 перед, 0 +X, 90 зад.
     */
    public void shell(float cx, float cy, float cz, float rx, float ry, float rz, float n,
                      float lat0, float lat1, float lon0, float lon1, Paint paint) {
        float size = Math.max(rx, Math.max(ry, rz));
        int lats = size > 2 ? detail(8, 4) : size > 0.6f ? detail(4, 2) : 2, lons = size > 2 ? detail(16, 8) : size > 0.6f ? detail(8, 6) : 4;
        int a = Math.max(2, (int) Math.ceil(Math.abs(lat1 - lat0) / 180 * lats));
        int b = Math.max(3, (int) Math.ceil(Math.abs(lon1 - lon0) / 360 * lons));
        for (int i = 0; i < a; i++) for (int j = 0; j < b; j++) {
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int[] k : q) {
                double lat = Math.toRadians(lat0 + (lat1 - lat0) * k[0] / a);
                double lon = Math.toRadians(lon0 + (lon1 - lon0) * k[1] / b);
                float e = 2f / n;
                float x = pow((float) Math.cos(lat), e) * pow((float) Math.cos(lon), e);
                float y = pow((float) Math.sin(lat), e);
                float z = pow((float) Math.cos(lat), e) * pow((float) Math.sin(lon), e);
                put(new float[]{cx + x * rx, cy + y * ry, cz + z * rz,
                        pow(x, n - 1) / rx, pow(y, n - 1) / ry, pow(z, n - 1) / rz},
                        (float) k[1] / b, (float) k[0] / a, paint);
            }
        }
    }

    public void blob(float cx, float cy, float cz, float rx, float ry, float rz, float n, Paint paint) {
        shell(cx, cy, cz, rx, ry, rz, n, -90, 90, -180, 180, paint);
    }

    /** Жёсткая деталь с фаской: 6 граней, 12 скосов и 8 углов. */
    public void box(float cx, float cy, float cz, float rx, float ry, float rz, Paint paint) {
        float[] c = {cx, cy, cz}, r = {rx, ry, rz};
        float bevel = Math.min(0.45f, 0.3f * Math.min(rx, Math.min(ry, rz)));
        for (int a = 0; a < 3; a++) {
            int b = (a + 1) % 3, d = (a + 2) % 3;
            for (int sa = -1; sa <= 1; sa += 2) {
                int[][] face = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
                for (int[] f : face) {
                    int[] sign = new int[3];
                    sign[a] = sa; sign[b] = f[0]; sign[d] = f[1];
                    point(c, r, bevel, a, sign, (f[0] + 1) / 2f, (f[1] + 1) / 2f, paint);
                }
                for (int sb = -1; sb <= 1; sb += 2) {
                    int[] sign = new int[3];
                    sign[a] = sa; sign[b] = sb;
                    sign[d] = -1; point(c, r, bevel, a, sign, 0, 0, paint); point(c, r, bevel, b, sign, 1, 0, paint);
                    sign[d] = 1; point(c, r, bevel, b, sign, 1, 1, paint); point(c, r, bevel, a, sign, 0, 1, paint);
                }
            }
        }
        for (int i = 0; i < 8; i++) {
            int[] sign = {(i & 1) * 2 - 1, (i >> 1 & 1) * 2 - 1, (i >> 2 & 1) * 2 - 1};
            point(c, r, bevel, 0, sign, 0, 0, paint);
            point(c, r, bevel, 1, sign, 1, 0, paint);
            point(c, r, bevel, 2, sign, 1, 1, paint);
            point(c, r, bevel, 2, sign, 1, 1, paint);
        }
    }

    /** Угловая точка коробки на грани с нормалью вдоль face. */
    private void point(float[] c, float[] r, float bevel, int face, int[] sign, float s, float t, Paint paint) {
        float[] p = new float[6];
        for (int k = 0; k < 3; k++) p[k] = c[k] + sign[k] * (k == face ? r[k] : r[k] - bevel);
        p[3 + face] = sign[face];
        put(p, s, t, paint);
    }

    /** Труба со скруглённым сечением; на камуфляже появляются складки ткани. */
    public void tube(float cx, float cz, float y0, float y1, float rx0, float rz0, float rx1, float rz1, float n, Paint paint) {
        float size = Math.max(Math.max(rx0, rz0), Math.max(rx1, rz1));
        int seg = size > 3 ? detail(24, 12) : size > 1 ? detail(16, 8) : 4;
        if (caps && y1 - y0 > 0.1f && n >= 3 && n < 8) n = 9;
        int rows = Math.max(1, (int) Math.ceil(Math.abs(y1 - y0) / 3f));
        for (int i = 0; i < rows; i++) for (int j = 0; j < seg; j++) {
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int[] k : q) {
                float t = (float) k[0] / rows;
                float y = y0 + (y1 - y0) * t;
                double a = Math.PI * 2 * k[1] / seg;
                float x = pow((float) Math.cos(a), 2f / n), z = pow((float) Math.sin(a), 2f / n);
                float rx = rx0 + (rx1 - rx0) * t, rz = rz0 + (rz1 - rz0) * t;
                put(new float[]{cx + x * rx, y, cz + z * rz, pow(x, n - 1), 0, pow(z, n - 1)},
                        (float) k[1] / seg, t, paint);
            }
        }
        if (caps) for (int e = 0; e < 2; e++) {
            float y = e == 0 ? y0 : y1, rx = e == 0 ? rx0 : rx1, rz = e == 0 ? rz0 : rz1;
            float ny = (e == 0) == (y0 < y1) ? -1 : 1;
            for (int j = 0; j < seg; j++) {
                int[] q = {j, j + 1, j + 1, j};
                for (int c = 0; c < 4; c++) {
                    double a = Math.PI * 2 * q[c] / seg;
                    float r = c < 2 ? 0 : 1;
                    float x = pow((float) Math.cos(a), 2f / n) * r, z = pow((float) Math.sin(a), 2f / n) * r;
                    put(new float[]{cx + x * rx, y, cz + z * rz, 0, ny, 0}, 0.5f + x / 2, 0.5f + z / 2, paint);
                }
            }
        }
    }

    /** Замкнутая оболочка вокруг головы: a0..a1 = угол от направления взгляда. Капюшон и стекло стыкуются без щелей. */
    public void dome(float cy, float r, float a0, float a1, Paint paint) {
        dome(cy, r, a0, a1, 4, paint);
    }

    /** n = прямоугольность: чем больше, тем плотнее оболочка облегает кубическую голову. */
    public void dome(float cy, float r, float a0, float a1, int n, Paint paint) {
        int rows = Math.max(1, (int) Math.ceil(Math.abs(a1 - a0) / 20)), cols = detail(24, 12);
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int[] k : q) {
                double t = Math.toRadians(a0 + (a1 - a0) * k[0] / rows), f = Math.PI * 2 * k[1] / cols;
                float x = (float) (Math.sin(t) * Math.cos(f)), y = (float) (Math.sin(t) * Math.sin(f)), z = (float) -Math.cos(t);
                float len = (float) Math.pow(Math.pow(Math.abs(x), n) + Math.pow(Math.abs(y), n) + Math.pow(Math.abs(z), n), 1.0 / n);
                put(new float[]{x / len * r, cy + y / len * r, z / len * r, pow(x, n - 1), pow(y, n - 1), pow(z, n - 1)}, (float) k[1] / cols, (float) k[0] / rows, paint);
            }
        }
    }

    /** Изогнутая линза или оправа по дуге вокруг головы; -90 градусов = прямо перед лицом. */
    public void lens(float rx, float rz, float a0, float a1, float y, float half, float notch, Paint paint) {
        int seg = detail(12, 6);
        for (int j = 0; j < seg; j++) for (int i = 0; i < 2; i++) {
            int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int[] k : q) {
                float s = (float) k[1] / seg, t = k[0] / 2f, c = s * 2 - 1;
                double a = Math.toRadians(a0 + (a1 - a0) * s);
                float x = pow((float) Math.cos(a), 0.6f), z = pow((float) Math.sin(a), 0.6f);
                float h = half * (float) Math.sqrt(Math.max(0.12f, 1 - c * c * c * c));
                float bottom = h - notch * Math.max(0, 1 - Math.abs(c) * 3.5f);
                float bulge = 0.25f * (float) Math.sin(Math.PI * t);
                put(new float[]{x * (rx + bulge), y - h + (h + bottom) * t, z * (rz + bulge),
                        pow(x, 2.3f), (t - 0.5f) * 0.8f, pow(z, 2.3f)}, s, t, paint);
            }
        }
    }

    /** Свисающий изогнутый лоскут маскхалата. (dx, dz) = направление наружу. */
    public void leaf(float x, float y, float z, float dx, float dz, float len, float width, float twist, Paint paint) {
        float sx = -dz + dx * twist, sz = dx + dz * twist;
        for (int i = 0; i < 2; i++) {
            int[][] q = {{i, -1}, {i + 1, -1}, {i + 1, 1}, {i, 1}};
            for (int[] k : q) {
                float t = k[0] / 2f, w = width * (1 - 0.75f * t) * k[1];
                float away = len * (0.55f * t - 0.25f * t * t);
                put(new float[]{x + dx * away + sx * (w + twist * t), y + len * t * t * 0.85f + len * 0.1f * t, z + dz * away + sz * (w + twist * t),
                        dx, -0.6f, dz}, (k[1] + 1) / 2f, t, paint);
            }
        }
    }

    /** Пятиконечная звезда на передней стороне. */
    public void star(float cx, float cy, float z, float r, Paint paint) {
        for (int i = 0; i < 5; i++) {
            put(new float[]{cx, cy, z - 0.15f, 0, 0, -1}, 0.5f, 0.5f, paint);
            for (int k = -1; k <= 1; k++) {
                double a = Math.toRadians(-90 + i * 72 + k * 36);
                float d = k == 0 ? r : r * 0.42f;
                put(new float[]{cx + (float) Math.cos(a) * d, cy + (float) Math.sin(a) * d, z, 0, 0, -1}, 0.5f, 0.5f, paint);
            }
        }
    }

    /** Плоская грань по четырём точкам. */
    public void face(float ax, float ay, float az, float bx, float by, float bz,
                     float cx, float cy, float cz, float dx, float dy, float dz, Paint paint) {
        float ux = cx - ax, uy = cy - ay, uz = cz - az, vx = dx - bx, vy = dy - by, vz = dz - bz;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float mx = (ax + bx + cx + dx) / 4, my = (ay + by + cy + dy) / 4 + 8, mz = (az + bz + cz + dz) / 4;
        if (nx * mx + ny * my + nz * mz < 0) { nx = -nx; ny = -ny; nz = -nz; }
        put(new float[]{ax, ay, az, nx, ny, nz}, 0, 0, paint);
        put(new float[]{bx, by, bz, nx, ny, nz}, 1, 0, paint);
        put(new float[]{cx, cy, cz, nx, ny, nz}, 1, 1, paint);
        put(new float[]{dx, dy, dz, nx, ny, nz}, 0, 1, paint);
    }

    /** Четырёхугольник с заданными нормалями: каждая точка {x, y, z, nx, ny, nz}. */
    public void quad(float[] a, float[] b, float[] c, float[] d, Paint paint) {
        put(a, 0, 0, paint);
        put(b, 1, 0, paint);
        put(c, 1, 1, paint);
        put(d, 0, 1, paint);
    }

    /** Труба круглого сечения по ломаной: валики, бинты, флаконы, шнуры. points = {x, y, z}. */
    public void sweep(float[][] points, float radius, boolean closed, boolean ends, int sides, Paint paint) {
        int n = points.length;
        float[][][] rings = new float[n][sides][];
        for (int i = 0; i < n; i++) {
            float[] prev = points[closed ? (i + n - 1) % n : Math.max(0, i - 1)];
            float[] next = points[closed ? (i + 1) % n : Math.min(n - 1, i + 1)];
            float[] t = unit(next[0] - prev[0], next[1] - prev[1], next[2] - prev[2]);
            float[] u = Math.abs(t[2]) < 0.9f ? unit(t[1], -t[0], 0) : unit(0, t[2], -t[1]);
            float[] v = {t[1] * u[2] - t[2] * u[1], t[2] * u[0] - t[0] * u[2], t[0] * u[1] - t[1] * u[0]};
            for (int j = 0; j < sides; j++) {
                double a = Math.PI * 2 * j / sides;
                float c = (float) Math.cos(a), s = (float) Math.sin(a);
                float nx = u[0] * c + v[0] * s, ny = u[1] * c + v[1] * s, nz = u[2] * c + v[2] * s;
                rings[i][j] = new float[]{points[i][0] + nx * radius, points[i][1] + ny * radius,
                        points[i][2] + nz * radius, nx, ny, nz};
            }
        }
        for (int i = 0; i < (closed ? n : n - 1); i++)
            for (int j = 0; j < sides; j++)
                quad(rings[i][j], rings[(i + 1) % n][j], rings[(i + 1) % n][(j + 1) % sides], rings[i][(j + 1) % sides], paint);
        if (closed || !ends) return;
        for (int e = 0; e < 2; e++) {
            int i = e == 0 ? 0 : n - 1;
            float[] p = points[i], q = points[e == 0 ? 1 : n - 2];
            float[] t = unit(p[0] - q[0], p[1] - q[1], p[2] - q[2]);
            float[] mid = {p[0], p[1], p[2], t[0], t[1], t[2]};
            for (int j = 0; j < sides; j++) {
                float[] a = rings[i][j].clone(), b = rings[i][(j + 1) % sides].clone();
                System.arraycopy(t, 0, a, 3, 3);
                System.arraycopy(t, 0, b, 3, 3);
                quad(mid, a, b, mid, paint);
            }
        }
    }

    private static float[] unit(float x, float y, float z) {
        float l = (float) Math.sqrt(x * x + y * y + z * z);
        return l < 1e-6f ? new float[]{1, 0, 0} : new float[]{x / l, y / l, z / l};
    }
}
