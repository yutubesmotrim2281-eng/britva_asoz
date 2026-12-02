package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V700 extends Schema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mb7e4eb5387c22a5e) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb7e4eb5387c22a5e = super.registerEntities(arg0_mb7e4eb5387c22a5e);
      arg0_mb7e4eb5387c22a5e.register(local2_1_mb7e4eb5387c22a5e, "ElderGuardian", () -> V100.equipment(arg0_mb7e4eb5387c22a5e));
      return local2_1_mb7e4eb5387c22a5e;
   }

   public V700(int arg0_mf2a2dfacf1564959, Schema arg1_mf2a2dfacf1564959) {
      super(arg0_mf2a2dfacf1564959, arg1_mf2a2dfacf1564959);
   }
}
