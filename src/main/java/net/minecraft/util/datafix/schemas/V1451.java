package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1451 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m1c1164c198b5508c) {
      Map<String, Supplier<TypeTemplate>> local2_1_m1c1164c198b5508c = super.registerBlockEntities(arg0_m1c1164c198b5508c);
      arg0_m1c1164c198b5508c.register(
         local2_1_m1c1164c198b5508c, "minecraft:trapped_chest", () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m1c1164c198b5508c)))
      );
      return local2_1_m1c1164c198b5508c;
   }

   public V1451(int arg0_mbffaabe170c78aff, Schema arg1_mbffaabe170c78aff) {
      super(arg0_mbffaabe170c78aff, arg1_mbffaabe170c78aff);
   }
}
