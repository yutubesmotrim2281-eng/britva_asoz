package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2707 extends NamespacedSchema {
   public V2707(int arg0_m3f6fed297f9ed202, Schema arg1_m3f6fed297f9ed202) {
      super(arg0_m3f6fed297f9ed202, arg1_m3f6fed297f9ed202);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m212267e35a0f5004) {
      Map<String, Supplier<TypeTemplate>> local2_1_m212267e35a0f5004 = super.registerEntities(arg0_m212267e35a0f5004);
      this.registerSimple(local2_1_m212267e35a0f5004, "minecraft:marker");
      return local2_1_m212267e35a0f5004;
   }
}
