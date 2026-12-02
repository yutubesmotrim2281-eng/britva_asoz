package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class RemoveGolemGossipFix extends NamedEntityFix {
   public RemoveGolemGossipFix(Schema arg0_mfa6f75e510c7ad0d, boolean arg1_mfa6f75e510c7ad0d) {
      super(arg0_mfa6f75e510c7ad0d, arg1_mfa6f75e510c7ad0d, "Remove Golem Gossip Fix", References.ENTITY, "minecraft:villager");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m6c684261df0085d7) {
      return arg0_m6c684261df0085d7.update(DSL.remainderFinder(), RemoveGolemGossipFix::fixValue);
   }

   private static Dynamic<?> fixValue(Dynamic<?> arg0_m0ba290d7007a663c) {
      return arg0_m0ba290d7007a663c.update(
         "Gossips",
         arg1_mcb2f8911256666a4 -> arg0_m0ba290d7007a663c.createList(
            arg1_mcb2f8911256666a4.asStream().filter(arg0_m7301a7ec3e09ba8f -> !arg0_m7301a7ec3e09ba8f.get("Type").asString("").equals("golem"))
         )
      );
   }
}
