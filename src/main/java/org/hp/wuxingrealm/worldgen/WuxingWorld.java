package org.hp.wuxingrealm.worldgen;

import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.hp.wuxingrealm.config.WuxingConfig;

public final class WuxingWorld {
    public static final int BASE_HEIGHT = 72;
    public static final int WATER_LEVEL = 64;
    public static final int LAVA_LEVEL = 69;
    public static final int SALT_FLAT_LEVEL = -94;
    public static final int UNDERGROUND_TOP = -36;
    public static final int SEAL_BOTTOM = -33;
    public static final int SEAL_TOP = -31;
    public static final int CAVERN_CEILING = -40;
    public static final int SINKHOLE_GRID = 256;
    public static final int VOLCANO_GRID = 384;
    public static final int SKYFALL_GRID = 384;
    public static final int LAKE_GRID = 512;
    public static final int SWORD_SHRINE_GRID = 512;
    public static final double LAKE_ISLAND = 11.0;

    public static final int SUBZONE_0 = 0;
    public static final int SUBZONE_1 = 1;
    public static final int SUBZONE_2 = 2;
    public static final double SUBZONE_A_SPLIT = 0.20;
    public static final double SUBZONE_B_SPLIT = 0.02;

    private static final double BLEND = 48.0;
    private static final long CENTER_SALT = 0x51C0E1L;
    private static final long SINKHOLE_SALT = 0x5A1E77L;
    private static final long VOLCANO_SALT = 0x7011CAL;
    private static final long SKYFALL_SALT = 0x39AF2BL;
    private static final long LAKE_SALT = 0x1A4E7EL;
    private static final long SWORD_SHRINE_SALT = 0x570BD5L;
    private static final long MARSH_SITE_SALT = 0x4D41525348L;

    private static final Map<RandomState, WuxingWorld> BY_STATE = new WeakHashMap<>();
    private static final ThreadLocal<Scratch> SCRATCH = ThreadLocal.withInitial(Scratch::new);

    private final NormalNoise warpX;
    private final NormalNoise warpZ;
    private final NormalNoise detailX;
    private final NormalNoise detailZ;
    private final NormalNoise hills;
    private final NormalNoise ridge;
    private final NormalNoise crest;
    private final NormalNoise fine;
    private final NormalNoise islands;
    private final NormalNoise crack;
    private final NormalNoise gully;
    private final NormalNoise cavern;
    private final NormalNoise hang;
    private final NormalNoise pillar;
    private final NormalNoise subzoneA;
    private final NormalNoise subzoneB;
    private final NormalNoise underZoneA;
    private final NormalNoise underZoneB;
    private final long seed;

    public WuxingWorld(NormalNoise warpX, NormalNoise warpZ, NormalNoise detailX, NormalNoise detailZ,
                       NormalNoise hills, NormalNoise ridge, NormalNoise crest, NormalNoise fine, NormalNoise islands,
                       NormalNoise crack, NormalNoise gully, NormalNoise cavern, NormalNoise hang, NormalNoise pillar,
                       @Nullable NormalNoise subzoneA, @Nullable NormalNoise subzoneB,
                       @Nullable NormalNoise underZoneA, @Nullable NormalNoise underZoneB) {
        this.warpX = warpX;
        this.warpZ = warpZ;
        this.detailX = detailX;
        this.detailZ = detailZ;
        this.hills = hills;
        this.ridge = ridge;
        this.crest = crest;
        this.fine = fine;
        this.islands = islands;
        this.crack = crack;
        this.gully = gully;
        this.cavern = cavern;
        this.hang = hang;
        this.pillar = pillar;
        this.subzoneA = subzoneA;
        this.subzoneB = subzoneB;
        this.underZoneA = underZoneA;
        this.underZoneB = underZoneB;
        long a = Double.doubleToLongBits(v(warpX, 1234.5678, -8765.4321));
        long b = Double.doubleToLongBits(v(warpZ, -321.123, 777.777));
        long c = Double.doubleToLongBits(v(detailX, 4321.5, 987.25));
        this.seed = mix(a * 31 + mix(b) * 17 + c);
    }

