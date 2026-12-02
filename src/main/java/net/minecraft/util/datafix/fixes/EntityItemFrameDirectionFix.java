package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class EntityItemFrameDirectionFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_mdc07e443bebd7197) {
      return arg0_mdc07e443bebd7197.update(DSL.remainderFinder(), this::fixTag);
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_m75de968414358023) {
      return arg0_m75de968414358023.set("Facing", arg0_m75de968414358023.createByte(direction2dTo3d(arg0_m75de968414358023.get("Facing").asByte((byte)0))));
   }

   public EntityItemFrameDirectionFix(Schema arg0_m1e68c780404d1510, boolean arg1_m1e68c780404d1510) {
      super(arg0_m1e68c780404d1510, arg1_m1e68c780404d1510, "EntityItemFrameDirectionFix", References.ENTITY, "minecraft:item_frame");
   }

   private static byte direction2dTo3d(byte arg0_m1dc8f22a5280ee5c) {
      switch (arg0_m1dc8f22a5280ee5c) {
         case 0:
            return 3;
         case 1:
            return 4;
         case 2:
         default:
            return 2;
         case 3:
            return 5;
      }
   }
}
