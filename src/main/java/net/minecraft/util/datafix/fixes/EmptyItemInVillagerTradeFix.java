package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EmptyItemInVillagerTradeFix extends DataFix {
   public EmptyItemInVillagerTradeFix(Schema arg0_m9527e04c5af05c2e) {
      super(arg0_m9527e04c5af05c2e, false);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m37819aa1bebddf8e = this.getInputSchema().getType(References.VILLAGER_TRADE);
      return this.writeFixAndRead(
         "EmptyItemInVillagerTradeFix",
         local1_1_m37819aa1bebddf8e,
         local1_1_m37819aa1bebddf8e,
         arg0_mdda76413fd50d670 -> {
            Dynamic<?> local1_1_mdda76413fd50d670 = arg0_mdda76413fd50d670.get("buyB").orElseEmptyMap();
            String local2_2_mdda76413fd50d670 = NamespacedSchema.ensureNamespaced(local1_1_mdda76413fd50d670.get("id").asString("minecraft:air"));
            int local3_3_mdda76413fd50d670 = local1_1_mdda76413fd50d670.get("count").asInt(0);
            return !local2_2_mdda76413fd50d670.equals("minecraft:air") && local3_3_mdda76413fd50d670 != 0
               ? arg0_mdda76413fd50d670
               : arg0_mdda76413fd50d670.remove("buyB");
         }
      );
   }
}
