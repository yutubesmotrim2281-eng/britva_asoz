package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3808 extends NamespacedSchema {
   public V3808(int arg0_m5e0ebe4b675c5616, Schema arg1_m5e0ebe4b675c5616) {
      super(arg0_m5e0ebe4b675c5616, arg1_m5e0ebe4b675c5616);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m8cc536cbf05986a1) {
      Map<String, Supplier<TypeTemplate>> local2_1_m8cc536cbf05986a1 = super.registerEntities(arg0_m8cc536cbf05986a1);
      arg0_m8cc536cbf05986a1.register(
         local2_1_m8cc536cbf05986a1,
         "minecraft:horse",
         arg1_ma6fe5d3eb69e49cd -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m8cc536cbf05986a1), V100.equipment(arg0_m8cc536cbf05986a1))
      );
      return local2_1_m8cc536cbf05986a1;
   }
}
