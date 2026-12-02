package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import net.minecraft.Util;

public class EntityHorseSplitFix extends EntityRenameFix {
   public EntityHorseSplitFix(Schema arg0_m267c532df2ecf8ca, boolean arg1_m267c532df2ecf8ca) {
      super("EntityHorseSplitFix", arg0_m267c532df2ecf8ca, arg1_m267c532df2ecf8ca);
   }

   @Override
   protected Pair<String, Typed<?>> fix(String arg0_mabe5fcbe2f30f538, Typed<?> arg1_mabe5fcbe2f30f538) {
      if (Objects.equals("EntityHorse", arg0_mabe5fcbe2f30f538)) {
         Dynamic<?> local3_1_mabe5fcbe2f30f538 = arg1_mabe5fcbe2f30f538.get(DSL.remainderFinder());
         int local4_2_mabe5fcbe2f30f538 = local3_1_mabe5fcbe2f30f538.get("Type").asInt(0);

         String local5_9_mabe5fcbe2f30f538 = switch (local4_2_mabe5fcbe2f30f538) {
            case 1 -> "Donkey";
            case 2 -> "Mule";
            case 3 -> "ZombieHorse";
            case 4 -> "SkeletonHorse";
            default -> "Horse";
         };
         Type<?> local6_10_mabe5fcbe2f30f538 = this.getOutputSchema().findChoiceType(References.ENTITY).types().get(local5_9_mabe5fcbe2f30f538);
         return Pair.of(
            local5_9_mabe5fcbe2f30f538,
            Util.writeAndReadTypedOrThrow(arg1_mabe5fcbe2f30f538, local6_10_mabe5fcbe2f30f538, arg0_m4864f0af7a6fab23 -> arg0_m4864f0af7a6fab23.remove("Type"))
         );
      } else {
         return Pair.of(arg0_mabe5fcbe2f30f538, arg1_mabe5fcbe2f30f538);
      }
   }
}
