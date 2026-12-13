package org.hp.wuxingrealm.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.registry.ModBlocks;
import org.hp.wuxingrealm.registry.ModTags;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import org.hp.wuxingrealm.worldgen.WuxingWorld;
import org.hp.wuxingrealm.worldgen.feature.WaterConfiguration.Type;

final class MarshFormation {
    private static final int WATER = WuxingWorld.WATER_LEVEL;
    private final WorldGenLevel level;
    private final int cx, cz;
    private final int minX, maxX, minZ, maxZ;
    private final RandomSource random;
    private final double cos, sin, phase;
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private final BlockState turf = ModBlocks.MARSH_TURF.get().defaultBlockState();
    private final BlockState limestone = ModBlocks.MIST_LIMESTONE.get().defaultBlockState();
    private final BlockState karst = ModBlocks.WEATHERED_ABYSS_KARST.get().defaultBlockState();
    private final BlockState slate = ModBlocks.ABYSSAL_SLATE.get().defaultBlockState();
    private final BlockState pearl = ModBlocks.PEARL_SHELL_SAND.get().defaultBlockState();
    private final BlockState prism = ModBlocks.TIDAL_PRISM_ROCK.get().defaultBlockState();
    private final BlockState spring = ModBlocks.SPRING_CORE.get().defaultBlockState();
    private boolean placed;

    MarshFormation(WorldGenLevel level, ChunkPos chunk, WuxingWorld.MarshSite site) {
        this.level = level;
        cx = site.x();
        cz = site.z();
        minX = chunk.getMinBlockX() - cx;
        maxX = chunk.getMaxBlockX() - cx;
        minZ = chunk.getMinBlockZ() - cz;
        maxZ = chunk.getMaxBlockZ() - cz;
        random = RandomSource.create(site.seed());
        double angle = random.nextDouble() * Math.PI * 2;
        cos = Math.cos(angle);
        sin = Math.sin(angle);
        phase = random.nextDouble() * Math.PI * 2;
    }

    boolean draw(Type type) {
        // 各区块按同一个种子预先决定形状，裁切后的逐列绘制不再抽取随机数。
        int height = random.nextFloat() < 0.33f ? Mth.nextInt(random, 4, 7) : Mth.nextInt(random, 10, 18);
        double width = 0.85 + random.nextDouble() * 0.26;
        int bridge = Mth.nextInt(random, 7, 12);
        boolean falls = random.nextFloat() < 0.42f;
        if (type != Type.CORAL_SHOAL_REEF) {
            for (int dx = Math.max(minX, -12); dx <= Math.min(maxX, 12); dx++) {
                for (int dz = Math.max(minZ, -12); dz <= Math.min(maxZ, 12); dz++) {
                    if (dx * dx + dz * dz > 144) continue;
                    double u = dx * cos + dz * sin;
                    double v = dz * cos - dx * sin;
                    switch (type) {
                        case MIST_SEA_STACKS -> island(dx, dz, u, v / width, height);
                        case FLOATING_MEDUSA_COURT -> crescent(dx, dz, u, v);
                        case KARST_ARCH -> bridge(dx, dz, u, v, bridge, falls);
                        case PEARL_CORAL_SANCTUARY -> lagoon(dx, dz, u, v);
                        default -> {}
                    }
                }
            }
        }
        switch (type) {
            case FLOATING_MEDUSA_COURT -> medusa();
            case PEARL_CORAL_SANCTUARY -> coralGarden();
            case CORAL_SHOAL_REEF -> reef();
            default -> {}
        }
        return placed;
    }

