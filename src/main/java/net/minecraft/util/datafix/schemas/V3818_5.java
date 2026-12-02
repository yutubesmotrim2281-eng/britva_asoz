package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3818_5 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_m3f4101213c174325, Map<String, Supplier<TypeTemplate>> arg1_m3f4101213c174325, Map<String, Supplier<TypeTemplate>> arg2_m3f4101213c174325
   ) {
      super.registerTypes(arg0_m3f4101213c174325, arg1_m3f4101213c174325, arg2_m3f4101213c174325);
      arg0_m3f4101213c174325.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.optionalFields("id", References.ITEM_NAME.in(arg0_m3f4101213c174325), "components", References.DATA_COMPONENTS.in(arg0_m3f4101213c174325))
      );
   }

   public V3818_5(int arg0_m6fd3cfe9db0a8fd2, Schema arg1_m6fd3cfe9db0a8fd2) {
      super(arg0_m6fd3cfe9db0a8fd2, arg1_m6fd3cfe9db0a8fd2);
   }
}
