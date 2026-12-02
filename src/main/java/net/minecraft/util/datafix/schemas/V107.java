package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V107 extends Schema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_me71915040dedb0b8) {
      Map<String, Supplier<TypeTemplate>> local2_1_me71915040dedb0b8 = super.registerEntities(arg0_me71915040dedb0b8);
      local2_1_me71915040dedb0b8.remove("Minecart");
      return local2_1_me71915040dedb0b8;
   }

   public V107(int arg0_m8be3b2260dc639cb, Schema arg1_m8be3b2260dc639cb) {
      super(arg0_m8be3b2260dc639cb, arg1_m8be3b2260dc639cb);
   }
}
