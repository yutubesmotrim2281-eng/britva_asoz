package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;

public class WeaponSmithChestLootTableFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_mbd41c247c44e87ff) {
      return arg0_mbd41c247c44e87ff.update(
         DSL.remainderFinder(),
         arg0_m8b16c02de4f54eb1 -> {
            String local1_1_m8b16c02de4f54eb1 = arg0_m8b16c02de4f54eb1.get("LootTable").asString("");
            return local1_1_m8b16c02de4f54eb1.equals("minecraft:chests/village_blacksmith")
               ? arg0_m8b16c02de4f54eb1.set("LootTable", arg0_m8b16c02de4f54eb1.createString("minecraft:chests/village/village_weaponsmith"))
               : arg0_m8b16c02de4f54eb1;
         }
      );
   }

   public WeaponSmithChestLootTableFix(Schema arg0_m47b13066b2db03d8, boolean arg1_m47b13066b2db03d8) {
      super(arg0_m47b13066b2db03d8, arg1_m47b13066b2db03d8, "WeaponSmithChestLootTableFix", References.BLOCK_ENTITY, "minecraft:chest");
   }
}
