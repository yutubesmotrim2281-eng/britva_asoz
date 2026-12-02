package net.minecraft.util.datafix.fixes;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.function.Supplier;
import net.minecraft.Util;

public class EntityZombieSplitFix extends EntityRenameFix {
   private final Supplier<Type<?>> zombieVillagerType = Suppliers.memoize(() -> this.getOutputSchema().getChoiceType(References.ENTITY, "ZombieVillager"));

   @Override
   protected Pair<String, Typed<?>> fix(String arg0_m3925c25aea5e0dcd, Typed<?> arg1_m3925c25aea5e0dcd) {
      if (!arg0_m3925c25aea5e0dcd.equals("Zombie")) {
         return Pair.of(arg0_m3925c25aea5e0dcd, arg1_m3925c25aea5e0dcd);
      }

      Dynamic<?> local3_2_m3925c25aea5e0dcd = arg1_m3925c25aea5e0dcd.getOptional(DSL.remainderFinder()).orElseThrow();
      int local4_3_m3925c25aea5e0dcd = local3_2_m3925c25aea5e0dcd.get("ZombieType").asInt(0);
      String local5_5_m3925c25aea5e0dcd;
      Typed<?> local6_6_m3925c25aea5e0dcd;
      switch (local4_3_m3925c25aea5e0dcd) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
            local5_5_m3925c25aea5e0dcd = "ZombieVillager";
            local6_6_m3925c25aea5e0dcd = this.changeSchemaToZombieVillager(arg1_m3925c25aea5e0dcd, local4_3_m3925c25aea5e0dcd - 1);
            break;
         case 6:
            local5_5_m3925c25aea5e0dcd = "Husk";
            local6_6_m3925c25aea5e0dcd = arg1_m3925c25aea5e0dcd;
            break;
         default:
            local5_5_m3925c25aea5e0dcd = "Zombie";
            local6_6_m3925c25aea5e0dcd = arg1_m3925c25aea5e0dcd;
      }

      return Pair.of(
         local5_5_m3925c25aea5e0dcd,
         local6_6_m3925c25aea5e0dcd.update(DSL.remainderFinder(), arg0_m789bdc4221327e3f -> arg0_m789bdc4221327e3f.remove("ZombieType"))
      );
   }

   private Typed<?> changeSchemaToZombieVillager(Typed<?> arg0_m5258a14607fe9e88, int arg1_m5258a14607fe9e88) {
      return Util.writeAndReadTypedOrThrow(
         arg0_m5258a14607fe9e88,
         this.zombieVillagerType.get(),
         arg1_m512d2039a4272e55 -> arg1_m512d2039a4272e55.set("Profession", arg1_m512d2039a4272e55.createInt(arg1_m5258a14607fe9e88))
      );
   }

   public EntityZombieSplitFix(Schema arg0_ma5959160644141c4) {
      super("EntityZombieSplitFix", arg0_ma5959160644141c4, true);
   }
}
