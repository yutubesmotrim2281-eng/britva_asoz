package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3326 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_ma34178ae11adadca) {
      Map<String, Supplier<TypeTemplate>> local2_1_ma34178ae11adadca = super.registerEntities(arg0_ma34178ae11adadca);
      arg0_ma34178ae11adadca.register(local2_1_ma34178ae11adadca, "minecraft:sniffer", () -> V100.equipment(arg0_ma34178ae11adadca));
      return local2_1_ma34178ae11adadca;
   }

   public V3326(int arg0_me215eb9c8d957b52, Schema arg1_me215eb9c8d957b52) {
      super(arg0_me215eb9c8d957b52, arg1_me215eb9c8d957b52);
   }
}
