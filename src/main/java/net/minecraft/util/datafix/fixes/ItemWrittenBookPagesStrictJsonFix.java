package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class ItemWrittenBookPagesStrictJsonFix extends DataFix {
   public ItemWrittenBookPagesStrictJsonFix(Schema arg0_m0db7c4b00e482767, boolean arg1_m0db7c4b00e482767) {
      super(arg0_m0db7c4b00e482767, arg1_m0db7c4b00e482767);
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_m1d69099f84caa90c) {
      return arg0_m1d69099f84caa90c.update(
         "pages",
         arg1_mb867d122d6d979af -> DataFixUtils.orElse(
            arg1_mb867d122d6d979af.asStreamOpt()
               .map(arg0_m916eff99f7127739 -> arg0_m916eff99f7127739.map(ComponentDataFixUtils::rewriteFromLenient))
               .map(arg0_m1d69099f84caa90c::createList)
               .result(),
            arg0_m1d69099f84caa90c.emptyList()
         )
      );
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m17f6c7e9e3dcc561 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<?> local2_2_m17f6c7e9e3dcc561 = local1_1_m17f6c7e9e3dcc561.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemWrittenBookPagesStrictJsonFix",
         local1_1_m17f6c7e9e3dcc561,
         arg1_m35c12ae10e566e4d -> arg1_m35c12ae10e566e4d.updateTyped(
            local2_2_m17f6c7e9e3dcc561, arg0_m96d4fad35ca6aa3a -> arg0_m96d4fad35ca6aa3a.update(DSL.remainderFinder(), this::fixTag)
         )
      );
   }
}
