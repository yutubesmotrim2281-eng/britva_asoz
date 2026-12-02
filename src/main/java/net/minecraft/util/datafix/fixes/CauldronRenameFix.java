package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

public class CauldronRenameFix extends DataFix {
   public CauldronRenameFix(Schema arg0_m45a343666488f331, boolean arg1_m45a343666488f331) {
      super(arg0_m45a343666488f331, arg1_m45a343666488f331);
   }

   private static Dynamic<?> fix(Dynamic<?> arg0_m7123255c60c98a24) {
      Optional<String> local1_1_m7123255c60c98a24 = arg0_m7123255c60c98a24.get("Name").asString().result();
      if (local1_1_m7123255c60c98a24.equals(Optional.of("minecraft:cauldron"))) {
         Dynamic<?> local2_2_m7123255c60c98a24 = arg0_m7123255c60c98a24.get("Properties").orElseEmptyMap();
         return local2_2_m7123255c60c98a24.get("level").asString("0").equals("0")
            ? arg0_m7123255c60c98a24.remove("Properties")
            : arg0_m7123255c60c98a24.set("Name", arg0_m7123255c60c98a24.createString("minecraft:water_cauldron"));
      } else {
         return arg0_m7123255c60c98a24;
      }
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "cauldron_rename_fix",
         this.getInputSchema().getType(References.BLOCK_STATE),
         arg0_mf1757cad5ce50c1e -> arg0_mf1757cad5ce50c1e.update(DSL.remainderFinder(), CauldronRenameFix::fix)
      );
   }
}
