package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;

public class ChunkDeleteIgnoredLightDataFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_mc40c1af55b005489 = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_mc40c1af55b005489 = local1_1_mc40c1af55b005489.findField("sections");
      return this.fixTypeEverywhereTyped(
         "ChunkDeleteIgnoredLightDataFix",
         local1_1_mc40c1af55b005489,
         arg1_m78c822ac244e1e89 -> {
            boolean local2_1_m78c822ac244e1e89 = arg1_m78c822ac244e1e89.get(DSL.remainderFinder()).get("isLightOn").asBoolean(false);
            return !local2_1_m78c822ac244e1e89
               ? arg1_m78c822ac244e1e89.updateTyped(
                  local2_2_mc40c1af55b005489,
                  arg0_m73f222cc1b39765b -> arg0_m73f222cc1b39765b.update(
                     DSL.remainderFinder(), arg0_md2cc49a9a6c740d4 -> arg0_md2cc49a9a6c740d4.remove("BlockLight").remove("SkyLight")
                  )
               )
               : arg1_m78c822ac244e1e89;
         }
      );
   }

   public ChunkDeleteIgnoredLightDataFix(Schema arg0_m46ac9b40a00cde1c) {
      super(arg0_m46ac9b40a00cde1c, true);
   }
}
