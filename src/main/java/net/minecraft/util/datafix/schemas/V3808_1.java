package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3808_1 extends NamespacedSchema {
   public V3808_1(int arg0_me6cc1c56510ed3a8, Schema arg1_me6cc1c56510ed3a8) {
      super(arg0_me6cc1c56510ed3a8, arg1_me6cc1c56510ed3a8);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mc4d3308d1a451786) {
      Map<String, Supplier<TypeTemplate>> local2_1_mc4d3308d1a451786 = super.registerEntities(arg0_mc4d3308d1a451786);
      arg0_mc4d3308d1a451786.register(
         local2_1_mc4d3308d1a451786,
         "minecraft:llama",
         arg1_mc8745e537b2c9892 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_mc4d3308d1a451786)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_mc4d3308d1a451786),
            V100.equipment(arg0_mc4d3308d1a451786)
         )
      );
      return local2_1_mc4d3308d1a451786;
   }
}
