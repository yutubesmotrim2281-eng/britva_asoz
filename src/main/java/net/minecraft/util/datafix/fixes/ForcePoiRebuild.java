package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;

public class ForcePoiRebuild extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<Pair<String, Dynamic<?>>> local1_1_m5197be3b67073735 = DSL.named(References.POI_CHUNK.typeName(), DSL.remainderType());
      if (!Objects.equals(local1_1_m5197be3b67073735, this.getInputSchema().getType(References.POI_CHUNK))) {
         throw new IllegalStateException("Poi type is not what was expected.");
      } else {
         return this.fixTypeEverywhere(
            "POI rebuild",
            local1_1_m5197be3b67073735,
            arg0_m253035d8b6c030a6 -> arg0_m7853cd394078a1b9 -> arg0_m7853cd394078a1b9.mapSecond(ForcePoiRebuild::cap)
         );
      }
   }

   public ForcePoiRebuild(Schema arg0_m47481c1ee753a797, boolean arg1_m47481c1ee753a797) {
      super(arg0_m47481c1ee753a797, arg1_m47481c1ee753a797);
   }

   private static <T> Dynamic<T> cap(Dynamic<T> arg0_me341cce90cfb74cc) {
      return arg0_me341cce90cfb74cc.update(
         "Sections",
         arg0_m63ac9416bf7dfdea -> arg0_m63ac9416bf7dfdea.updateMapValues(
            arg0_m0f8bb15a3f067b49 -> arg0_m0f8bb15a3f067b49.mapSecond(arg0_mf1cfc11a3d41d94b -> arg0_mf1cfc11a3d41d94b.remove("Valid"))
         )
      );
   }
}
