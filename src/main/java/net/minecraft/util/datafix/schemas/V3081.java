package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3081 extends NamespacedSchema {
   public V3081(int arg0_mc41c602b2f80e9b5, Schema arg1_mc41c602b2f80e9b5) {
      super(arg0_mc41c602b2f80e9b5, arg1_mc41c602b2f80e9b5);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m9cbba9d1266e4299) {
      Map<String, Supplier<TypeTemplate>> local2_1_m9cbba9d1266e4299 = super.registerEntities(arg0_m9cbba9d1266e4299);
      arg0_m9cbba9d1266e4299.register(
         local2_1_m9cbba9d1266e4299,
         "minecraft:warden",
         () -> DSL.optionalFields(
            "listener",
            DSL.optionalFields("event", DSL.optionalFields("game_event", References.GAME_EVENT_NAME.in(arg0_m9cbba9d1266e4299))),
            V100.equipment(arg0_m9cbba9d1266e4299)
         )
      );
      return local2_1_m9cbba9d1266e4299;
   }
}
