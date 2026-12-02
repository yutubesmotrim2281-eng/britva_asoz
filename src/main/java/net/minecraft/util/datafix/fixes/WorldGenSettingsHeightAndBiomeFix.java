package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.stream.Stream;
import net.minecraft.Util;
import org.apache.commons.lang3.mutable.MutableBoolean;

public class WorldGenSettingsHeightAndBiomeFix extends DataFix {
   private static final String NAME = "WorldGenSettingsHeightAndBiomeFix";
   public static final String WAS_PREVIOUSLY_INCREASED_KEY = "has_increased_height_already";

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_mc841fa7c65815c32 = this.getInputSchema().getType(References.WORLD_GEN_SETTINGS);
      OpticFinder<?> local2_2_mc841fa7c65815c32 = local1_1_mc841fa7c65815c32.findField("dimensions");
      Type<?> local3_3_mc841fa7c65815c32 = this.getOutputSchema().getType(References.WORLD_GEN_SETTINGS);
      Type<?> local4_4_mc841fa7c65815c32 = local3_3_mc841fa7c65815c32.findFieldType("dimensions");
      return this.fixTypeEverywhereTyped(
         "WorldGenSettingsHeightAndBiomeFix",
         local1_1_mc841fa7c65815c32,
         local3_3_mc841fa7c65815c32,
         arg2_mcb57e576e89a0ce7 -> {
            OptionalDynamic<?> local3_1_mcb57e576e89a0ce7 = arg2_mcb57e576e89a0ce7.get(DSL.remainderFinder()).get("has_increased_height_already");
            boolean local4_2_mcb57e576e89a0ce7 = local3_1_mcb57e576e89a0ce7.result().isEmpty();
            boolean local5_3_mcb57e576e89a0ce7 = local3_1_mcb57e576e89a0ce7.asBoolean(true);
            return arg2_mcb57e576e89a0ce7.update(DSL.remainderFinder(), arg0_m99d034c08cf40787 -> arg0_m99d034c08cf40787.remove("has_increased_height_already"))
               .updateTyped(
                  local2_2_mc841fa7c65815c32,
                  local4_4_mc841fa7c65815c32,
                  arg3_mf622b394a62ebd78 -> Util.writeAndReadTypedOrThrow(
                     arg3_mf622b394a62ebd78,
                     local4_4_mc841fa7c65815c32,
                     arg2_mef76240b28c5241a -> arg2_mef76240b28c5241a.update(
                        "minecraft:overworld",
                        arg2_m16bf66a9bc6f2ce0 -> arg2_m16bf66a9bc6f2ce0.update(
                           "generator",
                           arg2_mbe113ab6d8cdbd7d -> {
                              String local3_1_mbe113ab6d8cdbd7d = arg2_mbe113ab6d8cdbd7d.get("type").asString("");
                              if ("minecraft:noise".equals(local3_1_mbe113ab6d8cdbd7d)) {
                                 MutableBoolean local4_2_mbe113ab6d8cdbd7d = new MutableBoolean();
                                 arg2_mbe113ab6d8cdbd7d = arg2_mbe113ab6d8cdbd7d.update(
                                    "biome_source",
                                    arg2_m2b806ecba668f8cd -> {
                                       String local3_1_m2b806ecba668f8cd = arg2_m2b806ecba668f8cd.get("type").asString("");
                                       if ("minecraft:vanilla_layered".equals(local3_1_m2b806ecba668f8cd)
                                          || local4_2_mcb57e576e89a0ce7 && "minecraft:multi_noise".equals(local3_1_m2b806ecba668f8cd)) {
                                          if (arg2_m2b806ecba668f8cd.get("large_biomes").asBoolean(false)) {
                                             local4_2_mbe113ab6d8cdbd7d.setTrue();
                                          }

                                          return arg2_m2b806ecba668f8cd.createMap(
                                             ImmutableMap.of(
                                                arg2_m2b806ecba668f8cd.createString("preset"),
                                                arg2_m2b806ecba668f8cd.createString("minecraft:overworld"),
                                                arg2_m2b806ecba668f8cd.createString("type"),
                                                arg2_m2b806ecba668f8cd.createString("minecraft:multi_noise")
                                             )
                                          );
                                       } else {
                                          return arg2_m2b806ecba668f8cd;
                                       }
                                    }
                                 );
                                 return local4_2_mbe113ab6d8cdbd7d.booleanValue()
                                    ? arg2_mbe113ab6d8cdbd7d.update(
                                       "settings",
                                       arg0_ma9f4d94330f6dc22 -> "minecraft:overworld".equals(arg0_ma9f4d94330f6dc22.asString(""))
                                          ? arg0_ma9f4d94330f6dc22.createString("minecraft:large_biomes")
                                          : arg0_ma9f4d94330f6dc22
                                    )
                                    : arg2_mbe113ab6d8cdbd7d;
                              } else if ("minecraft:flat".equals(local3_1_mbe113ab6d8cdbd7d)) {
                                 return local5_3_mcb57e576e89a0ce7
                                    ? arg2_mbe113ab6d8cdbd7d
                                    : arg2_mbe113ab6d8cdbd7d.update(
                                       "settings",
                                       arg0_me5b2eb7e1e78271f -> arg0_me5b2eb7e1e78271f.update("layers", WorldGenSettingsHeightAndBiomeFix::updateLayers)
                                    );
                              } else {
                                 return arg2_mbe113ab6d8cdbd7d;
                              }
                           }
                        )
                     )
                  )
               );
         }
      );
   }

   public WorldGenSettingsHeightAndBiomeFix(Schema arg0_m0b642c22e7496b66) {
      super(arg0_m0b642c22e7496b66, true);
   }

   private static Dynamic<?> updateLayers(Dynamic<?> arg0_ma9061d06fa47e0ab) {
      Dynamic<?> local1_1_ma9061d06fa47e0ab = arg0_ma9061d06fa47e0ab.createMap(
         ImmutableMap.of(
            arg0_ma9061d06fa47e0ab.createString("height"),
            arg0_ma9061d06fa47e0ab.createInt(64),
            arg0_ma9061d06fa47e0ab.createString("block"),
            arg0_ma9061d06fa47e0ab.createString("minecraft:air")
         )
      );
      return arg0_ma9061d06fa47e0ab.createList(Stream.concat(Stream.of(local1_1_ma9061d06fa47e0ab), arg0_ma9061d06fa47e0ab.asStream()));
   }
}
