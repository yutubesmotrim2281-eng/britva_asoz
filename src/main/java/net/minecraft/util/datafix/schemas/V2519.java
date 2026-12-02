package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2519 extends NamespacedSchema {
   public V2519(int arg0_m47ec0b382b2f3ba1, Schema arg1_m47ec0b382b2f3ba1) {
      super(arg0_m47ec0b382b2f3ba1, arg1_m47ec0b382b2f3ba1);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m6db79f2fb7981c51) {
      Map<String, Supplier<TypeTemplate>> local2_1_m6db79f2fb7981c51 = super.registerEntities(arg0_m6db79f2fb7981c51);
      arg0_m6db79f2fb7981c51.register(local2_1_m6db79f2fb7981c51, "minecraft:strider", () -> V100.equipment(arg0_m6db79f2fb7981c51));
      return local2_1_m6db79f2fb7981c51;
   }
}
