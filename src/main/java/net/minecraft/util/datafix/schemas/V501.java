package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V501 extends Schema {
   public V501(int arg0_m252dc824029a6175, Schema arg1_m252dc824029a6175) {
      super(arg0_m252dc824029a6175, arg1_m252dc824029a6175);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m997774d357821662) {
      Map<String, Supplier<TypeTemplate>> local2_1_m997774d357821662 = super.registerEntities(arg0_m997774d357821662);
      arg0_m997774d357821662.register(local2_1_m997774d357821662, "PolarBear", () -> V100.equipment(arg0_m997774d357821662));
      return local2_1_m997774d357821662;
   }
}
