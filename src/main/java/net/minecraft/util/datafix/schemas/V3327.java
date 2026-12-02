package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3327 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m3ee3990329752ed3) {
      Map<String, Supplier<TypeTemplate>> local2_1_m3ee3990329752ed3 = super.registerBlockEntities(arg0_m3ee3990329752ed3);
      arg0_m3ee3990329752ed3.register(
         local2_1_m3ee3990329752ed3,
         "minecraft:decorated_pot",
         () -> DSL.optionalFields("shards", DSL.list(References.ITEM_NAME.in(arg0_m3ee3990329752ed3)), "item", References.ITEM_STACK.in(arg0_m3ee3990329752ed3))
      );
      arg0_m3ee3990329752ed3.register(
         local2_1_m3ee3990329752ed3, "minecraft:suspicious_sand", () -> DSL.optionalFields("item", References.ITEM_STACK.in(arg0_m3ee3990329752ed3))
      );
      return local2_1_m3ee3990329752ed3;
   }

   public V3327(int arg0_m65c86d3bd932d4a2, Schema arg1_m65c86d3bd932d4a2) {
      super(arg0_m65c86d3bd932d4a2, arg1_m65c86d3bd932d4a2);
   }
}