    private static double smooth(double a, double b, double value) {
        double t = Mth.clamp((value - a) / (b - a), 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    private double ripple(double u, double v) {
        return 0.62 * Math.sin(u * 0.85 + v * 0.35 + phase) + 0.38 * Math.sin(v * 1.45 - phase);
    }

    private boolean local(int dx, int dz) {
        return dx >= minX && dx <= maxX && dz >= minZ && dz <= maxZ;
    }

    private int bed(int dx, int dz) {
        int x = cx + dx, z = cz + dz;
        int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        if (y < WATER - 8 || y > WATER + 6 || !level.getBiome(pos.set(x, WATER, z)).is(WuxingKeys.WATER)
                || !GenUtil.get(level, pos.set(x, y, z)).is(ModTags.WATER_GROUND)) return Integer.MIN_VALUE;
        return y;
    }

    private void put(int dx, int y, int dz, BlockState state) {
        GenUtil.set(level, pos.set(cx + dx, y, cz + dz), state);
        placed = true;
    }

    // 同一岩层使用连续的颜色带，发光藤壶只在水下露出小斑块。
    private void rock(int dx, int dz, int bottom, int top, double wave, BlockState cap) {
        for (int y = bottom; y < top; y++) {
            int band = y - WATER;
            BlockState state;
            if (band < 0) {
                state = band >= -2 && wave > 0.76 ? ModBlocks.BARNACLE_REEF_ROCK.get().defaultBlockState() : slate;
            } else if (band <= 1 || band == 5 + Mth.floor(wave + 0.5) || y == top - 1 && wave > 0.1) {
                state = limestone;
            } else {
                state = karst;
            }
            put(dx, y, dz, state);
        }
        if (top >= bottom) put(dx, top, dz, cap);
    }

    // 一座岛用不等高的主峰、侧肩与潮间石阶组成，留出能走上岸的缓坡。
    private void island(int dx, int dz, double u, double v, int height) {
        double wave = ripple(u, v);
        double shore = Math.hypot(u * 0.72, v + Math.sin(u * 0.39 + phase)) + wave * 0.7;
        if (shore > 7.35) return;
        int floor = bed(dx, dz);
        if (floor == Integer.MIN_VALUE) return;
        double crown = Math.hypot((u + 2.25) * 0.86, (v + 0.85) * 1.16) + wave * 0.62;
        double spur = Math.hypot(u - 3.2, (v - 0.7) * 1.15) - wave * 0.44;
        double primary = 1.0 - smooth(1.38, 5.8, crown);
        double shoulder = 0.52 * (1.0 - smooth(0.96, 4.3, spur));
        double rim = 3.7 * (1.0 - smooth(4.65, 7.35, shore));
        double rise = height * Math.max(primary, shoulder) * (1.0 - smooth(5.0, 7.2, shore));
        double tier = Mth.lerp(0.56, rise, Math.round(rise / 2.0) * 2.0);
        int top = WATER - 2 + Mth.floor(rim + tier + wave * 0.52);
        if (top <= floor) return;
        BlockState cap = top < WATER ? slate : top == WATER || wave < -0.69 ? limestone : turf;
        rock(dx, dz, floor + 1, top, wave, cap);
    }

    // 弯月岛背面略高，两端没入湖水，内湾向水道敞开。
    private void crescent(int dx, int dz, double u, double v) {
        double wave = ripple(u, v);
        double radius = Math.hypot(u, v * 1.09) + 0.58 * wave;
        double inner = Math.hypot(u, v - 3.3) - 0.37 * wave;
        if (radius > 10.9 || inner < 6.8) return;
        int floor = bed(dx, dz);
        if (floor == Integer.MIN_VALUE) return;
        double lip = Math.min(10.9 - radius, inner - 6.8);
        int top = WATER - 1 + Mth.floor(3.3 * smooth(0.0, 2.4, lip) + wave * 0.4);
        if (top <= floor) return;
        rock(dx, dz, floor + 1, top, wave, top > WATER ? turf : limestone);
        if (top == WATER + 2 && v < -5 && Math.abs(u) < 0.67) {
            put(dx, top, dz, prism);
            if (Math.abs(v + 7.0) < 0.65) put(dx, top + 1, dz, spring);
        }
    }

    // 石拱下留出连通的通航孔，水帘从拱腹的泉眼一直垂到水面。
    private void bridge(int dx, int dz, double u, double v, int height, boolean falls) {
        double wave = ripple(u, v);
        double cross = Math.abs(v - Math.sin(u * 0.33) * 1.15);
        double foot = Math.hypot(Math.abs(u) - 7.4, cross) + 0.32 * wave;
        double width = 1.54 + 1.17 * smooth(3, 8, Math.abs(u)) + 0.27 * wave;
        if (foot > 3.98 && (cross > width || Math.abs(u) > 9.6)) return;
        int floor = bed(dx, dz);
        if (floor == Integer.MIN_VALUE) return;
        double outer = Math.sqrt(Math.max(0, 1.0 - u * u / 97.0));
        int top = WATER + Mth.floor(height * outer - cross * 0.6 + wave * 0.5);
        if (cross > width) top = WATER + Mth.floor(2.0 * (3.5 - foot));
        int base = floor + 1;
        if (Math.abs(u) < 5.65 && cross <= width) {
            int opening = Mth.floor((height - 2.6) * Math.sqrt(1.0 - u * u / (5.65 * 5.65)));
            base = Math.max(base, WATER + opening + 1);
        }
        if (base > top) return;
        rock(dx, dz, base, top, wave, top <= WATER || wave < -0.42 ? limestone : turf);
        if (falls && dx == 0 && dz == 0 && floor < WATER) {
            put(dx, base, dz, spring);
            for (int y = base - 1; y > WATER; y--) put(dx, y, dz, ModBlocks.ABYSSAL_WATERFALL.get().defaultBlockState());
        }
    }

    // 仅母巢庭有浮伞。伞心透空，七条长短不一的须从独立的伞缘垂下。
    private void medusa() {
        int y = WATER + Mth.nextInt(random, 11, 13);
        BlockState membrane = ModBlocks.JELLY_MEMBRANE.get().defaultBlockState();
        BlockState bell = ModBlocks.JELLY_NEST_BLOCK.get().defaultBlockState();
        BlockState lantern = ModBlocks.MEDUSA_BELL_LANTERN.get().defaultBlockState();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                if (!local(dx, dz)) continue;
                double d = Math.hypot(dx, dz);
                double lobe = Math.cos(7 * (Math.atan2(dz, dx) - phase));
                if (d > 5.25 + 0.46 * lobe) continue;
                int cap = d < 1.85 ? 4 : d < 3.6 ? 3 : d < 4.55 ? 2 : 1;
                int start = d < 0.5 ? 0 : d > 4.0 ? 0 : cap - 1;
                for (int k = start; k <= cap; k++) {
                    put(dx, y + k, dz, k == 0 && d > 4.0 ? membrane : bell);
                }
                if (d < 0.5) put(dx, y - 1, dz, lantern);
                if (d > 4.35 && lobe > 0.56) put(dx, y - 1, dz, membrane);
            }
        }
        for (int i = 0; i < 7; i++) {
            double angle = phase + i * Math.PI * 2.0 / 7.0;
            int dx = (int) Math.round(Math.cos(angle) * 4.9);
            int dz = (int) Math.round(Math.sin(angle) * 4.9);
            int length = Mth.nextInt(random, 3, 5) + (i % 3 == 0 ? 2 : 0);
            if (!local(dx, dz)) continue;
            put(dx, y, dz, membrane);
            put(dx, y - 1, dz, membrane);
            int count = 0;
            while (count < length && GenUtil.get(level, pos.set(cx + dx, y - 2 - count, cz + dz)).isAir()) count++;
            for (int k = 0; k < count; k++) {
                put(dx, y - 2 - k, dz, ModBlocks.JELLY_TENDRIL.get().defaultBlockState()
                        .setValue(RootCurtainBlock.TIP, k == count - 1));
            }
        }
    }

