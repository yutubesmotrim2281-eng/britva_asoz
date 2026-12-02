package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2522 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_med9928e6945de305) {
      Map<String, Supplier<TypeTemplate>> local2_1_med9928e6945de305 = super.registerEntities(arg0_med9928e6945de305);
      arg0_med9928e6945de305.register(local2_1_med9928e6945de305, "minecraft:zoglin", () -> V100.equipment(arg0_med9928e6945de305));
      return local2_1_med9928e6945de305;
   }

   public V2522(int arg0_m3fdc546abeeff9df, Schema arg1_m3fdc546abeeff9df) {
      super(arg0_m3fdc546abeeff9df, arg1_m3fdc546abeeff9df);
   }
}
