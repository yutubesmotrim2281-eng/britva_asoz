package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2684 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_m0a07c563c3b45d71, Map<String, Supplier<TypeTemplate>> arg1_m0a07c563c3b45d71, Map<String, Supplier<TypeTemplate>> arg2_m0a07c563c3b45d71
   ) {
      super.registerTypes(arg0_m0a07c563c3b45d71, arg1_m0a07c563c3b45d71, arg2_m0a07c563c3b45d71);
      arg0_m0a07c563c3b45d71.registerType(false, References.GAME_EVENT_NAME, () -> DSL.constType(namespacedString()));
   }

   public V2684(int arg0_m4cb1ffec18ac4852, Schema arg1_m4cb1ffec18ac4852) {
      super(arg0_m4cb1ffec18ac4852, arg1_m4cb1ffec18ac4852);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mb207bfdc21e9f794) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb207bfdc21e9f794 = super.registerBlockEntities(arg0_mb207bfdc21e9f794);
      arg0_mb207bfdc21e9f794.register(
         local2_1_mb207bfdc21e9f794,
         "minecraft:sculk_sensor",
         () -> DSL.optionalFields(
            "listener", DSL.optionalFields("event", DSL.optionalFields("game_event", References.GAME_EVENT_NAME.in(arg0_mb207bfdc21e9f794)))
         )
      );
      return local2_1_mb207bfdc21e9f794;
   }
}
