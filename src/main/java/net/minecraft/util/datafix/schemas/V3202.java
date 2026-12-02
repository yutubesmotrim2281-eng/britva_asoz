package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V3202 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m8dbb7fdfffb84bc6) {
      Map<String, Supplier<TypeTemplate>> local2_1_m8dbb7fdfffb84bc6 = super.registerBlockEntities(arg0_m8dbb7fdfffb84bc6);
      arg0_m8dbb7fdfffb84bc6.registerSimple(local2_1_m8dbb7fdfffb84bc6, "minecraft:hanging_sign");
      return local2_1_m8dbb7fdfffb84bc6;
   }

   public V3202(int arg0_mc6939997475f82a7, Schema arg1_mc6939997475f82a7) {
      super(arg0_mc6939997475f82a7, arg1_mc6939997475f82a7);
   }
}
