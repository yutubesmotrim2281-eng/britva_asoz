package net.minecraft.util.datafix.fixes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.apache.commons.lang3.math.NumberUtils;

public class LevelFlatGeneratorInfoFix extends DataFix {
   private static final String GENERATOR_OPTIONS = "generatorOptions";
   @VisibleForTesting
   static final String DEFAULT = "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
   private static final Splitter SPLITTER = Splitter.on(';').limit(5);
   private static final Splitter LAYER_SPLITTER = Splitter.on(',');
   private static final Splitter OLD_AMOUNT_SPLITTER = Splitter.on('x').limit(2);
   private static final Splitter AMOUNT_SPLITTER = Splitter.on('*').limit(2);
   private static final Splitter BLOCK_SPLITTER = Splitter.on(':').limit(3);

   private Dynamic<?> fix(Dynamic<?> arg0_m1b93805389f435f4) {
      return arg0_m1b93805389f435f4.get("generatorName").asString("").equalsIgnoreCase("flat")
         ? arg0_m1b93805389f435f4.update(
            "generatorOptions",
            arg0_m5dd0bbc2fe3f5957 -> DataFixUtils.orElse(
               arg0_m5dd0bbc2fe3f5957.asString().map(this::fixString).map(arg0_m5dd0bbc2fe3f5957::createString).result(), arg0_m5dd0bbc2fe3f5957
            )
         )
         : arg0_m1b93805389f435f4;
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "LevelFlatGeneratorInfoFix",
         this.getInputSchema().getType(References.LEVEL),
         arg0_m24bf5eded0f15db1 -> arg0_m24bf5eded0f15db1.update(DSL.remainderFinder(), this::fix)
      );
   }

   public LevelFlatGeneratorInfoFix(Schema arg0_m44607e7f28be78f5, boolean arg1_m44607e7f28be78f5) {
      super(arg0_m44607e7f28be78f5, arg1_m44607e7f28be78f5);
   }

   @VisibleForTesting
   String fixString(String arg0_mab5c49a9b0ba8fe5) {
      if (arg0_mab5c49a9b0ba8fe5.isEmpty()) {
         return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
      }

      Iterator<String> local2_2_mab5c49a9b0ba8fe5 = SPLITTER.split(arg0_mab5c49a9b0ba8fe5).iterator();
      String local3_3_mab5c49a9b0ba8fe5 = local2_2_mab5c49a9b0ba8fe5.next();
      int local4_4_mab5c49a9b0ba8fe5;
      String local5_5_mab5c49a9b0ba8fe5;
      if (local2_2_mab5c49a9b0ba8fe5.hasNext()) {
         local4_4_mab5c49a9b0ba8fe5 = NumberUtils.toInt(local3_3_mab5c49a9b0ba8fe5, 0);
         local5_5_mab5c49a9b0ba8fe5 = local2_2_mab5c49a9b0ba8fe5.next();
      } else {
         local4_4_mab5c49a9b0ba8fe5 = 0;
         local5_5_mab5c49a9b0ba8fe5 = local3_3_mab5c49a9b0ba8fe5;
      }

      if (local4_4_mab5c49a9b0ba8fe5 >= 0 && local4_4_mab5c49a9b0ba8fe5 <= 3) {
         StringBuilder local6_9_mab5c49a9b0ba8fe5 = new StringBuilder();
         Splitter local7_12_mab5c49a9b0ba8fe5 = local4_4_mab5c49a9b0ba8fe5 < 3 ? OLD_AMOUNT_SPLITTER : AMOUNT_SPLITTER;
         local6_9_mab5c49a9b0ba8fe5.append(
            StreamSupport.stream(LAYER_SPLITTER.split(local5_5_mab5c49a9b0ba8fe5).spliterator(), false)
               .map(
                  arg2_m2c3dc7e0ec8ea457 -> {
                     List<String> local3_1_m2c3dc7e0ec8ea457 = local7_12_mab5c49a9b0ba8fe5.splitToList(arg2_m2c3dc7e0ec8ea457);
                     int local4_2_m2c3dc7e0ec8ea457;
                     String local5_3_m2c3dc7e0ec8ea457;
                     if (local3_1_m2c3dc7e0ec8ea457.size() == 2) {
                        local4_2_m2c3dc7e0ec8ea457 = NumberUtils.toInt(local3_1_m2c3dc7e0ec8ea457.get(0));
                        local5_3_m2c3dc7e0ec8ea457 = local3_1_m2c3dc7e0ec8ea457.get(1);
                     } else {
                        local4_2_m2c3dc7e0ec8ea457 = 1;
                        local5_3_m2c3dc7e0ec8ea457 = local3_1_m2c3dc7e0ec8ea457.get(0);
                     }

                     List<String> local6_7_m2c3dc7e0ec8ea457 = BLOCK_SPLITTER.splitToList(local5_3_m2c3dc7e0ec8ea457);
                     int local7_10_m2c3dc7e0ec8ea457 = local6_7_m2c3dc7e0ec8ea457.get(0).equals("minecraft") ? 1 : 0;
                     String local8_11_m2c3dc7e0ec8ea457 = local6_7_m2c3dc7e0ec8ea457.get(local7_10_m2c3dc7e0ec8ea457);
                     int local9_14_m2c3dc7e0ec8ea457 = local4_4_mab5c49a9b0ba8fe5 == 3
                        ? EntityBlockStateFix.getBlockId("minecraft:" + local8_11_m2c3dc7e0ec8ea457)
                        : NumberUtils.toInt(local8_11_m2c3dc7e0ec8ea457, 0);
                     int local10_15_m2c3dc7e0ec8ea457 = local7_10_m2c3dc7e0ec8ea457 + 1;
                     int local11_18_m2c3dc7e0ec8ea457 = local6_7_m2c3dc7e0ec8ea457.size() > local10_15_m2c3dc7e0ec8ea457
                        ? NumberUtils.toInt(local6_7_m2c3dc7e0ec8ea457.get(local10_15_m2c3dc7e0ec8ea457), 0)
                        : 0;
                     return (local4_2_m2c3dc7e0ec8ea457 == 1 ? "" : local4_2_m2c3dc7e0ec8ea457 + "*")
                        + BlockStateData.getTag(local9_14_m2c3dc7e0ec8ea457 << 4 | local11_18_m2c3dc7e0ec8ea457).get("Name").asString("");
                  }
               )
               .collect(Collectors.joining(","))
         );

         while (local2_2_mab5c49a9b0ba8fe5.hasNext()) {
            local6_9_mab5c49a9b0ba8fe5.append(';').append(local2_2_mab5c49a9b0ba8fe5.next());
         }

         return local6_9_mab5c49a9b0ba8fe5.toString();
      } else {
         return "minecraft:bedrock,2*minecraft:dirt,minecraft:grass_block;1;village";
      }
   }
}
