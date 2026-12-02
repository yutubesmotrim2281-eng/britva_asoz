package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3082 extends NamespacedSchema {
   public V3082(int arg0_m8135fd4d26ba3d47, Schema arg1_m8135fd4d26ba3d47) {
      super(arg0_m8135fd4d26ba3d47, arg1_m8135fd4d26ba3d47);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m0842813d627fcd35) {
      Map<String, Supplier<TypeTemplate>> local2_1_m0842813d627fcd35 = super.registerEntities(arg0_m0842813d627fcd35);
      arg0_m0842813d627fcd35.register(
         local2_1_m0842813d627fcd35,
         "minecraft:chest_boat",
         arg1_mf15fa3cb1c8d327a -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_m0842813d627fcd35)))
      );
      return local2_1_m0842813d627fcd35;
   }
}
