package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1909 extends NamespacedSchema {
   public V1909(int arg0_m33c257569e3a2fae, Schema arg1_m33c257569e3a2fae) {
      super(arg0_m33c257569e3a2fae, arg1_m33c257569e3a2fae);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m313e9dbe970ed735) {
      Map<String, Supplier<TypeTemplate>> local2_1_m313e9dbe970ed735 = super.registerBlockEntities(arg0_m313e9dbe970ed735);
      arg0_m313e9dbe970ed735.register(
         local2_1_m313e9dbe970ed735, "minecraft:jigsaw", () -> DSL.optionalFields("final_state", References.FLAT_BLOCK_STATE.in(arg0_m313e9dbe970ed735))
      );
      return local2_1_m313e9dbe970ed735;
   }
}
