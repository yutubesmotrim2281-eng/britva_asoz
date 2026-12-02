package net.minecraft.world.effect;

import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

class OozingMobEffect extends MobEffect {
   private static final int RADIUS_TO_CHECK_SLIMES = 2;
   public static final int SLIME_SIZE = 2;
   private final ToIntFunction<RandomSource> spawnedCount;

   private void spawnSlimeOffspring(Level arg0_mf2d8dffd843669f8, double arg1_mf2d8dffd843669f8, double arg2_mf2d8dffd843669f8, double arg3_mf2d8dffd843669f8) {
      Slime local8_1_mf2d8dffd843669f8 = EntityType.SLIME.create(arg0_mf2d8dffd843669f8, EntitySpawnReason.TRIGGERED);
      if (local8_1_mf2d8dffd843669f8 != null) {
         local8_1_mf2d8dffd843669f8.setSize(2, true);
         local8_1_mf2d8dffd843669f8.moveTo(
            arg1_mf2d8dffd843669f8, arg2_mf2d8dffd843669f8, arg3_mf2d8dffd843669f8, arg0_mf2d8dffd843669f8.getRandom().nextFloat() * 360.0F, 0.0F
         );
         arg0_mf2d8dffd843669f8.addFreshEntity(local8_1_mf2d8dffd843669f8);
      }
   }

   @Override
   public void onMobRemoved(
      ServerLevel arg0_me64efe68d22aa2a7, LivingEntity arg1_me64efe68d22aa2a7, int arg2_me64efe68d22aa2a7, Entity.RemovalReason arg3_me64efe68d22aa2a7
   ) {
      if (arg3_me64efe68d22aa2a7 == Entity.RemovalReason.KILLED) {
         int local5_1_me64efe68d22aa2a7 = this.spawnedCount.applyAsInt(arg1_me64efe68d22aa2a7.getRandom());
         int local6_2_me64efe68d22aa2a7 = arg0_me64efe68d22aa2a7.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
         int local7_3_me64efe68d22aa2a7 = numberOfSlimesToSpawn(
            local6_2_me64efe68d22aa2a7, OozingMobEffect.NearbySlimes.closeTo(arg1_me64efe68d22aa2a7), local5_1_me64efe68d22aa2a7
         );

         for (int local8_4_me64efe68d22aa2a7 = 0; local8_4_me64efe68d22aa2a7 < local7_3_me64efe68d22aa2a7; local8_4_me64efe68d22aa2a7++) {
            this.spawnSlimeOffspring(
               arg1_me64efe68d22aa2a7.level(), arg1_me64efe68d22aa2a7.getX(), arg1_me64efe68d22aa2a7.getY() + 0.5, arg1_me64efe68d22aa2a7.getZ()
            );
         }
      }
   }

   protected OozingMobEffect(MobEffectCategory arg0_m3c2357b6c5c68974, int arg1_m3c2357b6c5c68974, ToIntFunction<RandomSource> arg2_m3c2357b6c5c68974) {
      super(arg0_m3c2357b6c5c68974, arg1_m3c2357b6c5c68974, ParticleTypes.ITEM_SLIME);
      this.spawnedCount = arg2_m3c2357b6c5c68974;
   }

   @VisibleForTesting
   protected static int numberOfSlimesToSpawn(int arg0_m32e9232a39703ab8, OozingMobEffect.NearbySlimes arg1_m32e9232a39703ab8, int arg2_m32e9232a39703ab8) {
      return arg0_m32e9232a39703ab8 < 1
         ? arg2_m32e9232a39703ab8
         : Mth.clamp(0, arg0_m32e9232a39703ab8 - arg1_m32e9232a39703ab8.count(arg0_m32e9232a39703ab8), arg2_m32e9232a39703ab8);
   }

   @FunctionalInterface
   protected interface NearbySlimes {
      int count(int var1);

      static OozingMobEffect.NearbySlimes closeTo(LivingEntity arg0_mef532cf475ac7e1c) {
         return arg1_m8c41552f0ad0fad8 -> {
            List<Slime> local2_1_m8c41552f0ad0fad8 = new ArrayList<>();
            arg0_mef532cf475ac7e1c.level()
               .getEntities(
                  EntityType.SLIME,
                  arg0_mef532cf475ac7e1c.getBoundingBox().inflate(2.0),
                  arg1_mfa3065ebec3f8bba -> arg1_mfa3065ebec3f8bba != arg0_mef532cf475ac7e1c,
                  local2_1_m8c41552f0ad0fad8,
                  arg1_m8c41552f0ad0fad8
               );
            return local2_1_m8c41552f0ad0fad8.size();
         };
      }
   }
}
