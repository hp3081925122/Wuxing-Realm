package org.hp.wuxingrealm.registry;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.hp.wuxingrealm.Wuxingrealm;
import org.hp.wuxingrealm.block.AbyssalLotusBlock;
import org.hp.wuxingrealm.block.AbyssalWaterfallBlock;
import org.hp.wuxingrealm.block.AbyssalWatergrassBlock;
import org.hp.wuxingrealm.block.AmberResinBlock;
import org.hp.wuxingrealm.block.AmphibiousWaterPlantBlock;
import org.hp.wuxingrealm.block.BrokenBladeBlock;
import org.hp.wuxingrealm.block.CavernPlantBlock;
import org.hp.wuxingrealm.block.EmberPodBlock;
import org.hp.wuxingrealm.block.FireGeyserBlock;
import org.hp.wuxingrealm.block.FirePlantBlock;
import org.hp.wuxingrealm.block.FumaroleRockBlock;
import org.hp.wuxingrealm.block.HeavyChainBlock;
import org.hp.wuxingrealm.block.HorsetailBlock;
import org.hp.wuxingrealm.block.InkReedBlock;
import org.hp.wuxingrealm.block.IronThornBlock;
import org.hp.wuxingrealm.block.JadeBambooStalkBlock;
import org.hp.wuxingrealm.block.JellyTendrilBlock;
import org.hp.wuxingrealm.block.LevitationCoreBlock;
import org.hp.wuxingrealm.block.MarshTurfBlock;
import org.hp.wuxingrealm.block.MetalPlantBlock;
import org.hp.wuxingrealm.block.MetalTallPlantBlock;
import org.hp.wuxingrealm.block.MoltenCrustBlock;
import org.hp.wuxingrealm.block.RootCurtainBlock;
import org.hp.wuxingrealm.block.RootwoodLogBlock;
import org.hp.wuxingrealm.block.RustMireBlock;
import org.hp.wuxingrealm.block.RustStalactiteBlock;
import org.hp.wuxingrealm.block.SealStoneBlock;
import org.hp.wuxingrealm.block.SinkingLoessBlock;
import org.hp.wuxingrealm.block.SpiritLoamBlock;
import org.hp.wuxingrealm.block.SpringCoreBlock;
import org.hp.wuxingrealm.block.UmbrellaLeafBlock;
import org.hp.wuxingrealm.block.UpdraftWaterBlock;
import org.hp.wuxingrealm.block.VerdantPlantBlock;
import org.hp.wuxingrealm.block.VerdantTurfBlock;
import org.hp.wuxingrealm.block.VerdigrisLichenBlock;
import org.hp.wuxingrealm.block.WaterPlantBlock;
import org.hp.wuxingrealm.worldgen.WuxingKeys;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Wuxingrealm.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Wuxingrealm.MOD_ID);

    public static final DeferredBlock<SealStoneBlock> SEAL_STONE = BLOCKS.registerBlock("seal_stone", SealStoneBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(30.0F, 3600000.0F)
                    .sound(SoundType.DEEPSLATE)
                    .pushReaction(PushReaction.BLOCK)
                    .noLootTable()
                    .isValidSpawn((state, level, pos, type) -> false));
    public static final DeferredItem<BlockItem> SEAL_STONE_ITEM = ITEMS.registerSimpleBlockItem(SEAL_STONE, new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredBlock<VerdantTurfBlock> VERDANT_TURF = withItem("verdant_turf", VerdantTurfBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.GRASS_BLOCK).mapColor(MapColor.COLOR_LIGHT_GREEN));
    public static final DeferredBlock<SpiritLoamBlock> SPIRIT_LOAM = withItem("spirit_loam", SpiritLoamBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.DIRT).mapColor(MapColor.DIRT));
    public static final DeferredBlock<SpiritLoamBlock> LEAF_MOLD = withItem("leaf_mold", SpiritLoamBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.PODZOL).mapColor(MapColor.TERRACOTTA_BROWN));
    public static final DeferredBlock<Block> JADE_MOSS = withItem("jade_moss", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_CYAN));
    public static final DeferredBlock<Block> POND_SILT = withItem("pond_silt", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.6F, 2.0F).sound(SoundType.MUD));

    public static final TreeGrower ROOTWOOD_GROWER = new TreeGrower("wuxingrealm_rootwood", Optional.empty(),
            Optional.of(WuxingKeys.configured("rootwood_tree")), Optional.empty());
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_ROOTWOOD_LOG = withItem("stripped_rootwood_log", RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_LOG).mapColor(MapColor.TERRACOTTA_YELLOW));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_ROOTWOOD_WOOD = withItem("stripped_rootwood_wood", RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.STRIPPED_JUNGLE_WOOD).mapColor(MapColor.TERRACOTTA_YELLOW));
    public static final DeferredBlock<RootwoodLogBlock> ROOTWOOD_LOG = withItem("rootwood_log", p -> new RootwoodLogBlock(p, STRIPPED_ROOTWOOD_LOG),
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.TERRACOTTA_GREEN));
    public static final DeferredBlock<RootwoodLogBlock> ROOTWOOD_WOOD = withItem("rootwood_wood", p -> new RootwoodLogBlock(p, STRIPPED_ROOTWOOD_WOOD),
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_WOOD).mapColor(MapColor.TERRACOTTA_GREEN));
    public static final DeferredBlock<RootwoodLogBlock> VEINED_ROOTWOOD = withItem("veined_rootwood", p -> new RootwoodLogBlock(p, STRIPPED_ROOTWOOD_LOG),
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(state -> 8));
    public static final DeferredBlock<AmberResinBlock> AMBER_RESIN_BLOCK = withItem("amber_resin_block", AmberResinBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.8F, 3.0F).sound(SoundType.AMETHYST)
                    .noOcclusion().lightLevel(state -> 13)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false));
    public static final DeferredBlock<Block> ROOTWOOD_PLANKS = withItem("rootwood_planks", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.JUNGLE_PLANKS).mapColor(MapColor.TERRACOTTA_YELLOW));
    public static final DeferredBlock<LeavesBlock> ROOTWOOD_LEAVES = withItem("rootwood_leaves", LeavesBlock::new, leaves());
    public static final DeferredBlock<LeavesBlock> FLOWERING_ROOTWOOD_LEAVES = withItem("flowering_rootwood_leaves", LeavesBlock::new, leaves());
    public static final DeferredBlock<SaplingBlock> ROOTWOOD_SAPLING = withItem("rootwood_sapling", p -> new SaplingBlock(ROOTWOOD_GROWER, p),
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.OAK_SAPLING));
    public static final DeferredBlock<LadderBlock> ROOTWOOD_LADDER = withItem("rootwood_ladder", LadderBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.LADDER));

    public static final DeferredBlock<RotatedPillarBlock> SPORE_STEM = withItem("spore_stem", RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.MUSHROOM_STEM));
    public static final DeferredBlock<Block> SPORE_CAP = withItem("spore_cap", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BROWN_MUSHROOM_BLOCK).mapColor(MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<Block> SPORE_LAMP = withItem("spore_lamp", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.SHROOMLIGHT).mapColor(MapColor.COLOR_LIGHT_GREEN));

    public static final DeferredBlock<VerdantPlantBlock> ROOT_GRASS = withItem("root_grass", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.SHORT_GRASS));
    public static final DeferredBlock<VerdantPlantBlock> JADE_FERN = withItem("jade_fern", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.FERN));

    public static final DeferredBlock<DoublePlantBlock> AMBER_TASSEL = withItem("amber_tassel", DoublePlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_ORANGE));
    public static final DeferredBlock<VerdantPlantBlock> JADE_BELL = withItem("jade_bell", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.FERN).lightLevel(state -> 4));
    public static final DeferredBlock<VerdantPlantBlock> FIDDLEHEAD = withItem("fiddlehead", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.FERN));
    public static final DeferredBlock<WaterlilyBlock> JADE_PAD = BLOCKS.registerBlock("jade_pad", WaterlilyBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.LILY_PAD).mapColor(MapColor.COLOR_CYAN));
    public static final DeferredItem<PlaceOnWaterBlockItem> JADE_PAD_ITEM = ITEMS.register("jade_pad",
            () -> new PlaceOnWaterBlockItem(JADE_PAD.get(), new Item.Properties()));
    public static final DeferredBlock<HorsetailBlock> HORSETAIL = withItem("horsetail", HorsetailBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.SUGAR_CANE).mapColor(MapColor.COLOR_GREEN));
    public static final DeferredBlock<RotatedPillarBlock> UMBRELLA_STALK = withItem("umbrella_stalk", RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.MUSHROOM_STEM).mapColor(MapColor.COLOR_GREEN).strength(1.0F).sound(SoundType.STEM));
    public static final DeferredBlock<UmbrellaLeafBlock> UMBRELLA_LEAF = withItem("umbrella_leaf", UmbrellaLeafBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.4F).sound(SoundType.GRASS).noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> FERN_FROND = withItem("fern_frond", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.2F).sound(SoundType.GRASS).noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false));
    public static final DeferredBlock<RootCurtainBlock> ROOT_CURTAIN = withItem("root_curtain", RootCurtainBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.TERRACOTTA_GREEN)
                    .sound(SoundType.HANGING_ROOTS).lightLevel(state -> state.getValue(RootCurtainBlock.TIP) ? 6 : 0));
    public static final DeferredBlock<VerdantTurfBlock> MEADOW_TURF = withItem("meadow_turf", VerdantTurfBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.GRASS_BLOCK).mapColor(MapColor.COLOR_GREEN));
    public static final DeferredBlock<VerdantPlantBlock> SUNBURST_BLOSSOM = withItem("sunburst_blossom", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.FERN).mapColor(MapColor.GOLD).lightLevel(state -> 7));
    public static final DeferredBlock<DoublePlantBlock> DEWDROP_HYACINTH = withItem("dewdrop_hyacinth", DoublePlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.TALL_GRASS).mapColor(MapColor.DIAMOND).lightLevel(state -> 9));
    public static final DeferredBlock<SpiritLoamBlock> BAMBOO_LITTER = withItem("bamboo_litter", SpiritLoamBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.PODZOL).mapColor(MapColor.TERRACOTTA_YELLOW).sound(SoundType.BAMBOO_SAPLING));
    public static final DeferredBlock<JadeBambooStalkBlock> JADE_BAMBOO_STALK = withItem("jade_bamboo_stalk", JadeBambooStalkBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(1.0F, 2.0F).sound(SoundType.BAMBOO)
                    .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<RotatedPillarBlock> GIANT_JADE_BAMBOO = withItem("giant_jade_bamboo", RotatedPillarBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BAMBOO_BLOCK).mapColor(MapColor.COLOR_CYAN).strength(1.6F, 3.0F).sound(SoundType.BAMBOO));
    public static final DeferredBlock<LeavesBlock> JADE_BAMBOO_LEAVES = withItem("jade_bamboo_leaves", LeavesBlock::new, leaves());
    public static final DeferredBlock<VerdantPlantBlock> JADE_BAMBOO_SHOOT = withItem("jade_bamboo_shoot", VerdantPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.FERN).mapColor(MapColor.GOLD).sound(SoundType.BAMBOO_SAPLING).lightLevel(state -> 6));

    public static final DeferredBlock<Block> FERRIC_SCREE = withItem("ferric_scree", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.8F, 2.5F).sound(SoundType.GILDED_BLACKSTONE));
    public static final DeferredBlock<Block> FERRIC_STONE = withItem("ferric_stone", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.DEEPSLATE).mapColor(MapColor.DEEPSLATE).strength(2.0F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> FROST_BLADE_ROCK = withItem("frost_blade_rock", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.CALCITE).mapColor(MapColor.QUARTZ).strength(2.2F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> RUSTED_STONE = withItem("rusted_stone", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.TUFF).mapColor(MapColor.TERRACOTTA_RED).strength(1.8F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GILDED_FERRIC_ROCK = withItem("gilded_ferric_rock", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.GILDED_BLACKSTONE).mapColor(MapColor.GOLD).strength(2.5F, 6.0F)
                    .lightLevel(state -> 4).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> FORGED_IRON_BLOCK = withItem("forged_iron_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0F, 12.0F).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> KEEN_STEEL_BLOCK = withItem("keen_steel_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 12.0F).sound(SoundType.METAL).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ANCIENT_RUSTED_IRON = withItem("ancient_rusted_iron", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(4.0F, 9.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> GILDED_SWORD_BLOCK = withItem("gilded_sword_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(5.0F, 12.0F).sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(state -> 6).requiresCorrectToolForDrops());
    public static final DeferredBlock<RotatedPillarBlock> MAGNET_PILLAR = withItem("magnet_pillar", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(5.0F, 12.0F).sound(SoundType.LODESTONE)
                    .lightLevel(state -> 7).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> LODESTONE_CORE = withItem("lodestone_core", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(6.0F, 15.0F).sound(SoundType.LODESTONE)
                    .lightLevel(state -> 14).requiresCorrectToolForDrops());
    public static final DeferredBlock<HeavyChainBlock> HEAVY_IRON_CHAIN = withItem("heavy_iron_chain", HeavyChainBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHAIN).strength(5.0F, 8.0F).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<LadderBlock> IRON_RUNG_LADDER = withItem("iron_rung_ladder", LadderBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.LADDER).strength(1.5F, 4.0F).sound(SoundType.METAL).noOcclusion());

    public static final DeferredBlock<MetalPlantBlock> BLADE_GRASS = withItem("blade_grass", MetalPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.SHORT_GRASS).mapColor(MapColor.METAL));
    public static final DeferredBlock<MetalTallPlantBlock> TALL_BLADE_GRASS = withItem("tall_blade_grass", MetalTallPlantBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.TALL_GRASS).mapColor(MapColor.GOLD));
    public static final DeferredBlock<IronThornBlock> IRON_THORN = withItem("iron_thorn", IronThornBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollission().noOcclusion().strength(0.2F)
                    .sound(SoundType.CHAIN).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<BrokenBladeBlock> BROKEN_BLADE_REMNANT = withItem("broken_blade_remnant", BrokenBladeBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noCollission().noOcclusion().strength(0.4F)
                    .sound(SoundType.CHAIN).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> STAR_IRON_REGOLITH = withItem("star_iron_regolith", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(1.6F, 5.5F).sound(SoundType.GILDED_BLACKSTONE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> POLARIZED_MAGNET_STONE = withItem("polarized_magnet_stone", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.4F, 8.0F).sound(SoundType.LODESTONE)
                    .lightLevel(state -> 6).requiresCorrectToolForDrops());
    public static final DeferredBlock<LevitationCoreBlock> MAGNETIC_LEVITATION_CORE = withItem("magnetic_levitation_core", LevitationCoreBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(5.5F, 14.0F).sound(SoundType.LODESTONE)
                    .lightLevel(state -> 13).requiresCorrectToolForDrops());
    public static final DeferredBlock<MetalPlantBlock> ARC_SPARK_FERN = withItem("arc_spark_fern", MetalPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().instabreak().sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 8).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> TEMPERED_BRONZE_PLATE = withItem("tempered_bronze_plate", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.5F, 11.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> AURIC_SLAG_ROCK = withItem("auric_slag_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.2F, 6.5F).sound(SoundType.GILDED_BLACKSTONE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> QUENCHED_ANVIL_BLOCK = withItem("quenched_anvil_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(5.0F, 12.0F).sound(SoundType.ANVIL)
                    .lightLevel(state -> 7).requiresCorrectToolForDrops());
    public static final DeferredBlock<MetalPlantBlock> GILDED_SPEAR_GRASS = withItem("gilded_spear_grass", MetalPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CHAIN)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 5).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> SCORCHED_EARTH = withItem("scorched_earth", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(0.9F, 3.0F).sound(SoundType.PACKED_MUD));
    public static final DeferredBlock<Block> ASH_SOIL = withItem("ash_soil", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.6F, 2.0F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> CHARRED_ROCK = withItem("charred_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).sound(SoundType.BASALT).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OCHRE_SCORIA = withItem("ochre_scoria", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(1.6F, 5.0F).sound(SoundType.TUFF).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OBSIDIAN_FLOW_STONE = withItem("obsidian_flow_stone", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(6.0F, 40.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> EMBER_VEIN_ROCK = withItem("ember_vein_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.4F, 6.0F).sound(SoundType.GILDED_BLACKSTONE)
                    .lightLevel(state -> 6).requiresCorrectToolForDrops());
    public static final DeferredBlock<MoltenCrustBlock> MOLTEN_CRUST = withItem("molten_crust", MoltenCrustBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(1.5F, 5.0F).sound(SoundType.GILDED_BLACKSTONE)
                    .lightLevel(state -> 10).isValidSpawn((state, level, pos, type) -> type.fireImmune()).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> GEYSER_CRUST = withItem("geyser_crust", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(2.0F, 6.0F).sound(SoundType.CALCITE).requiresCorrectToolForDrops());
    public static final DeferredBlock<FireGeyserBlock> FIRE_GEYSER = withItem("fire_geyser", FireGeyserBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(2.8F, 8.0F).sound(SoundType.CALCITE).randomTicks()
                    .lightLevel(state -> {
                        int stage = state.getValue(FireGeyserBlock.STAGE);
                        return stage == 0 ? 5 : (stage == 1 ? 10 : 15);
                    })
                    .isValidSpawn((state, level, pos, type) -> false).requiresCorrectToolForDrops());

    public static final DeferredBlock<EmberPodBlock> EMBER_POD = withItem("ember_pod", EmberPodBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(0.3F).sound(SoundType.SHROOMLIGHT)
                    .noCollission().noOcclusion().lightLevel(state -> 13).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<CarpetBlock> VOLCANIC_ASH_CARPET = withItem("volcanic_ash_carpet", CarpetBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.1F).sound(SoundType.SAND).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<FirePlantBlock> CINDER_GRASS = withItem("cinder_grass", FirePlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noCollission().instabreak().sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 3).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<FirePlantBlock> ASH_FERN = withItem("ash_fern", FirePlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).noCollission().instabreak().sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<FirePlantBlock> BLAZING_LOTUS = withItem("blazing_lotus", FirePlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).noCollission().instabreak().sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 11).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> SULFUR_SINTER_BLOCK = withItem("sulfur_sinter_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.8F, 5.5F).sound(SoundType.CALCITE).requiresCorrectToolForDrops());
    public static final DeferredBlock<FumaroleRockBlock> FUMAROLE_VENT_ROCK = withItem("fumarole_vent_rock", FumaroleRockBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.2F, 6.0F).sound(SoundType.CALCITE)
                    .lightLevel(state -> 8).requiresCorrectToolForDrops());
    public static final DeferredBlock<FirePlantBlock> SULFUR_CRYSTAL_CLUSTER = withItem("sulfur_crystal_cluster", FirePlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().strength(0.4F).sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 9).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<RotatedPillarBlock> COLUMNAR_BASALT_ROCK = withItem("columnar_basalt_rock", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.4F, 7.0F).sound(SoundType.BASALT).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> VITRIFIED_SLAG_GLASS = withItem("vitrified_slag_glass", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.8F, 9.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 11).requiresCorrectToolForDrops());
    public static final DeferredBlock<FirePlantBlock> EMBER_CRYSTAL_THORN = withItem("ember_crystal_thorn", FirePlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).noCollission().strength(0.4F).sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 6).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<MarshTurfBlock> MARSH_TURF = withItem("marsh_turf", MarshTurfBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.7F, 2.0F).randomTicks().sound(SoundType.WET_GRASS));
    public static final DeferredBlock<Block> ABYSSAL_SILT = withItem("abyssal_silt", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(0.6F, 2.0F).sound(SoundType.MUD));
    public static final DeferredBlock<Block> ABYSSAL_SLATE = withItem("abyssal_slate", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.DEEPSLATE).mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> MIST_LIMESTONE = withItem("mist_limestone", Block::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.CALCITE).mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> TIDAL_PRISM_ROCK = withItem("tidal_prism_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(2.4F, 8.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 5).requiresCorrectToolForDrops());
    public static final DeferredBlock<SpringCoreBlock> SPRING_CORE = withItem("spring_core", SpringCoreBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(3.0F, 10.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14).requiresCorrectToolForDrops());

    public static final DeferredBlock<UpdraftWaterBlock> UPDRAFT_WATER = withItem("updraft_water", UpdraftWaterBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(100.0F, 100.0F).sound(SoundType.AMETHYST)
                    .noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK).lightLevel(state -> 9)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false));
    public static final DeferredBlock<AbyssalWaterfallBlock> ABYSSAL_WATERFALL = withItem("abyssal_waterfall", AbyssalWaterfallBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WATER).strength(100.0F, 100.0F).sound(SoundType.WET_GRASS)
                    .noCollission().noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK).lightLevel(state -> 4)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false));

    public static final DeferredBlock<HalfTransparentBlock> JELLY_NEST_BLOCK = withItem("jelly_nest_block", HalfTransparentBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(0.8F, 2.5F).sound(SoundType.SLIME_BLOCK)
                    .noOcclusion().lightLevel(state -> 13)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false));
    public static final DeferredBlock<Block> JELLY_MEMBRANE = withItem("jelly_membrane", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(1.0F, 3.0F).sound(SoundType.SLIME_BLOCK)
                    .lightLevel(state -> 8));
    public static final DeferredBlock<JellyTendrilBlock> JELLY_TENDRIL = withItem("jelly_tendril", JellyTendrilBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().noOcclusion().strength(0.2F)
                    .sound(SoundType.CAVE_VINES).lightLevel(state -> state.getValue(RootCurtainBlock.TIP) ? 12 : 9)
                    .pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<WaterlilyBlock> MIST_LILY_PAD = BLOCKS.registerBlock("mist_lily_pad", WaterlilyBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.LILY_PAD).mapColor(MapColor.COLOR_CYAN));
    public static final DeferredItem<PlaceOnWaterBlockItem> MIST_LILY_PAD_ITEM = ITEMS.register("mist_lily_pad",
            () -> new PlaceOnWaterBlockItem(MIST_LILY_PAD.get(), new Item.Properties()));
    public static final DeferredBlock<AbyssalLotusBlock> ABYSSAL_LOTUS = BLOCKS.registerBlock("abyssal_lotus", AbyssalLotusBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().noOcclusion().instabreak()
                    .sound(SoundType.LILY_PAD).lightLevel(state -> 11).pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<PlaceOnWaterBlockItem> ABYSSAL_LOTUS_ITEM = ITEMS.register("abyssal_lotus",
            () -> new PlaceOnWaterBlockItem(ABYSSAL_LOTUS.get(), new Item.Properties()));

    public static final DeferredBlock<InkReedBlock> INK_REED = withItem("ink_reed", InkReedBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.TALL_GRASS).mapColor(MapColor.COLOR_BLUE).sound(SoundType.WET_GRASS));
    public static final DeferredBlock<WaterPlantBlock> MARSH_SEDGE = withItem("marsh_sedge", WaterPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).noCollission().instabreak().sound(SoundType.WET_GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<WaterPlantBlock> MIST_ORCHIDS = withItem("mist_orchids", WaterPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().instabreak().sound(SoundType.WET_GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 7).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<AbyssalWatergrassBlock> ABYSSAL_WATERGRASS = withItem("abyssal_watergrass", AbyssalWatergrassBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).noCollission().instabreak().sound(SoundType.WET_GRASS)
                    .lightLevel(state -> 6).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> PEARL_SHELL_SAND = withItem("pearl_shell_sand", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.65F, 2.0F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> AZURE_SPIRIT_CORAL_BLOCK = withItem("azure_spirit_coral_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(1.6F, 6.0F).sound(SoundType.CORAL_BLOCK)
                    .lightLevel(state -> 11).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ROSY_PLUME_CORAL_BLOCK = withItem("rosy_plume_coral_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(1.6F, 6.0F).sound(SoundType.CORAL_BLOCK)
                    .lightLevel(state -> 9).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> PEARL_CONCH_LANTERN = withItem("pearl_conch_lantern", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.8F, 6.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14).requiresCorrectToolForDrops());
    public static final DeferredBlock<AmphibiousWaterPlantBlock> LUMINOUS_SEA_FAN = withItem("luminous_sea_fan", AmphibiousWaterPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().instabreak().sound(SoundType.WET_GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 9).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<RotatedPillarBlock> WEATHERED_ABYSS_KARST = withItem("weathered_abyss_karst", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 6.5F).sound(SoundType.CALCITE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> BARNACLE_REEF_ROCK = withItem("barnacle_reef_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(2.1F, 6.5F).sound(SoundType.DRIPSTONE_BLOCK)
                    .lightLevel(state -> 6).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> MEDUSA_BELL_LANTERN = withItem("medusa_bell_lantern", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(0.9F, 3.0F).sound(SoundType.SLIME_BLOCK)
                    .lightLevel(state -> 14));

    public static final DeferredBlock<Block> RAMMED_EARTH = withItem("rammed_earth", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(1.4F, 5.0F).sound(SoundType.PACKED_MUD).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OCHRE_LOESS_ROCK = withItem("ochre_loess_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(1.8F, 6.0F).sound(SoundType.DRIPSTONE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> SIENNA_SHALE = withItem("sienna_shale", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(2.0F, 6.0F).sound(SoundType.TUFF).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CRACKED_LOESS = withItem("cracked_loess", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.9F, 3.0F).sound(SoundType.PACKED_MUD));
    public static final DeferredBlock<Block> LEYLINE_EARTH_STONE = withItem("leyline_earth_stone", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.2F, 7.0F).sound(SoundType.GILDED_BLACKSTONE)
                    .lightLevel(state -> 11).requiresCorrectToolForDrops());
    public static final DeferredBlock<SinkingLoessBlock> SINKING_LOESS = withItem("sinking_loess", SinkingLoessBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6F, 1.5F).sound(SoundType.SAND));

    public static final DeferredBlock<RustMireBlock> RUST_MIRE = withItem("rust_mire", RustMireBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(0.7F, 2.0F).sound(SoundType.MUD));
    public static final DeferredBlock<Block> VERDIGRIS_SLATE = withItem("verdigris_slate", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(2.0F, 6.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OXIDIZED_OCHRE_ROCK = withItem("oxidized_ochre_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(1.9F, 6.0F).sound(SoundType.DRIPSTONE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> RUST_SILT = withItem("rust_silt", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.65F, 2.0F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> SLAG_CRUST_BLOCK = withItem("slag_crust_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(2.6F, 8.0F).sound(SoundType.BASALT).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> PATINA_GLOW_ROCK = withItem("patina_glow_rock", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(2.4F, 7.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 13).requiresCorrectToolForDrops());
    public static final DeferredBlock<RustStalactiteBlock> RUST_STALACTITE = withItem("rust_stalactite", RustStalactiteBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(1.4F, 3.0F).sound(SoundType.POINTED_DRIPSTONE)
                    .noOcclusion().pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops());
    public static final DeferredBlock<HeavyChainBlock> CORRODED_CHAIN = withItem("corroded_chain", HeavyChainBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.CHAIN).mapColor(MapColor.COLOR_CYAN).strength(3.2F, 6.0F)
                    .sound(SoundType.CHAIN).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredBlock<VerdigrisLichenBlock> VERDIGRIS_LICHEN = withItem("verdigris_lichen", VerdigrisLichenBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.2F).sound(SoundType.GLOW_LICHEN)
                    .noCollission().noOcclusion().lightLevel(state -> 10).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<BrokenBladeBlock> CORRODED_RELIC = withItem("corroded_relic", BrokenBladeBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).noCollission().noOcclusion().strength(0.4F)
                    .sound(SoundType.CHAIN).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> COPPER_VITRIOL_CRYSTAL = withItem("copper_vitriol_crystal", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(2.2F, 7.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 10).requiresCorrectToolForDrops());
    public static final DeferredBlock<CavernPlantBlock> VITRIOL_CRYSTAL_CLUSTER = withItem("vitriol_crystal_cluster", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).noCollission().strength(0.4F).sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 9).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<Block> GILDED_BRONZE_GEAR_BLOCK = withItem("gilded_bronze_gear_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.8F, 10.0F).sound(SoundType.COPPER).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ALCHEMICAL_SLAG_GLASS = withItem("alchemical_slag_glass", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(2.6F, 8.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 11).requiresCorrectToolForDrops());

    public static final DeferredBlock<Block> DESICCATED_LOAM = withItem("desiccated_loam", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.85F, 2.5F).sound(SoundType.PACKED_MUD));
    public static final DeferredBlock<RotatedPillarBlock> PETRIFIED_ROOT_STONE = withItem("petrified_root_stone", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.2F, 7.0F).sound(SoundType.CALCITE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ASH_MYCELIUM_EARTH = withItem("ash_mycelium_earth", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.8F, 2.5F).sound(SoundType.ROOTED_DIRT));
    public static final DeferredBlock<RotatedPillarBlock> ANCIENT_BONE_ROCK = withItem("ancient_bone_rock", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.4F, 7.5F).sound(SoundType.BONE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> FOSSIL_AMBER_ORE = withItem("fossil_amber_ore", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5F, 8.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 12).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> PALLID_SPORE_CRUST = withItem("pallid_spore_crust", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.0F, 3.0F).sound(SoundType.SHROOMLIGHT)
                    .lightLevel(state -> 10));
    public static final DeferredBlock<CavernPlantBlock> WITHERED_BRAMBLE = withItem("withered_bramble", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noCollission().instabreak().sound(SoundType.HANGING_ROOTS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<CavernPlantBlock> CORPSE_LANTERN_FUNGUS = withItem("corpse_lantern_fungus", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().instabreak().sound(SoundType.FUNGUS)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 11).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> PERMAFROST_LOESS = withItem("permafrost_loess", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.8F, 5.5F).sound(SoundType.TUFF).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> HOARFROST_SLATE = withItem("hoarfrost_slate", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.1F, 6.5F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> ABYSSAL_GLACIER_ICE = withItem("abyssal_glacier_ice", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.96F).strength(1.6F, 5.0F).sound(SoundType.GLASS).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> CRYO_PRISM_ICE = withItem("cryo_prism_ice", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).friction(0.92F).strength(2.2F, 7.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 11).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> RIME_SNOW_DRIFT = withItem("rime_snow_drift", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.5F, 1.5F).sound(SoundType.SNOW));
    public static final DeferredBlock<Block> FROZEN_EMBER_AMBER = withItem("frozen_ember_amber", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.8F, 9.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 14).requiresCorrectToolForDrops());
    public static final DeferredBlock<RustStalactiteBlock> GLACIAL_ICICLE = withItem("glacial_icicle", RustStalactiteBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.0F, 2.5F).sound(SoundType.GLASS)
                    .noOcclusion().lightLevel(state -> 5).pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops());
    public static final DeferredBlock<CavernPlantBlock> FROST_LOTUS_CRYSTAL = withItem("frost_lotus_crystal", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noCollission().strength(0.3F).sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 9).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<Block> GILDED_DUNE_SAND = withItem("gilded_dune_sand", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.65F, 2.0F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> WIND_CARVED_SANDSTONE = withItem("wind_carved_sandstone", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.8F, 6.0F).sound(SoundType.SAND).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> HALITE_SALT_CRUST = withItem("halite_salt_crust", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(1.5F, 5.0F).sound(SoundType.CALCITE).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> MIRAGE_SALT_CRYSTAL = withItem("mirage_salt_crystal", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(2.2F, 7.0F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 12).requiresCorrectToolForDrops());
    public static final DeferredBlock<RotatedPillarBlock> FULGURITE_GLASS_PILLAR = withItem("fulgurite_glass_pillar", RotatedPillarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.0F, 6.5F).sound(SoundType.AMETHYST)
                    .lightLevel(state -> 9).requiresCorrectToolForDrops());
    public static final DeferredBlock<Block> OASIS_FOSSIL_SHELL = withItem("oasis_fossil_shell", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.9F, 6.0F).sound(SoundType.DRIPSTONE_BLOCK).requiresCorrectToolForDrops());
    public static final DeferredBlock<CavernPlantBlock> SALT_THORN_CRYSTAL = withItem("salt_thorn_crystal", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).noCollission().strength(0.3F).sound(SoundType.AMETHYST_CLUSTER)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 8).pushReaction(PushReaction.DESTROY));
    public static final DeferredBlock<CavernPlantBlock> DESERT_ROSE_CLUSTER = withItem("desert_rose_cluster", CavernPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PINK).noCollission().strength(0.3F).sound(SoundType.CALCITE)
                    .offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(state -> 6).pushReaction(PushReaction.DESTROY));

    public static final DeferredBlock<DropExperienceBlock> WOOD_CRYSTAL_ORE = crystalOre("wood_crystal_ore", Blocks.DIAMOND_ORE);
    public static final DeferredBlock<DropExperienceBlock> FIRE_CRYSTAL_ORE = crystalOre("fire_crystal_ore", Blocks.DIAMOND_ORE);
    public static final DeferredBlock<DropExperienceBlock> METAL_CRYSTAL_ORE = crystalOre("metal_crystal_ore", Blocks.DIAMOND_ORE);
    public static final DeferredBlock<DropExperienceBlock> WATER_CRYSTAL_ORE = crystalOre("water_crystal_ore", Blocks.DIAMOND_ORE);
    public static final DeferredBlock<DropExperienceBlock> EARTH_CRYSTAL_ORE = crystalOre("earth_crystal_ore", Blocks.DIAMOND_ORE);
    public static final DeferredBlock<DropExperienceBlock> DEEP_EARTH_CRYSTAL_ORE = crystalOre("deep_earth_crystal_ore", Blocks.TERRACOTTA);

    public static final DeferredItem<Item> WOOD_CRYSTAL = ITEMS.registerSimpleItem("wood_crystal");
    public static final DeferredItem<Item> FIRE_CRYSTAL = ITEMS.registerSimpleItem("fire_crystal");
    public static final DeferredItem<Item> METAL_CRYSTAL = ITEMS.registerSimpleItem("metal_crystal");
    public static final DeferredItem<Item> WATER_CRYSTAL = ITEMS.registerSimpleItem("water_crystal");
    public static final DeferredItem<Item> EARTH_CRYSTAL = ITEMS.registerSimpleItem("earth_crystal");

    public static final DeferredItem<PickaxeItem> SEAL_BREAKER = ITEMS.register("seal_breaker", () -> new PickaxeItem(Tiers.NETHERITE,
            new Item.Properties().fireResistant().rarity(Rarity.EPIC).attributes(PickaxeItem.createAttributes(Tiers.NETHERITE, 1.0F, -2.8F))));

    private ModBlocks() {
    }

    private static <B extends Block> DeferredBlock<B> withItem(String name, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
        DeferredBlock<B> block = BLOCKS.registerBlock(name, factory, properties);
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static DeferredBlock<DropExperienceBlock> crystalOre(String name, Block host) {
        return withItem(name, p -> new DropExperienceBlock(UniformInt.of(3, 7), p),
                BlockBehaviour.Properties.ofLegacyCopy(host).strength(3.0F, 3.0F).requiresCorrectToolForDrops());
    }

    private static BlockBehaviour.Properties leaves() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_CYAN)
                .strength(0.2F)
                .randomTicks()
                .sound(SoundType.GRASS)
                .noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY)
                .isRedstoneConductor((state, level, pos) -> false);
    }

    public static void registerFlammables() {
        FireBlock fire = (FireBlock) Blocks.FIRE;
        fire.setFlammable(ROOTWOOD_LOG.get(), 5, 5);
        fire.setFlammable(ROOTWOOD_WOOD.get(), 5, 5);
        fire.setFlammable(VEINED_ROOTWOOD.get(), 5, 5);
        fire.setFlammable(STRIPPED_ROOTWOOD_LOG.get(), 5, 5);
        fire.setFlammable(STRIPPED_ROOTWOOD_WOOD.get(), 5, 5);
        fire.setFlammable(ROOTWOOD_PLANKS.get(), 5, 20);
        fire.setFlammable(ROOTWOOD_LEAVES.get(), 30, 60);
        fire.setFlammable(FLOWERING_ROOTWOOD_LEAVES.get(), 30, 60);
        fire.setFlammable(ROOT_GRASS.get(), 60, 100);
        fire.setFlammable(JADE_FERN.get(), 60, 100);
        fire.setFlammable(AMBER_TASSEL.get(), 60, 100);
        fire.setFlammable(JADE_BELL.get(), 60, 100);
        fire.setFlammable(FIDDLEHEAD.get(), 60, 100);
        fire.setFlammable(HORSETAIL.get(), 60, 100);
        fire.setFlammable(UMBRELLA_STALK.get(), 5, 5);
        fire.setFlammable(UMBRELLA_LEAF.get(), 30, 60);
        fire.setFlammable(FERN_FROND.get(), 30, 60);
        fire.setFlammable(ROOT_CURTAIN.get(), 15, 60);
        fire.setFlammable(SUNBURST_BLOSSOM.get(), 60, 100);
        fire.setFlammable(DEWDROP_HYACINTH.get(), 60, 100);
        fire.setFlammable(JADE_BAMBOO_STALK.get(), 20, 60);
        fire.setFlammable(GIANT_JADE_BAMBOO.get(), 5, 20);
        fire.setFlammable(JADE_BAMBOO_LEAVES.get(), 30, 60);
        fire.setFlammable(JADE_BAMBOO_SHOOT.get(), 60, 100);
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
