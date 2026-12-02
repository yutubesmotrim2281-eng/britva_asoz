package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V808 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m26aac16265cbf64a) {
      Map<String, Supplier<TypeTemplate>> local2_1_m26aac16265cbf64a = super.registerBlockEntities(arg0_m26aac16265cbf64a);
      registerInventory(arg0_m26aac16265cbf64a, local2_1_m26aac16265cbf64a, "minecraft:shulker_box");
      return local2_1_m26aac16265cbf64a;
   }

   protected static void registerInventory(
      Schema arg0_m68639bf104d54e8b, Map<String, Supplier<TypeTemplate>> arg1_m68639bf104d54e8b, String arg2_m68639bf104d54e8b
   ) {
      arg0_m68639bf104d54e8b.register(
         arg1_m68639bf104d54e8b, arg2_m68639bf104d54e8b, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m68639bf104d54e8b)))
      );
   }

   public V808(int arg0_ma3339e49f4832402, Schema arg1_ma3339e49f4832402) {
      super(arg0_ma3339e49f4832402, arg1_ma3339e49f4832402);
   }
}
