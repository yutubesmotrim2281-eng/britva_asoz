package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.ComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EntityCustomNameToComponentFix extends DataFix {
   public EntityCustomNameToComponentFix(Schema arg0_m06fad8d2bf0e90e1, boolean arg1_m06fad8d2bf0e90e1) {
      super(arg0_m06fad8d2bf0e90e1, arg1_m06fad8d2bf0e90e1);
   }

   @Override
   public TypeRewriteRule makeRule() {
      OpticFinder<String> local1_1_mda6b06b9ad989fbc = DSL.fieldFinder("id", NamespacedSchema.namespacedString());
      return this.fixTypeEverywhereTyped(
         "EntityCustomNameToComponentFix",
         this.getInputSchema().getType(References.ENTITY),
         arg1_m620d10e30fb59510 -> arg1_m620d10e30fb59510.update(
            DSL.remainderFinder(),
            arg2_mf9138f8e10fa74e1 -> {
               Optional<String> local3_1_mf9138f8e10fa74e1 = arg1_m620d10e30fb59510.getOptional(local1_1_mda6b06b9ad989fbc);
               return local3_1_mf9138f8e10fa74e1.isPresent() && Objects.equals(local3_1_mf9138f8e10fa74e1.get(), "minecraft:commandblock_minecart")
                  ? arg2_mf9138f8e10fa74e1
                  : fixTagCustomName(arg2_mf9138f8e10fa74e1);
            }
         )
      );
   }

   public static Dynamic<?> fixTagCustomName(Dynamic<?> arg0_m6f3f4a114d742d58) {
      String local1_1_m6f3f4a114d742d58 = arg0_m6f3f4a114d742d58.get("CustomName").asString("");
      return local1_1_m6f3f4a114d742d58.isEmpty()
         ? arg0_m6f3f4a114d742d58.remove("CustomName")
         : arg0_m6f3f4a114d742d58.set("CustomName", ComponentDataFixUtils.createPlainTextComponent(arg0_m6f3f4a114d742d58.getOps(), local1_1_m6f3f4a114d742d58));
   }
}
