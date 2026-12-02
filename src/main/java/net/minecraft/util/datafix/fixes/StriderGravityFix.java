package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;

public class StriderGravityFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_m1e9cf1486e3d15a5) {
      return arg0_m1e9cf1486e3d15a5.update(DSL.remainderFinder(), this::fixTag);
   }

   public StriderGravityFix(Schema arg0_m5107dba5e1f12513, boolean arg1_m5107dba5e1f12513) {
      super(arg0_m5107dba5e1f12513, arg1_m5107dba5e1f12513, "StriderGravityFix", References.ENTITY, "minecraft:strider");
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_m3afcd4a7dbb69b8a) {
      return arg0_m3afcd4a7dbb69b8a.get("NoGravity").asBoolean(false)
         ? arg0_m3afcd4a7dbb69b8a.set("NoGravity", arg0_m3afcd4a7dbb69b8a.createBoolean(false))
         : arg0_m3afcd4a7dbb69b8a;
   }
}
