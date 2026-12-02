package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.Util;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableObject;

public class ChunkHeightAndBiomeFix extends DataFix {
   public static final String DATAFIXER_CONTEXT_TAG = "__context";
   private static final String NAME = "ChunkHeightAndBiomeFix";
   private static final int OLD_SECTION_COUNT = 16;
   private static final int NEW_SECTION_COUNT = 24;
   private static final int NEW_MIN_SECTION_Y = -4;
   public static final int BLOCKS_PER_SECTION = 4096;
   private static final int LONGS_PER_SECTION = 64;
   private static final int HEIGHTMAP_BITS = 9;
   private static final long HEIGHTMAP_MASK = 511L;
   private static final int HEIGHTMAP_OFFSET = 64;
   private static final String[] HEIGHTMAP_TYPES = new String[]{
      "WORLD_SURFACE_WG", "WORLD_SURFACE", "WORLD_SURFACE_IGNORE_SNOW", "OCEAN_FLOOR_WG", "OCEAN_FLOOR", "MOTION_BLOCKING", "MOTION_BLOCKING_NO_LEAVES"
   };
   private static final Set<String> STATUS_IS_OR_AFTER_SURFACE = Set.of(
      "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"
   );
   private static final Set<String> STATUS_IS_OR_AFTER_NOISE = Set.of(
      "noise", "surface", "carvers", "liquid_carvers", "features", "light", "spawn", "heightmaps", "full"
   );
   private static final Set<String> BLOCKS_BEFORE_FEATURE_STATUS = Set.of(
      "minecraft:air",
      "minecraft:basalt",
      "minecraft:bedrock",
      "minecraft:blackstone",
      "minecraft:calcite",
      "minecraft:cave_air",
      "minecraft:coarse_dirt",
      "minecraft:crimson_nylium",
      "minecraft:dirt",
      "minecraft:end_stone",
      "minecraft:grass_block",
      "minecraft:gravel",
      "minecraft:ice",
      "minecraft:lava",
      "minecraft:mycelium",
      "minecraft:nether_wart_block",
      "minecraft:netherrack",
      "minecraft:orange_terracotta",
      "minecraft:packed_ice",
      "minecraft:podzol",
      "minecraft:powder_snow",
      "minecraft:red_sand",
      "minecraft:red_sandstone",
      "minecraft:sand",
      "minecraft:sandstone",
      "minecraft:snow_block",
      "minecraft:soul_sand",
      "minecraft:soul_soil",
      "minecraft:stone",
      "minecraft:terracotta",
      "minecraft:warped_nylium",
      "minecraft:warped_wart_block",
      "minecraft:water",
      "minecraft:white_terracotta"
   );
   private static final int BIOME_CONTAINER_LAYER_SIZE = 16;
   private static final int BIOME_CONTAINER_SIZE = 64;
   private static final int BIOME_CONTAINER_TOP_LAYER_OFFSET = 1008;
   public static final String DEFAULT_BIOME = "minecraft:plains";
   private static final Int2ObjectMap<String> BIOMES_BY_ID = new Int2ObjectOpenHashMap<>();

   private static int getOldBiome(int[] arg0_m60e8ed252456f50a, int arg1_m60e8ed252456f50a) {
      return arg0_m60e8ed252456f50a[arg1_m60e8ed252456f50a] & 0xFF;
   }

