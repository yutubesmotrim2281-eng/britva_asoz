package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class TeamDisplayNameFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<Pair<String, Dynamic<?>>> local1_1_mb2898fd72c6c3b2b = DSL.named(References.TEAM.typeName(), DSL.remainderType());
      if (!Objects.equals(local1_1_mb2898fd72c6c3b2b, this.getInputSchema().getType(References.TEAM))) {
         throw new IllegalStateException("Team type is not what was expected.");
      } else {
         return this.fixTypeEverywhere(
            "TeamDisplayNameFix",
            local1_1_mb2898fd72c6c3b2b,
            arg0_mf55fc2ba022053b2 -> arg0_m3c406530195e9a58 -> arg0_m3c406530195e9a58.mapSecond(
               arg0_mea756daad2ab77ee -> arg0_mea756daad2ab77ee.update("DisplayName", ComponentDataFixUtils::wrapLiteralStringAsComponent)
            )
         );
      }
   }

   public TeamDisplayNameFix(Schema arg0_mea7b741d6640b1d2, boolean arg1_mea7b741d6640b1d2) {
      super(arg0_mea7b741d6640b1d2, arg1_mea7b741d6640b1d2);
   }
}
