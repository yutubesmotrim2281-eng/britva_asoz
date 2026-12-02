package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Map.Entry;

public class EntityFieldsRenameFix extends NamedEntityFix {
   private final Map<String, String> renames;

   public Dynamic<?> fixTag(Dynamic<?> var1) {
      for (java.util.Map.Entry<java.lang.String,java.lang.String> var3 : this.renames.entrySet()) {
         var1 = var1.renameField((String)var3.getKey(), (String)var3.getValue());
      }

      return var1;
   }

   public EntityFieldsRenameFix(Schema var1, String var2, String var3, Map<String, String> var4) {
      super(var1, false, var2, References.ENTITY, var3);
      this.renames = var4;
   }

   @Override
   protected Typed<?> fix(Typed<?> var1) {
      return var1.update(DSL.remainderFinder(), this::fixTag);
   }
}
