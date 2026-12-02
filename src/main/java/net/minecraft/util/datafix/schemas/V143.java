package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V143 extends Schema {
   public V143(int arg0_m5f7e684fb4a3b220, Schema arg1_m5f7e684fb4a3b220) {
      super(arg0_m5f7e684fb4a3b220, arg1_m5f7e684fb4a3b220);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m21218c25dcf80e7b) {
      Map<String, Supplier<TypeTemplate>> local2_1_m21218c25dcf80e7b = super.registerEntities(arg0_m21218c25dcf80e7b);
      local2_1_m21218c25dcf80e7b.remove("TippedArrow");
      return local2_1_m21218c25dcf80e7b;
   }
}
