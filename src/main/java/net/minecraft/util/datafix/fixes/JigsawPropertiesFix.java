package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class JigsawPropertiesFix extends NamedEntityFix {
   public JigsawPropertiesFix(Schema arg0_m15cb83f858cb31b9, boolean arg1_m15cb83f858cb31b9) {
      super(arg0_m15cb83f858cb31b9, arg1_m15cb83f858cb31b9, "JigsawPropertiesFix", References.BLOCK_ENTITY, "minecraft:jigsaw");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m27f4fd269e434fc8) {
      return arg0_m27f4fd269e434fc8.update(DSL.remainderFinder(), JigsawPropertiesFix::fixTag);
   }

   private static Dynamic<?> fixTag(Dynamic<?> arg0_m03df3852567ed050) {
      String local1_1_m03df3852567ed050 = arg0_m03df3852567ed050.get("attachement_type").asString("minecraft:empty");
      String local2_2_m03df3852567ed050 = arg0_m03df3852567ed050.get("target_pool").asString("minecraft:empty");
      return arg0_m03df3852567ed050.set("name", arg0_m03df3852567ed050.createString(local1_1_m03df3852567ed050))
         .set("target", arg0_m03df3852567ed050.createString(local1_1_m03df3852567ed050))
         .remove("attachement_type")
         .set("pool", arg0_m03df3852567ed050.createString(local2_2_m03df3852567ed050))
         .remove("target_pool");
   }
}
