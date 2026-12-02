package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

public class StructureReferenceCountFix extends DataFix {
   private static <T> Dynamic<T> setCountToAtLeastOne(Dynamic<T> arg0_mf55398a52f759a42) {
      return arg0_mf55398a52f759a42.update(
         "references",
         arg0_m14b4b3104dfc7dc2 -> arg0_m14b4b3104dfc7dc2.createInt(
            arg0_m14b4b3104dfc7dc2.asNumber().map(Number::intValue).result().filter(arg0_m35578288b7789337 -> arg0_m35578288b7789337 > 0).orElse(1)
         )
      );
   }

   public StructureReferenceCountFix(Schema arg0_m32116996b7860305, boolean arg1_m32116996b7860305) {
      super(arg0_m32116996b7860305, arg1_m32116996b7860305);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m82695a6934b338ad = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
      return this.fixTypeEverywhereTyped(
         "Structure Reference Fix",
         local1_1_m82695a6934b338ad,
         arg0_mb145f6c37088393e -> arg0_mb145f6c37088393e.update(DSL.remainderFinder(), StructureReferenceCountFix::setCountToAtLeastOne)
      );
   }
}
