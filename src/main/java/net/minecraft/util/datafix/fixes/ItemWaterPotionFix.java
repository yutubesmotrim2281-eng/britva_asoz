package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemWaterPotionFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_me1fdfcd4c218bc89 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_me1fdfcd4c218bc89 = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_me1fdfcd4c218bc89 = local1_1_me1fdfcd4c218bc89.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemWaterPotionFix",
         local1_1_me1fdfcd4c218bc89,
         arg2_m8b446b1762384ed8 -> {
            Optional<Pair<String, String>> local3_1_m8b446b1762384ed8 = arg2_m8b446b1762384ed8.getOptional(local2_2_me1fdfcd4c218bc89);
            if (local3_1_m8b446b1762384ed8.isPresent()) {
               String local4_2_m8b446b1762384ed8 = local3_1_m8b446b1762384ed8.get().getSecond();
               if ("minecraft:potion".equals(local4_2_m8b446b1762384ed8)
                  || "minecraft:splash_potion".equals(local4_2_m8b446b1762384ed8)
                  || "minecraft:lingering_potion".equals(local4_2_m8b446b1762384ed8)
                  || "minecraft:tipped_arrow".equals(local4_2_m8b446b1762384ed8)) {
                  Typed<?> local5_4_m8b446b1762384ed8 = arg2_m8b446b1762384ed8.getOrCreateTyped(local3_3_me1fdfcd4c218bc89);
                  Dynamic<?> local6_5_m8b446b1762384ed8 = local5_4_m8b446b1762384ed8.get(DSL.remainderFinder());
                  if (local6_5_m8b446b1762384ed8.get("Potion").asString().result().isEmpty()) {
                     local6_5_m8b446b1762384ed8 = local6_5_m8b446b1762384ed8.set("Potion", local6_5_m8b446b1762384ed8.createString("minecraft:water"));
                  }

                  return arg2_m8b446b1762384ed8.set(
                     local3_3_me1fdfcd4c218bc89, local5_4_m8b446b1762384ed8.set(DSL.remainderFinder(), local6_5_m8b446b1762384ed8)
                  );
               }
            }

            return arg2_m8b446b1762384ed8;
         }
      );
   }

   public ItemWaterPotionFix(Schema arg0_m8c5ec482dcde20ab, boolean arg1_m8c5ec482dcde20ab) {
      super(arg0_m8c5ec482dcde20ab, arg1_m8c5ec482dcde20ab);
   }
}
