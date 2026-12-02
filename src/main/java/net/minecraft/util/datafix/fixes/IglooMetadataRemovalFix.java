package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;

public class IglooMetadataRemovalFix extends DataFix {
   public IglooMetadataRemovalFix(Schema arg0_mbb64598361f2bf0a, boolean arg1_mbb64598361f2bf0a) {
      super(arg0_mbb64598361f2bf0a, arg1_mbb64598361f2bf0a);
   }

   private static <T> Dynamic<T> removeIglooPieces(Dynamic<T> arg0_m4bdb0e37ca51b70c) {
      return arg0_m4bdb0e37ca51b70c.asStreamOpt()
         .map(arg0_m08600d46ff895a12 -> arg0_m08600d46ff895a12.filter(arg0_m122d43b4d66c8365 -> !isIglooPiece((Dynamic<?>)arg0_m122d43b4d66c8365)))
         .map(arg0_m4bdb0e37ca51b70c::createList)
         .result()
         .orElse(arg0_m4bdb0e37ca51b70c);
   }

   private static <T> Dynamic<T> fixTag(Dynamic<T> arg0_md9fddcbc8efa9f25) {
      boolean local1_1_md9fddcbc8efa9f25 = arg0_md9fddcbc8efa9f25.get("Children")
         .asStreamOpt()
         .map(arg0_md17b5dec43f35bc7 -> arg0_md17b5dec43f35bc7.allMatch(IglooMetadataRemovalFix::isIglooPiece))
         .result()
         .orElse(false);
      return local1_1_md9fddcbc8efa9f25
         ? arg0_md9fddcbc8efa9f25.set("id", arg0_md9fddcbc8efa9f25.createString("Igloo")).remove("Children")
         : arg0_md9fddcbc8efa9f25.update("Children", IglooMetadataRemovalFix::removeIglooPieces);
   }

   private static boolean isIglooPiece(Dynamic<?> arg0_m39f88c166f4d961e) {
      return arg0_m39f88c166f4d961e.get("id").asString("").equals("Iglu");
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m295e3e7fdc8a0f42 = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
      return this.fixTypeEverywhereTyped(
         "IglooMetadataRemovalFix",
         local1_1_m295e3e7fdc8a0f42,
         arg0_mdd5abe60ff91b8b8 -> arg0_mdd5abe60ff91b8b8.update(DSL.remainderFinder(), IglooMetadataRemovalFix::fixTag)
      );
   }
}
