package sg;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

final class ShaderBiomeIds {
   private static final Map<ResourceLocation, Integer> biomeIds = new HashMap<>();
   private static boolean initialized;
   static final String[] CATEGORY_NAMES = new String[]{
      sg.ShaderBiomeIds.CATEGORY_NONE,
      sg.ShaderBiomeIds.CATEGORY_TAIGA,
      sg.ShaderBiomeIds.CATEGORY_EXTREME_HILLS,
      sg.ShaderBiomeIds.CATEGORY_JUNGLE,
      sg.ShaderBiomeIds.CATEGORY_MESA,
      sg.ShaderBiomeIds.CATEGORY_PLAINS,
      sg.ShaderBiomeIds.CATEGORY_SAVANNA,
      sg.ShaderBiomeIds.CATEGORY_ICY,
      sg.ShaderBiomeIds.CATEGORY_THE_END,
      sg.ShaderBiomeIds.CATEGORY_BEACH,
      sg.ShaderBiomeIds.CATEGORY_FOREST,
      sg.ShaderBiomeIds.CATEGORY_OCEAN,
      sg.ShaderBiomeIds.CATEGORY_DESERT,
      sg.ShaderBiomeIds.CATEGORY_RIVER,
      sg.ShaderBiomeIds.CATEGORY_SWAMP,
      sg.ShaderBiomeIds.CATEGORY_MUSHROOM,
      sg.ShaderBiomeIds.CATEGORY_NETHER,
      sg.ShaderBiomeIds.CATEGORY_MOUNTAIN,
      sg.ShaderBiomeIds.CATEGORY_UNDERGROUND
   };
   static final String[] PRECIPITATION_NAMES = new String[]{sg.ShaderBiomeIds.PRECIPITATION_NONE, sg.ShaderBiomeIds.PRECIPITATION_RAIN, sg.ShaderBiomeIds.PRECIPITATION_SNOW};
   private static final String BIOME_DEFINE_PREFIX = "BIOME_";
   private static final String BIOME_PREFIX_TO_STRIP = "BIOME_";
   private static final String CATEGORY_DEFINE_PREFIX = "CAT_";
   private static final String PRECIPITATION_DEFINE_PREFIX = "PPT_";
   private static final String SWAMP_PATH = "swamp";
   private static final String MUSHROOM_PATH = "mushroom";
   private static final String DESERT_PATH = "desert";
   private static final String DRIPSTONE_PATH = "dripstone";
   private static final String LUSH_CAVES_PATH = "lush_caves";
   private static final String DEEP_DARK_PATH = "deep_dark";
   private static final String FROZEN_PATH = "frozen";
   private static final String SNOWY_PATH = "snowy";
   private static final String ICE_PATH = "ice";
   private static final String GROVE_PATH = "grove";
   private static final String PLAINS_PATH = "plains";
   private static final String MEADOW_PATH = "meadow";
   private static final String CATEGORY_NONE = "NONE";
   private static final String CATEGORY_TAIGA = "TAIGA";
   private static final String CATEGORY_EXTREME_HILLS = "EXTREME_HILLS";
   private static final String CATEGORY_JUNGLE = "JUNGLE";
   private static final String CATEGORY_MESA = "MESA";
   private static final String CATEGORY_PLAINS = "PLAINS";
   private static final String CATEGORY_SAVANNA = "SAVANNA";
   private static final String CATEGORY_ICY = "ICY";
   private static final String CATEGORY_THE_END = "THE_END";
   private static final String CATEGORY_BEACH = "BEACH";
   private static final String CATEGORY_FOREST = "FOREST";
   private static final String CATEGORY_OCEAN = "OCEAN";
   private static final String CATEGORY_DESERT = "DESERT";
   private static final String CATEGORY_RIVER = "RIVER";
   private static final String CATEGORY_SWAMP = "SWAMP";
   private static final String CATEGORY_MUSHROOM = "MUSHROOM";
   private static final String CATEGORY_NETHER = "NETHER";
   private static final String CATEGORY_MOUNTAIN = "MOUNTAIN";
   private static final String CATEGORY_UNDERGROUND = "UNDERGROUND";
   private static final String PRECIPITATION_NONE = "NONE";
   private static final String PRECIPITATION_RAIN = "RAIN";
   private static final String PRECIPITATION_SNOW = "SNOW";

   static synchronized void addDefines(Map<String, String> defines) {
      initialize();

      for (Entry<ResourceLocation, Integer> biome : biomeIds.entrySet()) {
         defines.put(
            "BIOME_" + biome.getKey().getPath().toUpperCase(Locale.ROOT), String.valueOf(biome.getValue())
         );
      }

      for (int categoryIndex = 0; categoryIndex < CATEGORY_NAMES.length; categoryIndex++) {
         defines.put("CAT_" + CATEGORY_NAMES[categoryIndex], String.valueOf(categoryIndex));
      }

      for (int precipitationIndex = 0; precipitationIndex < PRECIPITATION_NAMES.length; precipitationIndex++) {
         defines.put("PPT_" + PRECIPITATION_NAMES[precipitationIndex], String.valueOf(precipitationIndex));
      }
   }

