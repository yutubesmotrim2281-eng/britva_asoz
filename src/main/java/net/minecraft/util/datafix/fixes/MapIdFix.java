package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class MapIdFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "Map id fix",
         this.getInputSchema().getType(References.SAVED_DATA_MAP_DATA),
         arg0_mc7f4a3daa909168c -> arg0_mc7f4a3daa909168c.update(
            DSL.remainderFinder(),
            arg0_ma8cba5391544dc5b -> arg0_ma8cba5391544dc5b.createMap(ImmutableMap.of(arg0_ma8cba5391544dc5b.createString("data"), arg0_ma8cba5391544dc5b))
         )
      );
   }

   public MapIdFix(Schema arg0_m07d153b54e981db2, boolean arg1_m07d153b54e981db2) {
      super(arg0_m07d153b54e981db2, arg1_m07d153b54e981db2);
   }
}
