package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.schemas.Schema;

public abstract class NamedEntityFix extends DataFix {
   private final String name;
   private final String entityName;
   private final TypeReference type;

   @Override
   public TypeRewriteRule makeRule() {
      OpticFinder<?> local1_1_m7ae7ad8dba79a7f2 = DSL.namedChoice(this.entityName, this.getInputSchema().getChoiceType(this.type, this.entityName));
      return this.fixTypeEverywhereTyped(
         this.name,
         this.getInputSchema().getType(this.type),
         this.getOutputSchema().getType(this.type),
         arg1_m69ba07ae5356505c -> arg1_m69ba07ae5356505c.updateTyped(
            local1_1_m7ae7ad8dba79a7f2, this.getOutputSchema().getChoiceType(this.type, this.entityName), this::fix
         )
      );
   }

   protected abstract Typed<?> fix(Typed<?> var1);

   public NamedEntityFix(
      Schema arg0_m8ba6822675932db0,
      boolean arg1_m8ba6822675932db0,
      String arg2_m8ba6822675932db0,
      TypeReference arg3_m8ba6822675932db0,
      String arg4_m8ba6822675932db0
   ) {
      super(arg0_m8ba6822675932db0, arg1_m8ba6822675932db0);
      this.name = arg2_m8ba6822675932db0;
      this.type = arg3_m8ba6822675932db0;
      this.entityName = arg4_m8ba6822675932db0;
   }
}
