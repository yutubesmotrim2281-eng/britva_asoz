package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EntityAttributeBaseValueFix extends NamedEntityFix {
   private final String attributeId;
   private final DoubleUnaryOperator valueFixer;

   private Dynamic<?> fixValue(Dynamic<?> arg0_mde9401a478bc6922) {
      return arg0_mde9401a478bc6922.update(
         "attributes", arg1_mf313867e559e8280 -> arg0_mde9401a478bc6922.createList(arg1_mf313867e559e8280.asStream().map(arg0_m0e34726cc1855fda -> {
            String local2_1_m0e34726cc1855fda = NamespacedSchema.ensureNamespaced(arg0_m0e34726cc1855fda.get("id").asString(""));
            if (!local2_1_m0e34726cc1855fda.equals(this.attributeId)) {
               return arg0_m0e34726cc1855fda;
            }

            double local3_3_m0e34726cc1855fda = arg0_m0e34726cc1855fda.get("base").asDouble(0.0);
            return arg0_m0e34726cc1855fda.set("base", arg0_m0e34726cc1855fda.createDouble(this.valueFixer.applyAsDouble(local3_3_m0e34726cc1855fda)));
         }))
      );
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m03cdbfef1ebcf67e) {
      return arg0_m03cdbfef1ebcf67e.update(DSL.remainderFinder(), this::fixValue);
   }

   public EntityAttributeBaseValueFix(
      Schema arg0_m96f2741519048b0e,
      String arg1_m96f2741519048b0e,
      String arg2_m96f2741519048b0e,
      String arg3_m96f2741519048b0e,
      DoubleUnaryOperator arg4_m96f2741519048b0e
   ) {
      super(arg0_m96f2741519048b0e, false, arg1_m96f2741519048b0e, References.ENTITY, arg2_m96f2741519048b0e);
      this.attributeId = arg3_m96f2741519048b0e;
      this.valueFixer = arg4_m96f2741519048b0e;
   }
}
