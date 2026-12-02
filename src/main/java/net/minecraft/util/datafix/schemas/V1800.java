package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1800 extends NamespacedSchema {
   public V1800(int arg0_m7f9b93a29b18e11a, Schema arg1_m7f9b93a29b18e11a) {
      super(arg0_m7f9b93a29b18e11a, arg1_m7f9b93a29b18e11a);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mb787e53325b6d81b) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb787e53325b6d81b = super.registerEntities(arg0_mb787e53325b6d81b);
      arg0_mb787e53325b6d81b.register(local2_1_mb787e53325b6d81b, "minecraft:panda", () -> V100.equipment(arg0_mb787e53325b6d81b));
      arg0_mb787e53325b6d81b.register(
         local2_1_mb787e53325b6d81b,
         "minecraft:pillager",
         arg1_m66754786f199f37f -> DSL.optionalFields(
            "Inventory", DSL.list(References.ITEM_STACK.in(arg0_mb787e53325b6d81b)), V100.equipment(arg0_mb787e53325b6d81b)
         )
      );
      return local2_1_mb787e53325b6d81b;
   }
}