   static {
      BIOMES_BY_ID.put(0, "minecraft:ocean");
      BIOMES_BY_ID.put(1, "minecraft:plains");
      BIOMES_BY_ID.put(2, "minecraft:desert");
      BIOMES_BY_ID.put(3, "minecraft:mountains");
      BIOMES_BY_ID.put(4, "minecraft:forest");
      BIOMES_BY_ID.put(5, "minecraft:taiga");
      BIOMES_BY_ID.put(6, "minecraft:swamp");
      BIOMES_BY_ID.put(7, "minecraft:river");
      BIOMES_BY_ID.put(8, "minecraft:nether_wastes");
      BIOMES_BY_ID.put(9, "minecraft:the_end");
      BIOMES_BY_ID.put(10, "minecraft:frozen_ocean");
      BIOMES_BY_ID.put(11, "minecraft:frozen_river");
      BIOMES_BY_ID.put(12, "minecraft:snowy_tundra");
      BIOMES_BY_ID.put(13, "minecraft:snowy_mountains");
      BIOMES_BY_ID.put(14, "minecraft:mushroom_fields");
      BIOMES_BY_ID.put(15, "minecraft:mushroom_field_shore");
      BIOMES_BY_ID.put(16, "minecraft:beach");
      BIOMES_BY_ID.put(17, "minecraft:desert_hills");
      BIOMES_BY_ID.put(18, "minecraft:wooded_hills");
      BIOMES_BY_ID.put(19, "minecraft:taiga_hills");
      BIOMES_BY_ID.put(20, "minecraft:mountain_edge");
      BIOMES_BY_ID.put(21, "minecraft:jungle");
      BIOMES_BY_ID.put(22, "minecraft:jungle_hills");
      BIOMES_BY_ID.put(23, "minecraft:jungle_edge");
      BIOMES_BY_ID.put(24, "minecraft:deep_ocean");
      BIOMES_BY_ID.put(25, "minecraft:stone_shore");
      BIOMES_BY_ID.put(26, "minecraft:snowy_beach");
      BIOMES_BY_ID.put(27, "minecraft:birch_forest");
      BIOMES_BY_ID.put(28, "minecraft:birch_forest_hills");
      BIOMES_BY_ID.put(29, "minecraft:dark_forest");
      BIOMES_BY_ID.put(30, "minecraft:snowy_taiga");
      BIOMES_BY_ID.put(31, "minecraft:snowy_taiga_hills");
      BIOMES_BY_ID.put(32, "minecraft:giant_tree_taiga");
      BIOMES_BY_ID.put(33, "minecraft:giant_tree_taiga_hills");
      BIOMES_BY_ID.put(34, "minecraft:wooded_mountains");
      BIOMES_BY_ID.put(35, "minecraft:savanna");
      BIOMES_BY_ID.put(36, "minecraft:savanna_plateau");
      BIOMES_BY_ID.put(37, "minecraft:badlands");
      BIOMES_BY_ID.put(38, "minecraft:wooded_badlands_plateau");
      BIOMES_BY_ID.put(39, "minecraft:badlands_plateau");
      BIOMES_BY_ID.put(40, "minecraft:small_end_islands");
      BIOMES_BY_ID.put(41, "minecraft:end_midlands");
      BIOMES_BY_ID.put(42, "minecraft:end_highlands");
      BIOMES_BY_ID.put(43, "minecraft:end_barrens");
      BIOMES_BY_ID.put(44, "minecraft:warm_ocean");
      BIOMES_BY_ID.put(45, "minecraft:lukewarm_ocean");
      BIOMES_BY_ID.put(46, "minecraft:cold_ocean");
      BIOMES_BY_ID.put(47, "minecraft:deep_warm_ocean");
      BIOMES_BY_ID.put(48, "minecraft:deep_lukewarm_ocean");
      BIOMES_BY_ID.put(49, "minecraft:deep_cold_ocean");
      BIOMES_BY_ID.put(50, "minecraft:deep_frozen_ocean");
      BIOMES_BY_ID.put(127, "minecraft:the_void");
      BIOMES_BY_ID.put(129, "minecraft:sunflower_plains");
      BIOMES_BY_ID.put(130, "minecraft:desert_lakes");
      BIOMES_BY_ID.put(131, "minecraft:gravelly_mountains");
      BIOMES_BY_ID.put(132, "minecraft:flower_forest");
      BIOMES_BY_ID.put(133, "minecraft:taiga_mountains");
      BIOMES_BY_ID.put(134, "minecraft:swamp_hills");
      BIOMES_BY_ID.put(140, "minecraft:ice_spikes");
      BIOMES_BY_ID.put(149, "minecraft:modified_jungle");
      BIOMES_BY_ID.put(151, "minecraft:modified_jungle_edge");
      BIOMES_BY_ID.put(155, "minecraft:tall_birch_forest");
      BIOMES_BY_ID.put(156, "minecraft:tall_birch_hills");
      BIOMES_BY_ID.put(157, "minecraft:dark_forest_hills");
      BIOMES_BY_ID.put(158, "minecraft:snowy_taiga_mountains");
      BIOMES_BY_ID.put(160, "minecraft:giant_spruce_taiga");
      BIOMES_BY_ID.put(161, "minecraft:giant_spruce_taiga_hills");
      BIOMES_BY_ID.put(162, "minecraft:modified_gravelly_mountains");
      BIOMES_BY_ID.put(163, "minecraft:shattered_savanna");
      BIOMES_BY_ID.put(164, "minecraft:shattered_savanna_plateau");
      BIOMES_BY_ID.put(165, "minecraft:eroded_badlands");
      BIOMES_BY_ID.put(166, "minecraft:modified_wooded_badlands_plateau");
      BIOMES_BY_ID.put(167, "minecraft:modified_badlands_plateau");
      BIOMES_BY_ID.put(168, "minecraft:bamboo_jungle");
      BIOMES_BY_ID.put(169, "minecraft:bamboo_jungle_hills");
      BIOMES_BY_ID.put(170, "minecraft:soul_sand_valley");
      BIOMES_BY_ID.put(171, "minecraft:crimson_forest");
      BIOMES_BY_ID.put(172, "minecraft:warped_forest");
      BIOMES_BY_ID.put(173, "minecraft:basalt_deltas");
      BIOMES_BY_ID.put(174, "minecraft:dripstone_caves");
      BIOMES_BY_ID.put(175, "minecraft:lush_caves");
      BIOMES_BY_ID.put(177, "minecraft:meadow");
      BIOMES_BY_ID.put(178, "minecraft:grove");
      BIOMES_BY_ID.put(179, "minecraft:snowy_slopes");
      BIOMES_BY_ID.put(180, "minecraft:snowcapped_peaks");
      BIOMES_BY_ID.put(181, "minecraft:lofty_peaks");
      BIOMES_BY_ID.put(182, "minecraft:stony_peaks");
   }

   private static Dynamic<?> updateHeightmaps(Dynamic<?> arg0_m6bbd08c6f94f8e04) {
      return arg0_m6bbd08c6f94f8e04.update("Heightmaps", arg0_mffa4ff6613dbe286 -> {
         for (String local4_2_mffa4ff6613dbe286 : HEIGHTMAP_TYPES) {
            arg0_mffa4ff6613dbe286 = arg0_mffa4ff6613dbe286.update(local4_2_mffa4ff6613dbe286, ChunkHeightAndBiomeFix::getFixedHeightmap);
         }

         return arg0_mffa4ff6613dbe286;
      });
   }

