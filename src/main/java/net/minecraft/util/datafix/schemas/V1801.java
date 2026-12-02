package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1801 extends NamespacedSchema {
   public V1801(int arg0_m043167c8c61b3f5d, Schema arg1_m043167c8c61b3f5d) {
      super(arg0_m043167c8c61b3f5d, arg1_m043167c8c61b3f5d);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m0b5b1ce7f51bda30) {
      Map<String, Supplier<TypeTemplate>> local2_1_m0b5b1ce7f51bda30 = super.registerEntities(arg0_m0b5b1ce7f51bda30);
      arg0_m0b5b1ce7f51bda30.register(local2_1_m0b5b1ce7f51bda30, "minecraft:illager_beast", () -> V100.equipment(arg0_m0b5b1ce7f51bda30));
      return local2_1_m0b5b1ce7f51bda30;
   }
}
