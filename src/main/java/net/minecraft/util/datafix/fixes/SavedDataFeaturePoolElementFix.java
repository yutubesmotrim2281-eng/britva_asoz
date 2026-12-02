package net.minecraft.util.datafix.fixes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SavedDataFeaturePoolElementFix extends DataFix {
   private static final Pattern INDEX_PATTERN = Pattern.compile("\\[(\\d+)\\]");
   private static final Set<String> PIECE_TYPE = Sets.newHashSet(
      "minecraft:jigsaw", "minecraft:nvi", "minecraft:pcp", "minecraft:bastionremnant", "minecraft:runtime"
   );
   private static final Set<String> FEATURES = Sets.newHashSet("minecraft:tree", "minecraft:flower", "minecraft:block_pile", "minecraft:random_patch");

   @Override
   public TypeRewriteRule makeRule() {
      return this.writeFixAndRead(
         "SavedDataFeaturePoolElementFix",
         this.getInputSchema().getType(References.STRUCTURE_FEATURE),
         this.getOutputSchema().getType(References.STRUCTURE_FEATURE),
         SavedDataFeaturePoolElementFix::fixTag
      );
   }

   private static Stream<? extends Dynamic<?>> updateChildren(Stream<? extends Dynamic<?>> arg0_m9f733bacc316411a) {
      return arg0_m9f733bacc316411a.map(
         arg0_m2f05db54ffcf1ca4 -> {
            String local1_1_m2f05db54ffcf1ca4 = arg0_m2f05db54ffcf1ca4.get("id").asString("");
            if (!PIECE_TYPE.contains(local1_1_m2f05db54ffcf1ca4)) {
               return arg0_m2f05db54ffcf1ca4;
            }

            OptionalDynamic<?> local2_3_m2f05db54ffcf1ca4 = arg0_m2f05db54ffcf1ca4.get("pool_element");
            return !local2_3_m2f05db54ffcf1ca4.get("element_type").asString("").equals("minecraft:feature_pool_element")
               ? arg0_m2f05db54ffcf1ca4
               : arg0_m2f05db54ffcf1ca4.update(
                  "pool_element", arg0_mfe747fde0dcc869d -> arg0_mfe747fde0dcc869d.update("feature", SavedDataFeaturePoolElementFix::fixFeature)
               );
         }
      );
   }

   private static <T> OptionalDynamic<T> get(Dynamic<T> arg0_m0175987a060456bc, String... arg1_m0175987a060456bc) {
      if (arg1_m0175987a060456bc.length == 0) {
         throw new IllegalArgumentException("Missing path");
      }

      OptionalDynamic<T> local2_2_m0175987a060456bc = arg0_m0175987a060456bc.get(arg1_m0175987a060456bc[0]);

      for (int local3_3_m0175987a060456bc = 1; local3_3_m0175987a060456bc < arg1_m0175987a060456bc.length; local3_3_m0175987a060456bc++) {
         String local4_4_m0175987a060456bc = arg1_m0175987a060456bc[local3_3_m0175987a060456bc];
         Matcher local5_5_m0175987a060456bc = INDEX_PATTERN.matcher(local4_4_m0175987a060456bc);
         if (local5_5_m0175987a060456bc.matches()) {
            int local6_6_m0175987a060456bc = Integer.parseInt(local5_5_m0175987a060456bc.group(1));
            List<? extends Dynamic<T>> local7_7_m0175987a060456bc = local2_2_m0175987a060456bc.asList(Function.identity());
            if (local6_6_m0175987a060456bc >= 0 && local6_6_m0175987a060456bc < local7_7_m0175987a060456bc.size()) {
               local2_2_m0175987a060456bc = new OptionalDynamic<>(
                  arg0_m0175987a060456bc.getOps(), DataResult.success((Dynamic<T>)local7_7_m0175987a060456bc.get(local6_6_m0175987a060456bc))
               );
            } else {
               local2_2_m0175987a060456bc = new OptionalDynamic<>(
                  arg0_m0175987a060456bc.getOps(), DataResult.error(() -> "Missing id:" + local6_6_m0175987a060456bc)
               );
            }
         } else {
            local2_2_m0175987a060456bc = local2_2_m0175987a060456bc.get(local4_4_m0175987a060456bc);
         }
      }

      return local2_2_m0175987a060456bc;
   }

   public SavedDataFeaturePoolElementFix(Schema arg0_m206f736cda1db86d) {
      super(arg0_m206f736cda1db86d, false);
   }

   private static Optional<String> getReplacement(
      String arg0_m972f8687c8e93d1d,
      String arg1_m972f8687c8e93d1d,
      String arg2_m972f8687c8e93d1d,
      String arg3_m972f8687c8e93d1d,
      String arg4_m972f8687c8e93d1d,
      String arg5_m972f8687c8e93d1d,
      String arg6_m972f8687c8e93d1d
   ) {
      String local7_1_m972f8687c8e93d1d;
      if (!arg0_m972f8687c8e93d1d.isEmpty()) {
         local7_1_m972f8687c8e93d1d = arg0_m972f8687c8e93d1d;
      } else {
         if (arg1_m972f8687c8e93d1d.isEmpty()) {
            return Optional.empty();
         }

         if ("minecraft:normal_tree".equals(arg1_m972f8687c8e93d1d)) {
            local7_1_m972f8687c8e93d1d = "minecraft:tree";
         } else {
            local7_1_m972f8687c8e93d1d = arg1_m972f8687c8e93d1d;
         }
      }

      if (FEATURES.contains(local7_1_m972f8687c8e93d1d)) {
         if ("minecraft:random_patch".equals(local7_1_m972f8687c8e93d1d)) {
            if ("minecraft:simple_state_provider".equals(arg2_m972f8687c8e93d1d)) {
               if ("minecraft:sweet_berry_bush".equals(arg3_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:patch_berry_bush");
               }

               if ("minecraft:cactus".equals(arg3_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:patch_cactus");
               }
            } else if ("minecraft:weighted_state_provider".equals(arg2_m972f8687c8e93d1d)
               && ("minecraft:grass".equals(arg4_m972f8687c8e93d1d) || "minecraft:fern".equals(arg4_m972f8687c8e93d1d))) {
               return Optional.of("minecraft:patch_taiga_grass");
            }
         } else if ("minecraft:block_pile".equals(local7_1_m972f8687c8e93d1d)) {
            if (!"minecraft:simple_state_provider".equals(arg2_m972f8687c8e93d1d) && !"minecraft:rotated_block_provider".equals(arg2_m972f8687c8e93d1d)) {
               if ("minecraft:weighted_state_provider".equals(arg2_m972f8687c8e93d1d)) {
                  if ("minecraft:packed_ice".equals(arg4_m972f8687c8e93d1d) || "minecraft:blue_ice".equals(arg4_m972f8687c8e93d1d)) {
                     return Optional.of("minecraft:pile_ice");
                  }

                  if ("minecraft:jack_o_lantern".equals(arg4_m972f8687c8e93d1d) || "minecraft:pumpkin".equals(arg4_m972f8687c8e93d1d)) {
                     return Optional.of("minecraft:pile_pumpkin");
                  }
               }
            } else {
               if ("minecraft:hay_block".equals(arg3_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:pile_hay");
               }

               if ("minecraft:melon".equals(arg3_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:pile_melon");
               }

               if ("minecraft:snow".equals(arg3_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:pile_snow");
               }
            }
         } else {
            if ("minecraft:flower".equals(local7_1_m972f8687c8e93d1d)) {
               return Optional.of("minecraft:flower_plain");
            }

            if ("minecraft:tree".equals(local7_1_m972f8687c8e93d1d)) {
               if ("minecraft:acacia_foliage_placer".equals(arg5_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:acacia");
               }

               if ("minecraft:blob_foliage_placer".equals(arg5_m972f8687c8e93d1d) && "minecraft:oak_leaves".equals(arg6_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:oak");
               }

               if ("minecraft:pine_foliage_placer".equals(arg5_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:pine");
               }

               if ("minecraft:spruce_foliage_placer".equals(arg5_m972f8687c8e93d1d)) {
                  return Optional.of("minecraft:spruce");
               }
            }
         }
      }

      return Optional.empty();
   }

   @VisibleForTesting
   protected static Dynamic<?> fixFeature(Dynamic<?> arg0_mb1dc5871ea619bfc) {
      Optional<String> local1_1_mb1dc5871ea619bfc = getReplacement(
         get(arg0_mb1dc5871ea619bfc, "type").asString(""),
         get(arg0_mb1dc5871ea619bfc, "name").asString(""),
         get(arg0_mb1dc5871ea619bfc, "config", "state_provider", "type").asString(""),
         get(arg0_mb1dc5871ea619bfc, "config", "state_provider", "state", "Name").asString(""),
         get(arg0_mb1dc5871ea619bfc, "config", "state_provider", "entries", "[0]", "data", "Name").asString(""),
         get(arg0_mb1dc5871ea619bfc, "config", "foliage_placer", "type").asString(""),
         get(arg0_mb1dc5871ea619bfc, "config", "leaves_provider", "state", "Name").asString("")
      );
      return local1_1_mb1dc5871ea619bfc.isPresent() ? arg0_mb1dc5871ea619bfc.createString(local1_1_mb1dc5871ea619bfc.get()) : arg0_mb1dc5871ea619bfc;
   }

   private static <T> Dynamic<T> updateChildren(Dynamic<T> arg0_m73c269c481caddaa) {
      return arg0_m73c269c481caddaa.asStreamOpt()
         .map(SavedDataFeaturePoolElementFix::updateChildren)
         .map(arg0_m73c269c481caddaa::createList)
         .result()
         .orElse(arg0_m73c269c481caddaa);
   }

   private static <T> Dynamic<T> fixTag(Dynamic<T> arg0_m01ca17483aca0dca) {
      return arg0_m01ca17483aca0dca.update("Children", SavedDataFeaturePoolElementFix::updateChildren);
   }
}
