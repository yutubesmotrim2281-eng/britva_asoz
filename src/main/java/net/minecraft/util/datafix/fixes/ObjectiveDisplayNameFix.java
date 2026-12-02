package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class ObjectiveDisplayNameFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m8346e5a9a63a9472 = this.getInputSchema().getType(References.OBJECTIVE);
      return this.fixTypeEverywhereTyped(
         "ObjectiveDisplayNameFix",
         local1_1_m8346e5a9a63a9472,
         arg0_m5c4650b36b4b1a6d -> arg0_m5c4650b36b4b1a6d.update(
            DSL.remainderFinder(), arg0_m6b53ca4755e7bd2e -> arg0_m6b53ca4755e7bd2e.update("DisplayName", ComponentDataFixUtils::wrapLiteralStringAsComponent)
         )
      );
   }

   public ObjectiveDisplayNameFix(Schema arg0_m2be1405d53e0a164, boolean arg1_m2be1405d53e0a164) {
      super(arg0_m2be1405d53e0a164, arg1_m2be1405d53e0a164);
   }
}
