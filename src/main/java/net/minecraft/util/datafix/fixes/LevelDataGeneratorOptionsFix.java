package net.minecraft.util.datafix.fixes;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.GsonHelper;

public class LevelDataGeneratorOptionsFix extends DataFix {
   static final Map<String, String> MAP = Util.make(Maps.newHashMap(), arg0_mb4b404af081e1753 -> {
      arg0_mb4b404af081e1753.put("0", "minecraft:ocean");
      arg0_mb4b404af081e1753.put("1", "minecraft:plains");
      arg0_mb4b404af081e1753.put("2", "minecraft:desert");
      arg0_mb4b404af081e1753.put("3", "minecraft:mountains");
      arg0_mb4b404af081e1753.put("4", "minecraft:forest");
      arg0_mb4b404af081e1753.put("5", "minecraft:taiga");
      arg0_mb4b404af081e1753.put("6", "minecraft:swamp");
      arg0_mb4b404af081e1753.put("7", "minecraft:river");
      arg0_mb4b404af081e1753.put("8", "minecraft:nether");
      arg0_mb4b404af081e1753.put("9", "minecraft:the_end");
      arg0_mb4b404af081e1753.put("10", "minecraft:frozen_ocean");
      arg0_mb4b404af081e1753.put("11", "minecraft:frozen_river");
      arg0_mb4b404af081e1753.put("12", "minecraft:snowy_tundra");
      arg0_mb4b404af081e1753.put("13", "minecraft:snowy_mountains");
      arg0_mb4b404af081e1753.put("14", "minecraft:mushroom_fields");
      arg0_mb4b404af081e1753.put("15", "minecraft:mushroom_field_shore");
      arg0_mb4b404af081e1753.put("16", "minecraft:beach");
      arg0_mb4b404af081e1753.put("17", "minecraft:desert_hills");
      arg0_mb4b404af081e1753.put("18", "minecraft:wooded_hills");
      arg0_mb4b404af081e1753.put("19", "minecraft:taiga_hills");
      arg0_mb4b404af081e1753.put("20", "minecraft:mountain_edge");
      arg0_mb4b404af081e1753.put("21", "minecraft:jungle");
      arg0_mb4b404af081e1753.put("22", "minecraft:jungle_hills");
      arg0_mb4b404af081e1753.put("23", "minecraft:jungle_edge");
      arg0_mb4b404af081e1753.put("24", "minecraft:deep_ocean");
      arg0_mb4b404af081e1753.put("25", "minecraft:stone_shore");
      arg0_mb4b404af081e1753.put("26", "minecraft:snowy_beach");
      arg0_mb4b404af081e1753.put("27", "minecraft:birch_forest");
      arg0_mb4b404af081e1753.put("28", "minecraft:birch_forest_hills");
      arg0_mb4b404af081e1753.put("29", "minecraft:dark_forest");
      arg0_mb4b404af081e1753.put("30", "minecraft:snowy_taiga");
      arg0_mb4b404af081e1753.put("31", "minecraft:snowy_taiga_hills");
      arg0_mb4b404af081e1753.put("32", "minecraft:giant_tree_taiga");
      arg0_mb4b404af081e1753.put("33", "minecraft:giant_tree_taiga_hills");
      arg0_mb4b404af081e1753.put("34", "minecraft:wooded_mountains");
      arg0_mb4b404af081e1753.put("35", "minecraft:savanna");
      arg0_mb4b404af081e1753.put("36", "minecraft:savanna_plateau");
      arg0_mb4b404af081e1753.put("37", "minecraft:badlands");
      arg0_mb4b404af081e1753.put("38", "minecraft:wooded_badlands_plateau");
      arg0_mb4b404af081e1753.put("39", "minecraft:badlands_plateau");
      arg0_mb4b404af081e1753.put("40", "minecraft:small_end_islands");
      arg0_mb4b404af081e1753.put("41", "minecraft:end_midlands");
      arg0_mb4b404af081e1753.put("42", "minecraft:end_highlands");
      arg0_mb4b404af081e1753.put("43", "minecraft:end_barrens");
      arg0_mb4b404af081e1753.put("44", "minecraft:warm_ocean");
      arg0_mb4b404af081e1753.put("45", "minecraft:lukewarm_ocean");
      arg0_mb4b404af081e1753.put("46", "minecraft:cold_ocean");
      arg0_mb4b404af081e1753.put("47", "minecraft:deep_warm_ocean");
      arg0_mb4b404af081e1753.put("48", "minecraft:deep_lukewarm_ocean");
      arg0_mb4b404af081e1753.put("49", "minecraft:deep_cold_ocean");
      arg0_mb4b404af081e1753.put("50", "minecraft:deep_frozen_ocean");
      arg0_mb4b404af081e1753.put("127", "minecraft:the_void");
      arg0_mb4b404af081e1753.put("129", "minecraft:sunflower_plains");
      arg0_mb4b404af081e1753.put("130", "minecraft:desert_lakes");
      arg0_mb4b404af081e1753.put("131", "minecraft:gravelly_mountains");
      arg0_mb4b404af081e1753.put("132", "minecraft:flower_forest");
      arg0_mb4b404af081e1753.put("133", "minecraft:taiga_mountains");
      arg0_mb4b404af081e1753.put("134", "minecraft:swamp_hills");
      arg0_mb4b404af081e1753.put("140", "minecraft:ice_spikes");
      arg0_mb4b404af081e1753.put("149", "minecraft:modified_jungle");
      arg0_mb4b404af081e1753.put("151", "minecraft:modified_jungle_edge");
      arg0_mb4b404af081e1753.put("155", "minecraft:tall_birch_forest");
      arg0_mb4b404af081e1753.put("156", "minecraft:tall_birch_hills");
      arg0_mb4b404af081e1753.put("157", "minecraft:dark_forest_hills");
      arg0_mb4b404af081e1753.put("158", "minecraft:snowy_taiga_mountains");
      arg0_mb4b404af081e1753.put("160", "minecraft:giant_spruce_taiga");
      arg0_mb4b404af081e1753.put("161", "minecraft:giant_spruce_taiga_hills");
      arg0_mb4b404af081e1753.put("162", "minecraft:modified_gravelly_mountains");
      arg0_mb4b404af081e1753.put("163", "minecraft:shattered_savanna");
      arg0_mb4b404af081e1753.put("164", "minecraft:shattered_savanna_plateau");
      arg0_mb4b404af081e1753.put("165", "minecraft:eroded_badlands");
      arg0_mb4b404af081e1753.put("166", "minecraft:modified_wooded_badlands_plateau");
      arg0_mb4b404af081e1753.put("167", "minecraft:modified_badlands_plateau");
   });
   public static final String GENERATOR_OPTIONS = "generatorOptions";

