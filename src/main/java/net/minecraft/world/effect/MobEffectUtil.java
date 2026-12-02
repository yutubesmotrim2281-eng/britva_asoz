package net.minecraft.world.effect;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class MobEffectUtil {
   public static Component formatDuration(MobEffectInstance arg0_m6317257f52825bb5, float arg1_m6317257f52825bb5, float arg2_m6317257f52825bb5) {
      if (arg0_m6317257f52825bb5.isInfiniteDuration()) {
         return Component.translatable("effect.duration.infinite");
      }

      int local3_2_m6317257f52825bb5 = Mth.floor(arg0_m6317257f52825bb5.getDuration() * arg1_m6317257f52825bb5);
      return Component.literal(StringUtil.formatTickDuration(local3_2_m6317257f52825bb5, arg2_m6317257f52825bb5));
   }

   public static int getDigSpeedAmplification(LivingEntity arg0_mb6dfbbfdcdffbdad) {
      int local1_1_mb6dfbbfdcdffbdad = 0;
      int local2_2_mb6dfbbfdcdffbdad = 0;
      if (arg0_mb6dfbbfdcdffbdad.hasEffect(MobEffects.DIG_SPEED)) {
         local1_1_mb6dfbbfdcdffbdad = arg0_mb6dfbbfdcdffbdad.getEffect(MobEffects.DIG_SPEED).getAmplifier();
      }

      if (arg0_mb6dfbbfdcdffbdad.hasEffect(MobEffects.CONDUIT_POWER)) {
         local2_2_mb6dfbbfdcdffbdad = arg0_mb6dfbbfdcdffbdad.getEffect(MobEffects.CONDUIT_POWER).getAmplifier();
      }

      return Math.max(local1_1_mb6dfbbfdcdffbdad, local2_2_mb6dfbbfdcdffbdad);
   }

   public static boolean hasWaterBreathing(LivingEntity arg0_m1dde37249c177256) {
      return arg0_m1dde37249c177256.hasEffect(MobEffects.WATER_BREATHING) || arg0_m1dde37249c177256.hasEffect(MobEffects.CONDUIT_POWER);
   }

   public static List<ServerPlayer> addEffectToPlayersAround(
      ServerLevel arg0_m4f8544af456af2c2,
      @Nullable Entity arg1_m4f8544af456af2c2,
      Vec3 arg2_m4f8544af456af2c2,
      double arg3_m4f8544af456af2c2,
      MobEffectInstance arg4_m4f8544af456af2c2,
      int arg5_m4f8544af456af2c2
   ) {
      Holder<MobEffect> local7_1_m4f8544af456af2c2 = arg4_m4f8544af456af2c2.getEffect();
      List<ServerPlayer> local8_2_m4f8544af456af2c2 = arg0_m4f8544af456af2c2.getPlayers(
         arg6_m9501d86d60d2f043 -> arg6_m9501d86d60d2f043.gameMode.isSurvival()
            && (arg1_m4f8544af456af2c2 == null || !arg1_m4f8544af456af2c2.isAlliedTo(arg6_m9501d86d60d2f043))
            && arg2_m4f8544af456af2c2.closerThan(arg6_m9501d86d60d2f043.position(), arg3_m4f8544af456af2c2)
            && (
               !arg6_m9501d86d60d2f043.hasEffect(local7_1_m4f8544af456af2c2)
                  || arg6_m9501d86d60d2f043.getEffect(local7_1_m4f8544af456af2c2).getAmplifier() < arg4_m4f8544af456af2c2.getAmplifier()
                  || arg6_m9501d86d60d2f043.getEffect(local7_1_m4f8544af456af2c2).endsWithin(arg5_m4f8544af456af2c2 - 1)
            )
      );
      local8_2_m4f8544af456af2c2.forEach(
         arg2_mc0f469777782b501 -> arg2_mc0f469777782b501.addEffect(new MobEffectInstance(arg4_m4f8544af456af2c2), arg1_m4f8544af456af2c2)
      );
      return local8_2_m4f8544af456af2c2;
   }

   public static boolean hasDigSpeed(LivingEntity arg0_m57532f64a6913c8f) {
      return arg0_m57532f64a6913c8f.hasEffect(MobEffects.DIG_SPEED) || arg0_m57532f64a6913c8f.hasEffect(MobEffects.CONDUIT_POWER);
   }
}
