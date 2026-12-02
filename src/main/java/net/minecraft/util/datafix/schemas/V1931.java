package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1931 extends NamespacedSchema {
   public V1931(int arg0_me79a596084f68d6d, Schema arg1_me79a596084f68d6d) {
      super(arg0_me79a596084f68d6d, arg1_me79a596084f68d6d);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_md2b69692e47a03e8) {
      Map<String, Supplier<TypeTemplate>> local2_1_md2b69692e47a03e8 = super.registerEntities(arg0_md2b69692e47a03e8);
      arg0_md2b69692e47a03e8.register(local2_1_md2b69692e47a03e8, "minecraft:fox", () -> V100.equipment(arg0_md2b69692e47a03e8));
      return local2_1_md2b69692e47a03e8;
   }
}
