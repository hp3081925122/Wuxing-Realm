package org.hp.wuxingrealm.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import org.hp.wuxingrealm.worldgen.WuxingKeys;

public final class ModTags {
    public static final TagKey<Block> CAVERN_ORE_REPLACEABLES = TagKey.create(Registries.BLOCK, WuxingKeys.id("cavern_ore_replaceables"));
    public static final TagKey<Block> METAL_GROUND = TagKey.create(Registries.BLOCK, WuxingKeys.id("metal_ground"));
    public static final TagKey<Block> FIRE_GROUND = TagKey.create(Registries.BLOCK, WuxingKeys.id("fire_ground"));
    public static final TagKey<Block> WATER_GROUND = TagKey.create(Registries.BLOCK, WuxingKeys.id("water_ground"));
    public static final TagKey<Item> SEAL_BREAKERS = TagKey.create(Registries.ITEM, WuxingKeys.id("seal_breakers"));
    public static final TagKey<Biome> HAS_CRIMSON_CRUCIBLE_DUNGEON = TagKey.create(Registries.BIOME, WuxingKeys.id("has_structure/crimson_crucible_dungeon"));

    private ModTags() {
    }
}
