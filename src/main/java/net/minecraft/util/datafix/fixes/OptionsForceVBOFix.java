package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class OptionsForceVBOFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "OptionsForceVBOFix",
         this.getInputSchema().getType(References.OPTIONS),
         arg0_m7f7d228ed919a1e3 -> arg0_m7f7d228ed919a1e3.update(
            DSL.remainderFinder(), arg0_m2fc0c983e905c592 -> arg0_m2fc0c983e905c592.set("useVbo", arg0_m2fc0c983e905c592.createString("true"))
         )
      );
   }

   public OptionsForceVBOFix(Schema arg0_m92f7029ecf585b8f, boolean arg1_m92f7029ecf585b8f) {
      super(arg0_m92f7029ecf585b8f, arg1_m92f7029ecf585b8f);
   }
}
