package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1904 extends NamespacedSchema {
   public V1904(int arg0_m9c10fce6234a8f57, Schema arg1_m9c10fce6234a8f57) {
      super(arg0_m9c10fce6234a8f57, arg1_m9c10fce6234a8f57);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m5fc88a6323111f9a) {
      Map<String, Supplier<TypeTemplate>> local2_1_m5fc88a6323111f9a = super.registerEntities(arg0_m5fc88a6323111f9a);
      arg0_m5fc88a6323111f9a.register(local2_1_m5fc88a6323111f9a, "minecraft:cat", () -> V100.equipment(arg0_m5fc88a6323111f9a));
      return local2_1_m5fc88a6323111f9a;
   }
}