    public static WuxingWorld of(RandomState state) {
        synchronized (BY_STATE) {
            return BY_STATE.computeIfAbsent(state, s -> new WuxingWorld(
                    s.getOrCreateNoise(WuxingNoises.WARP_X),
                    s.getOrCreateNoise(WuxingNoises.WARP_Z),
                    s.getOrCreateNoise(WuxingNoises.DETAIL_X),
                    s.getOrCreateNoise(WuxingNoises.DETAIL_Z),
                    s.getOrCreateNoise(WuxingNoises.HILLS),
                    s.getOrCreateNoise(WuxingNoises.RIDGE),
                    s.getOrCreateNoise(WuxingNoises.CREST),
                    s.getOrCreateNoise(WuxingNoises.FINE),
                    s.getOrCreateNoise(WuxingNoises.ISLANDS),
                    s.getOrCreateNoise(WuxingNoises.CRACK),
                    s.getOrCreateNoise(WuxingNoises.GULLY),
                    s.getOrCreateNoise(WuxingNoises.CAVERN),
                    s.getOrCreateNoise(WuxingNoises.HANG),
                    s.getOrCreateNoise(WuxingNoises.PILLAR),
                    s.getOrCreateNoise(WuxingNoises.SUBZONE_A),
                    s.getOrCreateNoise(WuxingNoises.SUBZONE_B),
                    s.getOrCreateNoise(WuxingNoises.UNDER_ZONE_A),
                    s.getOrCreateNoise(WuxingNoises.UNDER_ZONE_B)));
        }
    }

    public int surfaceSubZone(int x, int z) {
        if (v(subzoneA, x, z) > SUBZONE_A_SPLIT) {
            return SUBZONE_2;
        }
        return v(subzoneB, x, z) > SUBZONE_B_SPLIT ? SUBZONE_1 : SUBZONE_0;
    }

    public int underSubZone(int x, int z) {
        if (v(underZoneA, x, z) > SUBZONE_A_SPLIT) {
            return SUBZONE_2;
        }
        return v(underZoneB, x, z) > SUBZONE_B_SPLIT ? SUBZONE_1 : SUBZONE_0;
    }

    public int subZone(int x, int y, int z) {
        return y < UNDERGROUND_TOP ? underSubZone(x, z) : surfaceSubZone(x, z);
    }

    public double[] surfaceZoneWeights(int x, int z) {
        double w2 = smoothstep(SUBZONE_A_SPLIT - 0.08, SUBZONE_A_SPLIT + 0.08, v(subzoneA, x, z));
        double rem = 1.0 - w2;
        double w1 = rem * smoothstep(SUBZONE_B_SPLIT - 0.08, SUBZONE_B_SPLIT + 0.08, v(subzoneB, x, z));
        double w0 = rem - w1;
        return new double[]{w0, w1, w2};
    }

    public double[] underZoneWeights(int x, int z) {
        double w2 = smoothstep(SUBZONE_A_SPLIT - 0.08, SUBZONE_A_SPLIT + 0.08, v(underZoneA, x, z));
        double rem = 1.0 - w2;
        double w1 = rem * smoothstep(SUBZONE_B_SPLIT - 0.08, SUBZONE_B_SPLIT + 0.08, v(underZoneB, x, z));
        double w0 = rem - w1;
        return new double[]{w0, w1, w2};
    }

