package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3807 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m9178fa2fb431e0c0) {
      Map<String, Supplier<TypeTemplate>> local2_1_m9178fa2fb431e0c0 = super.registerBlockEntities(arg0_m9178fa2fb431e0c0);
      arg0_m9178fa2fb431e0c0.register(
         local2_1_m9178fa2fb431e0c0,
         "minecraft:vault",
         () -> DSL.optionalFields(
            "config",
            DSL.optionalFields("key_item", References.ITEM_STACK.in(arg0_m9178fa2fb431e0c0)),
            "server_data",
            DSL.optionalFields("items_to_eject", DSL.list(References.ITEM_STACK.in(arg0_m9178fa2fb431e0c0))),
            "shared_data",
            DSL.optionalFields("display_item", References.ITEM_STACK.in(arg0_m9178fa2fb431e0c0))
         )
      );
      return local2_1_m9178fa2fb431e0c0;
   }

   public V3807(int arg0_m55a0f90e3e88e627, Schema arg1_m55a0f90e3e88e627) {
      super(arg0_m55a0f90e3e88e627, arg1_m55a0f90e3e88e627);
   }
}