   private static List<Pair<Integer, String>> getLayersInfoFromString(String arg0_m4aa07be63742d11d) {
      List<Pair<Integer, String>> local1_1_m4aa07be63742d11d = Lists.newArrayList();
      String[] local2_2_m4aa07be63742d11d = arg0_m4aa07be63742d11d.split(",");

      for (String local6_4_m4aa07be63742d11d : local2_2_m4aa07be63742d11d) {
         Pair<Integer, String> local7_5_m4aa07be63742d11d = getLayerInfoFromString(local6_4_m4aa07be63742d11d);
         if (local7_5_m4aa07be63742d11d == null) {
            return Collections.emptyList();
         }

         local1_1_m4aa07be63742d11d.add(local7_5_m4aa07be63742d11d);
      }

      return local1_1_m4aa07be63742d11d;
   }

   @Nullable
   private static Pair<Integer, String> getLayerInfoFromString(String arg0_m2e045567312abb3d) {
      String[] local1_1_m2e045567312abb3d = arg0_m2e045567312abb3d.split("\\*", 2);
      int local2_3_m2e045567312abb3d;
      if (local1_1_m2e045567312abb3d.length == 2) {
         try {
            local2_3_m2e045567312abb3d = Integer.parseInt(local1_1_m2e045567312abb3d[0]);
         } catch (NumberFormatException local3_5_m2e045567312abb3d) {
            return null;
         }
      } else {
         local2_3_m2e045567312abb3d = 1;
      }

      String local3_8_m2e045567312abb3d = local1_1_m2e045567312abb3d[local1_1_m2e045567312abb3d.length - 1];
      return Pair.of(local2_3_m2e045567312abb3d, local3_8_m2e045567312abb3d);
   }