    public Sample sample(double x, double z) {
        double size = WuxingConfig.cellSize();
        double warp = size * 0.07;
        double wx = x + v(warpX, x, z) * warp + v(detailX, x, z) * 16.0;
        double wz = z + v(warpZ, x, z) * warp + v(detailZ, x, z) * 16.0;
        double fx = wx / size;
        double fz = wz / size;
        int gx = Mth.floor(fx + 0.5);
        int gz = Mth.floor(fz + 0.5);
        double u = fx - gx;
        double w = fz - gz;
        long h = hash(CENTER_SALT, gx, gz);
        double cu = (unit(h) - 0.5) * 0.12;
        double cv = (unit(mix(h)) - 0.5) * 0.12;
        double du = u - cu;
        double dv = w - cv;
        double[] ratios = {du / (0.5 - cu), dv / (0.5 - cv), -du / (0.5 + cu), -dv / (0.5 + cv)};
        int best = 0;
        for (int i = 1; i < 4; i++) {
            if (ratios[i] > ratios[best]) {
                best = i;
            }
        }
        double second = -Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            if (i != best && ratios[i] > second) {
                second = ratios[i];
            }
        }
        double edge = size * Math.min(Math.min(0.5 - u, u + 0.5), Math.min(0.5 - w, w + 0.5));
        double diag = (ratios[best] - second) * size * 0.35355;
        double weight = smooth(Math.min(edge, diag) / BLEND);
        return new Sample(WuxingElement.byId(best), weight, gx, gz);
    }

    public int biomeCode(int x, int z) {
        Scratch s = SCRATCH.get();
        if (s.owner != this) {
            s.reset(this);
        }
        if (s.layoutValid && s.layoutX == x && s.layoutZ == z) {
            return s.layoutCode;
        }
        Sample sample = sample(x, z);
        s.layoutX = x;
        s.layoutZ = z;
        s.layoutValid = true;
        s.layoutCode = sample.sector().ordinal();
        return s.layoutCode;
    }

    public Column column(int x, int z) {
        Scratch s = SCRATCH.get();
        if (s.owner != this) {
            s.reset(this);
        }
        Column c = s.column;
        if (c.valid && c.x == x && c.z == z) {
            return c;
        }
        compute(x, z, c, s);
        return c;
    }

    public double density(int x, int y, int z) {
        Column c = column(x, z);
        double d = (c.surface - y) * 0.25;
        double band = Math.min(y - c.floor, c.ceil - y);
        double flare = 0.12 * Math.max(0.0, 1.0 - (y - c.floor) / 10.0) + 0.12 * Math.max(0.0, 1.0 - (c.ceil - y) / 10.0);
        double open = Math.min(band, -(c.pillar + flare) * 40.0);
        if (y > c.floor) {
            open = Math.max(open, Math.min(c.shaft, y - c.floor));
        }
        return Mth.clamp(Math.min(d, -open * 0.25), -32.0, 32.0);
    }

    public double preliminary(int x, int y, int z) {
        return Mth.clamp((column(x, z).surface - y) * 0.25, -32.0, 32.0);
    }

    private void compute(int x, int z, Column c, Scratch s) {
        Sample sample = sample(x, z);
        double shaft = -1.0E9;
        double elem;
        switch (sample.sector()) {
            case WOOD -> {
                double[] zw = surfaceZoneWeights(x, z);
                double hForest = Math.max(66.0, 74.5 + 8.5 * v(hills, x, z));
                double hMeadow = Math.max(62.8, 69.2 + 4.4 * v(hills, x * 0.55 + 3100.0, z * 0.55 - 3100.0));
                double bambooHill = Math.max(0.0, 0.52 + v(hills, x * 0.85 - 4200.0, z * 0.85 + 4200.0));
                double hBamboo = 75.5 + 11.5 * bambooHill + 4.2 * Math.abs(v(crest, x, z));
                elem = zw[0] * hForest + zw[1] * hMeadow + zw[2] * hBamboo;
                Landmark lake = lake(Math.floorDiv(x, LAKE_GRID), Math.floorDiv(z, LAKE_GRID), s);
                if (lake != null) {
                    elem = lakeShape(lake, x, z, elem);
                }
            }
            case WATER -> {
                double[] zw = surfaceZoneWeights(x, z);
                double bed = 61.0 + 1.5 * v(hills, x + 5000.0, z - 5000.0);
                double rise = smoothstep(0.3, 0.55, v(islands, x, z));
                double hMarsh = bed + rise * (67.0 + 4.0 * v(crest, x + 1234.0, z) - bed);
                double rawShoal = 63.4 + 2.5 * v(islands, x * 1.15 - 3600.0, z * 1.15 + 3600.0)
                        + 0.9 * v(hills, x * 0.8 + 2200.0, z * 0.8);
                double hShoal = Mth.lerp(0.55, rawShoal, Math.round(rawShoal)) + 0.35 * v(fine, x, z);
                // 保持湖床在注水深度内。由岛心向外依次是草坪、浅岸与深水道，高峰只在离散的地物点拔起。
                double channel = Math.max(WATER_LEVEL - 7.0, 58.6 + 1.7 * v(hills, x - 4800.0, z + 4800.0));
                double coast = v(islands, x * 1.12 + 5200.0, z * 1.12 - 5200.0) + 0.07 * v(fine, x, z);
                double bank = smoothstep(0.07, 0.39, coast);
                double upland = smoothstep(0.38, 0.79, coast);
                double hStacks = Mth.lerp(bank, channel, 65.6) + upland * (3.2 + 2.0 * v(crest, x, z));
                elem = zw[0] * hMarsh + zw[1] * hShoal + zw[2] * hStacks;
                Landmark hole = sinkhole(Math.floorDiv(x, SINKHOLE_GRID), Math.floorDiv(z, SINKHOLE_GRID), s);
                if (hole != null) {
                    double d = hole.distance(x, z);
                    double rim = 69.0 - Math.max(0.0, d - hole.radius() - 2.0) * 1.2;
                    elem = Math.max(elem, rim);
                    shaft = hole.radius() - d;
                }
                Landmark sky = skyfall(Math.floorDiv(x, SKYFALL_GRID), Math.floorDiv(z, SKYFALL_GRID), s);
                if (sky != null) {
                    double sd = sky.distance(x, z);
                    double outer = sky.radius() + 14.0;
                    if (sd < outer) {
                        double basin = 58.2 + Math.min(12.0, sd) * 0.15;
                        elem = sd <= 12.0 ? basin : Mth.lerp(smooth((sd - 12.0) / (outer - 12.0)), basin, elem);
                    }
                    shaft = Math.max(shaft, 3.4 - sd);
                }
            }
            case METAL -> {
                double[] zw = surfaceZoneWeights(x, z);
                double valley = 79.0 + 3.0 * v(hills, x + 9000.0, z);
                double crest01 = Mth.clamp(0.5 + v(crest, x, z) * 0.8, 0.0, 1.0);
                double major = blade(1.0 - Math.abs(v(ridge, x, z)), 0.84) * (55.0 + 50.0 * crest01);
                double minor = blade(1.0 - Math.abs(v(ridge, x * 1.7 + 4000.0, z * 1.7 - 4000.0)), 0.88) * (20.0 + 25.0 * crest01);
                double top = Math.max(major, minor);
                double hRidges = valley + top + (top > 4.0 ? v(fine, x, z) * 3.0 : 0.0);
                double craterWave = Math.sin(v(hills, x * 0.8 - 5100.0, z * 0.8 + 5100.0) * 4.2);
                double hMagnet = 84.5 + 4.8 * v(hills, x * 0.6 + 6200.0, z * 0.6 - 6200.0) + 2.4 * craterWave + 0.8 * v(fine, x, z);
                double rawForge = 86.0 + 13.5 * (0.5 + 0.5 * v(hills, x * 0.65 - 2800.0, z * 0.65 - 2800.0))
                        + 3.5 * Math.abs(v(crest, x * 0.9 + 1700.0, z * 0.9));
                double hForge = Mth.lerp(0.66, rawForge, Math.floor(rawForge / 3.0) * 3.0) + 0.6 * v(fine, x, z);
                elem = zw[0] * hRidges + zw[1] * hMagnet + zw[2] * hForge;
                Landmark shrine = swordShrine(Math.floorDiv(x, SWORD_SHRINE_GRID), Math.floorDiv(z, SWORD_SHRINE_GRID), s);
                if (shrine != null) {
                    elem = swordShrineShape(shrine, x, z, elem);
                    shaft = 3.2 - shrine.distance(x, z);
                }
            }
            default -> {
                double[] zw = surfaceZoneWeights(x, z);
                double plate = 83.0 + 4.0 * v(hills, x - 7000.0, z + 1000.0);
                double cr = Math.min(Math.abs(v(crack, x, z)), Math.abs(v(crack, x * 1.37 + 3000.0, z * 1.37 - 2000.0)));
                double k = 1.0 - smoothstep(0.035, 0.09, cr);
                double hRift = plate - k * (plate - 66.0);
                double rawSinter = 74.2 + 5.6 * (0.5 + 0.5 * v(hills, x * 0.7 - 3200.0, z * 0.7 + 3200.0));
                double hSinter = Mth.lerp(0.62, rawSinter, Math.floor(rawSinter * 0.5) / 0.5) + 0.7 * v(fine, x, z);
                double hPillars = 85.5 + 5.5 * v(hills, x * 0.8 + 4600.0, z * 0.8 - 4600.0)
                        + 4.8 * Math.abs(v(ridge, x * 0.9 - 2100.0, z * 0.9 + 2100.0));
                elem = zw[0] * hRift + zw[1] * hSinter + zw[2] * hPillars;
                Landmark cone = volcano(Math.floorDiv(x, VOLCANO_GRID), Math.floorDiv(z, VOLCANO_GRID), s);
                if (cone != null) {
                    double d = cone.distance(x, z);
                    if (d < cone.radius()) {
                        double t = 1.0 - d / cone.radius();
                        double craterR = cone.radius() * 0.24;
                        double height = cone.height() * Math.pow(t, 1.6);
                        if (d < craterR) {
                            double rimH = cone.height() * Math.pow(0.76, 1.6);
                            double q = d / craterR;
                            height = rimH - 14.0 * (1.0 - q * q);
                        }
                        elem = Math.max(elem, plate + height);
                    }
                    shaft = 4.6 - d;
                }
            }
        }
        double weight = sample.weight();
        c.surface = BASE_HEIGHT + weight * (elem - BASE_HEIGHT);
        double floor = Math.max(-93.0, -89.0 + 4.0 * v(cavern, x, z));
        double[] uzw = underZoneWeights(x, z);
        switch (sample.sector()) {
            case WATER -> {
                double dune = Math.max(0.0, 1.0 - Math.abs(v(islands, x * 1.6 + 3000.0, z * 0.5 - 3000.0)) * 3.0);
                double fDune = floor + 5.8 * dune * dune;
                double fSalt = -96.5 + 0.6 * v(fine, x, z);
                double fYardang = -88.5 + 3.8 * Math.abs(v(ridge, x * 1.15 - 1900.0, z * 1.15 + 1900.0));
                double target = uzw[0] * fDune + uzw[1] * fSalt + uzw[2] * fYardang;
                floor = Mth.lerp(weight, floor, target);
            }
            case FIRE -> {
                double fCascade = floor;
                double fMirror = -90.8 + 0.4 * v(fine, x, z);
                double fDrift = floor + 3.4 * (0.5 + 0.5 * v(hills, x * 0.85 - 2400.0, z * 0.85 + 2400.0));
                floor = Mth.lerp(weight, floor, uzw[0] * fCascade + uzw[1] * fMirror + uzw[2] * fDrift);
            }
            case WOOD -> {
                double fRoot = floor + 1.2 * v(fine, x, z);
                double fBone = floor - 2.4;
                double fSpore = floor + 2.2 * (0.5 + 0.5 * v(hills, x * 0.8 + 1500.0, z * 0.8 - 1500.0));
                floor = Mth.lerp(weight, floor, uzw[0] * fRoot + uzw[1] * fBone + uzw[2] * fSpore);
            }
            case METAL -> {
                double fStal = floor;
                double fVitriol = floor - 2.0;
                double fSmelt = Mth.lerp(0.55, floor + 1.5, Math.round((floor + 1.5) * 0.5) / 0.5);
                floor = Mth.lerp(weight, floor, uzw[0] * fStal + uzw[1] * fVitriol + uzw[2] * fSmelt);
            }
        }
        c.floor = floor;
        c.ceil = CAVERN_CEILING - 3.0 * v(cavern, x - 3333.0, z + 3333.0) - 26.0 * smoothstep(0.2, 0.65, v(hang, x, z));
        c.pillar = v(pillar, x, z) - 0.5;
        c.shaft = shaft;
        c.x = x;
        c.z = z;
        c.valid = true;
    }

    @Nullable
    public Landmark sinkhole(int gx, int gz) {
        return sinkhole(gx, gz, null);
    }

    @Nullable
    public Landmark volcano(int gx, int gz) {
        return volcano(gx, gz, null);
    }

    @Nullable
    public Landmark lake(int gx, int gz) {
        return lake(gx, gz, null);
    }

    @Nullable
    public Landmark swordShrine(int gx, int gz) {
        return swordShrine(gx, gz, null);
    }

    @Nullable
    public Landmark skyfall(int gx, int gz) {
        return skyfall(gx, gz, null);
    }

    public long landmarkSeed(Landmark landmark) {
        return mix(seed ^ LAKE_SALT ^ Double.doubleToLongBits(landmark.x() * 31.0 + landmark.z()));
    }

    // 每区块一个抖动候选点。较高优先级的邻点排除近邻，大小地物共用间距，生成顺序不影响选址。
    @Nullable
    public MarshSite marshSite(int chunkX, int chunkZ) {
        long h = hash(MARSH_SITE_SALT, chunkX, chunkZ);
        int x = (chunkX << 4) + ((int) h & 15);
        int z = (chunkZ << 4) + ((int) (h >>> 4) & 15);
        boolean large = true;
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                long other = hash(MARSH_SITE_SALT, chunkX + i, chunkZ + j);
                if (other <= h) continue;
                int dx = ((chunkX + i) << 4) + ((int) other & 15) - x;
                int dz = ((chunkZ + j) << 4) + ((int) (other >>> 4) & 15) - z;
                int distance = dx * dx + dz * dz;
                if (distance < 18 * 18) return null;
                if (distance < 26 * 26) large = false;
            }
        }
        return new MarshSite(x, z, large, mix(h));
    }

    public record MarshSite(int x, int z, boolean large, long seed) {}

    public double marshVegetation(int x, int z) {
        return v(fine, x * 0.64 - 1940.0, z * 0.64 + 730.0);
    }

    public boolean inLakeArea(int x, int z, double margin) {
        Landmark lake = lake(Math.floorDiv(x, LAKE_GRID), Math.floorDiv(z, LAKE_GRID));
        return lake != null && lake.distance(x, z) < lake.radius() + margin;
    }

    public boolean inSinkholeArea(int x, int z, double margin) {
        Landmark hole = sinkhole(Math.floorDiv(x, SINKHOLE_GRID), Math.floorDiv(z, SINKHOLE_GRID));
        return hole != null && hole.distance(x, z) < hole.radius() + margin;
    }

    public boolean inSkyfallArea(int x, int z, double margin) {
        Landmark sky = skyfall(Math.floorDiv(x, SKYFALL_GRID), Math.floorDiv(z, SKYFALL_GRID));
        return sky != null && sky.distance(x, z) < sky.radius() + margin;
    }

    public boolean inSwordShrineArea(int x, int z, double margin) {
        Landmark shrine = swordShrine(Math.floorDiv(x, SWORD_SHRINE_GRID), Math.floorDiv(z, SWORD_SHRINE_GRID));
        return shrine != null && shrine.distance(x, z) < shrine.radius() + margin;
    }

    public boolean inVolcanoCrater(int x, int z, double margin) {
        Landmark cone = volcano(Math.floorDiv(x, VOLCANO_GRID), Math.floorDiv(z, VOLCANO_GRID));
        return cone != null && cone.distance(x, z) < cone.radius() * 0.24 + margin;
    }

    public int woodZone(int x, int z) {
        return surfaceSubZone(x, z);
    }

    private double lakeShape(Landmark lake, int x, int z, double elem) {
        double d = lake.distance(x, z);
        double r = lake.radius();
        if (d >= r + 14.0) {
            return elem;
        }
        if (d < LAKE_ISLAND) {
            return 67.5 + (LAKE_ISLAND - d) * 0.15;
        }
        if (d < LAKE_ISLAND + 5.0) {
            return 67.5 - (d - LAKE_ISLAND) / 5.0 * 9.5;
        }
        if (d < r - 7.0) {
            return 58.0 + 1.2 * v(fine, x, z);
        }
        if (d < r) {
            return 58.0 + (d - (r - 7.0)) / 7.0 * 5.5;
        }
        return Mth.lerp(smooth((d - r) / 14.0), 63.5, elem);
    }

    private double swordShrineShape(Landmark shrine, int x, int z, double elem) {
        double d = shrine.distance(x, z);
        double r = shrine.radius();
        if (d >= r + 24.0) {
            return elem;
        }
        double basin;
        if (d < 9.0) {
            basin = 82.2 - d * 0.2;
        } else if (d < r - 5.0) {
            basin = 80.2 + 0.7 * v(fine, x, z);
        } else if (d < r) {
            double t = (d - (r - 5.0)) / 5.0;
            basin = 80.2 + Math.sin(t * Math.PI) * 3.8;
        } else {
            return Mth.lerp(smooth((d - r) / 24.0), 80.8, elem);
        }
        return basin;
    }

    @Nullable
    private Landmark swordShrine(int gx, int gz, @Nullable Scratch s) {
        long key = pack(gx, gz);
        if (s != null && s.shrineValid && s.shrineKey == key) {
            return s.shrine;
        }
        Landmark result = null;
        long h = hash(SWORD_SHRINE_SALT, gx, gz);
        if (unit(h) < 0.80) {
            long h2 = mix(h);
            long h3 = mix(h2);
            long h4 = mix(h3);
            double cx = gx * (double) SWORD_SHRINE_GRID + 128.0 + unit(h2) * (SWORD_SHRINE_GRID - 256.0);
            double cz = gz * (double) SWORD_SHRINE_GRID + 128.0 + unit(h3) * (SWORD_SHRINE_GRID - 256.0);
            double radius = 32.0 + unit(h4) * 8.0;
            boolean inside = surfaceSubZone(Mth.floor(cx), Mth.floor(cz)) == SUBZONE_0;
            for (int i = 0; i < 5 && inside; i++) {
                double px = i == 0 ? cx : cx + Math.cos(i * Math.PI * 0.5) * (radius + 28.0);
                double pz = i == 0 ? cz : cz + Math.sin(i * Math.PI * 0.5) * (radius + 28.0);
                Sample at = sample(px, pz);
                inside = at.sector() == WuxingElement.METAL && at.weight() > 0.95;
            }
            if (inside) {
                result = new Landmark(Math.floor(cx) + 0.5, Math.floor(cz) + 0.5, radius, 88.0 + unit(mix(h4)) * 24.0);
            }
        }
        if (s != null) {
            s.shrineKey = key;
            s.shrine = result;
            s.shrineValid = true;
        }
        return result;
    }

    @Nullable
    private Landmark lake(int gx, int gz, @Nullable Scratch s) {
        long key = pack(gx, gz);
        if (s != null && s.lakeValid && s.lakeKey == key) {
            return s.lake;
        }
        Landmark result = null;
        long h = hash(LAKE_SALT, gx, gz);
        if (unit(h) < 0.82) {
            long h2 = mix(h);
            long h3 = mix(h2);
            long h4 = mix(h3);
            double cx = gx * (double) LAKE_GRID + 120.0 + unit(h2) * (LAKE_GRID - 240.0);
            double cz = gz * (double) LAKE_GRID + 120.0 + unit(h3) * (LAKE_GRID - 240.0);
            double radius = 30.0 + unit(h4) * 15.0;
            boolean inside = surfaceSubZone(Mth.floor(cx), Mth.floor(cz)) == SUBZONE_0;
            for (int i = 0; i < 5 && inside; i++) {
                double px = i == 0 ? cx : cx + Math.cos(i * Math.PI * 0.5) * (radius + 30.0);
                double pz = i == 0 ? cz : cz + Math.sin(i * Math.PI * 0.5) * (radius + 30.0);
                Sample at = sample(px, pz);
                inside = at.sector() == WuxingElement.WOOD && at.weight() > 0.95;
            }
            if (inside) {
                result = new Landmark(Math.floor(cx) + 0.5, Math.floor(cz) + 0.5, radius, 70.0 + unit(mix(h4)) * 20.0);
            }
        }
        if (s != null) {
            s.lakeKey = key;
            s.lake = result;
            s.lakeValid = true;
        }
        return result;
    }

    @Nullable
    private Landmark sinkhole(int gx, int gz, @Nullable Scratch s) {
        long key = pack(gx, gz);
        if (s != null && s.sinkholeValid && s.sinkholeKey == key) {
            return s.sinkhole;
        }
        Landmark result = null;
        long h = hash(SINKHOLE_SALT, gx, gz);
        if (unit(h) < 0.78) {
            long h2 = mix(h);
            long h3 = mix(h2);
            double cx = gx * (double) SINKHOLE_GRID + 40.0 + unit(h2) * (SINKHOLE_GRID - 80.0);
            double cz = gz * (double) SINKHOLE_GRID + 40.0 + unit(h3) * (SINKHOLE_GRID - 80.0);
            Sample at = sample(cx, cz);
            if (at.sector() == WuxingElement.WATER && at.weight() > 0.95
                    && surfaceSubZone(Mth.floor(cx), Mth.floor(cz)) == SUBZONE_0) {
                result = new Landmark(Math.floor(cx) + 0.5, Math.floor(cz) + 0.5, 9.0 + unit(mix(h3)) * 5.0, 0.0);
            }
        }
        if (s != null) {
            s.sinkholeKey = key;
            s.sinkhole = result;
            s.sinkholeValid = true;
        }
        return result;
    }

    @Nullable
    private Landmark skyfall(int gx, int gz, @Nullable Scratch s) {
        long key = pack(gx, gz);
        if (s != null && s.skyfallValid && s.skyfallKey == key) {
            return s.skyfall;
        }
        Landmark result = null;
        long h = hash(SKYFALL_SALT, gx, gz);
        if (unit(h) < 0.85) {
            long h2 = mix(h);
            long h3 = mix(h2);
            long h4 = mix(h3);
            double cx = gx * (double) SKYFALL_GRID + 104.0 + unit(h2) * (SKYFALL_GRID - 208.0);
            double cz = gz * (double) SKYFALL_GRID + 104.0 + unit(h3) * (SKYFALL_GRID - 208.0);
            double radius = 15.0 + unit(h4) * 5.0;
            boolean inside = surfaceSubZone(Mth.floor(cx), Mth.floor(cz)) == SUBZONE_0;
            for (int i = 0; i < 5 && inside; i++) {
                double px = i == 0 ? cx : cx + Math.cos(i * Math.PI * 0.5) * (radius + 26.0);
                double pz = i == 0 ? cz : cz + Math.sin(i * Math.PI * 0.5) * (radius + 26.0);
                Sample at = sample(px, pz);
                inside = at.sector() == WuxingElement.WATER && at.weight() > 0.96;
            }
            if (inside) {
                int sgx = Math.floorDiv(Mth.floor(cx), SINKHOLE_GRID);
                int sgz = Math.floorDiv(Mth.floor(cz), SINKHOLE_GRID);
                for (int dx = -1; dx <= 1 && inside; dx++) {
                    for (int dz = -1; dz <= 1 && inside; dz++) {
                        Landmark nearHole = sinkhole(sgx + dx, sgz + dz, null);
                        if (nearHole != null && nearHole.distance(cx, cz) < 96.0) {
                            inside = false;
                        }
                    }
                }
            }
            if (inside) {
                result = new Landmark(Math.floor(cx) + 0.5, Math.floor(cz) + 0.5, radius, 148.0 + unit(mix(h4)) * 18.0);
            }
        }
        if (s != null) {
            s.skyfallKey = key;
            s.skyfall = result;
            s.skyfallValid = true;
        }
        return result;
    }

    @Nullable
    private Landmark volcano(int gx, int gz, @Nullable Scratch s) {
        long key = pack(gx, gz);
        if (s != null && s.volcanoValid && s.volcanoKey == key) {
            return s.volcano;
        }
        Landmark result = null;
        long h = hash(VOLCANO_SALT, gx, gz);
        if (unit(h) < 0.78) {
            long h2 = mix(h);
            long h3 = mix(h2);
            long h4 = mix(h3);
            double cx = gx * (double) VOLCANO_GRID + 104.0 + unit(h2) * (VOLCANO_GRID - 208.0);
            double cz = gz * (double) VOLCANO_GRID + 104.0 + unit(h3) * (VOLCANO_GRID - 208.0);
            Sample at = sample(cx, cz);
            if (at.sector() == WuxingElement.FIRE && at.weight() > 0.99
                    && surfaceSubZone(Mth.floor(cx), Mth.floor(cz)) == SUBZONE_0) {
                result = new Landmark(Math.floor(cx) + 0.5, Math.floor(cz) + 0.5, 60.0 + unit(h4) * 40.0, 45.0 + unit(mix(h4)) * 30.0);
            }
        }
        if (s != null) {
            s.volcanoKey = key;
            s.volcano = result;
            s.volcanoValid = true;
        }
        return result;
    }

    private static double v(@Nullable NormalNoise noise, double x, double z) {
        return noise == null ? 0.0 : noise.getValue(x, 0.0, z);
    }

    private long hash(long salt, int a, int b) {
        return mix(seed ^ salt ^ (a * 0x9E3779B97F4A7C15L) ^ (b * 0xC2B2AE3D27D4EB4FL));
    }

    private static long pack(int a, int b) {
        return ((long) a << 32) ^ (b & 0xFFFFFFFFL);
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static double unit(long h) {
        return (h >>> 11) * 0x1.0p-53;
    }

    private static double blade(double r, double start) {
        double t = Mth.clamp((r - start) / (1.0 - start), 0.0, 1.0);
        return t * Math.sqrt(t);
    }

    private static double smooth(double t) {
        double c = Mth.clamp(t, 0.0, 1.0);
        return c * c * (3.0 - 2.0 * c);
    }

    private static double smoothstep(double a, double b, double x) {
        return smooth((x - a) / (b - a));
    }

    public record Sample(WuxingElement sector, double weight, int cellX, int cellZ) {
    }

    public record Landmark(double x, double z, double radius, double height) {
        public double distance(double px, double pz) {
            double dx = px - x;
            double dz = pz - z;
            return Math.sqrt(dx * dx + dz * dz);
        }
    }

    public static final class Column {
        public double surface;
        public double floor;
        public double ceil;
        public double pillar;
        public double shaft;
        int x;
        int z;
        boolean valid;
    }

    private static final class Scratch {
        WuxingWorld owner;
        final Column column = new Column();
        int layoutX;
        int layoutZ;
        boolean layoutValid;
        int layoutCode;
        long sinkholeKey;
        boolean sinkholeValid;
        Landmark sinkhole;
        long volcanoKey;
        boolean volcanoValid;
        Landmark volcano;
        long lakeKey;
        boolean lakeValid;
        Landmark lake;
        long shrineKey;
        boolean shrineValid;
        Landmark shrine;
        long skyfallKey;
        boolean skyfallValid;
        Landmark skyfall;

        void reset(WuxingWorld world) {
            owner = world;
            column.valid = false;
            layoutValid = false;
            sinkholeValid = false;
            volcanoValid = false;
            lakeValid = false;
            shrineValid = false;
            skyfallValid = false;
        }
    }
}