   private static Dynamic<?> updateChunkTag(
      Dynamic<?> arg0_ma484b600299f0695,
      boolean arg1_ma484b600299f0695,
      boolean arg2_ma484b600299f0695,
      boolean arg3_ma484b600299f0695,
      Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer> arg4_ma484b600299f0695
   ) {
      arg0_ma484b600299f0695 = arg0_ma484b600299f0695.remove("Biomes");
      if (!arg1_ma484b600299f0695) {
         return updateCarvingMasks(arg0_ma484b600299f0695, 16, 0);
      }

      if (arg2_ma484b600299f0695) {
         return updateCarvingMasks(arg0_ma484b600299f0695, 24, 0);
      }

      arg0_ma484b600299f0695 = updateHeightmaps(arg0_ma484b600299f0695);
      arg0_ma484b600299f0695 = addPaddingEntries(arg0_ma484b600299f0695, "LiquidsToBeTicked");
      arg0_ma484b600299f0695 = addPaddingEntries(arg0_ma484b600299f0695, "PostProcessing");
      arg0_ma484b600299f0695 = addPaddingEntries(arg0_ma484b600299f0695, "ToBeTicked");
      arg0_ma484b600299f0695 = updateCarvingMasks(arg0_ma484b600299f0695, 24, 4);
      arg0_ma484b600299f0695 = arg0_ma484b600299f0695.update("UpgradeData", ChunkHeightAndBiomeFix::shiftUpgradeData);
      if (!arg3_ma484b600299f0695) {
         return arg0_ma484b600299f0695;
      }

      Optional<? extends Dynamic<?>> local5_4_ma484b600299f0695 = arg0_ma484b600299f0695.get("Status").result();
      if (local5_4_ma484b600299f0695.isPresent()) {
         Dynamic<?> local6_5_ma484b600299f0695 = (Dynamic<?>)local5_4_ma484b600299f0695.get();
         String local7_6_ma484b600299f0695 = local6_5_ma484b600299f0695.asString("");
         if (!"empty".equals(local7_6_ma484b600299f0695)) {
            arg0_ma484b600299f0695 = arg0_ma484b600299f0695.set(
               "blending_data",
               arg0_ma484b600299f0695.createMap(
                  ImmutableMap.of(
                     arg0_ma484b600299f0695.createString("old_noise"),
                     arg0_ma484b600299f0695.createBoolean(STATUS_IS_OR_AFTER_NOISE.contains(local7_6_ma484b600299f0695))
                  )
               )
            );
            ChunkProtoTickListFix.PoorMansPalettedContainer local8_7_ma484b600299f0695 = arg4_ma484b600299f0695.get();
            if (local8_7_ma484b600299f0695 != null) {
               BitSet local9_8_ma484b600299f0695 = new BitSet(256);
               boolean local10_9_ma484b600299f0695 = local7_6_ma484b600299f0695.equals("noise");

               for (int local11_10_ma484b600299f0695 = 0; local11_10_ma484b600299f0695 < 16; local11_10_ma484b600299f0695++) {
                  for (int local12_11_ma484b600299f0695 = 0; local12_11_ma484b600299f0695 < 16; local12_11_ma484b600299f0695++) {
                     Dynamic<?> local13_12_ma484b600299f0695 = local8_7_ma484b600299f0695.get(local12_11_ma484b600299f0695, 0, local11_10_ma484b600299f0695);
                     boolean local14_15_ma484b600299f0695 = local13_12_ma484b600299f0695 != null
                        && "minecraft:bedrock".equals(local13_12_ma484b600299f0695.get("Name").asString(""));
                     boolean local15_18_ma484b600299f0695 = local13_12_ma484b600299f0695 != null
                        && "minecraft:air".equals(local13_12_ma484b600299f0695.get("Name").asString(""));
                     if (local15_18_ma484b600299f0695) {
                        local9_8_ma484b600299f0695.set(local11_10_ma484b600299f0695 * 16 + local12_11_ma484b600299f0695);
                     }

                     local10_9_ma484b600299f0695 |= local14_15_ma484b600299f0695;
                  }
               }

               if (local10_9_ma484b600299f0695 && local9_8_ma484b600299f0695.cardinality() != local9_8_ma484b600299f0695.size()) {
                  Dynamic<?> local11_25_ma484b600299f0695 = "full".equals(local7_6_ma484b600299f0695)
                     ? arg0_ma484b600299f0695.createString("heightmaps")
                     : local6_5_ma484b600299f0695;
                  arg0_ma484b600299f0695 = arg0_ma484b600299f0695.set(
                     "below_zero_retrogen",
                     arg0_ma484b600299f0695.createMap(
                        ImmutableMap.of(
                           arg0_ma484b600299f0695.createString("target_status"),
                           local11_25_ma484b600299f0695,
                           arg0_ma484b600299f0695.createString("missing_bedrock"),
                           arg0_ma484b600299f0695.createLongList(LongStream.of(local9_8_ma484b600299f0695.toLongArray()))
                        )
                     )
                  );
                  arg0_ma484b600299f0695 = arg0_ma484b600299f0695.set("Status", arg0_ma484b600299f0695.createString("empty"));
               }

               arg0_ma484b600299f0695 = arg0_ma484b600299f0695.set("isLightOn", arg0_ma484b600299f0695.createBoolean(false));
            }
         }
      }

      return arg0_ma484b600299f0695;
   }

