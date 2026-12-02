package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import net.minecraft.Util;

public class EntityMinecartIdentifiersFix extends EntityRenameFix {
   @Override
   protected Pair<String, Typed<?>> fix(String arg0_ma0dfff8110aa9065, Typed<?> arg1_ma0dfff8110aa9065) {
      if (!arg0_ma0dfff8110aa9065.equals("Minecart")) {
         return Pair.of(arg0_ma0dfff8110aa9065, arg1_ma0dfff8110aa9065);
      }

      int local3_2_ma0dfff8110aa9065 = arg1_ma0dfff8110aa9065.getOrCreate(DSL.remainderFinder()).get("Type").asInt(0);

      String local4_7_ma0dfff8110aa9065 = switch (local3_2_ma0dfff8110aa9065) {
         case 1 -> "MinecartChest";
         case 2 -> "MinecartFurnace";
         default -> "MinecartRideable";
      };
      Type<?> local5_8_ma0dfff8110aa9065 = this.getOutputSchema().findChoiceType(References.ENTITY).types().get(local4_7_ma0dfff8110aa9065);
      return Pair.of(
         local4_7_ma0dfff8110aa9065,
         Util.writeAndReadTypedOrThrow(arg1_ma0dfff8110aa9065, local5_8_ma0dfff8110aa9065, arg0_m0d6ff72d7b2a2cd7 -> arg0_m0d6ff72d7b2a2cd7.remove("Type"))
      );
   }

   public EntityMinecartIdentifiersFix(Schema arg0_m97a38a2f7b683374) {
      super("EntityMinecartIdentifiersFix", arg0_m97a38a2f7b683374, true);
   }
}
