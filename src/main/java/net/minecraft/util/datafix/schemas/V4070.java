package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V4070 extends NamespacedSchema {
   public V4070(int arg0_m5a517d640f001eb0, Schema arg1_m5a517d640f001eb0) {
      super(arg0_m5a517d640f001eb0, arg1_m5a517d640f001eb0);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m0d0f20c1cd036c4a) {
      Map<String, Supplier<TypeTemplate>> local2_1_m0d0f20c1cd036c4a = super.registerEntities(arg0_m0d0f20c1cd036c4a);
      arg0_m0d0f20c1cd036c4a.registerSimple(local2_1_m0d0f20c1cd036c4a, "minecraft:pale_oak_boat");
      arg0_m0d0f20c1cd036c4a.register(
         local2_1_m0d0f20c1cd036c4a,
         "minecraft:pale_oak_chest_boat",
         arg1_m98d45e331887cd06 -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m0d0f20c1cd036c4a)))
      );
      return local2_1_m0d0f20c1cd036c4a;
   }
}
