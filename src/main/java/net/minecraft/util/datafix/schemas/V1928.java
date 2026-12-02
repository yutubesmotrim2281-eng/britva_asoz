package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1928 extends NamespacedSchema {
   protected static void registerMob(Schema arg0_m8d01355ef010f9de, Map<String, Supplier<TypeTemplate>> arg1_m8d01355ef010f9de, String arg2_m8d01355ef010f9de) {
      arg0_m8d01355ef010f9de.register(arg1_m8d01355ef010f9de, arg2_m8d01355ef010f9de, () -> V100.equipment(arg0_m8d01355ef010f9de));
   }

   public V1928(int arg0_m59eb0c68f65bb880, Schema arg1_m59eb0c68f65bb880) {
      super(arg0_m59eb0c68f65bb880, arg1_m59eb0c68f65bb880);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m4a03c2d9aa93c6b7) {
      Map<String, Supplier<TypeTemplate>> local2_1_m4a03c2d9aa93c6b7 = super.registerEntities(arg0_m4a03c2d9aa93c6b7);
      local2_1_m4a03c2d9aa93c6b7.remove("minecraft:illager_beast");
      registerMob(arg0_m4a03c2d9aa93c6b7, local2_1_m4a03c2d9aa93c6b7, "minecraft:ravager");
      return local2_1_m4a03c2d9aa93c6b7;
   }
}
