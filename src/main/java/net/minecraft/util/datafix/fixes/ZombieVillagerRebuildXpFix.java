package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.NamedEntityFix;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.fixes.VillagerRebuildLevelAndXpFix;

public class ZombieVillagerRebuildXpFix extends NamedEntityFix {
   @Override
   protected Typed<?> fix(Typed<?> arg0_mf622d383d1326227) {
      return arg0_mf622d383d1326227.update(
         DSL.remainderFinder(),
         arg0_m7d166adc7e583638 -> {
            Optional<Number> local1_1_m7d166adc7e583638 = arg0_m7d166adc7e583638.get("Xp").asNumber().result();
            if (local1_1_m7d166adc7e583638.isEmpty()) {
               int local2_2_m7d166adc7e583638 = arg0_m7d166adc7e583638.get("VillagerData").get("level").asInt(1);
               return arg0_m7d166adc7e583638.set(
                  "Xp", arg0_m7d166adc7e583638.createInt(VillagerRebuildLevelAndXpFix.getMinXpPerLevel(local2_2_m7d166adc7e583638))
               );
            } else {
               return arg0_m7d166adc7e583638;
            }
         }
      );
   }

   public ZombieVillagerRebuildXpFix(Schema arg0_me9c0eee91ee64309, boolean arg1_me9c0eee91ee64309) {
      super(arg0_me9c0eee91ee64309, arg1_me9c0eee91ee64309, "Zombie Villager XP rebuild", References.ENTITY, "minecraft:zombie_villager");
   }
}
