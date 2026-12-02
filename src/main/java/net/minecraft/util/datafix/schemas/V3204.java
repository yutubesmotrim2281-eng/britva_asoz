package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3204 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_md21025efa1c0302a) {
      Map<String, Supplier<TypeTemplate>> local2_1_md21025efa1c0302a = super.registerBlockEntities(arg0_md21025efa1c0302a);
      arg0_md21025efa1c0302a.register(
         local2_1_md21025efa1c0302a,
         "minecraft:chiseled_bookshelf",
         () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_md21025efa1c0302a)))
      );
      return local2_1_md21025efa1c0302a;
   }

   public V3204(int arg0_mfbc0073abf1bd1b5, Schema arg1_mfbc0073abf1bd1b5) {
      super(arg0_mfbc0073abf1bd1b5, arg1_mfbc0073abf1bd1b5);
   }
}
