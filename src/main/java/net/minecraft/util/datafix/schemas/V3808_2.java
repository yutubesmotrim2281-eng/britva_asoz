package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3808_2 extends NamespacedSchema {
   public V3808_2(int arg0_m55f054506f87b9b6, Schema arg1_m55f054506f87b9b6) {
      super(arg0_m55f054506f87b9b6, arg1_m55f054506f87b9b6);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m56a34577faab1586) {
      Map<String, Supplier<TypeTemplate>> local2_1_m56a34577faab1586 = super.registerEntities(arg0_m56a34577faab1586);
      arg0_m56a34577faab1586.register(
         local2_1_m56a34577faab1586,
         "minecraft:trader_llama",
         arg1_m64ac1bb4c7e225e9 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m56a34577faab1586)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m56a34577faab1586),
            V100.equipment(arg0_m56a34577faab1586)
         )
      );
      return local2_1_m56a34577faab1586;
   }
}
