package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1929 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m38988c4ef655112d) {
      Map<String, Supplier<TypeTemplate>> local2_1_m38988c4ef655112d = super.registerEntities(arg0_m38988c4ef655112d);
      arg0_m38988c4ef655112d.register(
         local2_1_m38988c4ef655112d,
         "minecraft:wandering_trader",
         arg1_ma0d92d65fdbd74b1 -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_m38988c4ef655112d)),
            "Offers",
            DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m38988c4ef655112d))),
            V100.equipment(arg0_m38988c4ef655112d)
         )
      );
      arg0_m38988c4ef655112d.register(
         local2_1_m38988c4ef655112d,
         "minecraft:trader_llama",
         arg1_m7f58ba80eb90d8f7 -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m38988c4ef655112d)),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m38988c4ef655112d),
            "DecorItem",
            References.ITEM_STACK.in(arg0_m38988c4ef655112d),
            V100.equipment(arg0_m38988c4ef655112d)
         )
      );
      return local2_1_m38988c4ef655112d;
   }

   public V1929(int arg0_m5cd57248c22a5593, Schema arg1_m5cd57248c22a5593) {
      super(arg0_m5cd57248c22a5593, arg1_m5cd57248c22a5593);
   }
}
