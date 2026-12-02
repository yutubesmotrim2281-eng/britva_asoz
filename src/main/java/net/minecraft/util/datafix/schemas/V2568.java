package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2568 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_me2df4a34bf1bf65b) {
      Map<String, Supplier<TypeTemplate>> local2_1_me2df4a34bf1bf65b = super.registerEntities(arg0_me2df4a34bf1bf65b);
      arg0_me2df4a34bf1bf65b.register(local2_1_me2df4a34bf1bf65b, "minecraft:piglin_brute", () -> V100.equipment(arg0_me2df4a34bf1bf65b));
      return local2_1_me2df4a34bf1bf65b;
   }

   public V2568(int arg0_m662103c8fe93ae79, Schema arg1_m662103c8fe93ae79) {
      super(arg0_m662103c8fe93ae79, arg1_m662103c8fe93ae79);
   }
}
