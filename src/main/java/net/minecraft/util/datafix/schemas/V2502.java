package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2502 extends NamespacedSchema {
   public V2502(int arg0_mcf58b012c018923b, Schema arg1_mcf58b012c018923b) {
      super(arg0_mcf58b012c018923b, arg1_mcf58b012c018923b);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m4f393c93fa9a3b47) {
      Map<String, Supplier<TypeTemplate>> local2_1_m4f393c93fa9a3b47 = super.registerEntities(arg0_m4f393c93fa9a3b47);
      arg0_m4f393c93fa9a3b47.register(local2_1_m4f393c93fa9a3b47, "minecraft:hoglin", () -> V100.equipment(arg0_m4f393c93fa9a3b47));
      return local2_1_m4f393c93fa9a3b47;
   }
}
