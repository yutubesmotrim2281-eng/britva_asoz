package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1483 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m6cb804453d876ae3) {
      Map<String, Supplier<TypeTemplate>> local2_1_m6cb804453d876ae3 = super.registerEntities(arg0_m6cb804453d876ae3);
      local2_1_m6cb804453d876ae3.put("minecraft:pufferfish", local2_1_m6cb804453d876ae3.remove("minecraft:puffer_fish"));
      return local2_1_m6cb804453d876ae3;
   }

   public V1483(int arg0_mc1fc78529aca711c, Schema arg1_mc1fc78529aca711c) {
      super(arg0_mc1fc78529aca711c, arg1_mc1fc78529aca711c);
   }
}
