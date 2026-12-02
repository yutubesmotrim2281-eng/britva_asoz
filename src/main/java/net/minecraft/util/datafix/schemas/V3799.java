package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3799 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m4de4b3e1b9951930) {
      Map<String, Supplier<TypeTemplate>> local2_1_m4de4b3e1b9951930 = super.registerEntities(arg0_m4de4b3e1b9951930);
      arg0_m4de4b3e1b9951930.register(local2_1_m4de4b3e1b9951930, "minecraft:armadillo", () -> V100.equipment(arg0_m4de4b3e1b9951930));
      return local2_1_m4de4b3e1b9951930;
   }

   public V3799(int arg0_mae0521a87329b196, Schema arg1_mae0521a87329b196) {
      super(arg0_mae0521a87329b196, arg1_mae0521a87329b196);
   }
}
