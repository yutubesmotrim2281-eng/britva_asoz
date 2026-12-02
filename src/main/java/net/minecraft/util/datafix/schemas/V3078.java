package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3078 extends NamespacedSchema {
   protected static void registerMob(Schema arg0_m2d73592e1ca7e3ba, Map<String, Supplier<TypeTemplate>> arg1_m2d73592e1ca7e3ba, String arg2_m2d73592e1ca7e3ba) {
      arg0_m2d73592e1ca7e3ba.register(arg1_m2d73592e1ca7e3ba, arg2_m2d73592e1ca7e3ba, () -> V100.equipment(arg0_m2d73592e1ca7e3ba));
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m3c3360f2ab795fba) {
      Map<String, Supplier<TypeTemplate>> local2_1_m3c3360f2ab795fba = super.registerEntities(arg0_m3c3360f2ab795fba);
      registerMob(arg0_m3c3360f2ab795fba, local2_1_m3c3360f2ab795fba, "minecraft:frog");
      registerMob(arg0_m3c3360f2ab795fba, local2_1_m3c3360f2ab795fba, "minecraft:tadpole");
      return local2_1_m3c3360f2ab795fba;
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m54d3f7b618c57e47) {
      Map<String, Supplier<TypeTemplate>> local2_1_m54d3f7b618c57e47 = super.registerBlockEntities(arg0_m54d3f7b618c57e47);
      arg0_m54d3f7b618c57e47.register(
         local2_1_m54d3f7b618c57e47,
         "minecraft:sculk_shrieker",
         () -> DSL.optionalFields(
            "listener", DSL.optionalFields("event", DSL.optionalFields("game_event", References.GAME_EVENT_NAME.in(arg0_m54d3f7b618c57e47)))
         )
      );
      return local2_1_m54d3f7b618c57e47;
   }

   public V3078(int arg0_meff324d00dd4ad27, Schema arg1_meff324d00dd4ad27) {
      super(arg0_meff324d00dd4ad27, arg1_meff324d00dd4ad27);
   }
}
