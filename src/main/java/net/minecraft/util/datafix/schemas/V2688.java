package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2688 extends NamespacedSchema {
   public V2688(int arg0_mb04b1f838c14a372, Schema arg1_mb04b1f838c14a372) {
      super(arg0_mb04b1f838c14a372, arg1_mb04b1f838c14a372);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mf6c2d7e068fdcf57) {
      Map<String, Supplier<TypeTemplate>> local2_1_mf6c2d7e068fdcf57 = super.registerEntities(arg0_mf6c2d7e068fdcf57);
      arg0_mf6c2d7e068fdcf57.register(local2_1_mf6c2d7e068fdcf57, "minecraft:glow_squid", () -> V100.equipment(arg0_mf6c2d7e068fdcf57));
      arg0_mf6c2d7e068fdcf57.register(
         local2_1_mf6c2d7e068fdcf57,
         "minecraft:glow_item_frame",
         arg1_m93b59598629f9616 -> DSL.optionalFields("Item", References.ITEM_STACK.in(arg0_mf6c2d7e068fdcf57))
      );
      return local2_1_mf6c2d7e068fdcf57;
   }
}