    // 不挖平原岸。环礁两处缺口连通外海，中央留一小片露水的泉台。
    private void lagoon(int dx, int dz, double u, double v) {
        double wave = ripple(u, v);
        double r = Math.hypot(u, v * 1.06) + 0.54 * wave;
        if (r > 11.2) return;
        int floor = bed(dx, dz);
        if (floor == Integer.MIN_VALUE) return;
        double gap = smooth(1.1, 3.6, Math.abs(u - v * 0.17));
        double ridge = 1.0 - smooth(0.65, 3.1, Math.abs(r - 8.45));
        int top = WATER - 3 + Mth.floor(3.5 * ridge * gap + wave * 0.5);
        if (r < 2.7) top = WATER + (r < 1.5 ? 1 : 0);
        if (top < floor) return;
        for (int y = floor + 1; y < top; y++) put(dx, y, dz, pearl);
        put(dx, top, dz, r < 1.5 ? prism : pearl);
        if (dx == 0 && dz == 0) put(dx, top + 1, dz, spring);
    }

    private void coralGarden() {
        // 朝内弯的两簇珊瑚，高低错开，避开进出潮池的缺口。
        for (int side : new int[]{-1, 1}) {
            for (int i = -1; i <= 1; i++) {
                double a = i * 0.63 + (random.nextDouble() - 0.5) * 0.24;
                double vx = (cos * Math.cos(a) - sin * Math.sin(a)) * side;
                double vz = (sin * Math.cos(a) + cos * Math.sin(a)) * side;
                int height = Mth.nextInt(random, 3, 5) + (i == 0 ? 2 : 0);
                BlockState coral = coral(i * side > 0 || i == 0 && side < 0);
                int px = (int) Math.round(vx * 8.3), pz = (int) Math.round(vz * 8.3);
                if (local(px, pz)) {
                    int floor = bed(px, pz);
                    if (floor != Integer.MIN_VALUE) {
                        for (int y = floor + 1; y <= WATER; y++) put(px, y, pz, pearl);
                    }
                }
                for (int h = 1; h <= height; h++) {
                    double t = (double) h / height;
                    double rad = 8.3 - 2.4 * t * t;
                    int x = (int) Math.round(vx * rad);
                    int z = (int) Math.round(vz * rad);
                    // 每一级先搭接上一层，再向内弯，避免斜对角悬空。
                    coralBlock(px, WATER + h, pz, coral);
                    coralBlock(x, WATER + h, pz, coral);
                    coralBlock(x, WATER + h, z, coral);
                    if (h <= 2) {
                        coralBlock(x + (Math.abs(vz) > 0.5 ? 1 : 0), WATER + h, z + (Math.abs(vz) > 0.5 ? 0 : 1), coral);
                    }
                    if (h == height && i == 0) {
                        coralBlock(x, WATER + h + 1, z, ModBlocks.PEARL_CONCH_LANTERN.get().defaultBlockState());
                    }
                    px = x;
                    pz = z;
                }
            }
        }
    }

