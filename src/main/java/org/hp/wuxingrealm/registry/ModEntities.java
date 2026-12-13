package org.hp.wuxingrealm.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hp.wuxingrealm.Wuxingrealm;
import org.hp.wuxingrealm.config.WuxingConfig;
import org.hp.wuxingrealm.entity.CreatureMotion;
import org.hp.wuxingrealm.entity.NeutralCreature;
import org.hp.wuxingrealm.entity.RealmCreature;
import org.hp.wuxingrealm.entity.RealmGuardian;
import org.hp.wuxingrealm.entity.ShrineBlade;
import org.hp.wuxingrealm.worldgen.SurfaceHabitat;
import org.hp.wuxingrealm.worldgen.WuxingKeys;
import software.bernie.geckolib.animatable.GeoEntity;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Wuxingrealm.MOD_ID);
    private static final List<Entry<?>> ALL = new ArrayList<>();

    public record Population(SurfaceHabitat habitat, CreatureMotion motion, double speed,
                             int weight, int minGroup, int maxGroup) {
        MobCategory category() {
            return motion.aquatic() ? MobCategory.WATER_CREATURE : MobCategory.CREATURE;
        }

        AttributeSupplier.Builder movementAttributes(AttributeSupplier.Builder attributes) {
            attributes.add(Attributes.MOVEMENT_SPEED, speed);
            if (motion.airborne()) {
                attributes.add(Attributes.FLYING_SPEED, speed * 1.6);
            }
            if (motion == CreatureMotion.SHORE || motion == CreatureMotion.FROG) {
                attributes.add(Attributes.STEP_HEIGHT, 1.0);
            }
            return attributes;
        }
    }

    public record Entry<T extends Mob & GeoEntity>(DeferredHolder<EntityType<?>, EntityType<T>> type,
            Supplier<? extends Item> egg, Supplier<AttributeSupplier> attributes, float shadow, Population population) {
    }

    // 千根古森
    public static final Entry<RealmCreature> SPORE_FROG = creature("spore_frog",
            new Population(SurfaceHabitat.OLD_FOREST, CreatureMotion.FROG, 0.25, 15, 2, 4),
            0.78F, 0.62F, 0.49F, 8, 0x31765A, 0x7FE3CA);
    public static final Entry<RealmCreature> AMBER_STAG_BEETLE = creature("amber_stag_beetle",
            new Population(SurfaceHabitat.OLD_FOREST, CreatureMotion.LAND, 0.21, 12, 1, 3),
            0.86F, 0.6F, 0.38F, 12, 0x205345, 0xF8B632);
    public static final Entry<RealmGuardian> ROOT_WARDEN = guardian("root_warden",
            new Population(SurfaceHabitat.OLD_FOREST, CreatureMotion.LAND, 0.22, 9, 1, 1),
            2.35F, 2.24F, 1.88F, WuxingConfig.ROOT_WARDEN, 0x674330, 0x97B632);
    public static final Entry<NeutralCreature> MOSS_TAPIR = neutral("moss_tapir",
            new Population(SurfaceHabitat.OLD_FOREST, CreatureMotion.LAND, 0.23, 6, 1, 2),
            1.05F, 1.22F, 0.92F, 26, 4, 0x342D41, 0x8BAA37);

    // 灵穗花甸
    public static final Entry<RealmCreature> TASSEL_HARE = creature("tassel_hare",
            new Population(SurfaceHabitat.MEADOW, CreatureMotion.HOP, 0.28, 16, 2, 4),
            0.6F, 0.86F, 0.63F, 8, 0xF5D8AD, 0xDD902C);
    public static final Entry<RealmCreature> DEW_MOTH = creature("dew_moth",
            new Population(SurfaceHabitat.MEADOW, CreatureMotion.HOVER, 0.23, 13, 2, 3),
            0.68F, 0.75F, 0.5F, 6, 0xFFDA5F, 0x38C3A1);
    public static final Entry<RealmGuardian> BLOOM_STAG = guardian("bloom_stag",
            new Population(SurfaceHabitat.MEADOW, CreatureMotion.LAND, 0.29, 8, 1, 1),
            1.28F, 2.68F, 2.38F, WuxingConfig.BLOOM_STAG, 0xB46425, 0xFFEDCD);
    public static final Entry<NeutralCreature> WREATH_BEE = neutral("wreath_bee",
            new Population(SurfaceHabitat.MEADOW, CreatureMotion.HOVER, 0.27, 7, 1, 2),
            0.76F, 0.76F, 0.55F, 14, 3, 0xEDAC24, 0xFFD3DC);

    // 苍玉竹海
    public static final Entry<RealmCreature> BAMBOO_PANDA = creature("bamboo_panda",
            new Population(SurfaceHabitat.BAMBOO, CreatureMotion.LAND, 0.20, 12, 1, 2),
            0.8F, 0.96F, 0.69F, 16, 0xC55C28, 0xFFEDCD);
    public static final Entry<RealmCreature> JADE_PHEASANT = creature("jade_pheasant",
            new Population(SurfaceHabitat.BAMBOO, CreatureMotion.LAND, 0.27, 15, 2, 3),
            0.7F, 1.32F, 1.13F, 10, 0x205345, 0xFFDA5F);
    public static final Entry<RealmGuardian> BAMBOO_MANTIS = guardian("bamboo_mantis",
            new Population(SurfaceHabitat.BAMBOO, CreatureMotion.LAND, 0.30, 10, 1, 1),
            1.58F, 2.46F, 2.2F, WuxingConfig.BAMBOO_MANTIS, 0x486325, 0xF8B632);
    public static final Entry<NeutralCreature> BAMBOO_PORCUPINE = neutral("bamboo_porcupine",
            new Population(SurfaceHabitat.BAMBOO, CreatureMotion.LAND, 0.22, 6, 1, 2),
            0.91F, 0.93F, 0.43F, 22, 4, 0x473448, 0xADCF54);

    // 劫火裂谷
    public static final Entry<RealmCreature> EMBER_NEWT = creature("ember_newt",
            new Population(SurfaceHabitat.RIFT, CreatureMotion.LAND, 0.23, 15, 2, 3),
            0.76F, 0.53F, 0.33F, 10, 0x372636, 0xFF7115);
    public static final Entry<RealmCreature> CINDER_FOX = creature("cinder_fox",
            new Population(SurfaceHabitat.RIFT, CreatureMotion.LAND, 0.29, 11, 1, 2),
            0.73F, 1.06F, 0.76F, 14, 0x473042, 0xF75B1F);
    public static final Entry<RealmGuardian> CALDERA_BOAR = guardian("caldera_boar",
            new Population(SurfaceHabitat.RIFT, CreatureMotion.LAND, 0.25, 9, 1, 1),
            1.85F, 1.92F, 1.17F, WuxingConfig.CALDERA_BOAR, 0x261926, 0xFC4211);
    public static final Entry<NeutralCreature> MAGMA_RHINO = neutral("magma_rhino",
            new Population(SurfaceHabitat.RIFT, CreatureMotion.LAND, 0.22, 5, 1, 1),
            1.62F, 1.68F, 1.19F, 46, 7, 0x342937, 0xFF7413);

    // 硫华沸泉滩
    public static final Entry<RealmCreature> SULFUR_SNAIL = creature("sulfur_snail",
            new Population(SurfaceHabitat.SPRINGS, CreatureMotion.LAND, 0.11, 15, 2, 4),
            0.84F, 1F, 0.91F, 12, 0xFFCC32, 0xA85822);
    public static final Entry<RealmCreature> GEYSER_FLAMINGO = creature("geyser_flamingo",
            new Population(SurfaceHabitat.SPRINGS, CreatureMotion.FLIGHT, 0.22, 12, 2, 3),
            0.69F, 2.15F, 2F, 12, 0xFFE5BD, 0xEA7051);
    public static final Entry<RealmGuardian> SINTER_CRAB = guardian("sinter_crab",
            new Population(SurfaceHabitat.SPRINGS, CreatureMotion.LAND, 0.21, 9, 1, 1),
            2.32F, 1.39F, 0.94F, WuxingConfig.SINTER_CRAB, 0xE89116, 0xFFEA81);
    public static final Entry<NeutralCreature> SPRING_CAPYBARA = neutral("spring_capybara",
            new Population(SurfaceHabitat.SPRINGS, CreatureMotion.LAND, 0.24, 7, 1, 2),
            0.96F, 1.08F, 0.92F, 24, 3, 0xAD6536, 0xFFE172);

    // 玄武琉璃柱林
    public static final Entry<RealmCreature> GLASS_BAT = creature("glass_bat",
            new Population(SurfaceHabitat.BASALT, CreatureMotion.HOVER, 0.26, 14, 2, 4),
            0.6F, 0.88F, 0.69F, 8, 0x5B2E70, 0xFE7215);
    public static final Entry<RealmCreature> ASH_JERBOA = creature("ash_jerboa",
            new Population(SurfaceHabitat.BASALT, CreatureMotion.HOP, 0.29, 15, 2, 3),
            0.64F, 1.1F, 0.88F, 8, 0xBDA2A5, 0x784193);
    public static final Entry<RealmGuardian> OBSIDIAN_COBRA = guardian("obsidian_cobra",
            new Population(SurfaceHabitat.BASALT, CreatureMotion.LAND, 0.27, 10, 1, 1),
            2.05F, 2.56F, 2.3F, WuxingConfig.OBSIDIAN_COBRA, 0x291336, 0xEA4014);
    public static final Entry<NeutralCreature> OBSIDIAN_FRILL = neutral("obsidian_frill",
            new Population(SurfaceHabitat.BASALT, CreatureMotion.LAND, 0.29, 7, 1, 2),
            1.03F, 0.92F, 0.72F, 22, 5, 0x442F52, 0xFF7C24);

    // 万剑锋脊与古剑冢
    public static final Entry<RealmCreature> SILVER_IBEX = creature("silver_ibex",
            new Population(SurfaceHabitat.SWORD_RIDGE, CreatureMotion.LAND, 0.26, 13, 2, 3),
            0.94F, 1.76F, 1.49F, 16, 0xDFDDE1, 0x404052);
    public static final Entry<RealmCreature> STEEL_MAGPIE = creature("steel_magpie",
            new Population(SurfaceHabitat.SWORD_RIDGE, CreatureMotion.FLIGHT, 0.24, 14, 2, 3),
            0.59F, 1.16F, 0.94F, 8, 0x18243B, 0xDEE8F0);
    public static final Entry<RealmGuardian> FROST_LYNX = guardian("frost_lynx",
            new Population(SurfaceHabitat.SWORD_RIDGE, CreatureMotion.LAND, 0.31, 9, 1, 1),
            1.57F, 2.05F, 1.67F, WuxingConfig.FROST_LYNX, 0xC4CFDA, 0x47516A);
    public static final Entry<NeutralCreature> BLADE_VULTURE = neutral("blade_vulture",
            new Population(SurfaceHabitat.SWORD_RIDGE, CreatureMotion.FLIGHT, 0.25, 6, 1, 2),
            0.87F, 1.48F, 1.29F, 26, 5, 0x2B284D, 0xE5DFD0);

    // 天磁星陨雷原
    public static final Entry<RealmCreature> LODESTONE_TORTOISE = creature("lodestone_tortoise",
            new Population(SurfaceHabitat.MAGNETIC_PLAIN, CreatureMotion.LAND, 0.13, 13, 1, 2),
            1.31F, 1.04F, 0.47F, 24, 0x2D3950, 0x3CDBE2);
    public static final Entry<RealmCreature> STAR_RAY = creature("star_ray",
            new Population(SurfaceHabitat.MAGNETIC_PLAIN, CreatureMotion.HOVER, 0.20, 12, 1, 3),
            1.36F, 0.93F, 0.66F, 12, 0x1B2E46, 0x79FAFF);
    public static final Entry<RealmGuardian> ASTRAL_SENTINEL = guardian("astral_sentinel",
            new Population(SurfaceHabitat.MAGNETIC_PLAIN, CreatureMotion.HOVER, 0.21, 9, 1, 1),
            2.66F, 2.47F, 1.69F, WuxingConfig.ASTRAL_SENTINEL, 0x142033, 0xEDB450);
    public static final Entry<NeutralCreature> MAGNETIC_RACCOON = neutral("magnetic_raccoon",
            new Population(SurfaceHabitat.MAGNETIC_PLAIN, CreatureMotion.LAND, 0.28, 7, 1, 2),
            0.76F, 0.81F, 0.58F, 20, 4, 0x55556B, 0x5AE3EF);

    // 百炼古铸剑台
    public static final Entry<RealmCreature> COPPER_PANGOLIN = creature("copper_pangolin",
            new Population(SurfaceHabitat.FOUNDRY, CreatureMotion.LAND, 0.21, 12, 1, 2),
            0.98F, 1.01F, 0.5F, 18, 0x884A30, 0xEDB450);
    public static final Entry<RealmCreature> FORGE_CRICKET = creature("forge_cricket",
            new Population(SurfaceHabitat.FOUNDRY, CreatureMotion.HOP, 0.24, 16, 2, 4),
            0.93F, 0.79F, 0.5F, 8, 0x67321E, 0xFFA223);
    public static final Entry<RealmGuardian> FOUNDRY_BULL = guardian("foundry_bull",
            new Population(SurfaceHabitat.FOUNDRY, CreatureMotion.LAND, 0.24, 9, 1, 1),
            1.92F, 2.2F, 1.51F, WuxingConfig.FOUNDRY_BULL, 0x442429, 0xC47C43);
    public static final Entry<NeutralCreature> ANVIL_ANKYLOSAUR = neutral("anvil_ankylosaur",
            new Population(SurfaceHabitat.FOUNDRY, CreatureMotion.LAND, 0.20, 5, 1, 1),
            1.51F, 1.24F, 0.69F, 42, 6, 0x824832, 0xF8AD42);

    // 幽渊天瀑镜泽
    public static final Entry<RealmCreature> MIRROR_CARP = creature("mirror_carp",
            new Population(SurfaceHabitat.MIRROR_LAKE, CreatureMotion.SWIM, 0.83, 18, 2, 4),
            0.78F, 0.54F, 0.3F, 8, 0x253475, 0x57F4D6);
    public static final Entry<RealmCreature> LOTUS_OTTER = creature("lotus_otter",
            new Population(SurfaceHabitat.MIRROR_LAKE, CreatureMotion.SHORE, 0.25, 13, 1, 2),
            0.74F, 1.16F, 0.86F, 14, 0x623A39, 0xA8D954);
    public static final Entry<RealmGuardian> CASCADE_CHI = guardian("cascade_chi",
            new Population(SurfaceHabitat.MIRROR_LAKE, CreatureMotion.SWIM, 0.86, 12, 1, 1),
            1.92F, 2.38F, 1.92F, WuxingConfig.CASCADE_CHI, 0x262969, 0x40E6DC);
    public static final Entry<NeutralCreature> MIRROR_STURGEON = neutral("mirror_sturgeon",
            new Population(SurfaceHabitat.MIRROR_LAKE, CreatureMotion.SWIM, 0.83, 6, 1, 2),
            1.12F, 0.69F, 0.34F, 26, 4, 0x272853, 0x45CBC8);

    // 珠贝灵珊浅滩
    public static final Entry<RealmCreature> ROSY_SEA_BUNNY = creature("rosy_sea_bunny",
            new Population(SurfaceHabitat.CORAL_SHOAL, CreatureMotion.BOTTOM, 0.48, 14, 2, 3),
            0.66F, 0.45F, 0.3F, 6, 0xFFDFD0, 0xF06493);
    public static final Entry<RealmCreature> PEARL_HERMIT = creature("pearl_hermit",
            new Population(SurfaceHabitat.CORAL_SHOAL, CreatureMotion.BOTTOM, 0.54, 12, 1, 3),
            0.85F, 0.89F, 0.52F, 16, 0xED6335, 0xFFDEC3);
    public static final Entry<RealmGuardian> CORAL_MATRIARCH = guardian("coral_matriarch",
            new Population(SurfaceHabitat.CORAL_SHOAL, CreatureMotion.BOTTOM, 0.52, 12, 1, 1),
            2.12F, 1.86F, 0.89F, WuxingConfig.CORAL_MATRIARCH, 0x652780, 0xFF87BC);
    public static final Entry<NeutralCreature> CORAL_SMASHER = neutral("coral_smasher",
            new Population(SurfaceHabitat.CORAL_SHOAL, CreatureMotion.SWIM, 0.72, 6, 1, 2),
            0.89F, 0.85F, 0.72F, 22, 6, 0x1B967E, 0xFA623F);

    // 烟雨冥母石林
    public static final Entry<RealmCreature> MIST_KINGFISHER = creature("mist_kingfisher",
            new Population(SurfaceHabitat.MIST_KARST, CreatureMotion.FLIGHT, 0.28, 15, 1, 3),
            0.51F, 0.85F, 0.69F, 8, 0x115C96, 0xEC7024);
    public static final Entry<RealmCreature> VEIL_SEAHORSE = creature("veil_seahorse",
            new Population(SurfaceHabitat.MIST_KARST, CreatureMotion.SWIM, 0.59, 16, 2, 3),
            0.51F, 1.09F, 0.86F, 10, 0x6E47B0, 0x5CE7DC);
    public static final Entry<RealmGuardian> CROWN_MEDUSA = guardian("crown_medusa",
            new Population(SurfaceHabitat.MIST_KARST, CreatureMotion.HOVER, 0.19, 7, 1, 1),
            2.18F, 2.55F, 1.58F, WuxingConfig.CROWN_MEDUSA, 0x652D9A, 0x69FDF1);
    public static final Entry<NeutralCreature> MIST_CUTTLEFISH = neutral("mist_cuttlefish",
            new Population(SurfaceHabitat.MIST_KARST, CreatureMotion.SWIM, 0.78, 6, 1, 2),
            1.03F, 0.72F, 0.42F, 24, 4, 0x663794, 0x64FAFA);

    // 镇台剑灵与铸剑台同区，仍使用独立的剑身和底座逻辑。
    public static final Entry<ShrineBlade> SHRINE_BLADE = add("shrine_blade",
            new Population(SurfaceHabitat.FOUNDRY, CreatureMotion.STATIONARY, 0.00, 5, 1, 1),
            EntityType.Builder.of(ShrineBlade::new, MobCategory.MONSTER),
            1.0F, 0.6F, 0.45F, () -> ShrineBlade.createAttributes().build(), 0x273953, 0x55E9F4);

    private ModEntities() {
    }

    private static Entry<RealmCreature> creature(String name, Population population, float width, float height,
                                                 float eyes, int health, int base, int spots) {
        var type = EntityType.Builder.<RealmCreature>of((entityType, level) ->
                new RealmCreature(entityType, level, population.motion()), population.category());
        return add(name, population, type, width, height, eyes,
                () -> population.movementAttributes(Mob.createMobAttributes()).add(Attributes.MAX_HEALTH, health).build(),
                base, spots);
    }

    private static Entry<NeutralCreature> neutral(String name, Population population, float width, float height,
                                                  float eyes, int health, int damage, int base, int spots) {
        var type = EntityType.Builder.<NeutralCreature>of((entityType, level) ->
                new NeutralCreature(entityType, level, population.motion()), population.category());
        return add(name, population, type, width, height, eyes,
                () -> population.movementAttributes(Mob.createMobAttributes())
                        .add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, damage).build(), base, spots);
    }

    private static Entry<RealmGuardian> guardian(String name, Population population, float width, float height,
                                                float eyes, WuxingConfig.GuardianStats stats, int base, int spots) {
        var type = EntityType.Builder.<RealmGuardian>of((entityType, level) ->
                new RealmGuardian(entityType, level, stats, population.motion()), MobCategory.MONSTER);
        return add(name, population, type, width, height, eyes,
                () -> population.movementAttributes(Monster.createMonsterAttributes())
                        .add(Attributes.MAX_HEALTH, stats.defaultHealth()).add(Attributes.ATTACK_DAMAGE, stats.defaultDamage()).build(),
                base, spots);
    }

    private static <T extends Mob & GeoEntity> Entry<T> add(String name, Population population,
            EntityType.Builder<T> builder,
            float width, float height, float eyes, Supplier<AttributeSupplier> attributes, int base, int spots) {
        // 赤烬原的熔壳只允许耐火实体自然生成。
        if (population.habitat().biome == WuxingKeys.FIRE) {
            builder.fireImmune();
        }
        DeferredHolder<EntityType<?>, EntityType<T>> type = TYPES.register(name, id ->
                builder.sized(width, height).eyeHeight(eyes).clientTrackingRange(10).build(id.toString()));
        var egg = ModBlocks.ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, base, spots, new Item.Properties()));
        Entry<T> entry = new Entry<>(type, egg, attributes, width * 0.5F, population);
        ALL.add(entry);
        return entry;
    }

    public static List<Entry<?>> entries() {
        return List.copyOf(ALL);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener((EntityAttributeCreationEvent event) ->
                ALL.forEach(entry -> event.put(entry.type().get(), entry.attributes().get())));
        bus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                ALL.forEach(entry -> event.accept(entry.egg().get()));
            }
        });
    }
}
