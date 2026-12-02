package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class RedstoneWireConnectionsFix extends DataFix {
   private <T> Dynamic<T> updateRedstoneConnections(Dynamic<T> arg0_m4391c84863c7dcbe) {
      boolean local2_1_m4391c84863c7dcbe = arg0_m4391c84863c7dcbe.get("Name").asString().result().filter("minecraft:redstone_wire"::equals).isPresent();
      return !local2_1_m4391c84863c7dcbe
         ? arg0_m4391c84863c7dcbe
         : arg0_m4391c84863c7dcbe.update(
            "Properties",
            arg0_m07f95af2358fbec0 -> {
               String local1_1_m07f95af2358fbec0 = arg0_m07f95af2358fbec0.get("east").asString("none");
               String local2_2_m07f95af2358fbec0 = arg0_m07f95af2358fbec0.get("west").asString("none");
               String local3_3_m07f95af2358fbec0 = arg0_m07f95af2358fbec0.get("north").asString("none");
               String local4_4_m07f95af2358fbec0 = arg0_m07f95af2358fbec0.get("south").asString("none");
               boolean local5_8_m07f95af2358fbec0 = isConnected(local1_1_m07f95af2358fbec0) || isConnected(local2_2_m07f95af2358fbec0);
               boolean local6_12_m07f95af2358fbec0 = isConnected(local3_3_m07f95af2358fbec0) || isConnected(local4_4_m07f95af2358fbec0);
               String local7_15_m07f95af2358fbec0 = !isConnected(local1_1_m07f95af2358fbec0) && !local6_12_m07f95af2358fbec0
                  ? "side"
                  : local1_1_m07f95af2358fbec0;
               String local8_18_m07f95af2358fbec0 = !isConnected(local2_2_m07f95af2358fbec0) && !local6_12_m07f95af2358fbec0
                  ? "side"
                  : local2_2_m07f95af2358fbec0;
               String local9_21_m07f95af2358fbec0 = !isConnected(local3_3_m07f95af2358fbec0) && !local5_8_m07f95af2358fbec0
                  ? "side"
                  : local3_3_m07f95af2358fbec0;
               String local10_24_m07f95af2358fbec0 = !isConnected(local4_4_m07f95af2358fbec0) && !local5_8_m07f95af2358fbec0
                  ? "side"
                  : local4_4_m07f95af2358fbec0;
               return arg0_m07f95af2358fbec0.update("east", arg1_mf86b39dea71e4f59 -> arg1_mf86b39dea71e4f59.createString(local7_15_m07f95af2358fbec0))
                  .update("west", arg1_mc41afd58c49f5781 -> arg1_mc41afd58c49f5781.createString(local8_18_m07f95af2358fbec0))
                  .update("north", arg1_m55d6572bd37b2742 -> arg1_m55d6572bd37b2742.createString(local9_21_m07f95af2358fbec0))
                  .update("south", arg1_m606f74678dc04cdf -> arg1_m606f74678dc04cdf.createString(local10_24_m07f95af2358fbec0));
            }
         );
   }

   private static boolean isConnected(String arg0_m6262a9e616f08328) {
      return !"none".equals(arg0_m6262a9e616f08328);
   }

   public RedstoneWireConnectionsFix(Schema arg0_m29ad6ec52a24c16c) {
      super(arg0_m29ad6ec52a24c16c, false);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Schema local1_1_m771c726b63efffe5 = this.getInputSchema();
      return this.fixTypeEverywhereTyped(
         "RedstoneConnectionsFix",
         local1_1_m771c726b63efffe5.getType(References.BLOCK_STATE),
         arg0_md786120f7c040f55 -> arg0_md786120f7c040f55.update(DSL.remainderFinder(), this::updateRedstoneConnections)
      );
   }
}
