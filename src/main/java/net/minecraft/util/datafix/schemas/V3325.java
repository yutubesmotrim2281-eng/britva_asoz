package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3325 extends NamespacedSchema {
   public V3325(int arg0_mbe5538dc70b3c767, Schema arg1_mbe5538dc70b3c767) {
      super(arg0_mbe5538dc70b3c767, arg1_mbe5538dc70b3c767);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m31d86bd8f31bb88b) {
      Map<String, Supplier<TypeTemplate>> local2_1_m31d86bd8f31bb88b = super.registerEntities(arg0_m31d86bd8f31bb88b);
      arg0_m31d86bd8f31bb88b.register(
         local2_1_m31d86bd8f31bb88b,
         "minecraft:item_display",
         arg1_m2596e2fae0c9bd10 -> DSL.optionalFields("item", References.ITEM_STACK.in(arg0_m31d86bd8f31bb88b))
      );
      arg0_m31d86bd8f31bb88b.register(
         local2_1_m31d86bd8f31bb88b,
         "minecraft:block_display",
         arg1_m08c3db77752da57f -> DSL.optionalFields("block_state", References.BLOCK_STATE.in(arg0_m31d86bd8f31bb88b))
      );
      arg0_m31d86bd8f31bb88b.registerSimple(local2_1_m31d86bd8f31bb88b, "minecraft:text_display");
      return local2_1_m31d86bd8f31bb88b;
   }
}
