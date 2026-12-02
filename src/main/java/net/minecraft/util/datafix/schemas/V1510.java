package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1510 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mc4270a4dfc812e34) {
      Map<String, Supplier<TypeTemplate>> local2_1_mc4270a4dfc812e34 = super.registerEntities(arg0_mc4270a4dfc812e34);
      local2_1_mc4270a4dfc812e34.put("minecraft:command_block_minecart", local2_1_mc4270a4dfc812e34.remove("minecraft:commandblock_minecart"));
      local2_1_mc4270a4dfc812e34.put("minecraft:end_crystal", local2_1_mc4270a4dfc812e34.remove("minecraft:ender_crystal"));
      local2_1_mc4270a4dfc812e34.put("minecraft:snow_golem", local2_1_mc4270a4dfc812e34.remove("minecraft:snowman"));
      local2_1_mc4270a4dfc812e34.put("minecraft:evoker", local2_1_mc4270a4dfc812e34.remove("minecraft:evocation_illager"));
      local2_1_mc4270a4dfc812e34.put("minecraft:evoker_fangs", local2_1_mc4270a4dfc812e34.remove("minecraft:evocation_fangs"));
      local2_1_mc4270a4dfc812e34.put("minecraft:illusioner", local2_1_mc4270a4dfc812e34.remove("minecraft:illusion_illager"));
      local2_1_mc4270a4dfc812e34.put("minecraft:vindicator", local2_1_mc4270a4dfc812e34.remove("minecraft:vindication_illager"));
      local2_1_mc4270a4dfc812e34.put("minecraft:iron_golem", local2_1_mc4270a4dfc812e34.remove("minecraft:villager_golem"));
      local2_1_mc4270a4dfc812e34.put("minecraft:experience_orb", local2_1_mc4270a4dfc812e34.remove("minecraft:xp_orb"));
      local2_1_mc4270a4dfc812e34.put("minecraft:experience_bottle", local2_1_mc4270a4dfc812e34.remove("minecraft:xp_bottle"));
      local2_1_mc4270a4dfc812e34.put("minecraft:eye_of_ender", local2_1_mc4270a4dfc812e34.remove("minecraft:eye_of_ender_signal"));
      local2_1_mc4270a4dfc812e34.put("minecraft:firework_rocket", local2_1_mc4270a4dfc812e34.remove("minecraft:fireworks_rocket"));
      return local2_1_mc4270a4dfc812e34;
   }

   public V1510(int arg0_m8693b7ab120b8093, Schema arg1_m8693b7ab120b8093) {
      super(arg0_m8693b7ab120b8093, arg1_m8693b7ab120b8093);
   }
}
