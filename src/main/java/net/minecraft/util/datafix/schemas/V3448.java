package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3448 extends NamespacedSchema {
   public V3448(int arg0_md8b17084cf1028c3, Schema arg1_md8b17084cf1028c3) {
      super(arg0_md8b17084cf1028c3, arg1_md8b17084cf1028c3);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m842d489dac6d624d) {
      Map<String, Supplier<TypeTemplate>> local2_1_m842d489dac6d624d = super.registerBlockEntities(arg0_m842d489dac6d624d);
      arg0_m842d489dac6d624d.register(
         local2_1_m842d489dac6d624d,
         "minecraft:decorated_pot",
         () -> DSL.optionalFields("sherds", DSL.list(References.ITEM_NAME.in(arg0_m842d489dac6d624d)), "item", References.ITEM_STACK.in(arg0_m842d489dac6d624d))
      );
      return local2_1_m842d489dac6d624d;
   }
}