   static int precipitationId(Level level, BlockPos position) {
      if (level == null) {
         return 0;
      } else {
         Biome biome = level.getBiome(position).value();
         if (!biome.hasPrecipitation()) {
            return 0;
         } else {
            return biome.getPrecipitationAt(position, level.getSeaLevel()) == Biome.Precipitation.SNOW
               ? 2
               : 1;
         }
      }
   }

   static float temperature(Level level, BlockPos position) {
      return level == null ? 0.0F : level.getBiome(position).value().getBaseTemperature();
   }

   static int categoryId(Level level, BlockPos position) {
      if (level == null) {
         return 0;
      } else {
         Holder<Biome> biome = level.getBiome(position);
         ResourceLocation biomeLocation = biome.unwrapKey().map(ResourceKey::location).orElse(null);
         String biomePath = biomeLocation == null ? "" : biomeLocation.getPath();
         if (biome.is(BiomeTags.IS_NETHER)) {
            return 16;
         } else if (biome.is(BiomeTags.IS_END)) {
            return 8;
         } else if (biomePath.contains(SWAMP_PATH)) {
            return 14;
         } else if (biomePath.contains(MUSHROOM_PATH)) {
            return 15;
         } else if (biomePath.contains(DESERT_PATH)) {
            return 12;
         } else if (biomePath.contains(DRIPSTONE_PATH)
            || biomePath.contains(LUSH_CAVES_PATH)
            || biomePath.contains(DEEP_DARK_PATH)) {
            return 18;
         } else if (biomePath.contains(FROZEN_PATH)
            || biomePath.contains(SNOWY_PATH)
            || biomePath.contains(ICE_PATH)
            || biomePath.contains(GROVE_PATH)) {
            return 7;
         } else if (biome.is(BiomeTags.IS_TAIGA)) {
            return 1;
         } else if (biome.is(BiomeTags.IS_JUNGLE)) {
            return 3;
         } else if (biome.is(BiomeTags.IS_BADLANDS)) {
            return 4;
         } else if (biome.is(BiomeTags.IS_SAVANNA)) {
            return 6;
         } else if (biome.is(BiomeTags.IS_BEACH)) {
            return 9;
         } else if (biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_DEEP_OCEAN)) {
            return 11;
         } else if (biome.is(BiomeTags.IS_RIVER)) {
            return 13;
         } else if (biome.is(BiomeTags.IS_MOUNTAIN)) {
            return 17;
         } else if (biome.is(BiomeTags.IS_HILL)) {
            return 2;
         } else if (biome.is(BiomeTags.IS_FOREST)) {
            return 10;
         } else {
            return !biomePath.contains(PLAINS_PATH) && !biomePath.contains(MEADOW_PATH) ? 0 : 5;
         }
      }
   }

   static float rainfall(Level level, BlockPos position) {
      return level == null ? 0.0F : level.getBiome(position).value().britvaDownfall();
   }

   private static void initialize() {
      if (!initialized) {
         initialized = true;
         List<ResourceLocation> locations = new ArrayList<>();

         for (Field field : Biomes.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && ResourceKey.class.isAssignableFrom(field.getType())) {
               try {
                  ResourceKey<?> key = (ResourceKey<?>)field.get(null);
                  if (key.isFor(Registries.BIOME)) {
                     locations.add(key.location());
                  }
               } catch (IllegalAccessException inaccessibleBiomeField) {
               }
            }
         }

         locations.sort(
            (first, second) -> first.toString().compareTo(second.toString())
         );

         for (int index = 0; index < locations.size(); index++) {
            biomeIds.put(locations.get(index), index + 1);
         }
      }
   }

   static synchronized int biomeId(Level level, BlockPos position) {
      initialize();
      if (level == null) {
         return -1;
      }

      Holder<Biome> biome = level.getBiome(position);
      return biome.unwrapKey().map(key -> biomeIds.getOrDefault(key.location(), -1)).orElse(-1);
   }

   static synchronized Integer resolveDefine(String define) {
      initialize();
      if (define.startsWith(BIOME_DEFINE_PREFIX)) {
         String biomePath = define.substring(BIOME_PREFIX_TO_STRIP.length()).toLowerCase(Locale.ROOT);
         return biomeIds.get(ResourceLocation.withDefaultNamespace(biomePath));
      }

      String[] names = define.startsWith(CATEGORY_DEFINE_PREFIX) ? CATEGORY_NAMES : (define.startsWith(PRECIPITATION_DEFINE_PREFIX) ? PRECIPITATION_NAMES : null);
      if (names != null) {
         String suffix = define.substring(4);

         for (int index = 0; index < names.length; index++) {
            if (names[index].equals(suffix)) {
               return index;
            }
         }
      }

      return null;
   }

   private ShaderBiomeIds() {
   }
}