   private static Dynamic<?> addPaddingEntries(Dynamic<?> arg0_mcdc77b53607ab025, String arg1_mcdc77b53607ab025) {
      List<Dynamic<?>> local2_1_mcdc77b53607ab025 = arg0_mcdc77b53607ab025.get(arg1_mcdc77b53607ab025)
         .orElseEmptyList()
         .asStream()
         .collect(Collectors.toCollection(ArrayList::new));
      if (local2_1_mcdc77b53607ab025.size() == 24) {
         return arg0_mcdc77b53607ab025;
      }

      Dynamic<?> local3_3_mcdc77b53607ab025 = arg0_mcdc77b53607ab025.emptyList();

      for (int local4_4_mcdc77b53607ab025 = 0; local4_4_mcdc77b53607ab025 < 4; local4_4_mcdc77b53607ab025++) {
         local2_1_mcdc77b53607ab025.add(0, local3_3_mcdc77b53607ab025);
         local2_1_mcdc77b53607ab025.add(local3_3_mcdc77b53607ab025);
      }

      return arg0_mcdc77b53607ab025.set(arg1_mcdc77b53607ab025, arg0_mcdc77b53607ab025.createList(local2_1_mcdc77b53607ab025.stream()));
   }

   private static Dynamic<?> getFixedHeightmap(Dynamic<?> arg0_m7746a8c9faa58954) {
      return arg0_m7746a8c9faa58954.createLongList(arg0_m7746a8c9faa58954.asLongStream().map(arg0_mb0c6a4e327a4273f -> {
         long local2_1_mb0c6a4e327a4273f = 0L;

         for (int local4_2_mb0c6a4e327a4273f = 0; local4_2_mb0c6a4e327a4273f + 9 <= 64; local4_2_mb0c6a4e327a4273f += 9) {
            long local5_3_mb0c6a4e327a4273f = arg0_mb0c6a4e327a4273f >> local4_2_mb0c6a4e327a4273f & 511L;
            long local7_4_mb0c6a4e327a4273f;
            if (local5_3_mb0c6a4e327a4273f == 0L) {
               local7_4_mb0c6a4e327a4273f = 0L;
            } else {
               local7_4_mb0c6a4e327a4273f = Math.min(local5_3_mb0c6a4e327a4273f + 64L, 511L);
            }

            local2_1_mb0c6a4e327a4273f |= local7_4_mb0c6a4e327a4273f << local4_2_mb0c6a4e327a4273f;
         }

         return local2_1_mb0c6a4e327a4273f;
      }));
   }

   private static Dynamic<?> makeOptimizedPalettedContainer(Dynamic<?> arg0_m8f638ac09440501c, Dynamic<?> arg1_m8f638ac09440501c) {
      List<Dynamic<?>> local2_1_m8f638ac09440501c = arg0_m8f638ac09440501c.asStream().collect(Collectors.toCollection(ArrayList::new));
      if (local2_1_m8f638ac09440501c.size() == 1) {
         return makePalettedContainer(arg0_m8f638ac09440501c);
      }

      arg0_m8f638ac09440501c = padPaletteEntries(arg0_m8f638ac09440501c, arg1_m8f638ac09440501c, local2_1_m8f638ac09440501c);
      return makePalettedContainer(arg0_m8f638ac09440501c, arg1_m8f638ac09440501c);
   }

   public ChunkHeightAndBiomeFix(Schema arg0_m1d055cff94214904) {
      super(arg0_m1d055cff94214904, true);
   }

   private static Dynamic<?> makePalettedContainer(Dynamic<?> arg0_m80f35970b0484515) {
      return arg0_m80f35970b0484515.createMap(ImmutableMap.of(arg0_m80f35970b0484515.createString("palette"), arg0_m80f35970b0484515));
   }

   private static Dynamic<?> padPaletteEntries(Dynamic<?> arg0_m26b52a30c930f11b, Dynamic<?> arg1_m26b52a30c930f11b, List<Dynamic<?>> arg2_m26b52a30c930f11b) {
      long local3_1_m26b52a30c930f11b = arg1_m26b52a30c930f11b.asLongStream().count() * 64L;
      long local5_2_m26b52a30c930f11b = local3_1_m26b52a30c930f11b / 4096L;
      int local7_3_m26b52a30c930f11b = arg2_m26b52a30c930f11b.size();
      int local8_4_m26b52a30c930f11b = ceillog2(local7_3_m26b52a30c930f11b);
      if (local5_2_m26b52a30c930f11b <= local8_4_m26b52a30c930f11b) {
         return arg0_m26b52a30c930f11b;
      }

      Dynamic<?> local9_6_m26b52a30c930f11b = arg0_m26b52a30c930f11b.createMap(
         ImmutableMap.of(arg0_m26b52a30c930f11b.createString("Name"), arg0_m26b52a30c930f11b.createString("minecraft:air"))
      );
      int local10_7_m26b52a30c930f11b = (1 << (int)(local5_2_m26b52a30c930f11b - 1L)) + 1;
      int local11_8_m26b52a30c930f11b = local10_7_m26b52a30c930f11b - local7_3_m26b52a30c930f11b;

      for (int local12_9_m26b52a30c930f11b = 0; local12_9_m26b52a30c930f11b < local11_8_m26b52a30c930f11b; local12_9_m26b52a30c930f11b++) {
         arg2_m26b52a30c930f11b.add(local9_6_m26b52a30c930f11b);
      }

      return arg0_m26b52a30c930f11b.createList(arg2_m26b52a30c930f11b.stream());
   }

