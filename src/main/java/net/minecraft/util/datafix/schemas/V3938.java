package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3938 extends NamespacedSchema {
   protected static TypeTemplate abstractArrow(Schema arg0_md1b6862d8c98f10d) {
      return DSL.optionalFields(
         "inBlockState",
         References.BLOCK_STATE.in(arg0_md1b6862d8c98f10d),
         "item",
         References.ITEM_STACK.in(arg0_md1b6862d8c98f10d),
         "weapon",
         References.ITEM_STACK.in(arg0_md1b6862d8c98f10d)
      );
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mef518c8d57efc20c) {
      Map<String, Supplier<TypeTemplate>> local2_1_mef518c8d57efc20c = super.registerEntities(arg0_mef518c8d57efc20c);
      arg0_mef518c8d57efc20c.register(local2_1_mef518c8d57efc20c, "minecraft:spectral_arrow", () -> abstractArrow(arg0_mef518c8d57efc20c));
      arg0_mef518c8d57efc20c.register(local2_1_mef518c8d57efc20c, "minecraft:arrow", () -> abstractArrow(arg0_mef518c8d57efc20c));
      return local2_1_mef518c8d57efc20c;
   }

   public V3938(int arg0_m45aa3dcc39122443, Schema arg1_m45aa3dcc39122443) {
      super(arg0_m45aa3dcc39122443, arg1_m45aa3dcc39122443);
   }
}
