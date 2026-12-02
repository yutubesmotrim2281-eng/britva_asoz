package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class ChunkStatusFix extends DataFix {
   public ChunkStatusFix(Schema arg0_m7ecce817c769f282, boolean arg1_m7ecce817c769f282) {
      super(arg0_m7ecce817c769f282, arg1_m7ecce817c769f282);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m1fc48eb2c552b37d = this.getInputSchema().getType(References.CHUNK);
      Type<?> local2_2_m1fc48eb2c552b37d = local1_1_m1fc48eb2c552b37d.findFieldType("Level");
      OpticFinder<?> local3_3_m1fc48eb2c552b37d = DSL.fieldFinder("Level", local2_2_m1fc48eb2c552b37d);
      return this.fixTypeEverywhereTyped(
         "ChunkStatusFix",
         local1_1_m1fc48eb2c552b37d,
         this.getOutputSchema().getType(References.CHUNK),
         arg1_m15631f611b028c51 -> arg1_m15631f611b028c51.updateTyped(local3_3_m1fc48eb2c552b37d, arg0_mb65d45e032749cc4 -> {
            Dynamic<?> local1_1_mb65d45e032749cc4 = arg0_mb65d45e032749cc4.get(DSL.remainderFinder());
            String local2_2_mb65d45e032749cc4 = local1_1_mb65d45e032749cc4.get("Status").asString("empty");
            if (Objects.equals(local2_2_mb65d45e032749cc4, "postprocessed")) {
               local1_1_mb65d45e032749cc4 = local1_1_mb65d45e032749cc4.set("Status", local1_1_mb65d45e032749cc4.createString("fullchunk"));
            }

            return arg0_mb65d45e032749cc4.set(DSL.remainderFinder(), local1_1_mb65d45e032749cc4);
         })
      );
   }
}
