package com.netheritesupremo.cavebiome;

/** Define onde ficam as regioes dos biomas de caverna (funcao deterministica da semente; sem depender do gerador de biomas). */
public final class CaveRegions {
    public enum Kind { NONE, HORROR, LEMON, DIAMOND, PRIMORDIAL }

    public static final int CELL = 224;
    /** Nivel da agua do Oceano Primordial e faixa dos rios de suco (y). */
    public static final int OCEAN_WATER_Y = 20;
    public static final int RIVER_BOTTOM = 4;
    public static final int RIVER_WATER = 8;
    public static final int RIVER_TOP = 12;

    private CaveRegions() {
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static long cellHash(long seed, int cx, int cz) {
        return mix(seed ^ mix(cx * 0x9E3779B97F4A7C15L + cz * 0xC2B2AE3D27D4EB4FL));
    }

    public static Kind cellKind(long seed, int cx, int cz) {
        double r = ((cellHash(seed, cx, cz) >>> 11) & 0xFFFFF) / 1048576.0D;
        if (r < 0.22D) {
            return Kind.HORROR;
        }
        if (r < 0.42D) {
            return Kind.LEMON;
        }
        if (r < 0.50D) {
            return Kind.DIAMOND;
        }
        if (r < 0.64D) {
            return Kind.PRIMORDIAL;
        }
        return Kind.NONE;
    }

    public static int centerX(long seed, int cx, int cz) {
        return cx * CELL + 80 + (int) ((cellHash(seed, cx, cz) >>> 20) & 0x2F);
    }

    public static int centerZ(long seed, int cx, int cz) {
        return cz * CELL + 80 + (int) ((cellHash(seed, cx, cz) >>> 28) & 0x2F);
    }

    private static double radius(long seed, int cx, int cz, Kind kind) {
        double f = ((cellHash(seed, cx, cz) >>> 36) & 0xFF) / 255.0D;
        return switch (kind) {
            case DIAMOND -> 38.0D + 12.0D * f;
            case LEMON -> 95.0D + 35.0D * f; // bem maior que os outros (1.94.0)
            case PRIMORDIAL -> 70.0D + 25.0D * f;
            default -> 44.0D + 16.0D * f;
        };
    }

    private static int priority(Kind kind) {
        return switch (kind) {
            case DIAMOND -> 4;
            case HORROR -> 3;
            case PRIMORDIAL -> 2;
            case LEMON -> 1;
            default -> 0;
        };
    }

    /** Tipo de regiao na coluna (x,z): olha as 9 celulas vizinhas (as regioes grandes passam da propria celula); diamante e terror tem prioridade. */
    public static Kind kindAt(long seed, int x, int z) {
        int cx0 = Math.floorDiv(x, CELL);
        int cz0 = Math.floorDiv(z, CELL);
        Kind best = Kind.NONE;
        for (int cx = cx0 - 1; cx <= cx0 + 1; cx++) {
            for (int cz = cz0 - 1; cz <= cz0 + 1; cz++) {
                Kind kind = cellKind(seed, cx, cz);
                if (kind == Kind.NONE || priority(kind) <= priority(best)) {
                    continue;
                }
                long h = cellHash(seed, cx, cz);
                double ph1 = ((h >>> 44) & 0x3FF) / 163.0D;
                double ph2 = ((h >>> 54) & 0x3FF) / 163.0D;
                double dx = x - centerX(seed, cx, cz);
                double dz = z - centerZ(seed, cx, cz);
                double d = Math.sqrt(dx * dx + dz * dz);
                double wob = 9.0D * Math.sin(x * 0.055D + ph1) + 8.0D * Math.sin(z * 0.05D + ph2);
                if (d + wob < radius(seed, cx, cz, kind)) {
                    best = kind;
                }
            }
        }
        return best;
    }

    /** Coluna de rio de suco (so na regiao de limao): linhas onde um ruido 2D cruza 0.5. */
    public static boolean isRiver(long seed, int x, int z) {
        double n = noise(seed + 31L, x * 0.013D, 7.0D, z * 0.013D);
        double w = 0.016D + 0.010D * noise(seed + 47L, x * 0.03D, 3.0D, z * 0.03D);
        return Math.abs(n - 0.5D) < w;
    }

    /** Trechos verdes (suco de limao taiti) e amarelos (suco de limao) dos rios. */
    public static boolean limeRiver(long seed, int x, int z) {
        return noise(seed + 77L, x * 0.012D, 5.0D, z * 0.012D) > 0.5D;
    }

    // ---------------------------------------------------------------- ruido 3D simples (cavernas)
    private static double lattice(long seed, int x, int y, int z) {
        long h = seed + x * 374761393L + y * 668265263L + z * 2147483647L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= h >>> 16;
        return (h & 0xFFFFL) / 65535.0D;
    }

    private static double fade(double t) {
        return t * t * (3.0D - 2.0D * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    public static double noise(long seed, double x, double y, double z) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int zi = (int) Math.floor(z);
        double fx = fade(x - xi);
        double fy = fade(y - yi);
        double fz = fade(z - zi);
        double c00 = lerp(lattice(seed, xi, yi, zi), lattice(seed, xi + 1, yi, zi), fx);
        double c10 = lerp(lattice(seed, xi, yi + 1, zi), lattice(seed, xi + 1, yi + 1, zi), fx);
        double c01 = lerp(lattice(seed, xi, yi, zi + 1), lattice(seed, xi + 1, yi, zi + 1), fx);
        double c11 = lerp(lattice(seed, xi, yi + 1, zi + 1), lattice(seed, xi + 1, yi + 1, zi + 1), fx);
        return lerp(lerp(c00, c10, fy), lerp(c01, c11, fy), fz);
    }

    /** Cavernas amplas do Oceano Primordial (cerca de metade do volume e aberto). */
    public static boolean isOpenWide(long seed, int x, int y, int z) {
        double n = 0.65D * noise(seed + 5L, x * 0.035D, y * 0.07D, z * 0.035D) + 0.35D * noise(seed + 6L, x * 0.08D, y * 0.12D, z * 0.08D);
        return n > 0.5D;
    }

    public static boolean isOpen(long seed, int x, int y, int z) {
        double n = 0.65D * noise(seed, x * 0.04D, y * 0.06D, z * 0.04D) + 0.35D * noise(seed + 1L, x * 0.09D, y * 0.12D, z * 0.09D);
        return n > 0.62D;
    }
}
