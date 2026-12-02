package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemStackTheFlatteningFix extends DataFix {
   private static final Map<String, String> MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m382ffd8125a1d488 -> {
      arg0_m382ffd8125a1d488.put("minecraft:stone.0", "minecraft:stone");
      arg0_m382ffd8125a1d488.put("minecraft:stone.1", "minecraft:granite");
      arg0_m382ffd8125a1d488.put("minecraft:stone.2", "minecraft:polished_granite");
      arg0_m382ffd8125a1d488.put("minecraft:stone.3", "minecraft:diorite");
      arg0_m382ffd8125a1d488.put("minecraft:stone.4", "minecraft:polished_diorite");
      arg0_m382ffd8125a1d488.put("minecraft:stone.5", "minecraft:andesite");
      arg0_m382ffd8125a1d488.put("minecraft:stone.6", "minecraft:polished_andesite");
      arg0_m382ffd8125a1d488.put("minecraft:dirt.0", "minecraft:dirt");
      arg0_m382ffd8125a1d488.put("minecraft:dirt.1", "minecraft:coarse_dirt");
      arg0_m382ffd8125a1d488.put("minecraft:dirt.2", "minecraft:podzol");
      arg0_m382ffd8125a1d488.put("minecraft:leaves.0", "minecraft:oak_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:leaves.1", "minecraft:spruce_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:leaves.2", "minecraft:birch_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:leaves.3", "minecraft:jungle_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:leaves2.0", "minecraft:acacia_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:leaves2.1", "minecraft:dark_oak_leaves");
      arg0_m382ffd8125a1d488.put("minecraft:log.0", "minecraft:oak_log");
      arg0_m382ffd8125a1d488.put("minecraft:log.1", "minecraft:spruce_log");
      arg0_m382ffd8125a1d488.put("minecraft:log.2", "minecraft:birch_log");
      arg0_m382ffd8125a1d488.put("minecraft:log.3", "minecraft:jungle_log");
      arg0_m382ffd8125a1d488.put("minecraft:log2.0", "minecraft:acacia_log");
      arg0_m382ffd8125a1d488.put("minecraft:log2.1", "minecraft:dark_oak_log");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.0", "minecraft:oak_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.1", "minecraft:spruce_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.2", "minecraft:birch_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.3", "minecraft:jungle_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.4", "minecraft:acacia_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:sapling.5", "minecraft:dark_oak_sapling");
      arg0_m382ffd8125a1d488.put("minecraft:planks.0", "minecraft:oak_planks");
      arg0_m382ffd8125a1d488.put("minecraft:planks.1", "minecraft:spruce_planks");
      arg0_m382ffd8125a1d488.put("minecraft:planks.2", "minecraft:birch_planks");
      arg0_m382ffd8125a1d488.put("minecraft:planks.3", "minecraft:jungle_planks");
      arg0_m382ffd8125a1d488.put("minecraft:planks.4", "minecraft:acacia_planks");
      arg0_m382ffd8125a1d488.put("minecraft:planks.5", "minecraft:dark_oak_planks");
      arg0_m382ffd8125a1d488.put("minecraft:sand.0", "minecraft:sand");
      arg0_m382ffd8125a1d488.put("minecraft:sand.1", "minecraft:red_sand");
      arg0_m382ffd8125a1d488.put("minecraft:quartz_block.0", "minecraft:quartz_block");
      arg0_m382ffd8125a1d488.put("minecraft:quartz_block.1", "minecraft:chiseled_quartz_block");
      arg0_m382ffd8125a1d488.put("minecraft:quartz_block.2", "minecraft:quartz_pillar");
      arg0_m382ffd8125a1d488.put("minecraft:anvil.0", "minecraft:anvil");
      arg0_m382ffd8125a1d488.put("minecraft:anvil.1", "minecraft:chipped_anvil");
      arg0_m382ffd8125a1d488.put("minecraft:anvil.2", "minecraft:damaged_anvil");
      arg0_m382ffd8125a1d488.put("minecraft:wool.0", "minecraft:white_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.1", "minecraft:orange_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.2", "minecraft:magenta_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.3", "minecraft:light_blue_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.4", "minecraft:yellow_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.5", "minecraft:lime_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.6", "minecraft:pink_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.7", "minecraft:gray_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.8", "minecraft:light_gray_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.9", "minecraft:cyan_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.10", "minecraft:purple_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.11", "minecraft:blue_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.12", "minecraft:brown_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.13", "minecraft:green_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.14", "minecraft:red_wool");
      arg0_m382ffd8125a1d488.put("minecraft:wool.15", "minecraft:black_wool");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.0", "minecraft:white_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.1", "minecraft:orange_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.2", "minecraft:magenta_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.3", "minecraft:light_blue_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.4", "minecraft:yellow_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.5", "minecraft:lime_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.6", "minecraft:pink_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.7", "minecraft:gray_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.8", "minecraft:light_gray_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.9", "minecraft:cyan_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.10", "minecraft:purple_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.11", "minecraft:blue_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.12", "minecraft:brown_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.13", "minecraft:green_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.14", "minecraft:red_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:carpet.15", "minecraft:black_carpet");
      arg0_m382ffd8125a1d488.put("minecraft:hardened_clay.0", "minecraft:terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.0", "minecraft:white_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.1", "minecraft:orange_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.2", "minecraft:magenta_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.3", "minecraft:light_blue_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.4", "minecraft:yellow_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.5", "minecraft:lime_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.6", "minecraft:pink_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.7", "minecraft:gray_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.8", "minecraft:light_gray_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.9", "minecraft:cyan_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.10", "minecraft:purple_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.11", "minecraft:blue_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.12", "minecraft:brown_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.13", "minecraft:green_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.14", "minecraft:red_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_hardened_clay.15", "minecraft:black_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:silver_glazed_terracotta.0", "minecraft:light_gray_glazed_terracotta");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.0", "minecraft:white_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.1", "minecraft:orange_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.2", "minecraft:magenta_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.3", "minecraft:light_blue_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.4", "minecraft:yellow_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.5", "minecraft:lime_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.6", "minecraft:pink_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.7", "minecraft:gray_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.8", "minecraft:light_gray_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.9", "minecraft:cyan_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.10", "minecraft:purple_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.11", "minecraft:blue_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.12", "minecraft:brown_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.13", "minecraft:green_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.14", "minecraft:red_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass.15", "minecraft:black_stained_glass");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.0", "minecraft:white_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.1", "minecraft:orange_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.2", "minecraft:magenta_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.3", "minecraft:light_blue_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.4", "minecraft:yellow_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.5", "minecraft:lime_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.6", "minecraft:pink_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.7", "minecraft:gray_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.8", "minecraft:light_gray_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.9", "minecraft:cyan_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.10", "minecraft:purple_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.11", "minecraft:blue_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.12", "minecraft:brown_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.13", "minecraft:green_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.14", "minecraft:red_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:stained_glass_pane.15", "minecraft:black_stained_glass_pane");
      arg0_m382ffd8125a1d488.put("minecraft:prismarine.0", "minecraft:prismarine");
      arg0_m382ffd8125a1d488.put("minecraft:prismarine.1", "minecraft:prismarine_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:prismarine.2", "minecraft:dark_prismarine");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.0", "minecraft:white_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.1", "minecraft:orange_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.2", "minecraft:magenta_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.3", "minecraft:light_blue_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.4", "minecraft:yellow_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.5", "minecraft:lime_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.6", "minecraft:pink_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.7", "minecraft:gray_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.8", "minecraft:light_gray_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.9", "minecraft:cyan_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.10", "minecraft:purple_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.11", "minecraft:blue_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.12", "minecraft:brown_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.13", "minecraft:green_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.14", "minecraft:red_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete.15", "minecraft:black_concrete");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.0", "minecraft:white_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.1", "minecraft:orange_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.2", "minecraft:magenta_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.3", "minecraft:light_blue_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.4", "minecraft:yellow_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.5", "minecraft:lime_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.6", "minecraft:pink_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.7", "minecraft:gray_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.8", "minecraft:light_gray_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.9", "minecraft:cyan_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.10", "minecraft:purple_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.11", "minecraft:blue_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.12", "minecraft:brown_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.13", "minecraft:green_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.14", "minecraft:red_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:concrete_powder.15", "minecraft:black_concrete_powder");
      arg0_m382ffd8125a1d488.put("minecraft:cobblestone_wall.0", "minecraft:cobblestone_wall");
      arg0_m382ffd8125a1d488.put("minecraft:cobblestone_wall.1", "minecraft:mossy_cobblestone_wall");
      arg0_m382ffd8125a1d488.put("minecraft:sandstone.0", "minecraft:sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:sandstone.1", "minecraft:chiseled_sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:sandstone.2", "minecraft:cut_sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:red_sandstone.0", "minecraft:red_sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:red_sandstone.1", "minecraft:chiseled_red_sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:red_sandstone.2", "minecraft:cut_red_sandstone");
      arg0_m382ffd8125a1d488.put("minecraft:stonebrick.0", "minecraft:stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:stonebrick.1", "minecraft:mossy_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:stonebrick.2", "minecraft:cracked_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:stonebrick.3", "minecraft:chiseled_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.0", "minecraft:infested_stone");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.1", "minecraft:infested_cobblestone");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.2", "minecraft:infested_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.3", "minecraft:infested_mossy_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.4", "minecraft:infested_cracked_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:monster_egg.5", "minecraft:infested_chiseled_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:yellow_flower.0", "minecraft:dandelion");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.0", "minecraft:poppy");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.1", "minecraft:blue_orchid");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.2", "minecraft:allium");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.3", "minecraft:azure_bluet");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.4", "minecraft:red_tulip");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.5", "minecraft:orange_tulip");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.6", "minecraft:white_tulip");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.7", "minecraft:pink_tulip");
      arg0_m382ffd8125a1d488.put("minecraft:red_flower.8", "minecraft:oxeye_daisy");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.0", "minecraft:sunflower");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.1", "minecraft:lilac");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.2", "minecraft:tall_grass");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.3", "minecraft:large_fern");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.4", "minecraft:rose_bush");
      arg0_m382ffd8125a1d488.put("minecraft:double_plant.5", "minecraft:peony");
      arg0_m382ffd8125a1d488.put("minecraft:deadbush.0", "minecraft:dead_bush");
      arg0_m382ffd8125a1d488.put("minecraft:tallgrass.0", "minecraft:dead_bush");
      arg0_m382ffd8125a1d488.put("minecraft:tallgrass.1", "minecraft:grass");
      arg0_m382ffd8125a1d488.put("minecraft:tallgrass.2", "minecraft:fern");
      arg0_m382ffd8125a1d488.put("minecraft:sponge.0", "minecraft:sponge");
      arg0_m382ffd8125a1d488.put("minecraft:sponge.1", "minecraft:wet_sponge");
      arg0_m382ffd8125a1d488.put("minecraft:purpur_slab.0", "minecraft:purpur_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.0", "minecraft:stone_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.1", "minecraft:sandstone_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.2", "minecraft:petrified_oak_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.3", "minecraft:cobblestone_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.4", "minecraft:brick_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.5", "minecraft:stone_brick_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.6", "minecraft:nether_brick_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab.7", "minecraft:quartz_slab");
      arg0_m382ffd8125a1d488.put("minecraft:stone_slab2.0", "minecraft:red_sandstone_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.0", "minecraft:oak_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.1", "minecraft:spruce_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.2", "minecraft:birch_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.3", "minecraft:jungle_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.4", "minecraft:acacia_slab");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_slab.5", "minecraft:dark_oak_slab");
      arg0_m382ffd8125a1d488.put("minecraft:coal.0", "minecraft:coal");
      arg0_m382ffd8125a1d488.put("minecraft:coal.1", "minecraft:charcoal");
      arg0_m382ffd8125a1d488.put("minecraft:fish.0", "minecraft:cod");
      arg0_m382ffd8125a1d488.put("minecraft:fish.1", "minecraft:salmon");
      arg0_m382ffd8125a1d488.put("minecraft:fish.2", "minecraft:clownfish");
      arg0_m382ffd8125a1d488.put("minecraft:fish.3", "minecraft:pufferfish");
      arg0_m382ffd8125a1d488.put("minecraft:cooked_fish.0", "minecraft:cooked_cod");
      arg0_m382ffd8125a1d488.put("minecraft:cooked_fish.1", "minecraft:cooked_salmon");
      arg0_m382ffd8125a1d488.put("minecraft:skull.0", "minecraft:skeleton_skull");
      arg0_m382ffd8125a1d488.put("minecraft:skull.1", "minecraft:wither_skeleton_skull");
      arg0_m382ffd8125a1d488.put("minecraft:skull.2", "minecraft:zombie_head");
      arg0_m382ffd8125a1d488.put("minecraft:skull.3", "minecraft:player_head");
      arg0_m382ffd8125a1d488.put("minecraft:skull.4", "minecraft:creeper_head");
      arg0_m382ffd8125a1d488.put("minecraft:skull.5", "minecraft:dragon_head");
      arg0_m382ffd8125a1d488.put("minecraft:golden_apple.0", "minecraft:golden_apple");
      arg0_m382ffd8125a1d488.put("minecraft:golden_apple.1", "minecraft:enchanted_golden_apple");
      arg0_m382ffd8125a1d488.put("minecraft:fireworks.0", "minecraft:firework_rocket");
      arg0_m382ffd8125a1d488.put("minecraft:firework_charge.0", "minecraft:firework_star");
      arg0_m382ffd8125a1d488.put("minecraft:dye.0", "minecraft:ink_sac");
      arg0_m382ffd8125a1d488.put("minecraft:dye.1", "minecraft:rose_red");
      arg0_m382ffd8125a1d488.put("minecraft:dye.2", "minecraft:cactus_green");
      arg0_m382ffd8125a1d488.put("minecraft:dye.3", "minecraft:cocoa_beans");
      arg0_m382ffd8125a1d488.put("minecraft:dye.4", "minecraft:lapis_lazuli");
      arg0_m382ffd8125a1d488.put("minecraft:dye.5", "minecraft:purple_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.6", "minecraft:cyan_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.7", "minecraft:light_gray_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.8", "minecraft:gray_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.9", "minecraft:pink_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.10", "minecraft:lime_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.11", "minecraft:dandelion_yellow");
      arg0_m382ffd8125a1d488.put("minecraft:dye.12", "minecraft:light_blue_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.13", "minecraft:magenta_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.14", "minecraft:orange_dye");
      arg0_m382ffd8125a1d488.put("minecraft:dye.15", "minecraft:bone_meal");
      arg0_m382ffd8125a1d488.put("minecraft:silver_shulker_box.0", "minecraft:light_gray_shulker_box");
      arg0_m382ffd8125a1d488.put("minecraft:fence.0", "minecraft:oak_fence");
      arg0_m382ffd8125a1d488.put("minecraft:fence_gate.0", "minecraft:oak_fence_gate");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_door.0", "minecraft:oak_door");
      arg0_m382ffd8125a1d488.put("minecraft:boat.0", "minecraft:oak_boat");
      arg0_m382ffd8125a1d488.put("minecraft:lit_pumpkin.0", "minecraft:jack_o_lantern");
      arg0_m382ffd8125a1d488.put("minecraft:pumpkin.0", "minecraft:carved_pumpkin");
      arg0_m382ffd8125a1d488.put("minecraft:trapdoor.0", "minecraft:oak_trapdoor");
      arg0_m382ffd8125a1d488.put("minecraft:nether_brick.0", "minecraft:nether_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:red_nether_brick.0", "minecraft:red_nether_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:netherbrick.0", "minecraft:nether_brick");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_button.0", "minecraft:oak_button");
      arg0_m382ffd8125a1d488.put("minecraft:wooden_pressure_plate.0", "minecraft:oak_pressure_plate");
      arg0_m382ffd8125a1d488.put("minecraft:noteblock.0", "minecraft:note_block");
      arg0_m382ffd8125a1d488.put("minecraft:bed.0", "minecraft:white_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.1", "minecraft:orange_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.2", "minecraft:magenta_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.3", "minecraft:light_blue_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.4", "minecraft:yellow_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.5", "minecraft:lime_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.6", "minecraft:pink_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.7", "minecraft:gray_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.8", "minecraft:light_gray_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.9", "minecraft:cyan_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.10", "minecraft:purple_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.11", "minecraft:blue_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.12", "minecraft:brown_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.13", "minecraft:green_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.14", "minecraft:red_bed");
      arg0_m382ffd8125a1d488.put("minecraft:bed.15", "minecraft:black_bed");
      arg0_m382ffd8125a1d488.put("minecraft:banner.15", "minecraft:white_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.14", "minecraft:orange_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.13", "minecraft:magenta_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.12", "minecraft:light_blue_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.11", "minecraft:yellow_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.10", "minecraft:lime_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.9", "minecraft:pink_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.8", "minecraft:gray_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.7", "minecraft:light_gray_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.6", "minecraft:cyan_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.5", "minecraft:purple_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.4", "minecraft:blue_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.3", "minecraft:brown_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.2", "minecraft:green_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.1", "minecraft:red_banner");
      arg0_m382ffd8125a1d488.put("minecraft:banner.0", "minecraft:black_banner");
      arg0_m382ffd8125a1d488.put("minecraft:grass.0", "minecraft:grass_block");
      arg0_m382ffd8125a1d488.put("minecraft:brick_block.0", "minecraft:bricks");
      arg0_m382ffd8125a1d488.put("minecraft:end_bricks.0", "minecraft:end_stone_bricks");
      arg0_m382ffd8125a1d488.put("minecraft:golden_rail.0", "minecraft:powered_rail");
      arg0_m382ffd8125a1d488.put("minecraft:magma.0", "minecraft:magma_block");
      arg0_m382ffd8125a1d488.put("minecraft:quartz_ore.0", "minecraft:nether_quartz_ore");
      arg0_m382ffd8125a1d488.put("minecraft:reeds.0", "minecraft:sugar_cane");
      arg0_m382ffd8125a1d488.put("minecraft:slime.0", "minecraft:slime_block");
      arg0_m382ffd8125a1d488.put("minecraft:stone_stairs.0", "minecraft:cobblestone_stairs");
      arg0_m382ffd8125a1d488.put("minecraft:waterlily.0", "minecraft:lily_pad");
      arg0_m382ffd8125a1d488.put("minecraft:web.0", "minecraft:cobweb");
      arg0_m382ffd8125a1d488.put("minecraft:snow.0", "minecraft:snow_block");
      arg0_m382ffd8125a1d488.put("minecraft:snow_layer.0", "minecraft:snow");
      arg0_m382ffd8125a1d488.put("minecraft:record_11.0", "minecraft:music_disc_11");
      arg0_m382ffd8125a1d488.put("minecraft:record_13.0", "minecraft:music_disc_13");
      arg0_m382ffd8125a1d488.put("minecraft:record_blocks.0", "minecraft:music_disc_blocks");
      arg0_m382ffd8125a1d488.put("minecraft:record_cat.0", "minecraft:music_disc_cat");
      arg0_m382ffd8125a1d488.put("minecraft:record_chirp.0", "minecraft:music_disc_chirp");
      arg0_m382ffd8125a1d488.put("minecraft:record_far.0", "minecraft:music_disc_far");
      arg0_m382ffd8125a1d488.put("minecraft:record_mall.0", "minecraft:music_disc_mall");
      arg0_m382ffd8125a1d488.put("minecraft:record_mellohi.0", "minecraft:music_disc_mellohi");
      arg0_m382ffd8125a1d488.put("minecraft:record_stal.0", "minecraft:music_disc_stal");
      arg0_m382ffd8125a1d488.put("minecraft:record_strad.0", "minecraft:music_disc_strad");
      arg0_m382ffd8125a1d488.put("minecraft:record_wait.0", "minecraft:music_disc_wait");
      arg0_m382ffd8125a1d488.put("minecraft:record_ward.0", "minecraft:music_disc_ward");
   });
   private static final Set<String> IDS = MAP.keySet()
      .stream()
      .map(arg0_mc60c5a9778a9a0d2 -> arg0_mc60c5a9778a9a0d2.substring(0, arg0_mc60c5a9778a9a0d2.indexOf(46)))
      .collect(Collectors.toSet());
   private static final Set<String> DAMAGE_IDS = Sets.newHashSet(
      "minecraft:bow",
      "minecraft:carrot_on_a_stick",
      "minecraft:chainmail_boots",
      "minecraft:chainmail_chestplate",
      "minecraft:chainmail_helmet",
      "minecraft:chainmail_leggings",
      "minecraft:diamond_axe",
      "minecraft:diamond_boots",
      "minecraft:diamond_chestplate",
      "minecraft:diamond_helmet",
      "minecraft:diamond_hoe",
      "minecraft:diamond_leggings",
      "minecraft:diamond_pickaxe",
      "minecraft:diamond_shovel",
      "minecraft:diamond_sword",
      "minecraft:elytra",
      "minecraft:fishing_rod",
      "minecraft:flint_and_steel",
      "minecraft:golden_axe",
      "minecraft:golden_boots",
      "minecraft:golden_chestplate",
      "minecraft:golden_helmet",
      "minecraft:golden_hoe",
      "minecraft:golden_leggings",
      "minecraft:golden_pickaxe",
      "minecraft:golden_shovel",
      "minecraft:golden_sword",
      "minecraft:iron_axe",
      "minecraft:iron_boots",
      "minecraft:iron_chestplate",
      "minecraft:iron_helmet",
      "minecraft:iron_hoe",
      "minecraft:iron_leggings",
      "minecraft:iron_pickaxe",
      "minecraft:iron_shovel",
      "minecraft:iron_sword",
      "minecraft:leather_boots",
      "minecraft:leather_chestplate",
      "minecraft:leather_helmet",
      "minecraft:leather_leggings",
      "minecraft:shears",
      "minecraft:shield",
      "minecraft:stone_axe",
      "minecraft:stone_hoe",
      "minecraft:stone_pickaxe",
      "minecraft:stone_shovel",
      "minecraft:stone_sword",
      "minecraft:wooden_axe",
      "minecraft:wooden_hoe",
      "minecraft:wooden_pickaxe",
      "minecraft:wooden_shovel",
      "minecraft:wooden_sword"
   );

   public ItemStackTheFlatteningFix(Schema arg0_m6241b4ac0aa355b9, boolean arg1_m6241b4ac0aa355b9) {
      super(arg0_m6241b4ac0aa355b9, arg1_m6241b4ac0aa355b9);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m860ee87c404bd87b = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m860ee87c404bd87b = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_m860ee87c404bd87b = local1_1_m860ee87c404bd87b.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemInstanceTheFlatteningFix",
         local1_1_m860ee87c404bd87b,
         arg2_m92158c371cd7da04 -> {
            Optional<Pair<String, String>> local3_1_m92158c371cd7da04 = arg2_m92158c371cd7da04.getOptional(local2_2_m860ee87c404bd87b);
            if (local3_1_m92158c371cd7da04.isEmpty()) {
               return arg2_m92158c371cd7da04;
            }

            Typed<?> local4_3_m92158c371cd7da04 = arg2_m92158c371cd7da04;
            Dynamic<?> local5_4_m92158c371cd7da04 = arg2_m92158c371cd7da04.get(DSL.remainderFinder());
            int local6_5_m92158c371cd7da04 = local5_4_m92158c371cd7da04.get("Damage").asInt(0);
            String local7_6_m92158c371cd7da04 = updateItem(local3_1_m92158c371cd7da04.get().getSecond(), local6_5_m92158c371cd7da04);
            if (local7_6_m92158c371cd7da04 != null) {
               local4_3_m92158c371cd7da04 = arg2_m92158c371cd7da04.set(
                  local2_2_m860ee87c404bd87b, Pair.of(References.ITEM_NAME.typeName(), local7_6_m92158c371cd7da04)
               );
            }

            if (DAMAGE_IDS.contains(local3_1_m92158c371cd7da04.get().getSecond())) {
               Typed<?> local8_8_m92158c371cd7da04 = arg2_m92158c371cd7da04.getOrCreateTyped(local3_3_m860ee87c404bd87b);
               Dynamic<?> local9_9_m92158c371cd7da04 = local8_8_m92158c371cd7da04.get(DSL.remainderFinder());
               local9_9_m92158c371cd7da04 = local9_9_m92158c371cd7da04.set("Damage", local9_9_m92158c371cd7da04.createInt(local6_5_m92158c371cd7da04));
               local4_3_m92158c371cd7da04 = local4_3_m92158c371cd7da04.set(
                  local3_3_m860ee87c404bd87b, local8_8_m92158c371cd7da04.set(DSL.remainderFinder(), local9_9_m92158c371cd7da04)
               );
            }

            return local4_3_m92158c371cd7da04.set(DSL.remainderFinder(), local5_4_m92158c371cd7da04.remove("Damage"));
         }
      );
   }

   @Nullable
   public static String updateItem(@Nullable String arg0_m9186163433d9208e, int arg1_m9186163433d9208e) {
      if (IDS.contains(arg0_m9186163433d9208e)) {
         String local2_1_m9186163433d9208e = MAP.get(arg0_m9186163433d9208e + "." + arg1_m9186163433d9208e);
         return local2_1_m9186163433d9208e == null ? MAP.get(arg0_m9186163433d9208e + ".0") : local2_1_m9186163433d9208e;
      } else {
         return null;
      }
   }
}
