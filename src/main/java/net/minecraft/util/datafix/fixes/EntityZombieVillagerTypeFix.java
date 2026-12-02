package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.RandomSource;

public class EntityZombieVillagerTypeFix extends NamedEntityFix {
   private static final int PROFESSION_MAX = 6;

   public EntityZombieVillagerTypeFix(Schema arg0_md50ed540db14db73, boolean arg1_md50ed540db14db73) {
      super(arg0_md50ed540db14db73, arg1_md50ed540db14db73, "EntityZombieVillagerTypeFix", References.ENTITY, "Zombie");
   }

   private int getVillagerProfession(int arg0_m0f18944ed5e628ed) {
      return arg0_m0f18944ed5e628ed >= 0 && arg0_m0f18944ed5e628ed < 6 ? arg0_m0f18944ed5e628ed : -1;
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m657ff936378f9d10) {
      return arg0_m657ff936378f9d10.update(DSL.remainderFinder(), this::fixTag);
   }

   public Dynamic<?> fixTag(Dynamic<?> arg0_m6e9fe280f66c317a) {
      if (arg0_m6e9fe280f66c317a.get("IsVillager").asBoolean(false)) {
         if (arg0_m6e9fe280f66c317a.get("ZombieType").result().isEmpty()) {
            int local2_1_m6e9fe280f66c317a = this.getVillagerProfession(arg0_m6e9fe280f66c317a.get("VillagerProfession").asInt(-1));
            if (local2_1_m6e9fe280f66c317a == -1) {
               local2_1_m6e9fe280f66c317a = this.getVillagerProfession(RandomSource.create().nextInt(6));
            }

            arg0_m6e9fe280f66c317a = arg0_m6e9fe280f66c317a.set("ZombieType", arg0_m6e9fe280f66c317a.createInt(local2_1_m6e9fe280f66c317a));
         }

         arg0_m6e9fe280f66c317a = arg0_m6e9fe280f66c317a.remove("IsVillager");
      }

      return arg0_m6e9fe280f66c317a;
   }
}
