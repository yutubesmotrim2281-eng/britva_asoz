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
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemStackMapIdFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m888ecb326d61d710 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m888ecb326d61d710 = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_m888ecb326d61d710 = local1_1_m888ecb326d61d710.findField("tag");
      return this.fixTypeEverywhereTyped(
         "ItemInstanceMapIdFix",
         local1_1_m888ecb326d61d710,
         arg2_mc53df46739752769 -> {
            Optional<Pair<String, String>> local3_1_mc53df46739752769 = arg2_mc53df46739752769.getOptional(local2_2_m888ecb326d61d710);
            if (local3_1_mc53df46739752769.isPresent() && Objects.equals(local3_1_mc53df46739752769.get().getSecond(), "minecraft:filled_map")) {
               Dynamic<?> local4_2_mc53df46739752769 = arg2_mc53df46739752769.get(DSL.remainderFinder());
               Typed<?> local5_3_mc53df46739752769 = arg2_mc53df46739752769.getOrCreateTyped(local3_3_m888ecb326d61d710);
               Dynamic<?> local6_4_mc53df46739752769 = local5_3_mc53df46739752769.get(DSL.remainderFinder());
               local6_4_mc53df46739752769 = local6_4_mc53df46739752769.set(
                  "map", local6_4_mc53df46739752769.createInt(local4_2_mc53df46739752769.get("Damage").asInt(0))
               );
               return arg2_mc53df46739752769.set(local3_3_m888ecb326d61d710, local5_3_mc53df46739752769.set(DSL.remainderFinder(), local6_4_mc53df46739752769));
            } else {
               return arg2_mc53df46739752769;
            }
         }
      );
   }

   public ItemStackMapIdFix(Schema arg0_m09d2a3b761f62205, boolean arg1_m09d2a3b761f62205) {
      super(arg0_m09d2a3b761f62205, arg1_m09d2a3b761f62205);
   }
}
