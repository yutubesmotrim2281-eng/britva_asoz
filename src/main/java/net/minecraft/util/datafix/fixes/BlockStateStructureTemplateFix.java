package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class BlockStateStructureTemplateFix extends DataFix {
   public BlockStateStructureTemplateFix(Schema arg0_m30f548862ed3db4a, boolean arg1_m30f548862ed3db4a) {
      super(arg0_m30f548862ed3db4a, arg1_m30f548862ed3db4a);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "BlockStateStructureTemplateFix",
         this.getInputSchema().getType(References.BLOCK_STATE),
         arg0_m9820a1c3361fc927 -> arg0_m9820a1c3361fc927.update(DSL.remainderFinder(), BlockStateData::upgradeBlockStateTag)
      );
   }
}
