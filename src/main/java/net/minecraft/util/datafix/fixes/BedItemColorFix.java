package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class BedItemColorFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      OpticFinder<Pair<String, String>> local1_1_m2a6587e2314f9255 = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      return this.fixTypeEverywhereTyped(
         "BedItemColorFix",
         this.getInputSchema().getType(References.ITEM_STACK),
         arg1_m9a3eb4bbca5fc47d -> {
            Optional<Pair<String, String>> local2_1_m9a3eb4bbca5fc47d = arg1_m9a3eb4bbca5fc47d.getOptional(local1_1_m2a6587e2314f9255);
            if (local2_1_m9a3eb4bbca5fc47d.isPresent() && Objects.equals(local2_1_m9a3eb4bbca5fc47d.get().getSecond(), "minecraft:bed")) {
               Dynamic<?> local3_2_m9a3eb4bbca5fc47d = arg1_m9a3eb4bbca5fc47d.get(DSL.remainderFinder());
               if (local3_2_m9a3eb4bbca5fc47d.get("Damage").asInt(0) == 0) {
                  return arg1_m9a3eb4bbca5fc47d.set(
                     DSL.remainderFinder(), local3_2_m9a3eb4bbca5fc47d.set("Damage", local3_2_m9a3eb4bbca5fc47d.createShort((short)14))
                  );
               }
            }

            return arg1_m9a3eb4bbca5fc47d;
         }
      );
   }

   public BedItemColorFix(Schema arg0_mc69989ec74b3d854, boolean arg1_mc69989ec74b3d854) {
      super(arg0_mc69989ec74b3d854, arg1_mc69989ec74b3d854);
   }
}
