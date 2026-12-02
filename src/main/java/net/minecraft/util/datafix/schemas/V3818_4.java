package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3818_4 extends NamespacedSchema {
   public V3818_4(int arg0_med279a2ee1aa8629, Schema arg1_med279a2ee1aa8629) {
      super(arg0_med279a2ee1aa8629, arg1_med279a2ee1aa8629);
   }

   @Override
   public void registerTypes(
      Schema arg0_m8aa29ca4fb22db70, Map<String, Supplier<TypeTemplate>> arg1_m8aa29ca4fb22db70, Map<String, Supplier<TypeTemplate>> arg2_m8aa29ca4fb22db70
   ) {
      super.registerTypes(arg0_m8aa29ca4fb22db70, arg1_m8aa29ca4fb22db70, arg2_m8aa29ca4fb22db70);
      arg0_m8aa29ca4fb22db70.registerType(
         true,
         References.PARTICLE,
         () -> DSL.optionalFields("item", References.ITEM_STACK.in(arg0_m8aa29ca4fb22db70), "block_state", References.BLOCK_STATE.in(arg0_m8aa29ca4fb22db70))
      );
   }
}