    private void coralBlock(int dx, int y, int dz, BlockState state) {
        if (!local(dx, dz)) return;
        BlockState block = GenUtil.get(level, pos.set(cx + dx, y, cz + dz));
        if (block.isAir() || block.is(Blocks.WATER)) put(dx, y, dz, state);
    }

    private static BlockState coral(boolean rosy) {
        return (rosy ? ModBlocks.ROSY_PLUME_CORAL_BLOCK : ModBlocks.AZURE_SPIRIT_CORAL_BLOCK).get().defaultBlockState();
    }

    // 普通礁簇依海床长出低矮的扇面，颜色随簇变化，最高只略微探出水面。
    private void reef() {
        boolean rosy = random.nextFloat() < 0.5f;
        for (int dx = Math.max(-5, minX); dx <= Math.min(5, maxX); dx++) {
            for (int dz = Math.max(-5, minZ); dz <= Math.min(5, maxZ); dz++) {
                if (dx * dx + dz * dz > 25) continue;
                double u = dx * cos + dz * sin;
                double v = dz * cos - dx * sin;
                double wave = ripple(u, v);
                double main = Math.hypot(u * 0.72, v + 0.88 * Math.sin(u + phase)) + 0.5 * wave;
                double sprig = Math.hypot(u + 1.8, v - 2.35) - 0.4 * wave;
                if (main > 1.85 && sprig > 1.24) continue;
                int floor = bed(dx, dz);
                if (floor == Integer.MIN_VALUE || floor >= WATER) continue;
                int h = main < 0.86 ? 3 : main < 1.38 || sprig < 0.84 ? 2 : 1;
                int top = Math.min(WATER + 1, floor + h);
                BlockState state = coral(sprig < main ? !rosy : rosy);
                for (int y = floor + 1; y <= top; y++) put(dx, y, dz, state);
            }
        }
    }
}
