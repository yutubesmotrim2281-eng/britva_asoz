package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1906 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mb940c7b6559a8962) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb940c7b6559a8962 = super.registerBlockEntities(arg0_mb940c7b6559a8962);
      registerInventory(arg0_mb940c7b6559a8962, local2_1_mb940c7b6559a8962, "minecraft:barrel");
      registerInventory(arg0_mb940c7b6559a8962, local2_1_mb940c7b6559a8962, "minecraft:smoker");
      registerInventory(arg0_mb940c7b6559a8962, local2_1_mb940c7b6559a8962, "minecraft:blast_furnace");
      arg0_mb940c7b6559a8962.register(
         local2_1_mb940c7b6559a8962,
         "minecraft:lectern",
         arg1_mde79da0f12abfee9 -> DSL.optionalFields("Book", References.ITEM_STACK.in(arg0_mb940c7b6559a8962))
      );
      arg0_mb940c7b6559a8962.registerSimple(local2_1_mb940c7b6559a8962, "minecraft:bell");
      return local2_1_mb940c7b6559a8962;
   }

   protected static void registerInventory(
      Schema arg0_m4211a85e4f32d566, Map<String, Supplier<TypeTemplate>> arg1_m4211a85e4f32d566, String arg2_m4211a85e4f32d566
   ) {
      arg0_m4211a85e4f32d566.register(
         arg1_m4211a85e4f32d566, arg2_m4211a85e4f32d566, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m4211a85e4f32d566)))
      );
   }

   public V1906(int arg0_m44a083215344be8d, Schema arg1_m44a083215344be8d) {
      super(arg0_m44a083215344be8d, arg1_m44a083215344be8d);
   }
}
