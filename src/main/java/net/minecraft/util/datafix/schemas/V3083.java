package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3083 extends NamespacedSchema {
   public V3083(int arg0_ma23e866bddd81d13, Schema arg1_ma23e866bddd81d13) {
      super(arg0_ma23e866bddd81d13, arg1_ma23e866bddd81d13);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mf9a7f1b2afb671cd) {
      Map<String, Supplier<TypeTemplate>> local2_1_mf9a7f1b2afb671cd = super.registerEntities(arg0_mf9a7f1b2afb671cd);
      arg0_mf9a7f1b2afb671cd.register(
         local2_1_mf9a7f1b2afb671cd,
         "minecraft:allay",
         () -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_mf9a7f1b2afb671cd)),
            "listener",
            DSL.optionalFields("event", DSL.optionalFields("game_event", References.GAME_EVENT_NAME.in(arg0_mf9a7f1b2afb671cd))),
            V100.equipment(arg0_mf9a7f1b2afb671cd)
         )
      );
      return local2_1_mf9a7f1b2afb671cd;
   }
}
