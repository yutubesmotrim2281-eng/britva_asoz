package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2505 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mf0a8ff3876db719a) {
      Map<String, Supplier<TypeTemplate>> local2_1_mf0a8ff3876db719a = super.registerEntities(arg0_mf0a8ff3876db719a);
      arg0_mf0a8ff3876db719a.register(local2_1_mf0a8ff3876db719a, "minecraft:piglin", () -> V100.equipment(arg0_mf0a8ff3876db719a));
      return local2_1_mf0a8ff3876db719a;
   }

   public V2505(int arg0_m4308bcd5fc829599, Schema arg1_m4308bcd5fc829599) {
      super(arg0_m4308bcd5fc829599, arg1_m4308bcd5fc829599);
   }
}
