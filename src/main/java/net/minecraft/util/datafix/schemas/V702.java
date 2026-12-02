package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V702 extends Schema {
   public V702(int arg0_m8d79173c770aece2, Schema arg1_m8d79173c770aece2) {
      super(arg0_m8d79173c770aece2, arg1_m8d79173c770aece2);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mda86599a9a222ed6) {
      Map<String, Supplier<TypeTemplate>> local2_1_mda86599a9a222ed6 = super.registerEntities(arg0_mda86599a9a222ed6);
      arg0_mda86599a9a222ed6.register(
         local2_1_mda86599a9a222ed6,
         "ZombieVillager",
         arg1_maca0ef61b864de00 -> DSL.optionalFields(
            "Offers", DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_mda86599a9a222ed6))), V100.equipment(arg0_mda86599a9a222ed6)
         )
      );
      arg0_mda86599a9a222ed6.register(local2_1_mda86599a9a222ed6, "Husk", () -> V100.equipment(arg0_mda86599a9a222ed6));
      return local2_1_mda86599a9a222ed6;
   }
}
