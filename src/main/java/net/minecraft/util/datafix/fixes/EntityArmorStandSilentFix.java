package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class EntityArmorStandSilentFix extends NamedEntityFix {
   public Dynamic<?> fixTag(Dynamic<?> arg0_m8af551194fd4ae55) {
      return arg0_m8af551194fd4ae55.get("Silent").asBoolean(false) && !arg0_m8af551194fd4ae55.get("Marker").asBoolean(false)
         ? arg0_m8af551194fd4ae55.remove("Silent")
         : arg0_m8af551194fd4ae55;
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m2f69aae8a0d9eead) {
      return arg0_m2f69aae8a0d9eead.update(DSL.remainderFinder(), this::fixTag);
   }

   public EntityArmorStandSilentFix(Schema arg0_m6f1d9ea1898035b5, boolean arg1_m6f1d9ea1898035b5) {
      super(arg0_m6f1d9ea1898035b5, arg1_m6f1d9ea1898035b5, "EntityArmorStandSilentFix", References.ENTITY, "ArmorStand");
   }
}
