package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.mutable.MutableInt;

public class WorldGenSettingsFix extends DataFix {
   private static final String VILLAGE = "minecraft:village";
   private static final String DESERT_PYRAMID = "minecraft:desert_pyramid";
   private static final String IGLOO = "minecraft:igloo";
   private static final String JUNGLE_TEMPLE = "minecraft:jungle_pyramid";
   private static final String SWAMP_HUT = "minecraft:swamp_hut";
   private static final String PILLAGER_OUTPOST = "minecraft:pillager_outpost";
   private static final String END_CITY = "minecraft:endcity";
   private static final String WOODLAND_MANSION = "minecraft:mansion";
   private static final String OCEAN_MONUMENT = "minecraft:monument";
   private static final ImmutableMap<String, WorldGenSettingsFix.StructureFeatureConfiguration> DEFAULTS = ImmutableMap.<String, WorldGenSettingsFix.StructureFeatureConfiguration>builder()
      .put("minecraft:village", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 10387312))
      .put("minecraft:desert_pyramid", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 14357617))
      .put("minecraft:igloo", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 14357618))
      .put("minecraft:jungle_pyramid", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 14357619))
      .put("minecraft:swamp_hut", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 14357620))
      .put("minecraft:pillager_outpost", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 8, 165745296))
      .put("minecraft:monument", new WorldGenSettingsFix.StructureFeatureConfiguration(32, 5, 10387313))
      .put("minecraft:endcity", new WorldGenSettingsFix.StructureFeatureConfiguration(20, 11, 10387313))
      .put("minecraft:mansion", new WorldGenSettingsFix.StructureFeatureConfiguration(80, 20, 10387319))
      .build();

   protected static <T> T vanillaLevels(
      Dynamic<T> arg0_m679d4d63544be0b9, long arg1_m679d4d63544be0b9, Dynamic<T> arg2_m679d4d63544be0b9, boolean arg3_m679d4d63544be0b9
   ) {
      DynamicOps<T> local5_1_m679d4d63544be0b9 = arg0_m679d4d63544be0b9.getOps();
      return local5_1_m679d4d63544be0b9.createMap(
         ImmutableMap.of(
            local5_1_m679d4d63544be0b9.createString("minecraft:overworld"),
            local5_1_m679d4d63544be0b9.createMap(
               ImmutableMap.of(
                  local5_1_m679d4d63544be0b9.createString("type"),
                  local5_1_m679d4d63544be0b9.createString("minecraft:overworld" + (arg3_m679d4d63544be0b9 ? "_caves" : "")),
                  local5_1_m679d4d63544be0b9.createString("generator"),
                  arg2_m679d4d63544be0b9.getValue()
               )
            ),
            local5_1_m679d4d63544be0b9.createString("minecraft:the_nether"),
            local5_1_m679d4d63544be0b9.createMap(
               ImmutableMap.of(
                  local5_1_m679d4d63544be0b9.createString("type"),
                  local5_1_m679d4d63544be0b9.createString("minecraft:the_nether"),
                  local5_1_m679d4d63544be0b9.createString("generator"),
                  noise(
                        arg1_m679d4d63544be0b9,
                        arg0_m679d4d63544be0b9,
                        arg0_m679d4d63544be0b9.createString("minecraft:nether"),
                        arg0_m679d4d63544be0b9.createMap(
                           ImmutableMap.of(
                              arg0_m679d4d63544be0b9.createString("type"),
                              arg0_m679d4d63544be0b9.createString("minecraft:multi_noise"),
                              arg0_m679d4d63544be0b9.createString("seed"),
                              arg0_m679d4d63544be0b9.createLong(arg1_m679d4d63544be0b9),
                              arg0_m679d4d63544be0b9.createString("preset"),
                              arg0_m679d4d63544be0b9.createString("minecraft:nether")
                           )
                        )
                     )
                     .getValue()
               )
            ),
            local5_1_m679d4d63544be0b9.createString("minecraft:the_end"),
            local5_1_m679d4d63544be0b9.createMap(
               ImmutableMap.of(
                  local5_1_m679d4d63544be0b9.createString("type"),
                  local5_1_m679d4d63544be0b9.createString("minecraft:the_end"),
                  local5_1_m679d4d63544be0b9.createString("generator"),
                  noise(
                        arg1_m679d4d63544be0b9,
                        arg0_m679d4d63544be0b9,
                        arg0_m679d4d63544be0b9.createString("minecraft:end"),
                        arg0_m679d4d63544be0b9.createMap(
                           ImmutableMap.of(
                              arg0_m679d4d63544be0b9.createString("type"),
                              arg0_m679d4d63544be0b9.createString("minecraft:the_end"),
                              arg0_m679d4d63544be0b9.createString("seed"),
                              arg0_m679d4d63544be0b9.createLong(arg1_m679d4d63544be0b9)
                           )
                        )
                     )
                     .getValue()
               )
            )
         )
      );
   }

   public WorldGenSettingsFix(Schema arg0_mb1dc0bb5fd978ce4) {
      super(arg0_mb1dc0bb5fd978ce4, true);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "WorldGenSettings building",
         this.getInputSchema().getType(References.WORLD_GEN_SETTINGS),
         arg0_m05ed5f156d719eff -> arg0_m05ed5f156d719eff.update(DSL.remainderFinder(), WorldGenSettingsFix::fix)
      );
   }

   private static <T> Dynamic<T> vanillaBiomeSource(
      Dynamic<T> arg0_m9a677ae98e9fd7db, long arg1_m9a677ae98e9fd7db, boolean arg2_m9a677ae98e9fd7db, boolean arg3_m9a677ae98e9fd7db
   ) {
      Builder<Dynamic<T>, Dynamic<T>> local5_1_m9a677ae98e9fd7db = ImmutableMap.<Dynamic<T>, Dynamic<T>>builder()
         .put(arg0_m9a677ae98e9fd7db.createString("type"), arg0_m9a677ae98e9fd7db.createString("minecraft:vanilla_layered"))
         .put(arg0_m9a677ae98e9fd7db.createString("seed"), arg0_m9a677ae98e9fd7db.createLong(arg1_m9a677ae98e9fd7db))
         .put(arg0_m9a677ae98e9fd7db.createString("large_biomes"), arg0_m9a677ae98e9fd7db.createBoolean(arg3_m9a677ae98e9fd7db));
      if (arg2_m9a677ae98e9fd7db) {
         local5_1_m9a677ae98e9fd7db.put(
            arg0_m9a677ae98e9fd7db.createString("legacy_biome_init_layer"), arg0_m9a677ae98e9fd7db.createBoolean(arg2_m9a677ae98e9fd7db)
         );
      }

      return arg0_m9a677ae98e9fd7db.createMap(local5_1_m9a677ae98e9fd7db.build());
   }

   private static void setSpacing(
      Map<String, WorldGenSettingsFix.StructureFeatureConfiguration> arg0_m658b5142f492a106,
      String arg1_m658b5142f492a106,
      String arg2_m658b5142f492a106,
      int arg3_m658b5142f492a106
   ) {
      WorldGenSettingsFix.StructureFeatureConfiguration local4_1_m658b5142f492a106 = arg0_m658b5142f492a106.getOrDefault(
         arg1_m658b5142f492a106, DEFAULTS.get(arg1_m658b5142f492a106)
      );
      int local5_2_m658b5142f492a106 = getInt(arg2_m658b5142f492a106, local4_1_m658b5142f492a106.spacing, arg3_m658b5142f492a106);
      arg0_m658b5142f492a106.put(
         arg1_m658b5142f492a106,
         new WorldGenSettingsFix.StructureFeatureConfiguration(
            local5_2_m658b5142f492a106, local4_1_m658b5142f492a106.separation, local4_1_m658b5142f492a106.salt
         )
      );
   }

   private static <T> Dynamic<T> noise(
      long arg0_m1186733819e053f3, DynamicLike<T> arg1_m1186733819e053f3, Dynamic<T> arg2_m1186733819e053f3, Dynamic<T> arg3_m1186733819e053f3
   ) {
      return arg1_m1186733819e053f3.createMap(
         ImmutableMap.of(
            arg1_m1186733819e053f3.createString("type"),
            arg1_m1186733819e053f3.createString("minecraft:noise"),
            arg1_m1186733819e053f3.createString("biome_source"),
            arg3_m1186733819e053f3,
            arg1_m1186733819e053f3.createString("seed"),
            arg1_m1186733819e053f3.createLong(arg0_m1186733819e053f3),
            arg1_m1186733819e053f3.createString("settings"),
            arg2_m1186733819e053f3
         )
      );
   }

   private static int getInt(String arg0_m31487d38ac8ad88f, int arg1_m31487d38ac8ad88f, int arg2_m31487d38ac8ad88f) {
      return Math.max(arg2_m31487d38ac8ad88f, getInt(arg0_m31487d38ac8ad88f, arg1_m31487d38ac8ad88f));
   }

   private static <T> Dynamic<T> fix(Dynamic<T> arg0_med63d735d1b758e9) {
      DynamicOps<T> local1_1_med63d735d1b758e9 = arg0_med63d735d1b758e9.getOps();
      long local2_2_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("RandomSeed").asLong(0L);
      Optional<String> local4_3_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("generatorName")
         .asString()
         .map(arg0_m09d2f8ab9b92fba7 -> arg0_m09d2f8ab9b92fba7.toLowerCase(Locale.ROOT))
         .result();
      Optional<String> local5_4_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("legacy_custom_options")
         .asString()
         .result()
         .map(Optional::of)
         .orElseGet(
            () -> local4_3_med63d735d1b758e9.equals(Optional.of("customized"))
               ? arg0_med63d735d1b758e9.get("generatorOptions").asString().result()
               : Optional.empty()
         );
      boolean local6_5_med63d735d1b758e9 = false;
      Dynamic<T> local7_6_med63d735d1b758e9;
      if (local4_3_med63d735d1b758e9.equals(Optional.of("customized"))) {
         local7_6_med63d735d1b758e9 = defaultOverworld(arg0_med63d735d1b758e9, local2_2_med63d735d1b758e9);
      } else if (local4_3_med63d735d1b758e9.isEmpty()) {
         local7_6_med63d735d1b758e9 = defaultOverworld(arg0_med63d735d1b758e9, local2_2_med63d735d1b758e9);
      } else {
         String local8_10_med63d735d1b758e9 = local4_3_med63d735d1b758e9.get();
         switch (local8_10_med63d735d1b758e9) {
            case "flat":
               OptionalDynamic<T> local11_16_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("generatorOptions");
               Map<Dynamic<T>, Dynamic<T>> local12_17_med63d735d1b758e9 = fixFlatStructures(local1_1_med63d735d1b758e9, local11_16_med63d735d1b758e9);
               local7_6_med63d735d1b758e9 = arg0_med63d735d1b758e9.createMap(
                  ImmutableMap.of(
                     arg0_med63d735d1b758e9.createString("type"),
                     arg0_med63d735d1b758e9.createString("minecraft:flat"),
                     arg0_med63d735d1b758e9.createString("settings"),
                     arg0_med63d735d1b758e9.createMap(
                        ImmutableMap.of(
                           arg0_med63d735d1b758e9.createString("structures"),
                           arg0_med63d735d1b758e9.createMap(local12_17_med63d735d1b758e9),
                           arg0_med63d735d1b758e9.createString("layers"),
                           local11_16_med63d735d1b758e9.get("layers")
                              .result()
                              .orElseGet(
                                 () -> arg0_med63d735d1b758e9.createList(
                                    Stream.of(
                                       arg0_med63d735d1b758e9.createMap(
                                          ImmutableMap.of(
                                             arg0_med63d735d1b758e9.createString("height"),
                                             arg0_med63d735d1b758e9.createInt(1),
                                             arg0_med63d735d1b758e9.createString("block"),
                                             arg0_med63d735d1b758e9.createString("minecraft:bedrock")
                                          )
                                       ),
                                       arg0_med63d735d1b758e9.createMap(
                                          ImmutableMap.of(
                                             arg0_med63d735d1b758e9.createString("height"),
                                             arg0_med63d735d1b758e9.createInt(2),
                                             arg0_med63d735d1b758e9.createString("block"),
                                             arg0_med63d735d1b758e9.createString("minecraft:dirt")
                                          )
                                       ),
                                       arg0_med63d735d1b758e9.createMap(
                                          ImmutableMap.of(
                                             arg0_med63d735d1b758e9.createString("height"),
                                             arg0_med63d735d1b758e9.createInt(1),
                                             arg0_med63d735d1b758e9.createString("block"),
                                             arg0_med63d735d1b758e9.createString("minecraft:grass_block")
                                          )
                                       )
                                    )
                                 )
                              ),
                           arg0_med63d735d1b758e9.createString("biome"),
                           arg0_med63d735d1b758e9.createString(local11_16_med63d735d1b758e9.get("biome").asString("minecraft:plains"))
                        )
                     )
                  )
               );
               break;
            case "debug_all_block_states":
               local7_6_med63d735d1b758e9 = arg0_med63d735d1b758e9.createMap(
                  ImmutableMap.of(arg0_med63d735d1b758e9.createString("type"), arg0_med63d735d1b758e9.createString("minecraft:debug"))
               );
               break;
            case "buffet":
               OptionalDynamic<T> local13_22_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("generatorOptions");
               OptionalDynamic<?> local14_23_med63d735d1b758e9 = local13_22_med63d735d1b758e9.get("chunk_generator");
               Optional<String> local15_24_med63d735d1b758e9 = local14_23_med63d735d1b758e9.get("type").asString().result();
               Dynamic<T> local16_25_med63d735d1b758e9;
               if (Objects.equals(local15_24_med63d735d1b758e9, Optional.of("minecraft:caves"))) {
                  local16_25_med63d735d1b758e9 = arg0_med63d735d1b758e9.createString("minecraft:caves");
                  local6_5_med63d735d1b758e9 = true;
               } else if (Objects.equals(local15_24_med63d735d1b758e9, Optional.of("minecraft:floating_islands"))) {
                  local16_25_med63d735d1b758e9 = arg0_med63d735d1b758e9.createString("minecraft:floating_islands");
               } else {
                  local16_25_med63d735d1b758e9 = arg0_med63d735d1b758e9.createString("minecraft:overworld");
               }

               Dynamic<T> local17_30_med63d735d1b758e9 = local13_22_med63d735d1b758e9.get("biome_source")
                  .result()
                  .orElseGet(
                     () -> arg0_med63d735d1b758e9.createMap(
                        ImmutableMap.of(arg0_med63d735d1b758e9.createString("type"), arg0_med63d735d1b758e9.createString("minecraft:fixed"))
                     )
                  );
               Dynamic<T> local18_32_med63d735d1b758e9;
               if (local17_30_med63d735d1b758e9.get("type").asString().result().equals(Optional.of("minecraft:fixed"))) {
                  String local19_31_med63d735d1b758e9 = local17_30_med63d735d1b758e9.get("options")
                     .get("biomes")
                     .asStream()
                     .findFirst()
                     .flatMap(arg0_mf72ef871c23dc2ff -> arg0_mf72ef871c23dc2ff.asString().result())
                     .orElse("minecraft:ocean");
                  local18_32_med63d735d1b758e9 = local17_30_med63d735d1b758e9.remove("options")
                     .set("biome", arg0_med63d735d1b758e9.createString(local19_31_med63d735d1b758e9));
               } else {
                  local18_32_med63d735d1b758e9 = local17_30_med63d735d1b758e9;
               }

               local7_6_med63d735d1b758e9 = noise(
                  local2_2_med63d735d1b758e9, arg0_med63d735d1b758e9, local16_25_med63d735d1b758e9, local18_32_med63d735d1b758e9
               );
               break;
            default:
               boolean local19_37_med63d735d1b758e9 = local4_3_med63d735d1b758e9.get().equals("default");
               boolean local20_41_med63d735d1b758e9 = local4_3_med63d735d1b758e9.get().equals("default_1_1")
                  || local19_37_med63d735d1b758e9 && arg0_med63d735d1b758e9.get("generatorVersion").asInt(0) == 0;
               boolean local21_42_med63d735d1b758e9 = local4_3_med63d735d1b758e9.get().equals("amplified");
               boolean local22_43_med63d735d1b758e9 = local4_3_med63d735d1b758e9.get().equals("largebiomes");
               local7_6_med63d735d1b758e9 = noise(
                  local2_2_med63d735d1b758e9,
                  arg0_med63d735d1b758e9,
                  arg0_med63d735d1b758e9.createString(local21_42_med63d735d1b758e9 ? "minecraft:amplified" : "minecraft:overworld"),
                  vanillaBiomeSource(arg0_med63d735d1b758e9, local2_2_med63d735d1b758e9, local20_41_med63d735d1b758e9, local22_43_med63d735d1b758e9)
               );
         }
      }

      boolean local8_47_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("MapFeatures").asBoolean(true);
      boolean local9_48_med63d735d1b758e9 = arg0_med63d735d1b758e9.get("BonusChest").asBoolean(false);
      Builder<T, T> local10_49_med63d735d1b758e9 = ImmutableMap.builder();
      local10_49_med63d735d1b758e9.put(local1_1_med63d735d1b758e9.createString("seed"), local1_1_med63d735d1b758e9.createLong(local2_2_med63d735d1b758e9));
      local10_49_med63d735d1b758e9.put(
         local1_1_med63d735d1b758e9.createString("generate_features"), local1_1_med63d735d1b758e9.createBoolean(local8_47_med63d735d1b758e9)
      );
      local10_49_med63d735d1b758e9.put(
         local1_1_med63d735d1b758e9.createString("bonus_chest"), local1_1_med63d735d1b758e9.createBoolean(local9_48_med63d735d1b758e9)
      );
      local10_49_med63d735d1b758e9.put(
         local1_1_med63d735d1b758e9.createString("dimensions"),
         vanillaLevels(arg0_med63d735d1b758e9, local2_2_med63d735d1b758e9, local7_6_med63d735d1b758e9, local6_5_med63d735d1b758e9)
      );
      local5_4_med63d735d1b758e9.ifPresent(
         arg2_md81886316573f9d5 -> local10_49_med63d735d1b758e9.put(
            local1_1_med63d735d1b758e9.createString("legacy_custom_options"), local1_1_med63d735d1b758e9.createString(arg2_md81886316573f9d5)
         )
      );
      return new Dynamic<>(local1_1_med63d735d1b758e9, local1_1_med63d735d1b758e9.createMap(local10_49_med63d735d1b758e9.build()));
   }

   private static int getInt(String arg0_mab0d633306220508, int arg1_mab0d633306220508) {
      return NumberUtils.toInt(arg0_mab0d633306220508, arg1_mab0d633306220508);
   }

   protected static <T> Dynamic<T> defaultOverworld(Dynamic<T> arg0_ma1ce5475b3250585, long arg1_ma1ce5475b3250585) {
      return noise(
         arg1_ma1ce5475b3250585,
         arg0_ma1ce5475b3250585,
         arg0_ma1ce5475b3250585.createString("minecraft:overworld"),
         vanillaBiomeSource(arg0_ma1ce5475b3250585, arg1_ma1ce5475b3250585, false, false)
      );
   }

   private static <T> Map<Dynamic<T>, Dynamic<T>> fixFlatStructures(DynamicOps<T> arg0_m7bc4bed8abf8f2c7, OptionalDynamic<T> arg1_m7bc4bed8abf8f2c7) {
      MutableInt local2_1_m7bc4bed8abf8f2c7 = new MutableInt(32);
      MutableInt local3_2_m7bc4bed8abf8f2c7 = new MutableInt(3);
      MutableInt local4_3_m7bc4bed8abf8f2c7 = new MutableInt(128);
      MutableBoolean local5_4_m7bc4bed8abf8f2c7 = new MutableBoolean(false);
      Map<String, WorldGenSettingsFix.StructureFeatureConfiguration> local6_5_m7bc4bed8abf8f2c7 = Maps.newHashMap();
      if (arg1_m7bc4bed8abf8f2c7.result().isEmpty()) {
         local5_4_m7bc4bed8abf8f2c7.setTrue();
         local6_5_m7bc4bed8abf8f2c7.put("minecraft:village", DEFAULTS.get("minecraft:village"));
      }

      arg1_m7bc4bed8abf8f2c7.get("structures")
         .flatMap(Dynamic::getMapValues)
         .ifSuccess(
            arg5_mc619fff5df8bc9b9 -> arg5_mc619fff5df8bc9b9.forEach(
               (arg5_mcf274b538182ebef, arg6_mcf274b538182ebef) -> arg6_mcf274b538182ebef.getMapValues()
                  .result()
                  .ifPresent(
                     arg6_m3a78cbe7560c3845 -> arg6_m3a78cbe7560c3845.forEach(
                        (arg6_m95a813f6b381a1d1, arg7_m95a813f6b381a1d1) -> {
                           String local8_1_m95a813f6b381a1d1 = arg5_mcf274b538182ebef.asString("");
                           String local9_2_m95a813f6b381a1d1 = arg6_m95a813f6b381a1d1.asString("");
                           String local10_3_m95a813f6b381a1d1 = arg7_m95a813f6b381a1d1.asString("");
                           if ("stronghold".equals(local8_1_m95a813f6b381a1d1)) {
                              local5_4_m7bc4bed8abf8f2c7.setTrue();
                              switch (local9_2_m95a813f6b381a1d1) {
                                 case "distance":
                                    local2_1_m7bc4bed8abf8f2c7.setValue(getInt(local10_3_m95a813f6b381a1d1, local2_1_m7bc4bed8abf8f2c7.getValue(), 1));
                                    return;
                                 case "spread":
                                    local3_2_m7bc4bed8abf8f2c7.setValue(getInt(local10_3_m95a813f6b381a1d1, local3_2_m7bc4bed8abf8f2c7.getValue(), 1));
                                    return;
                                 case "count":
                                    local4_3_m7bc4bed8abf8f2c7.setValue(getInt(local10_3_m95a813f6b381a1d1, local4_3_m7bc4bed8abf8f2c7.getValue(), 1));
                                    return;
                              }
                           } else {
                              switch (local9_2_m95a813f6b381a1d1) {
                                 case "distance":
                                    switch (local8_1_m95a813f6b381a1d1) {
                                       case "village":
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:village", local10_3_m95a813f6b381a1d1, 9);
                                          return;
                                       case "biome_1":
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:desert_pyramid", local10_3_m95a813f6b381a1d1, 9);
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:igloo", local10_3_m95a813f6b381a1d1, 9);
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:jungle_pyramid", local10_3_m95a813f6b381a1d1, 9);
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:swamp_hut", local10_3_m95a813f6b381a1d1, 9);
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:pillager_outpost", local10_3_m95a813f6b381a1d1, 9);
                                          return;
                                       case "endcity":
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:endcity", local10_3_m95a813f6b381a1d1, 1);
                                          return;
                                       case "mansion":
                                          setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:mansion", local10_3_m95a813f6b381a1d1, 1);
                                          return;
                                       default:
                                          return;
                                    }
                                 case "separation":
                                    if ("oceanmonument".equals(local8_1_m95a813f6b381a1d1)) {
                                       WorldGenSettingsFix.StructureFeatureConfiguration local13_29_m95a813f6b381a1d1 = local6_5_m7bc4bed8abf8f2c7.getOrDefault(
                                          "minecraft:monument", DEFAULTS.get("minecraft:monument")
                                       );
                                       int local14_30_m95a813f6b381a1d1 = getInt(local10_3_m95a813f6b381a1d1, local13_29_m95a813f6b381a1d1.separation, 1);
                                       local6_5_m7bc4bed8abf8f2c7.put(
                                          "minecraft:monument",
                                          new WorldGenSettingsFix.StructureFeatureConfiguration(
                                             local14_30_m95a813f6b381a1d1, local13_29_m95a813f6b381a1d1.separation, local13_29_m95a813f6b381a1d1.salt
                                          )
                                       );
                                    }

                                    return;
                                 case "spacing":
                                    if ("oceanmonument".equals(local8_1_m95a813f6b381a1d1)) {
                                       setSpacing(local6_5_m7bc4bed8abf8f2c7, "minecraft:monument", local10_3_m95a813f6b381a1d1, 1);
                                    }

                                    return;
                              }
                           }
                        }
                     )
                  )
            )
         );
      Builder<Dynamic<T>, Dynamic<T>> local7_7_m7bc4bed8abf8f2c7 = ImmutableMap.builder();
      local7_7_m7bc4bed8abf8f2c7.put(
         arg1_m7bc4bed8abf8f2c7.createString("structures"),
         arg1_m7bc4bed8abf8f2c7.createMap(
            local6_5_m7bc4bed8abf8f2c7.entrySet()
               .stream()
               .collect(
                  Collectors.toMap(
                     arg1_m021413bdfb6f59b7 -> arg1_m7bc4bed8abf8f2c7.createString(arg1_m021413bdfb6f59b7.getKey()),
                     arg1_mc5eff0ae93ad15b0 -> arg1_mc5eff0ae93ad15b0.getValue().serialize(arg0_m7bc4bed8abf8f2c7)
                  )
               )
         )
      );
      if (local5_4_m7bc4bed8abf8f2c7.isTrue()) {
         local7_7_m7bc4bed8abf8f2c7.put(
            arg1_m7bc4bed8abf8f2c7.createString("stronghold"),
            arg1_m7bc4bed8abf8f2c7.createMap(
               ImmutableMap.of(
                  arg1_m7bc4bed8abf8f2c7.createString("distance"),
                  arg1_m7bc4bed8abf8f2c7.createInt(local2_1_m7bc4bed8abf8f2c7.getValue()),
                  arg1_m7bc4bed8abf8f2c7.createString("spread"),
                  arg1_m7bc4bed8abf8f2c7.createInt(local3_2_m7bc4bed8abf8f2c7.getValue()),
                  arg1_m7bc4bed8abf8f2c7.createString("count"),
                  arg1_m7bc4bed8abf8f2c7.createInt(local4_3_m7bc4bed8abf8f2c7.getValue())
               )
            )
         );
      }

      return local7_7_m7bc4bed8abf8f2c7.build();
   }

   static final class StructureFeatureConfiguration {
      public static final Codec<WorldGenSettingsFix.StructureFeatureConfiguration> CODEC = RecordCodecBuilder.create(
         arg0_m83963ecd80136750 -> arg0_m83963ecd80136750.group(
               Codec.INT.fieldOf("spacing").forGetter(arg0_ma3175cd03fd6b603 -> arg0_ma3175cd03fd6b603.spacing),
               Codec.INT.fieldOf("separation").forGetter(arg0_mda8c029dbd656ac8 -> arg0_mda8c029dbd656ac8.separation),
               Codec.INT.fieldOf("salt").forGetter(arg0_m7ca11a8c535ef50f -> arg0_m7ca11a8c535ef50f.salt)
            )
            .apply(arg0_m83963ecd80136750, WorldGenSettingsFix.StructureFeatureConfiguration::new)
      );
      final int spacing;
      final int separation;
      final int salt;

      public StructureFeatureConfiguration(int arg0_meff5f4dfab55a41c, int arg1_meff5f4dfab55a41c, int arg2_meff5f4dfab55a41c) {
         this.spacing = arg0_meff5f4dfab55a41c;
         this.separation = arg1_meff5f4dfab55a41c;
         this.salt = arg2_meff5f4dfab55a41c;
      }

      public <T> Dynamic<T> serialize(DynamicOps<T> arg0_m53302bab10e0c5de) {
         return new Dynamic<>(arg0_m53302bab10e0c5de, CODEC.encodeStart(arg0_m53302bab10e0c5de, this).result().orElse(arg0_m53302bab10e0c5de.emptyMap()));
      }
   }
}
