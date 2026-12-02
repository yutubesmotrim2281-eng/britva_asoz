package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class VillagerDataFix extends NamedEntityFix {
   private static String upgradeData(int arg0_m07191ae1aeaf8ede, int arg1_m07191ae1aeaf8ede) {
      if (arg0_m07191ae1aeaf8ede == 0) {
         if (arg1_m07191ae1aeaf8ede == 2) {
            return "minecraft:fisherman";
         } else if (arg1_m07191ae1aeaf8ede == 3) {
            return "minecraft:shepherd";
         } else {
            return arg1_m07191ae1aeaf8ede == 4 ? "minecraft:fletcher" : "minecraft:farmer";
         }
      } else {
         if (arg0_m07191ae1aeaf8ede == 1) {
            return arg1_m07191ae1aeaf8ede == 2 ? "minecraft:cartographer" : "minecraft:librarian";
         }

         if (arg0_m07191ae1aeaf8ede == 2) {
            return "minecraft:cleric";
         }

         if (arg0_m07191ae1aeaf8ede == 3) {
            if (arg1_m07191ae1aeaf8ede == 2) {
               return "minecraft:weaponsmith";
            } else {
               return arg1_m07191ae1aeaf8ede == 3 ? "minecraft:toolsmith" : "minecraft:armorer";
            }
         } else if (arg0_m07191ae1aeaf8ede == 4) {
            return arg1_m07191ae1aeaf8ede == 2 ? "minecraft:leatherworker" : "minecraft:butcher";
         } else {
            return arg0_m07191ae1aeaf8ede == 5 ? "minecraft:nitwit" : "minecraft:none";
         }
      }
   }

   public VillagerDataFix(Schema arg0_m67e640d8f5ec8e8d, String arg1_m67e640d8f5ec8e8d) {
      super(arg0_m67e640d8f5ec8e8d, false, "Villager profession data fix (" + arg1_m67e640d8f5ec8e8d + ")", References.ENTITY, arg1_m67e640d8f5ec8e8d);
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m691b1c3d6b44411c) {
      Dynamic<?> local2_1_m691b1c3d6b44411c = arg0_m691b1c3d6b44411c.get(DSL.remainderFinder());
      return arg0_m691b1c3d6b44411c.set(
         DSL.remainderFinder(),
         local2_1_m691b1c3d6b44411c.remove("Profession")
            .remove("Career")
            .remove("CareerLevel")
            .set(
               "VillagerData",
               local2_1_m691b1c3d6b44411c.createMap(
                  ImmutableMap.of(
                     local2_1_m691b1c3d6b44411c.createString("type"),
                     local2_1_m691b1c3d6b44411c.createString("minecraft:plains"),
                     local2_1_m691b1c3d6b44411c.createString("profession"),
                     local2_1_m691b1c3d6b44411c.createString(
                        upgradeData(local2_1_m691b1c3d6b44411c.get("Profession").asInt(0), local2_1_m691b1c3d6b44411c.get("Career").asInt(0))
                     ),
                     local2_1_m691b1c3d6b44411c.createString("level"),
                     DataFixUtils.orElse(local2_1_m691b1c3d6b44411c.get("CareerLevel").result(), local2_1_m691b1c3d6b44411c.createInt(1))
                  )
               )
            )
      );
   }
}
