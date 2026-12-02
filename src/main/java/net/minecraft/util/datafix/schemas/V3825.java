package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3825 extends NamespacedSchema {
   public V3825(int arg0_m8847064709478571, Schema arg1_m8847064709478571) {
      super(arg0_m8847064709478571, arg1_m8847064709478571);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m155bd3b20f227689) {
      Map<String, Supplier<TypeTemplate>> local2_1_m155bd3b20f227689 = super.registerEntities(arg0_m155bd3b20f227689);
      arg0_m155bd3b20f227689.register(
         local2_1_m155bd3b20f227689, "minecraft:ominous_item_spawner", () -> DSL.optionalFields("item", References.ITEM_STACK.in(arg0_m155bd3b20f227689))
      );
      return local2_1_m155bd3b20f227689;
   }
}
