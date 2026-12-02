package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3685 extends NamespacedSchema {
   public V3685(int arg0_m160b4f3a4e9694e6, Schema arg1_m160b4f3a4e9694e6) {
      super(arg0_m160b4f3a4e9694e6, arg1_m160b4f3a4e9694e6);
   }

   protected static TypeTemplate abstractArrow(Schema arg0_m940453f64f5a185b) {
      return DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(arg0_m940453f64f5a185b), "item", References.ITEM_STACK.in(arg0_m940453f64f5a185b));
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mfd9ecbb9b7a7e818) {
      Map<String, Supplier<TypeTemplate>> local2_1_mfd9ecbb9b7a7e818 = super.registerEntities(arg0_mfd9ecbb9b7a7e818);
      arg0_mfd9ecbb9b7a7e818.register(local2_1_mfd9ecbb9b7a7e818, "minecraft:trident", () -> abstractArrow(arg0_mfd9ecbb9b7a7e818));
      arg0_mfd9ecbb9b7a7e818.register(local2_1_mfd9ecbb9b7a7e818, "minecraft:spectral_arrow", () -> abstractArrow(arg0_mfd9ecbb9b7a7e818));
      arg0_mfd9ecbb9b7a7e818.register(local2_1_mfd9ecbb9b7a7e818, "minecraft:arrow", () -> abstractArrow(arg0_mfd9ecbb9b7a7e818));
      return local2_1_mfd9ecbb9b7a7e818;
   }
}