   public LevelDataGeneratorOptionsFix(Schema arg0_m68446d9103fd20a4, boolean arg1_m68446d9103fd20a4) {
      super(arg0_m68446d9103fd20a4, arg1_m68446d9103fd20a4);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_mdf3807def91c5bc2 = this.getOutputSchema().getType(References.LEVEL);
      return this.fixTypeEverywhereTyped(
         "LevelDataGeneratorOptionsFix",
         this.getInputSchema().getType(References.LEVEL),
         local1_1_mdf3807def91c5bc2,
         arg1_mcf8b2bc195905923 -> Util.writeAndReadTypedOrThrow(arg1_mcf8b2bc195905923, local1_1_mdf3807def91c5bc2, arg0_mdc6b3284fe2d93b4 -> {
            Optional<String> local1_1_mdc6b3284fe2d93b4 = arg0_mdc6b3284fe2d93b4.get("generatorOptions").asString().result();
            if ("flat".equalsIgnoreCase(arg0_mdc6b3284fe2d93b4.get("generatorName").asString(""))) {
               String local2_2_mdc6b3284fe2d93b4 = local1_1_mdc6b3284fe2d93b4.orElse("");
               return arg0_mdc6b3284fe2d93b4.set("generatorOptions", convert(local2_2_mdc6b3284fe2d93b4, arg0_mdc6b3284fe2d93b4.getOps()));
            } else if ("buffet".equalsIgnoreCase(arg0_mdc6b3284fe2d93b4.get("generatorName").asString("")) && local1_1_mdc6b3284fe2d93b4.isPresent()) {
               Dynamic<JsonElement> local2_4_mdc6b3284fe2d93b4 = new Dynamic<>(JsonOps.INSTANCE, GsonHelper.parse(local1_1_mdc6b3284fe2d93b4.get(), true));
               return arg0_mdc6b3284fe2d93b4.set("generatorOptions", local2_4_mdc6b3284fe2d93b4.convert(arg0_mdc6b3284fe2d93b4.getOps()));
            } else {
               return arg0_mdc6b3284fe2d93b4;
            }
         })
      );
   }

