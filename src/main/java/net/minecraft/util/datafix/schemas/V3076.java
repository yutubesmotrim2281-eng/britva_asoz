package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3076 extends NamespacedSchema {
   public V3076(int arg0_mafafa4cff9316d01, Schema arg1_mafafa4cff9316d01) {
      super(arg0_mafafa4cff9316d01, arg1_mafafa4cff9316d01);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m52488f890e0f4158) {
      Map<String, Supplier<TypeTemplate>> local2_1_m52488f890e0f4158 = super.registerBlockEntities(arg0_m52488f890e0f4158);
      arg0_m52488f890e0f4158.registerSimple(local2_1_m52488f890e0f4158, "minecraft:sculk_catalyst");
      return local2_1_m52488f890e0f4158;
   }
}
