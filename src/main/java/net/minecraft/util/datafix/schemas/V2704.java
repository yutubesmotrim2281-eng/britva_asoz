package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import net.minecraft.util.datafix.schemas.V100;

public class V2704 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mdbabf6c7ab6d1049) {
      Map<String, Supplier<TypeTemplate>> local2_1_mdbabf6c7ab6d1049 = super.registerEntities(arg0_mdbabf6c7ab6d1049);
      arg0_mdbabf6c7ab6d1049.register(local2_1_mdbabf6c7ab6d1049, "minecraft:goat", () -> V100.equipment(arg0_mdbabf6c7ab6d1049));
      return local2_1_mdbabf6c7ab6d1049;
   }

   public V2704(int arg0_m27cabda5f5174256, Schema arg1_m27cabda5f5174256) {
      super(arg0_m27cabda5f5174256, arg1_m27cabda5f5174256);
   }
}
