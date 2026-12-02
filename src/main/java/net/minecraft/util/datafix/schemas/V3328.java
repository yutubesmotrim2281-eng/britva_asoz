package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3328 extends NamespacedSchema {
   public V3328(int arg0_m23c5a41db5d82808, Schema arg1_m23c5a41db5d82808) {
      super(arg0_m23c5a41db5d82808, arg1_m23c5a41db5d82808);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m24fe99efb9bcc7a3) {
      Map<String, Supplier<TypeTemplate>> local2_1_m24fe99efb9bcc7a3 = super.registerEntities(arg0_m24fe99efb9bcc7a3);
      arg0_m24fe99efb9bcc7a3.registerSimple(local2_1_m24fe99efb9bcc7a3, "minecraft:interaction");
      return local2_1_m24fe99efb9bcc7a3;
   }
}
