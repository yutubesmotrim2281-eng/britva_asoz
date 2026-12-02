package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3203 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mbb4724a34c48e612) {
      Map<String, Supplier<TypeTemplate>> local2_1_mbb4724a34c48e612 = super.registerEntities(arg0_mbb4724a34c48e612);
      arg0_mbb4724a34c48e612.register(local2_1_mbb4724a34c48e612, "minecraft:camel", () -> V100.equipment(arg0_mbb4724a34c48e612));
      return local2_1_mbb4724a34c48e612;
   }

   public V3203(int arg0_mee34b08293dc4668, Schema arg1_mee34b08293dc4668) {
      super(arg0_mee34b08293dc4668, arg1_mee34b08293dc4668);
   }
}
