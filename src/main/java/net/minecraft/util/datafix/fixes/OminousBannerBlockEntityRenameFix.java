package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

public class OminousBannerBlockEntityRenameFix extends NamedEntityFix {
   public OminousBannerBlockEntityRenameFix(Schema arg0_mcc15aa4679aceb71, boolean arg1_mcc15aa4679aceb71) {
      super(arg0_mcc15aa4679aceb71, arg1_mcc15aa4679aceb71, "OminousBannerBlockEntityRenameFix", References.BLOCK_ENTITY, "minecraft:banner");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_mdd72adbf8443cbaf) {
      return arg0_mdd72adbf8443cbaf.update(DSL.remainderFinder(), this::fixTag);
   }

   private Dynamic<?> fixTag(Dynamic<?> arg0_m5faf833f9e036c84) {
      Optional<String> local2_1_m5faf833f9e036c84 = arg0_m5faf833f9e036c84.get("CustomName").asString().result();
      if (local2_1_m5faf833f9e036c84.isPresent()) {
         String local3_2_m5faf833f9e036c84 = local2_1_m5faf833f9e036c84.get();
         local3_2_m5faf833f9e036c84 = local3_2_m5faf833f9e036c84.replace(
            "\"translate\":\"block.minecraft.illager_banner\"", "\"translate\":\"block.minecraft.ominous_banner\""
         );
         return arg0_m5faf833f9e036c84.set("CustomName", arg0_m5faf833f9e036c84.createString(local3_2_m5faf833f9e036c84));
      } else {
         return arg0_m5faf833f9e036c84;
      }
   }
}
