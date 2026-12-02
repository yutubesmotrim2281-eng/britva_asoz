package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3438 extends NamespacedSchema {
   public V3438(int arg0_m076d69791f191715, Schema arg1_m076d69791f191715) {
      super(arg0_m076d69791f191715, arg1_m076d69791f191715);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mcca09284abf02532) {
      Map<String, Supplier<TypeTemplate>> local2_1_mcca09284abf02532 = super.registerBlockEntities(arg0_mcca09284abf02532);
      local2_1_mcca09284abf02532.put("minecraft:brushable_block", local2_1_mcca09284abf02532.remove("minecraft:suspicious_sand"));
      arg0_mcca09284abf02532.registerSimple(local2_1_mcca09284abf02532, "minecraft:calibrated_sculk_sensor");
      return local2_1_mcca09284abf02532;
   }
}
