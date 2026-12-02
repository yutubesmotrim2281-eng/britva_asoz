package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V4071 extends NamespacedSchema {
   public V4071(int arg0_m9c98f3471f6b0a52, Schema arg1_m9c98f3471f6b0a52) {
      super(arg0_m9c98f3471f6b0a52, arg1_m9c98f3471f6b0a52);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m9a92108168490351) {
      Map<String, Supplier<TypeTemplate>> local2_1_m9a92108168490351 = super.registerEntities(arg0_m9a92108168490351);
      arg0_m9a92108168490351.register(local2_1_m9a92108168490351, "minecraft:creaking", () -> V100.equipment(arg0_m9a92108168490351));
      arg0_m9a92108168490351.register(local2_1_m9a92108168490351, "minecraft:creaking_transient", () -> V100.equipment(arg0_m9a92108168490351));
      return local2_1_m9a92108168490351;
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m683b3fdfdb8dc834) {
      Map<String, Supplier<TypeTemplate>> local2_1_m683b3fdfdb8dc834 = super.registerBlockEntities(arg0_m683b3fdfdb8dc834);
      arg0_m683b3fdfdb8dc834.register(local2_1_m683b3fdfdb8dc834, "minecraft:creaking_heart", () -> DSL.optionalFields());
      return local2_1_m683b3fdfdb8dc834;
   }
}
