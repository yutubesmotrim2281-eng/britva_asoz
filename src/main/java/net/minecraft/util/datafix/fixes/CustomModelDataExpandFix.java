package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import java.util.Map;
import java.util.stream.Stream;

public class CustomModelDataExpandFix extends DataFix {
   public CustomModelDataExpandFix(Schema arg0_m004499e6b64db80e) {
      super(arg0_m004499e6b64db80e, false);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m434610398e466f92 = this.getInputSchema().getType(References.DATA_COMPONENTS);
      return this.fixTypeEverywhereTyped(
         "Custom Model Data expansion",
         local1_1_m434610398e466f92,
         arg0_mcad21fcb12d0fa84 -> arg0_mcad21fcb12d0fa84.update(
            DSL.remainderFinder(),
            arg0_m99b6e7784946a34a -> arg0_m99b6e7784946a34a.update(
               "minecraft:custom_model_data",
               arg0_m26bf4f44aec12491 -> {
                  float local1_1_m26bf4f44aec12491 = arg0_m26bf4f44aec12491.asNumber(0.0F).floatValue();
                  return arg0_m26bf4f44aec12491.createMap(
                     Map.of(
                        arg0_m26bf4f44aec12491.createString("floats"),
                        arg0_m26bf4f44aec12491.createList(Stream.of(arg0_m26bf4f44aec12491.createFloat(local1_1_m26bf4f44aec12491)))
                     )
                  );
               }
            )
         )
      );
   }
}
