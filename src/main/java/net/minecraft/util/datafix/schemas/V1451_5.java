package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1451_5 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mdc0fd4996292d08a) {
      Map<String, Supplier<TypeTemplate>> local2_1_mdc0fd4996292d08a = super.registerBlockEntities(arg0_mdc0fd4996292d08a);
      local2_1_mdc0fd4996292d08a.remove("minecraft:flower_pot");
      local2_1_mdc0fd4996292d08a.remove("minecraft:noteblock");
      return local2_1_mdc0fd4996292d08a;
   }

   public V1451_5(int arg0_m8b9c2233fd9b32e4, Schema arg1_m8b9c2233fd9b32e4) {
      super(arg0_m8b9c2233fd9b32e4, arg1_m8b9c2233fd9b32e4);
   }
}
