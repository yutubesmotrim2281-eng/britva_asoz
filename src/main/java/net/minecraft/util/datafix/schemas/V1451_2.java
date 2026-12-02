package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1451_2 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_md33bf26fc083733c) {
      Map<String, Supplier<TypeTemplate>> local2_1_md33bf26fc083733c = super.registerBlockEntities(arg0_md33bf26fc083733c);
      arg0_md33bf26fc083733c.register(
         local2_1_md33bf26fc083733c,
         "minecraft:piston",
         arg1_m895cda76bb4d4be5 -> DSL.optionalFields("blockState", References.BLOCK_STATE.in(arg0_md33bf26fc083733c))
      );
      return local2_1_md33bf26fc083733c;
   }

   public V1451_2(int arg0_m79cf41b8a6e2c2ca, Schema arg1_m79cf41b8a6e2c2ca) {
      super(arg0_m79cf41b8a6e2c2ca, arg1_m79cf41b8a6e2c2ca);
   }
}
