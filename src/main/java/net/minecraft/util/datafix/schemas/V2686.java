package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V2686 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m2af0218527053269) {
      Map<String, Supplier<TypeTemplate>> local2_1_m2af0218527053269 = super.registerEntities(arg0_m2af0218527053269);
      arg0_m2af0218527053269.register(local2_1_m2af0218527053269, "minecraft:axolotl", () -> V100.equipment(arg0_m2af0218527053269));
      return local2_1_m2af0218527053269;
   }

   public V2686(int arg0_m9e0f7925a4e065b9, Schema arg1_m9e0f7925a4e065b9) {
      super(arg0_m9e0f7925a4e065b9, arg1_m9e0f7925a4e065b9);
   }
}
