package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;

public class ChunkLightRemoveFix extends DataFix {
   public ChunkLightRemoveFix(Schema arg0_med2026057353ffb3, boolean arg1_med2026057353ffb3) {
      super(arg0_med2026057353ffb3, arg1_med2026057353ffb3);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m542d8d834962b6b9 = this.getInputSchema().getType(References.CHUNK);
      Type<?> local2_2_m542d8d834962b6b9 = local1_1_m542d8d834962b6b9.findFieldType("Level");
      OpticFinder<?> local3_3_m542d8d834962b6b9 = DSL.fieldFinder("Level", local2_2_m542d8d834962b6b9);
      return this.fixTypeEverywhereTyped(
         "ChunkLightRemoveFix",
         local1_1_m542d8d834962b6b9,
         this.getOutputSchema().getType(References.CHUNK),
         arg1_mcc1218cd78ad6858 -> arg1_mcc1218cd78ad6858.updateTyped(
            local3_3_m542d8d834962b6b9,
            arg0_m5c4fb6ec55346b27 -> arg0_m5c4fb6ec55346b27.update(DSL.remainderFinder(), arg0_m0dfc7bdda3b0c02b -> arg0_m0dfc7bdda3b0c02b.remove("isLightOn"))
         )
      );
   }
}
