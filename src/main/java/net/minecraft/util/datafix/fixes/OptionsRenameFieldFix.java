package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class OptionsRenameFieldFix extends DataFix {
   private final String fixName;
   private final String fieldFrom;
   private final String fieldTo;

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         this.fixName,
         this.getInputSchema().getType(References.OPTIONS),
         arg0_maffa298517435767 -> arg0_maffa298517435767.update(
            DSL.remainderFinder(),
            arg0_m085a5120b740f72f -> DataFixUtils.orElse(
               arg0_m085a5120b740f72f.get(this.fieldFrom)
                  .result()
                  .map(arg1_ma38518c05eb3051c -> arg0_m085a5120b740f72f.set(this.fieldTo, (Dynamic<?>)arg1_ma38518c05eb3051c).remove(this.fieldFrom)),
               arg0_m085a5120b740f72f
            )
         )
      );
   }

   public OptionsRenameFieldFix(
      Schema arg0_m2e72d277c477e864,
      boolean arg1_m2e72d277c477e864,
      String arg2_m2e72d277c477e864,
      String arg3_m2e72d277c477e864,
      String arg4_m2e72d277c477e864
   ) {
      super(arg0_m2e72d277c477e864, arg1_m2e72d277c477e864);
      this.fixName = arg2_m2e72d277c477e864;
      this.fieldFrom = arg3_m2e72d277c477e864;
      this.fieldTo = arg4_m2e72d277c477e864;
   }
}
