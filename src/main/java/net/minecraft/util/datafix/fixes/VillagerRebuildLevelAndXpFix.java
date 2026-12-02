package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.Mth;

public class VillagerRebuildLevelAndXpFix extends DataFix {
   private static final int TRADES_PER_LEVEL = 2;
   private static final int[] LEVEL_XP_THRESHOLDS = new int[]{0, 10, 50, 100, 150};

   public static int getMinXpPerLevel(int arg0_md7b645728fff5875) {
      return LEVEL_XP_THRESHOLDS[Mth.clamp(arg0_md7b645728fff5875 - 1, 0, LEVEL_XP_THRESHOLDS.length - 1)];
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mabb8ada8263cbfdc = this.getInputSchema().getChoiceType(References.ENTITY, "minecraft:villager");
      OpticFinder<?> local2_2_mabb8ada8263cbfdc = DSL.namedChoice("minecraft:villager", local1_1_mabb8ada8263cbfdc);
      OpticFinder<?> local3_3_mabb8ada8263cbfdc = local1_1_mabb8ada8263cbfdc.findField("Offers");
      Type<?> local4_4_mabb8ada8263cbfdc = local3_3_mabb8ada8263cbfdc.type();
      OpticFinder<?> local5_5_mabb8ada8263cbfdc = local4_4_mabb8ada8263cbfdc.findField("Recipes");
      ListType<?> local6_6_mabb8ada8263cbfdc = (ListType<?>)local5_5_mabb8ada8263cbfdc.type();
      OpticFinder<?> local7_7_mabb8ada8263cbfdc = local6_6_mabb8ada8263cbfdc.getElement().finder();
      return this.fixTypeEverywhereTyped(
         "Villager level and xp rebuild",
         this.getInputSchema().getType(References.ENTITY),
         arg5_m052c58eb1f43b538 -> arg5_m052c58eb1f43b538.updateTyped(
            local2_2_mabb8ada8263cbfdc,
            local1_1_mabb8ada8263cbfdc,
            arg3_m3f50b1fe31fc1090 -> {
               Dynamic<?> local4_1_m3f50b1fe31fc1090 = arg3_m3f50b1fe31fc1090.get(DSL.remainderFinder());
               int local5_2_m3f50b1fe31fc1090 = local4_1_m3f50b1fe31fc1090.get("VillagerData").get("level").asInt(0);
               Typed<?> local6_3_m3f50b1fe31fc1090 = arg3_m3f50b1fe31fc1090;
               if (local5_2_m3f50b1fe31fc1090 == 0 || local5_2_m3f50b1fe31fc1090 == 1) {
                  int local7_5_m3f50b1fe31fc1090 = arg3_m3f50b1fe31fc1090.getOptionalTyped(local3_3_mabb8ada8263cbfdc)
                     .flatMap(arg1_m8fb015db462b0126 -> arg1_m8fb015db462b0126.getOptionalTyped(local5_5_mabb8ada8263cbfdc))
                     .map(arg1_m409224d4c065c9d0 -> arg1_m409224d4c065c9d0.getAllTyped(local7_7_mabb8ada8263cbfdc).size())
                     .orElse(0);
                  local5_2_m3f50b1fe31fc1090 = Mth.clamp(local7_5_m3f50b1fe31fc1090 / 2, 1, 5);
                  if (local5_2_m3f50b1fe31fc1090 > 1) {
                     local6_3_m3f50b1fe31fc1090 = addLevel(arg3_m3f50b1fe31fc1090, local5_2_m3f50b1fe31fc1090);
                  }
               }

               Optional<Number> local7_7_m3f50b1fe31fc1090 = local4_1_m3f50b1fe31fc1090.get("Xp").asNumber().result();
               if (local7_7_m3f50b1fe31fc1090.isEmpty()) {
                  local6_3_m3f50b1fe31fc1090 = addXpFromLevel(local6_3_m3f50b1fe31fc1090, local5_2_m3f50b1fe31fc1090);
               }

               return local6_3_m3f50b1fe31fc1090;
            }
         )
      );
   }

   private static Typed<?> addLevel(Typed<?> arg0_me75080e2e9d1fd7c, int arg1_me75080e2e9d1fd7c) {
      return arg0_me75080e2e9d1fd7c.update(
         DSL.remainderFinder(),
         arg1_m51176fc33754c3da -> arg1_m51176fc33754c3da.update(
            "VillagerData", arg1_maf92c75d4c45902b -> arg1_maf92c75d4c45902b.set("level", arg1_maf92c75d4c45902b.createInt(arg1_me75080e2e9d1fd7c))
         )
      );
   }

   public VillagerRebuildLevelAndXpFix(Schema arg0_m797ffe622f6bf165, boolean arg1_m797ffe622f6bf165) {
      super(arg0_m797ffe622f6bf165, arg1_m797ffe622f6bf165);
   }

   private static Typed<?> addXpFromLevel(Typed<?> arg0_m93db69a74265846c, int arg1_m93db69a74265846c) {
      int local2_1_m93db69a74265846c = getMinXpPerLevel(arg1_m93db69a74265846c);
      return arg0_m93db69a74265846c.update(
         DSL.remainderFinder(), arg1_m85c3699c2dabeb90 -> arg1_m85c3699c2dabeb90.set("Xp", arg1_m85c3699c2dabeb90.createInt(local2_1_m93db69a74265846c))
      );
   }
}