   private static <T> Dynamic<T> convert(String arg0_mec9f6b25f4771b31, DynamicOps<T> arg1_mec9f6b25f4771b31) {
      Iterator<String> local2_1_mec9f6b25f4771b31 = Splitter.on(';').split(arg0_mec9f6b25f4771b31).iterator();
      String local3_2_mec9f6b25f4771b31 = "minecraft:plains";
      Map<String, Map<String, String>> local4_3_mec9f6b25f4771b31 = Maps.newHashMap();
      List<Pair<Integer, String>> local5_4_mec9f6b25f4771b31;
      if (!arg0_mec9f6b25f4771b31.isEmpty() && local2_1_mec9f6b25f4771b31.hasNext()) {
         local5_4_mec9f6b25f4771b31 = getLayersInfoFromString(local2_1_mec9f6b25f4771b31.next());
         if (!local5_4_mec9f6b25f4771b31.isEmpty()) {
            if (local2_1_mec9f6b25f4771b31.hasNext()) {
               local3_2_mec9f6b25f4771b31 = MAP.getOrDefault(local2_1_mec9f6b25f4771b31.next(), "minecraft:plains");
            }

            if (local2_1_mec9f6b25f4771b31.hasNext()) {
               String[] local6_6_mec9f6b25f4771b31 = local2_1_mec9f6b25f4771b31.next().toLowerCase(Locale.ROOT).split(",");

               for (String local10_8_mec9f6b25f4771b31 : local6_6_mec9f6b25f4771b31) {
                  String[] local11_9_mec9f6b25f4771b31 = local10_8_mec9f6b25f4771b31.split("\\(", 2);
                  if (!local11_9_mec9f6b25f4771b31[0].isEmpty()) {
                     local4_3_mec9f6b25f4771b31.put(local11_9_mec9f6b25f4771b31[0], Maps.newHashMap());
                     if (local11_9_mec9f6b25f4771b31.length > 1 && local11_9_mec9f6b25f4771b31[1].endsWith(")") && local11_9_mec9f6b25f4771b31[1].length() > 1) {
                        String[] local12_10_mec9f6b25f4771b31 = local11_9_mec9f6b25f4771b31[1]
                           .substring(0, local11_9_mec9f6b25f4771b31[1].length() - 1)
                           .split(" ");

                        for (String local16_12_mec9f6b25f4771b31 : local12_10_mec9f6b25f4771b31) {
                           String[] local17_13_mec9f6b25f4771b31 = local16_12_mec9f6b25f4771b31.split("=", 2);
                           if (local17_13_mec9f6b25f4771b31.length == 2) {
                              local4_3_mec9f6b25f4771b31.get(local11_9_mec9f6b25f4771b31[0])
                                 .put(local17_13_mec9f6b25f4771b31[0], local17_13_mec9f6b25f4771b31[1]);
                           }
                        }
                     }
                  }
               }
            } else {
               local4_3_mec9f6b25f4771b31.put("village", Maps.newHashMap());
            }
         }
      } else {
         local5_4_mec9f6b25f4771b31 = Lists.newArrayList();
         local5_4_mec9f6b25f4771b31.add(Pair.of(1, "minecraft:bedrock"));
         local5_4_mec9f6b25f4771b31.add(Pair.of(2, "minecraft:dirt"));
         local5_4_mec9f6b25f4771b31.add(Pair.of(1, "minecraft:grass_block"));
         local4_3_mec9f6b25f4771b31.put("village", Maps.newHashMap());
      }

      T local6_21_mec9f6b25f4771b31 = arg1_mec9f6b25f4771b31.createList(
         local5_4_mec9f6b25f4771b31.stream()
            .map(
               arg1_mdc09050806088ef6 -> arg1_mec9f6b25f4771b31.createMap(
                  ImmutableMap.of(
                     arg1_mec9f6b25f4771b31.createString("height"),
                     arg1_mec9f6b25f4771b31.createInt(arg1_mdc09050806088ef6.getFirst()),
                     arg1_mec9f6b25f4771b31.createString("block"),
                     arg1_mec9f6b25f4771b31.createString(arg1_mdc09050806088ef6.getSecond())
                  )
               )
            )
      );
      T local7_22_mec9f6b25f4771b31 = arg1_mec9f6b25f4771b31.createMap(
         local4_3_mec9f6b25f4771b31.entrySet()
            .stream()
            .map(
               arg1_mdd12809faacc2ef9 -> Pair.of(
                  arg1_mec9f6b25f4771b31.createString(arg1_mdd12809faacc2ef9.getKey().toLowerCase(Locale.ROOT)),
                  arg1_mec9f6b25f4771b31.createMap(
                     arg1_mdd12809faacc2ef9.getValue()
                        .entrySet()
                        .stream()
                        .map(
                           arg1_m20dc227de46b0b11 -> Pair.of(
                              arg1_mec9f6b25f4771b31.createString(arg1_m20dc227de46b0b11.getKey()),
                              arg1_mec9f6b25f4771b31.createString(arg1_m20dc227de46b0b11.getValue())
                           )
                        )
                        .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
                  )
               )
            )
            .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
      );
      return new Dynamic<>(
         arg1_mec9f6b25f4771b31,
         arg1_mec9f6b25f4771b31.createMap(
            ImmutableMap.of(
               arg1_mec9f6b25f4771b31.createString("layers"),
               local6_21_mec9f6b25f4771b31,
               arg1_mec9f6b25f4771b31.createString("biome"),
               arg1_mec9f6b25f4771b31.createString(local3_2_mec9f6b25f4771b31),
               arg1_mec9f6b25f4771b31.createString("structures"),
               local7_22_mec9f6b25f4771b31
            )
         )
      );
   }
}
