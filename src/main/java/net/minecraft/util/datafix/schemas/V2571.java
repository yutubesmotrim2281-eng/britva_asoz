package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.datafix.schemas.V100;

public class V2571 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m3af3b32a2e0c98d3) {
      Map<String, Supplier<TypeTemplate>> local2_1_m3af3b32a2e0c98d3 = super.registerEntities(arg0_m3af3b32a2e0c98d3);
      arg0_m3af3b32a2e0c98d3.register(local2_1_m3af3b32a2e0c98d3, "minecraft:goat", () -> V100.equipment(arg0_m3af3b32a2e0c98d3));
      return local2_1_m3af3b32a2e0c98d3;
   }

   public V2571(int arg0_m8ead5a2fe09dc27b, Schema arg1_m8ead5a2fe09dc27b) {
      super(arg0_m8ead5a2fe09dc27b, arg1_m8ead5a2fe09dc27b);
   }
}
