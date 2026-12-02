package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V703 extends Schema {
   public V703(int arg0_m619d9fc0ec091646, Schema arg1_m619d9fc0ec091646) {
      super(arg0_m619d9fc0ec091646, arg1_m619d9fc0ec091646);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m3b83a47bb86d8fc5) {
      Map<String, Supplier<TypeTemplate>> local2_1_m3b83a47bb86d8fc5 = super.registerEntities(arg0_m3b83a47bb86d8fc5);
      local2_1_m3b83a47bb86d8fc5.remove("EntityHorse");
      arg0_m3b83a47bb86d8fc5.register(
         local2_1_m3b83a47bb86d8fc5,
         "Horse",
         () -> DSL.optionalFields(
            "ArmorItem",
            References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5),
            V100.equipment(arg0_m3b83a47bb86d8fc5)
         )
      );
      arg0_m3b83a47bb86d8fc5.register(
         local2_1_m3b83a47bb86d8fc5,
         "Donkey",
         () -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5),
            V100.equipment(arg0_m3b83a47bb86d8fc5)
         )
      );
      arg0_m3b83a47bb86d8fc5.register(
         local2_1_m3b83a47bb86d8fc5,
         "Mule",
         () -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5),
            V100.equipment(arg0_m3b83a47bb86d8fc5)
         )
      );
      arg0_m3b83a47bb86d8fc5.register(
         local2_1_m3b83a47bb86d8fc5,
         "ZombieHorse",
         () -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5), V100.equipment(arg0_m3b83a47bb86d8fc5))
      );
      arg0_m3b83a47bb86d8fc5.register(
         local2_1_m3b83a47bb86d8fc5,
         "SkeletonHorse",
         () -> DSL.optionalFields("SaddleItem", References.ITEM_STACK.in(arg0_m3b83a47bb86d8fc5), V100.equipment(arg0_m3b83a47bb86d8fc5))
      );
      return local2_1_m3b83a47bb86d8fc5;
   }
}
