package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1920 extends NamespacedSchema {
   public V1920(int arg0_m1ff02b083f753264, Schema arg1_m1ff02b083f753264) {
      super(arg0_m1ff02b083f753264, arg1_m1ff02b083f753264);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mfc4570de4eb398d3) {
      Map<String, Supplier<TypeTemplate>> local2_1_mfc4570de4eb398d3 = super.registerBlockEntities(arg0_mfc4570de4eb398d3);
      registerInventory(arg0_mfc4570de4eb398d3, local2_1_mfc4570de4eb398d3, "minecraft:campfire");
      return local2_1_mfc4570de4eb398d3;
   }

   protected static void registerInventory(
      Schema arg0_m50b5097fd749e2b0, Map<String, Supplier<TypeTemplate>> arg1_m50b5097fd749e2b0, String arg2_m50b5097fd749e2b0
   ) {
      arg0_m50b5097fd749e2b0.register(
         arg1_m50b5097fd749e2b0, arg2_m50b5097fd749e2b0, () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m50b5097fd749e2b0)))
      );
   }
}
