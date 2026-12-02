package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V701 extends Schema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mc84db55ca805b049) {
      Map<String, Supplier<TypeTemplate>> local2_1_mc84db55ca805b049 = super.registerEntities(arg0_mc84db55ca805b049);
      registerMob(arg0_mc84db55ca805b049, local2_1_mc84db55ca805b049, "WitherSkeleton");
      registerMob(arg0_mc84db55ca805b049, local2_1_mc84db55ca805b049, "Stray");
      return local2_1_mc84db55ca805b049;
   }

   protected static void registerMob(Schema arg0_m744345ad581402b2, Map<String, Supplier<TypeTemplate>> arg1_m744345ad581402b2, String arg2_m744345ad581402b2) {
      arg0_m744345ad581402b2.register(arg1_m744345ad581402b2, arg2_m744345ad581402b2, () -> V100.equipment(arg0_m744345ad581402b2));
   }

   public V701(int arg0_mc5f4721068b03e2c, Schema arg1_mc5f4721068b03e2c) {
      super(arg0_mc5f4721068b03e2c, arg1_mc5f4721068b03e2c);
   }
}
