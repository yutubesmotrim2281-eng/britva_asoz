package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.function.Function;

public class AdvancementsRenameFix extends DataFix {
   private final String name;
   private final Function<String, String> renamer;

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         this.name,
         this.getInputSchema().getType(References.ADVANCEMENTS),
         arg0_m209e400a6ebaf4e4 -> arg0_m209e400a6ebaf4e4.update(
            DSL.remainderFinder(),
            arg0_m56c24b04af9d0e6d -> arg0_m56c24b04af9d0e6d.updateMapValues(
               arg1_mf6e4b28c62ece778 -> {
                  String local3_1_mf6e4b28c62ece778 = arg1_mf6e4b28c62ece778.getFirst().asString("");
                  return arg1_mf6e4b28c62ece778.mapFirst(
                     arg2_m12e08a685fa88009 -> arg0_m56c24b04af9d0e6d.createString(this.renamer.apply(local3_1_mf6e4b28c62ece778))
                  );
               }
            )
         )
      );
   }

   public AdvancementsRenameFix(
      Schema arg0_m0ed99deaa39cce93, boolean arg1_m0ed99deaa39cce93, String arg2_m0ed99deaa39cce93, Function<String, String> arg3_m0ed99deaa39cce93
   ) {
      super(arg0_m0ed99deaa39cce93, arg1_m0ed99deaa39cce93);
      this.name = arg2_m0ed99deaa39cce93;
      this.renamer = arg3_m0ed99deaa39cce93;
   }
}
