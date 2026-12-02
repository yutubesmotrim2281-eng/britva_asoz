package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;

public class AddFlagIfNotPresentFix extends DataFix {
   private final String name;
   private final boolean flagValue;
   private final String flagKey;
   private final TypeReference typeReference;

   public AddFlagIfNotPresentFix(
      Schema arg0_m48bc728e0099bd9c, TypeReference arg1_m48bc728e0099bd9c, String arg2_m48bc728e0099bd9c, boolean arg3_m48bc728e0099bd9c
   ) {
      super(arg0_m48bc728e0099bd9c, true);
      this.flagValue = arg3_m48bc728e0099bd9c;
      this.flagKey = arg2_m48bc728e0099bd9c;
      this.name = "AddFlagIfNotPresentFix_" + this.flagKey + "=" + this.flagValue + " for " + arg0_m48bc728e0099bd9c.getVersionKey();
      this.typeReference = arg1_m48bc728e0099bd9c;
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_madbc90c87034ccf1 = this.getInputSchema().getType(this.typeReference);
      return this.fixTypeEverywhereTyped(
         this.name,
         local1_1_madbc90c87034ccf1,
         arg0_m1018541cbb3fb3c0 -> arg0_m1018541cbb3fb3c0.update(
            DSL.remainderFinder(),
            arg0_mf49be6205bc57422 -> arg0_mf49be6205bc57422.set(
               this.flagKey,
               DataFixUtils.orElseGet(arg0_mf49be6205bc57422.get(this.flagKey).result(), () -> arg0_mf49be6205bc57422.createBoolean(this.flagValue))
            )
         )
      );
   }
}
