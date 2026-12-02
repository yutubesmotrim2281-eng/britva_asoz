package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2509 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mad8a4038fb317aea) {
      Map<String, Supplier<TypeTemplate>> local2_1_mad8a4038fb317aea = super.registerEntities(arg0_mad8a4038fb317aea);
      local2_1_mad8a4038fb317aea.remove("minecraft:zombie_pigman");
      arg0_mad8a4038fb317aea.register(local2_1_mad8a4038fb317aea, "minecraft:zombified_piglin", () -> V100.equipment(arg0_mad8a4038fb317aea));
      return local2_1_mad8a4038fb317aea;
   }

   public V2509(int arg0_mb521b1e0df1b9b64, Schema arg1_mb521b1e0df1b9b64) {
      super(arg0_mb521b1e0df1b9b64, arg1_mb521b1e0df1b9b64);
   }
}
