package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V1481 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_maf54364194b4bc17) {
      Map<String, Supplier<TypeTemplate>> local2_1_maf54364194b4bc17 = super.registerBlockEntities(arg0_maf54364194b4bc17);
      arg0_maf54364194b4bc17.registerSimple(local2_1_maf54364194b4bc17, "minecraft:conduit");
      return local2_1_maf54364194b4bc17;
   }

   public V1481(int arg0_md86e12fb113708b5, Schema arg1_md86e12fb113708b5) {
      super(arg0_md86e12fb113708b5, arg1_md86e12fb113708b5);
   }
}
