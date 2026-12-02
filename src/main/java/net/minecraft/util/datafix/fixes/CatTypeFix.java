package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class CatTypeFix extends NamedEntityFix {
   public Dynamic<?> fixTag(Dynamic<?> arg0_m11e56b85024c836e) {
      return arg0_m11e56b85024c836e.get("CatType").asInt(0) == 9
         ? arg0_m11e56b85024c836e.set("CatType", arg0_m11e56b85024c836e.createInt(10))
         : arg0_m11e56b85024c836e;
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_meb21ad8633fb1e8b) {
      return arg0_meb21ad8633fb1e8b.update(DSL.remainderFinder(), this::fixTag);
   }

   public CatTypeFix(Schema arg0_m83bbcf0989b5b132, boolean arg1_m83bbcf0989b5b132) {
      super(arg0_m83bbcf0989b5b132, arg1_m83bbcf0989b5b132, "CatTypeFix", References.ENTITY, "minecraft:cat");
   }
}
