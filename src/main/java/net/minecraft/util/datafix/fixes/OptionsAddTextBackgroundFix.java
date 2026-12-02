package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;

public class OptionsAddTextBackgroundFix extends DataFix {
   public OptionsAddTextBackgroundFix(Schema arg0_m1d5ff456baea7a74, boolean arg1_m1d5ff456baea7a74) {
      super(arg0_m1d5ff456baea7a74, arg1_m1d5ff456baea7a74);
   }

   private double calculateBackground(String arg0_m8b535eba320a0ebe) {
      try {
         double local2_1_m8b535eba320a0ebe = 0.9 * Double.parseDouble(arg0_m8b535eba320a0ebe) + 0.1;
         return local2_1_m8b535eba320a0ebe / 2.0;
      } catch (NumberFormatException local2_4_m8b535eba320a0ebe) {
         return 0.5;
      }
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "OptionsAddTextBackgroundFix",
         this.getInputSchema().getType(References.OPTIONS),
         arg0_m2d4962b7004d80bb -> arg0_m2d4962b7004d80bb.update(
            DSL.remainderFinder(),
            arg0_m182655473c3e9e83 -> DataFixUtils.orElse(
               arg0_m182655473c3e9e83.get("chatOpacity")
                  .asString()
                  .map(
                     arg1_mc52aba6ac8b1857a -> arg0_m182655473c3e9e83.set(
                        "textBackgroundOpacity", arg0_m182655473c3e9e83.createDouble(this.calculateBackground(arg1_mc52aba6ac8b1857a))
                     )
                  )
                  .result(),
               arg0_m182655473c3e9e83
            )
         )
      );
   }
}
