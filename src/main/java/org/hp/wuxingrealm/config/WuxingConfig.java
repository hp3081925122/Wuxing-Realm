package org.hp.wuxingrealm.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class WuxingConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue CELL_SIZE;
    public static final GuardianStats ROOT_WARDEN;
    public static final GuardianStats BLOOM_STAG;
    public static final GuardianStats BAMBOO_MANTIS;
    public static final GuardianStats CALDERA_BOAR;
    public static final GuardianStats SINTER_CRAB;
    public static final GuardianStats OBSIDIAN_COBRA;
    public static final GuardianStats FROST_LYNX;
    public static final GuardianStats ASTRAL_SENTINEL;
    public static final GuardianStats FOUNDRY_BULL;
    public static final GuardianStats CASCADE_CHI;
    public static final GuardianStats CORAL_MATRIARCH;
    public static final GuardianStats CROWN_MEDUSA;

    public record GuardianStats(double defaultHealth, double defaultDamage,
                                ModConfigSpec.DoubleValue health, ModConfigSpec.DoubleValue damage) {
        private static GuardianStats define(ModConfigSpec.Builder builder, String id, double health, double damage) {
            builder.push(id);
            var values = new GuardianStats(health, damage,
                    builder.defineInRange("maxHealth", health, 1.0, 1024.0),
                    builder.defineInRange("attackDamage", damage, 0.0, 2048.0));
            builder.pop();
            return values;
        }
    }

    private static volatile int cellSize = 1500;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("worldgen");
        CELL_SIZE = builder
                .comment("五行域单元边长（格）。修改后只影响新生成的区块，已生成区域会出现接缝。",
                        "Side length of one Wuxing cell in blocks. Changing it only affects newly generated chunks and causes seams in existing worlds.")
                .defineInRange("cellSize", 1500, 800, 8000);
        builder.pop();
        builder.comment("千根林精英基础属性，仅在实体首次加入世界时应用。").push("forestGuardians");
        ROOT_WARDEN = GuardianStats.define(builder, "root_warden", 96, 10);
        BLOOM_STAG = GuardianStats.define(builder, "bloom_stag", 72, 8);
        BAMBOO_MANTIS = GuardianStats.define(builder, "bamboo_mantis", 64, 12);
        builder.pop();
        builder.comment("赤烬原精英基础属性，仅在实体首次加入世界时应用。").push("emberGuardians");
        CALDERA_BOAR = GuardianStats.define(builder, "caldera_boar", 104, 11);
        SINTER_CRAB = GuardianStats.define(builder, "sinter_crab", 90, 10);
        OBSIDIAN_COBRA = GuardianStats.define(builder, "obsidian_cobra", 78, 12);
        builder.pop();
        builder.comment("锋岭精英基础属性，仅在实体首次加入世界时应用。").push("ridgeGuardians");
        FROST_LYNX = GuardianStats.define(builder, "frost_lynx", 80, 11);
        ASTRAL_SENTINEL = GuardianStats.define(builder, "astral_sentinel", 88, 10);
        FOUNDRY_BULL = GuardianStats.define(builder, "foundry_bull", 112, 12);
        builder.pop();
        builder.comment("玄渊泽精英基础属性，仅在实体首次加入世界时应用。").push("marshGuardians");
        CASCADE_CHI = GuardianStats.define(builder, "cascade_chi", 108, 12);
        CORAL_MATRIARCH = GuardianStats.define(builder, "coral_matriarch", 96, 9);
        CROWN_MEDUSA = GuardianStats.define(builder, "crown_medusa", 92, 10);
        builder.pop();
        SPEC = builder.build();
    }

    private WuxingConfig() {
    }

    public static int cellSize() {
        return cellSize;
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        refresh(event);
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        refresh(event);
    }

    private static void refresh(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            cellSize = CELL_SIZE.get();
        }
    }
}