   public static int ceillog2(int arg0_med029fae8e0e77a1) {
      return arg0_med029fae8e0e77a1 == 0 ? 0 : (int)Math.ceil(Math.log(arg0_med029fae8e0e77a1) / Math.log(2.0));
   }

   private static Dynamic<?> updateCarvingMasks(Dynamic<?> arg0_mfecf063206595642, int arg1_mfecf063206595642, int arg2_mfecf063206595642) {
      Dynamic<?> local3_1_mfecf063206595642 = arg0_mfecf063206595642.get("CarvingMasks").orElseEmptyMap();
      local3_1_mfecf063206595642 = local3_1_mfecf063206595642.updateMapValues(arg3_m260716d33633aaad -> {
         long[] local4_1_m260716d33633aaad = BitSet.valueOf(arg3_m260716d33633aaad.getSecond().asByteBuffer().array()).toLongArray();
         long[] local5_2_m260716d33633aaad = new long[64 * arg1_mfecf063206595642];
         System.arraycopy(local4_1_m260716d33633aaad, 0, local5_2_m260716d33633aaad, 64 * arg2_mfecf063206595642, local4_1_m260716d33633aaad.length);
         return Pair.of(arg3_m260716d33633aaad.getFirst(), arg0_mfecf063206595642.createLongList(LongStream.of(local5_2_m260716d33633aaad)));
      });
      return arg0_mfecf063206595642.set("CarvingMasks", local3_1_mfecf063206595642);
   }

   private static Dynamic<?>[] getBiomeContainers(
      Dynamic<?> arg0_mf521eb9d8251b240, boolean arg1_mf521eb9d8251b240, int arg2_mf521eb9d8251b240, MutableBoolean arg3_mf521eb9d8251b240
   ) {
      Dynamic<?>[] local4_3_mf521eb9d8251b240 = new Dynamic[arg1_mf521eb9d8251b240 ? 24 : 16];
      int[] local5_4_mf521eb9d8251b240 = arg0_mf521eb9d8251b240.get("Biomes").asIntStreamOpt().result().map(IntStream::toArray).orElse(null);
      if (local5_4_mf521eb9d8251b240 != null && local5_4_mf521eb9d8251b240.length == 1536) {
         arg3_mf521eb9d8251b240.setValue(true);

         for (int local6_5_mf521eb9d8251b240 = 0; local6_5_mf521eb9d8251b240 < 24; local6_5_mf521eb9d8251b240++) {
            int local7_6_mf521eb9d8251b240 = local6_5_mf521eb9d8251b240;
            local4_3_mf521eb9d8251b240[local6_5_mf521eb9d8251b240] = makeBiomeContainer(
               arg0_mf521eb9d8251b240,
               arg2_m4bc82882da445115 -> getOldBiome(local5_4_mf521eb9d8251b240, local7_6_mf521eb9d8251b240 * 64 + arg2_m4bc82882da445115)
            );
         }
      } else if (local5_4_mf521eb9d8251b240 != null && local5_4_mf521eb9d8251b240.length == 1024) {
         for (int local6_10_mf521eb9d8251b240 = 0; local6_10_mf521eb9d8251b240 < 16; local6_10_mf521eb9d8251b240++) {
            int local7_11_mf521eb9d8251b240 = local6_10_mf521eb9d8251b240 - arg2_mf521eb9d8251b240;
            int local8_12_mf521eb9d8251b240 = local6_10_mf521eb9d8251b240;
            local4_3_mf521eb9d8251b240[local7_11_mf521eb9d8251b240] = makeBiomeContainer(
               arg0_mf521eb9d8251b240,
               arg2_m4dc2b64890c1d5bb -> getOldBiome(local5_4_mf521eb9d8251b240, local8_12_mf521eb9d8251b240 * 64 + arg2_m4dc2b64890c1d5bb)
            );
         }

         if (arg1_mf521eb9d8251b240) {
            Dynamic<?> local6_15_mf521eb9d8251b240 = makeBiomeContainer(
               arg0_mf521eb9d8251b240, arg1_mec55bcae9924a3f7 -> getOldBiome(local5_4_mf521eb9d8251b240, arg1_mec55bcae9924a3f7 % 16)
            );
            Dynamic<?> local7_16_mf521eb9d8251b240 = makeBiomeContainer(
               arg0_mf521eb9d8251b240, arg1_m4f34e909b9328cc5 -> getOldBiome(local5_4_mf521eb9d8251b240, arg1_m4f34e909b9328cc5 % 16 + 1008)
            );

            for (int local8_17_mf521eb9d8251b240 = 0; local8_17_mf521eb9d8251b240 < 4; local8_17_mf521eb9d8251b240++) {
               local4_3_mf521eb9d8251b240[local8_17_mf521eb9d8251b240] = local6_15_mf521eb9d8251b240;
            }

            for (int local8_19_mf521eb9d8251b240 = 20; local8_19_mf521eb9d8251b240 < 24; local8_19_mf521eb9d8251b240++) {
               local4_3_mf521eb9d8251b240[local8_19_mf521eb9d8251b240] = local7_16_mf521eb9d8251b240;
            }
         }
      } else {
         Arrays.fill(
            local4_3_mf521eb9d8251b240,
            makePalettedContainer(arg0_mf521eb9d8251b240.createList(Stream.of(arg0_mf521eb9d8251b240.createString("minecraft:plains"))))
         );
      }

      return local4_3_mf521eb9d8251b240;
   }

