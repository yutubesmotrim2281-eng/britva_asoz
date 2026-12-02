package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3682 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mb1232ec9ef05f931) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb1232ec9ef05f931 = super.registerBlockEntities(arg0_mb1232ec9ef05f931);
      arg0_mb1232ec9ef05f931.register(
         local2_1_mb1232ec9ef05f931, "minecraft:crafter", () -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(arg0_mb1232ec9ef05f931)))
      );
      return local2_1_mb1232ec9ef05f931;
   }

   public V3682(int arg0_m6987eee022072bc2, Schema arg1_m6987eee022072bc2) {
      super(arg0_m6987eee022072bc2, arg1_m6987eee022072bc2);
   }
}
