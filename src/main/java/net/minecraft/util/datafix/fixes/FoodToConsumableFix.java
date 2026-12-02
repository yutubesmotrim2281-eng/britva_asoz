package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;

public class FoodToConsumableFix extends DataFix {
   public FoodToConsumableFix(Schema arg0_mf8d791187ce0ab31) {
      super(arg0_mf8d791187ce0ab31, true);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.writeFixAndRead(
         "Food to consumable fix",
         this.getInputSchema().getType(References.DATA_COMPONENTS),
         this.getOutputSchema().getType(References.DATA_COMPONENTS),
         arg0_mef99e7c25f2d6349 -> {
            Optional<? extends Dynamic<?>> local1_1_mef99e7c25f2d6349 = arg0_mef99e7c25f2d6349.get("minecraft:food").result();
            if (local1_1_mef99e7c25f2d6349.isPresent()) {
               float local2_2_mef99e7c25f2d6349 = local1_1_mef99e7c25f2d6349.get().get("eat_seconds").asFloat(1.6F);
               Stream<? extends Dynamic<?>> local3_3_mef99e7c25f2d6349 = local1_1_mef99e7c25f2d6349.get().get("effects").asStream();
               Stream<? extends Dynamic<?>> local4_4_mef99e7c25f2d6349 = local3_3_mef99e7c25f2d6349.map(
                  arg0_mffdb1b5d478567af -> arg0_mffdb1b5d478567af.emptyMap()
                     .set("type", arg0_mffdb1b5d478567af.createString("minecraft:apply_effects"))
                     .set("effects", arg0_mffdb1b5d478567af.createList(arg0_mffdb1b5d478567af.get("effect").result().stream()))
                     .set("probability", arg0_mffdb1b5d478567af.createFloat(arg0_mffdb1b5d478567af.get("probability").asFloat(1.0F)))
               );
               arg0_mef99e7c25f2d6349 = Dynamic.copyField(
                  (Dynamic<?>)local1_1_mef99e7c25f2d6349.get(), "using_converts_to", arg0_mef99e7c25f2d6349, "minecraft:use_remainder"
               );
               arg0_mef99e7c25f2d6349 = arg0_mef99e7c25f2d6349.set(
                  "minecraft:food", local1_1_mef99e7c25f2d6349.get().remove("eat_seconds").remove("effects").remove("using_converts_to")
               );
               return arg0_mef99e7c25f2d6349.set(
                  "minecraft:consumable",
                  arg0_mef99e7c25f2d6349.emptyMap()
                     .set("consume_seconds", arg0_mef99e7c25f2d6349.createFloat(local2_2_mef99e7c25f2d6349))
                     .set("on_consume_effects", arg0_mef99e7c25f2d6349.createList(local4_4_mef99e7c25f2d6349))
               );
            } else {
               return arg0_mef99e7c25f2d6349;
            }
         }
      );
   }
}