   private static Dynamic<?> makePalettedContainer(Dynamic<?> arg0_m5dbbbf8bb5197c79, Dynamic<?> arg1_m5dbbbf8bb5197c79) {
      return arg0_m5dbbbf8bb5197c79.createMap(
         ImmutableMap.of(
            arg0_m5dbbbf8bb5197c79.createString("palette"), arg0_m5dbbbf8bb5197c79, arg0_m5dbbbf8bb5197c79.createString("data"), arg1_m5dbbbf8bb5197c79
         )
      );
   }

   private static Dynamic<?> makeBiomeContainer(Dynamic<?> arg0_mea7f2ac47ecc1de9, Int2IntFunction arg1_mea7f2ac47ecc1de9) {
      Int2IntMap local2_1_mea7f2ac47ecc1de9 = new Int2IntLinkedOpenHashMap();

      for (int local3_2_mea7f2ac47ecc1de9 = 0; local3_2_mea7f2ac47ecc1de9 < 64; local3_2_mea7f2ac47ecc1de9++) {
         int local4_3_mea7f2ac47ecc1de9 = arg1_mea7f2ac47ecc1de9.applyAsInt(local3_2_mea7f2ac47ecc1de9);
         if (!local2_1_mea7f2ac47ecc1de9.containsKey(local4_3_mea7f2ac47ecc1de9)) {
            local2_1_mea7f2ac47ecc1de9.put(local4_3_mea7f2ac47ecc1de9, local2_1_mea7f2ac47ecc1de9.size());
         }
      }

      Dynamic<?> local3_6_mea7f2ac47ecc1de9 = arg0_mea7f2ac47ecc1de9.createList(
         local2_1_mea7f2ac47ecc1de9.keySet()
            .stream()
            .map(
               arg1_m94f3ff896821540c -> arg0_mea7f2ac47ecc1de9.createString(BIOMES_BY_ID.getOrDefault(arg1_m94f3ff896821540c.intValue(), "minecraft:plains"))
            )
      );
      int local4_7_mea7f2ac47ecc1de9 = ceillog2(local2_1_mea7f2ac47ecc1de9.size());
      if (local4_7_mea7f2ac47ecc1de9 == 0) {
         return makePalettedContainer(local3_6_mea7f2ac47ecc1de9);
      }

      int local5_9_mea7f2ac47ecc1de9 = 64 / local4_7_mea7f2ac47ecc1de9;
      int local6_10_mea7f2ac47ecc1de9 = (64 + local5_9_mea7f2ac47ecc1de9 - 1) / local5_9_mea7f2ac47ecc1de9;
      long[] local7_11_mea7f2ac47ecc1de9 = new long[local6_10_mea7f2ac47ecc1de9];
      int local8_12_mea7f2ac47ecc1de9 = 0;
      int local9_13_mea7f2ac47ecc1de9 = 0;

      for (int local10_14_mea7f2ac47ecc1de9 = 0; local10_14_mea7f2ac47ecc1de9 < 64; local10_14_mea7f2ac47ecc1de9++) {
         int local11_15_mea7f2ac47ecc1de9 = arg1_mea7f2ac47ecc1de9.applyAsInt(local10_14_mea7f2ac47ecc1de9);
         local7_11_mea7f2ac47ecc1de9[local8_12_mea7f2ac47ecc1de9] |= (long)local2_1_mea7f2ac47ecc1de9.get(local11_15_mea7f2ac47ecc1de9)
            << local9_13_mea7f2ac47ecc1de9;
         local9_13_mea7f2ac47ecc1de9 += local4_7_mea7f2ac47ecc1de9;
         if (local9_13_mea7f2ac47ecc1de9 + local4_7_mea7f2ac47ecc1de9 > 64) {
            local8_12_mea7f2ac47ecc1de9++;
            local9_13_mea7f2ac47ecc1de9 = 0;
         }
      }

      Dynamic<?> local10_18_mea7f2ac47ecc1de9 = arg0_mea7f2ac47ecc1de9.createLongList(Arrays.stream(local7_11_mea7f2ac47ecc1de9));
      return makePalettedContainer(local3_6_mea7f2ac47ecc1de9, local10_18_mea7f2ac47ecc1de9);
   }

   private static <T> Dynamic<T> shiftUpgradeData(Dynamic<T> arg0_md1ca07def1414bdd) {
      return arg0_md1ca07def1414bdd.update(
         "Indices",
         arg0_m7aef44f209c33bb1 -> {
            Map<Dynamic<?>, Dynamic<?>> local1_1_m7aef44f209c33bb1 = new HashMap<>();
            arg0_m7aef44f209c33bb1.getMapValues()
               .ifSuccess(
                  arg1_m6b468948be03f760 -> arg1_m6b468948be03f760.forEach(
                     (arg1_m808785fbe7e5f4d1, arg2_m808785fbe7e5f4d1) -> {
                        try {
                           arg1_m808785fbe7e5f4d1.asString()
                              .result()
                              .map(Integer::parseInt)
                              .ifPresent(
                                 arg3_md54b68e131d96d39 -> {
                                    int local4_1_md54b68e131d96d39 = arg3_md54b68e131d96d39 - -4;
                                    local1_1_m7aef44f209c33bb1.put(
                                       arg1_m808785fbe7e5f4d1.createString(Integer.toString(local4_1_md54b68e131d96d39)), (Dynamic<?>)arg2_m808785fbe7e5f4d1
                                    );
                                 }
                              );
                        } catch (NumberFormatException var4) {
                        }
                     }
                  )
               );
            return arg0_m7aef44f209c33bb1.createMap(local1_1_m7aef44f209c33bb1);
         }
      );
   }

