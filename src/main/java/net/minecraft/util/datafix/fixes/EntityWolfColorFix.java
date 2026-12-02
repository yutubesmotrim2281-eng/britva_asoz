package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class EntityWolfColorFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_mcb51e87097eefd68) {
      return arg0_mcb51e87097eefd68.update(DSL.remainderFinder(), this::fixTag);
   }

   public EntityWolfColorFix(Schema arg0_m5b60e21c3e5d6344, boolean arg1_m5b60e21c3e5d6344) {
      super(arg0_m5b60e21c3e5d6344, arg1_m5b60e21c3e5d6344, "EntityWolfColorFix", References.ENTITY, "minecraft:wolf");
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_me381d87166abd34c) {
      return arg0_me381d87166abd34c.update(
         "CollarColor", arg0_mb2ae65fd3e72713b -> arg0_mb2ae65fd3e72713b.createByte((byte)(15 - arg0_mb2ae65fd3e72713b.asInt(0)))
      );
   }
}
