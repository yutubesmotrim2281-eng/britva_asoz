package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1486 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m8af7397214b354f0) {
      Map<String, Supplier<TypeTemplate>> local2_1_m8af7397214b354f0 = super.registerEntities(arg0_m8af7397214b354f0);
      local2_1_m8af7397214b354f0.put("minecraft:cod", local2_1_m8af7397214b354f0.remove("minecraft:cod_mob"));
      local2_1_m8af7397214b354f0.put("minecraft:salmon", local2_1_m8af7397214b354f0.remove("minecraft:salmon_mob"));
      return local2_1_m8af7397214b354f0;
   }

   public V1486(int arg0_m5ce8baa02b6b2417, Schema arg1_m5ce8baa02b6b2417) {
      super(arg0_m5ce8baa02b6b2417, arg1_m5ce8baa02b6b2417);
   }
}