   private Dynamic<?> predictChunkStatusBeforeSurface(Dynamic<?> arg0_m57370e284e08184b, Set<String> arg1_m57370e284e08184b) {
      return arg0_m57370e284e08184b.update("Status", arg1_mfe294b3a46a7e988 -> {
         String local2_1_mfe294b3a46a7e988 = arg1_mfe294b3a46a7e988.asString("empty");
         if (STATUS_IS_OR_AFTER_SURFACE.contains(local2_1_mfe294b3a46a7e988)) {
            return arg1_mfe294b3a46a7e988;
         } else {
            arg1_m57370e284e08184b.remove("minecraft:air");
            boolean local3_5_mfe294b3a46a7e988 = !arg1_m57370e284e08184b.isEmpty();
            arg1_m57370e284e08184b.removeAll(BLOCKS_BEFORE_FEATURE_STATUS);
            boolean local4_8_mfe294b3a46a7e988 = !arg1_m57370e284e08184b.isEmpty();
            if (local4_8_mfe294b3a46a7e988) {
               return arg1_mfe294b3a46a7e988.createString("liquid_carvers");
            } else if (!"noise".equals(local2_1_mfe294b3a46a7e988) && !local3_5_mfe294b3a46a7e988) {
               return "biomes".equals(local2_1_mfe294b3a46a7e988) ? arg1_mfe294b3a46a7e988.createString("structure_references") : arg1_mfe294b3a46a7e988;
            } else {
               return arg1_mfe294b3a46a7e988.createString("noise");
            }
         }
      });
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m25c0217a3ca5aaa5 = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_m25c0217a3ca5aaa5 = local1_1_m25c0217a3ca5aaa5.findField("Level");
      OpticFinder<?> local3_3_m25c0217a3ca5aaa5 = local2_2_m25c0217a3ca5aaa5.type().findField("Sections");
      Schema local4_4_m25c0217a3ca5aaa5 = this.getOutputSchema();
      Type<?> local5_5_m25c0217a3ca5aaa5 = local4_4_m25c0217a3ca5aaa5.getType(References.CHUNK);
      Type<?> local6_6_m25c0217a3ca5aaa5 = local5_5_m25c0217a3ca5aaa5.findField("Level").type();
      Type<?> local7_7_m25c0217a3ca5aaa5 = local6_6_m25c0217a3ca5aaa5.findField("Sections").type();
      return this.fixTypeEverywhereTyped(
         "ChunkHeightAndBiomeFix",
         local1_1_m25c0217a3ca5aaa5,
         local5_5_m25c0217a3ca5aaa5,
         arg4_m22ed57a8ecd88a23 -> arg4_m22ed57a8ecd88a23.updateTyped(
            local2_2_m25c0217a3ca5aaa5,
            local6_6_m25c0217a3ca5aaa5,
            arg3_mf4800cd347d37562 -> {
               Dynamic<?> local5_1_mf4800cd347d37562 = arg3_mf4800cd347d37562.get(DSL.remainderFinder());
               OptionalDynamic<?> local6_2_mf4800cd347d37562 = arg4_m22ed57a8ecd88a23.get(DSL.remainderFinder()).get("__context");
               String local7_3_mf4800cd347d37562 = local6_2_mf4800cd347d37562.get("dimension").asString().result().orElse("");
               String local8_4_mf4800cd347d37562 = local6_2_mf4800cd347d37562.get("generator").asString().result().orElse("");
               boolean local9_5_mf4800cd347d37562 = "minecraft:overworld".equals(local7_3_mf4800cd347d37562);
               MutableBoolean local10_6_mf4800cd347d37562 = new MutableBoolean();
               int local11_9_mf4800cd347d37562 = local9_5_mf4800cd347d37562 ? -4 : 0;
               Dynamic<?>[] local12_10_mf4800cd347d37562 = getBiomeContainers(
                  local5_1_mf4800cd347d37562, local9_5_mf4800cd347d37562, local11_9_mf4800cd347d37562, local10_6_mf4800cd347d37562
               );
               Dynamic<?> local13_11_mf4800cd347d37562 = makePalettedContainer(
                  local5_1_mf4800cd347d37562.createList(
                     Stream.of(
                        local5_1_mf4800cd347d37562.createMap(
                           ImmutableMap.of(local5_1_mf4800cd347d37562.createString("Name"), local5_1_mf4800cd347d37562.createString("minecraft:air"))
                        )
                     )
                  )
               );
               Set<String> local14_12_mf4800cd347d37562 = Sets.newHashSet();
               MutableObject<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>> local15_13_mf4800cd347d37562 = new MutableObject<>(() -> null);
               arg3_mf4800cd347d37562 = arg3_mf4800cd347d37562.updateTyped(
                  local3_3_m25c0217a3ca5aaa5,
                  local7_7_m25c0217a3ca5aaa5,
                  arg7_m054d9e8df2dcd419 -> {
                     IntSet local8_1_m054d9e8df2dcd419 = new IntOpenHashSet();
                     Dynamic<?> local9_2_m054d9e8df2dcd419 = (Dynamic<?>)arg7_m054d9e8df2dcd419.write()
                        .result()
                        .orElseThrow(() -> new IllegalStateException("Malformed Chunk.Level.Sections"));
                     List<Dynamic<?>> local10_3_m054d9e8df2dcd419 = local9_2_m054d9e8df2dcd419.asStream()
                        .map(
                           arg6_m84571b6d7606eeea -> {
                              int local7_1_m84571b6d7606eeea = arg6_m84571b6d7606eeea.get("Y").asInt(0);
                              Dynamic<?> local8_2_m84571b6d7606eeea = DataFixUtils.orElse(
                                 arg6_m84571b6d7606eeea.get("Palette")
                                    .result()
                                    .flatMap(
                                       arg2_mf8b2e814f4ce4f3e -> {
                                          arg2_mf8b2e814f4ce4f3e.asStream()
                                             .map(arg0_m55c41053ee3db806 -> arg0_m55c41053ee3db806.get("Name").asString("minecraft:air"))
                                             .forEach(local14_12_mf4800cd347d37562::add);
                                          return arg6_m84571b6d7606eeea.get("BlockStates")
                                             .result()
                                             .map(
                                                arg1_m71f87c37ca19df17 -> makeOptimizedPalettedContainer(
                                                   arg2_mf8b2e814f4ce4f3e, (Dynamic<?>)arg1_m71f87c37ca19df17
                                                )
                                             );
                                       }
                                    ),
                                 local13_11_mf4800cd347d37562
                              );
                              Dynamic<?> local9_3_m84571b6d7606eeea = (Dynamic<?>)arg6_m84571b6d7606eeea;
                              int local10_4_m84571b6d7606eeea = local7_1_m84571b6d7606eeea - local11_9_mf4800cd347d37562;
                              if (local10_4_m84571b6d7606eeea >= 0 && local10_4_m84571b6d7606eeea < local12_10_mf4800cd347d37562.length) {
                                 local9_3_m84571b6d7606eeea = arg6_m84571b6d7606eeea.set("biomes", local12_10_mf4800cd347d37562[local10_4_m84571b6d7606eeea]);
                              }

                              local8_1_m054d9e8df2dcd419.add(local7_1_m84571b6d7606eeea);
                              if (arg6_m84571b6d7606eeea.get("Y").asInt(Integer.MAX_VALUE) == 0) {
                                 local15_13_mf4800cd347d37562.setValue(() -> {
                                    List<? extends Dynamic<?>> local1_1_ma903043253e44ce5 = local8_2_m84571b6d7606eeea.get("palette")
                                       .asList(Function.identity());
                                    long[] local2_2_ma903043253e44ce5 = local8_2_m84571b6d7606eeea.get("data").asLongStream().toArray();
                                    return new ChunkProtoTickListFix.PoorMansPalettedContainer(local1_1_ma903043253e44ce5, local2_2_ma903043253e44ce5);
                                 });
                              }

                              return local9_3_m84571b6d7606eeea.set("block_states", local8_2_m84571b6d7606eeea).remove("Palette").remove("BlockStates");
                           }
                        )
                        .collect(Collectors.toCollection(ArrayList::new));

                     for (int local11_4_m054d9e8df2dcd419 = 0; local11_4_m054d9e8df2dcd419 < local12_10_mf4800cd347d37562.length; local11_4_m054d9e8df2dcd419++) {
                        int local12_5_m054d9e8df2dcd419 = local11_4_m054d9e8df2dcd419 + local11_9_mf4800cd347d37562;
                        if (local8_1_m054d9e8df2dcd419.add(local12_5_m054d9e8df2dcd419)) {
                           Dynamic<?> local13_6_m054d9e8df2dcd419 = local5_1_mf4800cd347d37562.createMap(
                              Map.of(local5_1_mf4800cd347d37562.createString("Y"), local5_1_mf4800cd347d37562.createInt(local12_5_m054d9e8df2dcd419))
                           );
                           local13_6_m054d9e8df2dcd419 = local13_6_m054d9e8df2dcd419.set("block_states", local13_11_mf4800cd347d37562);
                           local13_6_m054d9e8df2dcd419 = local13_6_m054d9e8df2dcd419.set("biomes", local12_10_mf4800cd347d37562[local11_4_m054d9e8df2dcd419]);
                           local10_3_m054d9e8df2dcd419.add(local13_6_m054d9e8df2dcd419);
                        }
                     }

                     return Util.readTypedOrThrow(local7_7_m25c0217a3ca5aaa5, local5_1_mf4800cd347d37562.createList(local10_3_m054d9e8df2dcd419.stream()));
                  }
               );
               return arg3_mf4800cd347d37562.update(
                  DSL.remainderFinder(),
                  arg5_mf1dcf9790c7755c9 -> {
                     if (local9_5_mf4800cd347d37562) {
                        arg5_mf1dcf9790c7755c9 = this.predictChunkStatusBeforeSurface(arg5_mf1dcf9790c7755c9, local14_12_mf4800cd347d37562);
                     }

                     return updateChunkTag(
                        arg5_mf1dcf9790c7755c9,
                        local9_5_mf4800cd347d37562,
                        local10_6_mf4800cd347d37562.booleanValue(),
                        "minecraft:noise".equals(local8_4_mf4800cd347d37562),
                        local15_13_mf4800cd347d37562.getValue()
                     );
                  }
               );
            }
         )
      );
   }
}
