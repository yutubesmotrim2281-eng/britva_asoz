package net.minecraft.client.renderer;

import britva.client.BritvaClient;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.module.impl.render.CustomWorld;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.shaders.FogShape;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public class FogRenderer {
   private static final int WATER_FOG_DISTANCE = 96;
   private static final List<FogRenderer.MobEffectFogFunction> MOB_EFFECT_FOG = Lists.newArrayList(
      new FogRenderer.BlindnessFogFunction(), new FogRenderer.DarknessFogFunction()
   );
   public static final float BIOME_FOG_TRANSITION_TIME = 5000.0F;
   private static int targetBiomeFog = -1;
   private static int previousBiomeFog = -1;
   private static long biomeChangedTime = -1L;
   private static boolean fogEnabled = true;

   public static FogParameters setupFog(
      Camera arg0_m007eb43cad02920b,
      FogRenderer.FogMode arg1_m007eb43cad02920b,
      Vector4f arg2_m007eb43cad02920b,
      float arg3_m007eb43cad02920b,
      boolean arg4_m007eb43cad02920b,
      float arg5_m007eb43cad02920b,
      boolean arg6_m007eb43cad02920b
   ) {
      OverlayRenderEvent local7_1_m007eb43cad02920b = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.FOG);
      BritvaClient.getInstance().getEventBus().post(local7_1_m007eb43cad02920b);
      if (local7_1_m007eb43cad02920b.isCancelled()) {
         local7_1_m007eb43cad02920b.setCancelled(false);
         return FogParameters.NO_FOG;
      }

      if (!fogEnabled) {
         return FogParameters.NO_FOG;
      }

      FogParameters local8_6_m007eb43cad02920b = arg6_m007eb43cad02920b ? CustomWorld.getCustomFogParameters(arg0_m007eb43cad02920b) : null;
      if (local8_6_m007eb43cad02920b != null) {
         return local8_6_m007eb43cad02920b;
      }

      FogType local9_8_m007eb43cad02920b = arg0_m007eb43cad02920b.getFluidInCamera();
      Entity local10_9_m007eb43cad02920b = arg0_m007eb43cad02920b.getEntity();
      FogRenderer.FogData local11_10_m007eb43cad02920b = new FogRenderer.FogData(arg1_m007eb43cad02920b);
      FogRenderer.MobEffectFogFunction local12_11_m007eb43cad02920b = getPriorityFogFunction(local10_9_m007eb43cad02920b, arg5_m007eb43cad02920b);
      if (local9_8_m007eb43cad02920b == FogType.LAVA) {
         if (local10_9_m007eb43cad02920b.isSpectator()) {
            local11_10_m007eb43cad02920b.start = -8.0F;
            local11_10_m007eb43cad02920b.end = arg3_m007eb43cad02920b * 0.5F;
         } else if (local10_9_m007eb43cad02920b instanceof LivingEntity && ((LivingEntity)local10_9_m007eb43cad02920b).hasEffect(MobEffects.FIRE_RESISTANCE)) {
            local11_10_m007eb43cad02920b.start = 0.0F;
            local11_10_m007eb43cad02920b.end = 5.0F;
         } else {
            local11_10_m007eb43cad02920b.start = 0.25F;
            local11_10_m007eb43cad02920b.end = 1.0F;
         }
      } else if (local9_8_m007eb43cad02920b == FogType.POWDER_SNOW) {
         if (local10_9_m007eb43cad02920b.isSpectator()) {
            local11_10_m007eb43cad02920b.start = -8.0F;
            local11_10_m007eb43cad02920b.end = arg3_m007eb43cad02920b * 0.5F;
         } else {
            local11_10_m007eb43cad02920b.start = 0.0F;
            local11_10_m007eb43cad02920b.end = 2.0F;
         }
      } else if (local12_11_m007eb43cad02920b != null) {
         LivingEntity local13_17_m007eb43cad02920b = (LivingEntity)local10_9_m007eb43cad02920b;
         MobEffectInstance local14_18_m007eb43cad02920b = local13_17_m007eb43cad02920b.getEffect(local12_11_m007eb43cad02920b.getMobEffect());
         if (local14_18_m007eb43cad02920b != null) {
            local12_11_m007eb43cad02920b.setupFog(
               local11_10_m007eb43cad02920b, local13_17_m007eb43cad02920b, local14_18_m007eb43cad02920b, arg3_m007eb43cad02920b, arg5_m007eb43cad02920b
            );
         }
      } else if (local9_8_m007eb43cad02920b == FogType.WATER) {
         local11_10_m007eb43cad02920b.start = -8.0F;
         local11_10_m007eb43cad02920b.end = 96.0F;
         if (local10_9_m007eb43cad02920b instanceof LocalPlayer local13_21_m007eb43cad02920b) {
            local11_10_m007eb43cad02920b.end = local11_10_m007eb43cad02920b.end * Math.max(0.25F, local13_21_m007eb43cad02920b.getWaterVision());
            Holder<Biome> local14_22_m007eb43cad02920b = local13_21_m007eb43cad02920b.level().getBiome(local13_21_m007eb43cad02920b.blockPosition());
            if (local14_22_m007eb43cad02920b.is(BiomeTags.HAS_CLOSER_WATER_FOG)) {
               local11_10_m007eb43cad02920b.end *= 0.85F;
            }
         }

         if (local11_10_m007eb43cad02920b.end > arg3_m007eb43cad02920b) {
            local11_10_m007eb43cad02920b.end = arg3_m007eb43cad02920b;
            local11_10_m007eb43cad02920b.shape = FogShape.CYLINDER;
         }
      } else if (arg4_m007eb43cad02920b) {
         local11_10_m007eb43cad02920b.start = arg3_m007eb43cad02920b * 0.05F;
         local11_10_m007eb43cad02920b.end = Math.min(arg3_m007eb43cad02920b, 192.0F) * 0.5F;
      } else if (arg1_m007eb43cad02920b == FogRenderer.FogMode.FOG_SKY) {
         local11_10_m007eb43cad02920b.start = 0.0F;
         local11_10_m007eb43cad02920b.end = arg3_m007eb43cad02920b;
         local11_10_m007eb43cad02920b.shape = FogShape.CYLINDER;
      } else if (arg1_m007eb43cad02920b == FogRenderer.FogMode.FOG_TERRAIN) {
         float local13_27_m007eb43cad02920b = Mth.clamp(arg3_m007eb43cad02920b / 10.0F, 4.0F, 64.0F);
         local11_10_m007eb43cad02920b.start = arg3_m007eb43cad02920b - local13_27_m007eb43cad02920b;
         local11_10_m007eb43cad02920b.end = arg3_m007eb43cad02920b;
         local11_10_m007eb43cad02920b.shape = FogShape.CYLINDER;
      }

      return new FogParameters(
         local11_10_m007eb43cad02920b.start,
         local11_10_m007eb43cad02920b.end,
         local11_10_m007eb43cad02920b.shape,
         arg2_m007eb43cad02920b.x,
         arg2_m007eb43cad02920b.y,
         arg2_m007eb43cad02920b.z,
         arg2_m007eb43cad02920b.w
      );
   }

   public static Vector4f computeFogColor(
      Camera arg0_m8ba54130ef00db09, float arg1_m8ba54130ef00db09, ClientLevel arg2_m8ba54130ef00db09, int arg3_m8ba54130ef00db09, float arg4_m8ba54130ef00db09
   ) {
      FogType local5_1_m8ba54130ef00db09 = arg0_m8ba54130ef00db09.getFluidInCamera();
      Entity local6_2_m8ba54130ef00db09 = arg0_m8ba54130ef00db09.getEntity();
      float local7_16_m8ba54130ef00db09;
      float local8_17_m8ba54130ef00db09;
      float local9_18_m8ba54130ef00db09;
      if (local5_1_m8ba54130ef00db09 == FogType.WATER) {
         long local10_3_m8ba54130ef00db09 = Util.getMillis();
         int local12_4_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.getBiome(BlockPos.containing(arg0_m8ba54130ef00db09.getPosition()))
            .value()
            .getWaterFogColor();
         if (biomeChangedTime < 0L) {
            targetBiomeFog = local12_4_m8ba54130ef00db09;
            previousBiomeFog = local12_4_m8ba54130ef00db09;
            biomeChangedTime = local10_3_m8ba54130ef00db09;
         }

         int local13_6_m8ba54130ef00db09 = targetBiomeFog >> 16 & 0xFF;
         int local14_7_m8ba54130ef00db09 = targetBiomeFog >> 8 & 0xFF;
         int local15_8_m8ba54130ef00db09 = targetBiomeFog & 0xFF;
         int local16_9_m8ba54130ef00db09 = previousBiomeFog >> 16 & 0xFF;
         int local17_10_m8ba54130ef00db09 = previousBiomeFog >> 8 & 0xFF;
         int local18_11_m8ba54130ef00db09 = previousBiomeFog & 0xFF;
         float local19_12_m8ba54130ef00db09 = Mth.clamp((float)(local10_3_m8ba54130ef00db09 - biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
         float local20_13_m8ba54130ef00db09 = Mth.lerp(local19_12_m8ba54130ef00db09, local16_9_m8ba54130ef00db09, local13_6_m8ba54130ef00db09);
         float local21_14_m8ba54130ef00db09 = Mth.lerp(local19_12_m8ba54130ef00db09, local17_10_m8ba54130ef00db09, local14_7_m8ba54130ef00db09);
         float local22_15_m8ba54130ef00db09 = Mth.lerp(local19_12_m8ba54130ef00db09, local18_11_m8ba54130ef00db09, local15_8_m8ba54130ef00db09);
         local7_16_m8ba54130ef00db09 = local20_13_m8ba54130ef00db09 / 255.0F;
         local8_17_m8ba54130ef00db09 = local21_14_m8ba54130ef00db09 / 255.0F;
         local9_18_m8ba54130ef00db09 = local22_15_m8ba54130ef00db09 / 255.0F;
         if (targetBiomeFog != local12_4_m8ba54130ef00db09) {
            targetBiomeFog = local12_4_m8ba54130ef00db09;
            previousBiomeFog = Mth.floor(local20_13_m8ba54130ef00db09) << 16
               | Mth.floor(local21_14_m8ba54130ef00db09) << 8
               | Mth.floor(local22_15_m8ba54130ef00db09);
            biomeChangedTime = local10_3_m8ba54130ef00db09;
         }
      } else if (local5_1_m8ba54130ef00db09 == FogType.LAVA) {
         local7_16_m8ba54130ef00db09 = 0.6F;
         local8_17_m8ba54130ef00db09 = 0.1F;
         local9_18_m8ba54130ef00db09 = 0.0F;
         biomeChangedTime = -1L;
      } else if (local5_1_m8ba54130ef00db09 == FogType.POWDER_SNOW) {
         local7_16_m8ba54130ef00db09 = 0.623F;
         local8_17_m8ba54130ef00db09 = 0.734F;
         local9_18_m8ba54130ef00db09 = 0.785F;
         biomeChangedTime = -1L;
      } else {
         float local10_29_m8ba54130ef00db09 = 0.25F + 0.75F * arg3_m8ba54130ef00db09 / 32.0F;
         local10_29_m8ba54130ef00db09 = 1.0F - (float)Math.pow(local10_29_m8ba54130ef00db09, 0.25);
         int local11_30_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.getSkyColor(arg0_m8ba54130ef00db09.getPosition(), arg1_m8ba54130ef00db09);
         float local12_31_m8ba54130ef00db09 = ARGB.redFloat(local11_30_m8ba54130ef00db09);
         float local13_32_m8ba54130ef00db09 = ARGB.greenFloat(local11_30_m8ba54130ef00db09);
         float local14_33_m8ba54130ef00db09 = ARGB.blueFloat(local11_30_m8ba54130ef00db09);
         float local15_34_m8ba54130ef00db09 = Mth.clamp(
            Mth.cos(arg2_m8ba54130ef00db09.getTimeOfDay(arg1_m8ba54130ef00db09) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F
         );
         BiomeManager local16_35_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.getBiomeManager();
         Vec3 local17_36_m8ba54130ef00db09 = arg0_m8ba54130ef00db09.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
         Vec3 local18_37_m8ba54130ef00db09 = CubicSampler.gaussianSampleVec3(
            local17_36_m8ba54130ef00db09,
            (arg3_ma3ea2b085a88bf9f, arg4_ma3ea2b085a88bf9f, arg5_ma3ea2b085a88bf9f) -> arg2_m8ba54130ef00db09.effects()
               .getBrightnessDependentFogColor(
                  Vec3.fromRGB24(
                     local16_35_m8ba54130ef00db09.getNoiseBiomeAtQuart(arg3_ma3ea2b085a88bf9f, arg4_ma3ea2b085a88bf9f, arg5_ma3ea2b085a88bf9f)
                        .value()
                        .getFogColor()
                  ),
                  local15_34_m8ba54130ef00db09
               )
         );
         local7_16_m8ba54130ef00db09 = (float)local18_37_m8ba54130ef00db09.x();
         local8_17_m8ba54130ef00db09 = (float)local18_37_m8ba54130ef00db09.y();
         local9_18_m8ba54130ef00db09 = (float)local18_37_m8ba54130ef00db09.z();
         if (arg3_m8ba54130ef00db09 >= 4) {
            float local19_43_m8ba54130ef00db09 = Mth.sin(arg2_m8ba54130ef00db09.getSunAngle(arg1_m8ba54130ef00db09)) > 0.0F ? -1.0F : 1.0F;
            Vector3f local20_44_m8ba54130ef00db09 = new Vector3f(local19_43_m8ba54130ef00db09, 0.0F, 0.0F);
            float local21_45_m8ba54130ef00db09 = arg0_m8ba54130ef00db09.getLookVector().dot(local20_44_m8ba54130ef00db09);
            if (local21_45_m8ba54130ef00db09 < 0.0F) {
               local21_45_m8ba54130ef00db09 = 0.0F;
            }

            if (local21_45_m8ba54130ef00db09 > 0.0F
               && arg2_m8ba54130ef00db09.effects().isSunriseOrSunset(arg2_m8ba54130ef00db09.getTimeOfDay(arg1_m8ba54130ef00db09))) {
               int local22_47_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.effects()
                  .getSunriseOrSunsetColor(arg2_m8ba54130ef00db09.getTimeOfDay(arg1_m8ba54130ef00db09));
               local21_45_m8ba54130ef00db09 *= ARGB.alphaFloat(local22_47_m8ba54130ef00db09);
               local7_16_m8ba54130ef00db09 = local7_16_m8ba54130ef00db09 * (1.0F - local21_45_m8ba54130ef00db09)
                  + ARGB.redFloat(local22_47_m8ba54130ef00db09) * local21_45_m8ba54130ef00db09;
               local8_17_m8ba54130ef00db09 = local8_17_m8ba54130ef00db09 * (1.0F - local21_45_m8ba54130ef00db09)
                  + ARGB.greenFloat(local22_47_m8ba54130ef00db09) * local21_45_m8ba54130ef00db09;
               local9_18_m8ba54130ef00db09 = local9_18_m8ba54130ef00db09 * (1.0F - local21_45_m8ba54130ef00db09)
                  + ARGB.blueFloat(local22_47_m8ba54130ef00db09) * local21_45_m8ba54130ef00db09;
            }
         }

         local7_16_m8ba54130ef00db09 += (local12_31_m8ba54130ef00db09 - local7_16_m8ba54130ef00db09) * local10_29_m8ba54130ef00db09;
         local8_17_m8ba54130ef00db09 += (local13_32_m8ba54130ef00db09 - local8_17_m8ba54130ef00db09) * local10_29_m8ba54130ef00db09;
         local9_18_m8ba54130ef00db09 += (local14_33_m8ba54130ef00db09 - local9_18_m8ba54130ef00db09) * local10_29_m8ba54130ef00db09;
         float local19_49_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.getRainLevel(arg1_m8ba54130ef00db09);
         if (local19_49_m8ba54130ef00db09 > 0.0F) {
            float local20_50_m8ba54130ef00db09 = 1.0F - local19_49_m8ba54130ef00db09 * 0.5F;
            float local21_51_m8ba54130ef00db09 = 1.0F - local19_49_m8ba54130ef00db09 * 0.4F;
            local7_16_m8ba54130ef00db09 *= local20_50_m8ba54130ef00db09;
            local8_17_m8ba54130ef00db09 *= local20_50_m8ba54130ef00db09;
            local9_18_m8ba54130ef00db09 *= local21_51_m8ba54130ef00db09;
         }

         float local20_53_m8ba54130ef00db09 = arg2_m8ba54130ef00db09.getThunderLevel(arg1_m8ba54130ef00db09);
         if (local20_53_m8ba54130ef00db09 > 0.0F) {
            float local21_54_m8ba54130ef00db09 = 1.0F - local20_53_m8ba54130ef00db09 * 0.5F;
            local7_16_m8ba54130ef00db09 *= local21_54_m8ba54130ef00db09;
            local8_17_m8ba54130ef00db09 *= local21_54_m8ba54130ef00db09;
            local9_18_m8ba54130ef00db09 *= local21_54_m8ba54130ef00db09;
         }

         biomeChangedTime = -1L;
      }

      float local10_57_m8ba54130ef00db09 = ((float)arg0_m8ba54130ef00db09.getPosition().y - arg2_m8ba54130ef00db09.getMinY())
         * arg2_m8ba54130ef00db09.getLevelData().getClearColorScale();
      FogRenderer.MobEffectFogFunction local11_58_m8ba54130ef00db09 = getPriorityFogFunction(local6_2_m8ba54130ef00db09, arg1_m8ba54130ef00db09);
      if (local11_58_m8ba54130ef00db09 != null) {
         LivingEntity local12_59_m8ba54130ef00db09 = (LivingEntity)local6_2_m8ba54130ef00db09;
         local10_57_m8ba54130ef00db09 = local11_58_m8ba54130ef00db09.getModifiedVoidDarkness(
            local12_59_m8ba54130ef00db09,
            local12_59_m8ba54130ef00db09.getEffect(local11_58_m8ba54130ef00db09.getMobEffect()),
            local10_57_m8ba54130ef00db09,
            arg1_m8ba54130ef00db09
         );
      }

      if (local10_57_m8ba54130ef00db09 < 1.0F && local5_1_m8ba54130ef00db09 != FogType.LAVA && local5_1_m8ba54130ef00db09 != FogType.POWDER_SNOW) {
         if (local10_57_m8ba54130ef00db09 < 0.0F) {
            local10_57_m8ba54130ef00db09 = 0.0F;
         }

         local10_57_m8ba54130ef00db09 *= local10_57_m8ba54130ef00db09;
         local7_16_m8ba54130ef00db09 *= local10_57_m8ba54130ef00db09;
         local8_17_m8ba54130ef00db09 *= local10_57_m8ba54130ef00db09;
         local9_18_m8ba54130ef00db09 *= local10_57_m8ba54130ef00db09;
      }

      if (arg4_m8ba54130ef00db09 > 0.0F) {
         local7_16_m8ba54130ef00db09 = local7_16_m8ba54130ef00db09 * (1.0F - arg4_m8ba54130ef00db09)
            + local7_16_m8ba54130ef00db09 * 0.7F * arg4_m8ba54130ef00db09;
         local8_17_m8ba54130ef00db09 = local8_17_m8ba54130ef00db09 * (1.0F - arg4_m8ba54130ef00db09)
            + local8_17_m8ba54130ef00db09 * 0.6F * arg4_m8ba54130ef00db09;
         local9_18_m8ba54130ef00db09 = local9_18_m8ba54130ef00db09 * (1.0F - arg4_m8ba54130ef00db09)
            + local9_18_m8ba54130ef00db09 * 0.6F * arg4_m8ba54130ef00db09;
      }

      float local12_64_m8ba54130ef00db09;
      if (local5_1_m8ba54130ef00db09 == FogType.WATER) {
         if (local6_2_m8ba54130ef00db09 instanceof LocalPlayer) {
            local12_64_m8ba54130ef00db09 = ((LocalPlayer)local6_2_m8ba54130ef00db09).getWaterVision();
         } else {
            local12_64_m8ba54130ef00db09 = 1.0F;
         }
      } else if (local6_2_m8ba54130ef00db09 instanceof LivingEntity local13_68_m8ba54130ef00db09
         && local13_68_m8ba54130ef00db09.hasEffect(MobEffects.NIGHT_VISION)
         && !local13_68_m8ba54130ef00db09.hasEffect(MobEffects.DARKNESS)) {
         local12_64_m8ba54130ef00db09 = GameRenderer.getNightVisionScale(local13_68_m8ba54130ef00db09, arg1_m8ba54130ef00db09);
      } else {
         local12_64_m8ba54130ef00db09 = 0.0F;
      }

      if (local7_16_m8ba54130ef00db09 != 0.0F && local8_17_m8ba54130ef00db09 != 0.0F && local9_18_m8ba54130ef00db09 != 0.0F) {
         float local13_72_m8ba54130ef00db09 = Math.min(
            1.0F / local7_16_m8ba54130ef00db09, Math.min(1.0F / local8_17_m8ba54130ef00db09, 1.0F / local9_18_m8ba54130ef00db09)
         );
         local7_16_m8ba54130ef00db09 = local7_16_m8ba54130ef00db09 * (1.0F - local12_64_m8ba54130ef00db09)
            + local7_16_m8ba54130ef00db09 * local13_72_m8ba54130ef00db09 * local12_64_m8ba54130ef00db09;
         local8_17_m8ba54130ef00db09 = local8_17_m8ba54130ef00db09 * (1.0F - local12_64_m8ba54130ef00db09)
            + local8_17_m8ba54130ef00db09 * local13_72_m8ba54130ef00db09 * local12_64_m8ba54130ef00db09;
         local9_18_m8ba54130ef00db09 = local9_18_m8ba54130ef00db09 * (1.0F - local12_64_m8ba54130ef00db09)
            + local9_18_m8ba54130ef00db09 * local13_72_m8ba54130ef00db09 * local12_64_m8ba54130ef00db09;
      }

      return new Vector4f(local7_16_m8ba54130ef00db09, local8_17_m8ba54130ef00db09, local9_18_m8ba54130ef00db09, 1.0F);
   }

   public static FogParameters setupFog(
      Camera arg0_m54b9de8d5d8c7dd9,
      FogRenderer.FogMode arg1_m54b9de8d5d8c7dd9,
      Vector4f arg2_m54b9de8d5d8c7dd9,
      float arg3_m54b9de8d5d8c7dd9,
      boolean arg4_m54b9de8d5d8c7dd9,
      float arg5_m54b9de8d5d8c7dd9
   ) {
      return setupFog(
         arg0_m54b9de8d5d8c7dd9, arg1_m54b9de8d5d8c7dd9, arg2_m54b9de8d5d8c7dd9, arg3_m54b9de8d5d8c7dd9, arg4_m54b9de8d5d8c7dd9, arg5_m54b9de8d5d8c7dd9, true
      );
   }

   public static boolean toggleFog() {
      return fogEnabled = !fogEnabled;
   }

   @Nullable
   private static FogRenderer.MobEffectFogFunction getPriorityFogFunction(Entity arg0_mecaf4c72f78e6471, float arg1_mecaf4c72f78e6471) {
      return arg0_mecaf4c72f78e6471 instanceof LivingEntity local2_1_mecaf4c72f78e6471
         ? MOB_EFFECT_FOG.stream()
            .filter(arg2_m863df8cef2c8b2a6 -> arg2_m863df8cef2c8b2a6.isEnabled(local2_1_mecaf4c72f78e6471, arg1_mecaf4c72f78e6471))
            .findFirst()
            .orElse(null)
         : null;
   }

   @OnlyIn(Dist.CLIENT)
   static class BlindnessFogFunction implements FogRenderer.MobEffectFogFunction {
      @Override
      public Holder<MobEffect> getMobEffect() {
         return MobEffects.BLINDNESS;
      }

      @Override
      public void setupFog(
         FogRenderer.FogData arg0_m95d5a7d030a82d2a,
         LivingEntity arg1_m95d5a7d030a82d2a,
         MobEffectInstance arg2_m95d5a7d030a82d2a,
         float arg3_m95d5a7d030a82d2a,
         float arg4_m95d5a7d030a82d2a
      ) {
         float local6_3_m95d5a7d030a82d2a = arg2_m95d5a7d030a82d2a.isInfiniteDuration()
            ? 5.0F
            : Mth.lerp(Math.min(1.0F, arg2_m95d5a7d030a82d2a.getDuration() / 20.0F), arg3_m95d5a7d030a82d2a, 5.0F);
         if (arg0_m95d5a7d030a82d2a.mode == FogRenderer.FogMode.FOG_SKY) {
            arg0_m95d5a7d030a82d2a.start = 0.0F;
            arg0_m95d5a7d030a82d2a.end = local6_3_m95d5a7d030a82d2a * 0.8F;
         } else if (arg0_m95d5a7d030a82d2a.mode == FogRenderer.FogMode.FOG_TERRAIN) {
            arg0_m95d5a7d030a82d2a.start = local6_3_m95d5a7d030a82d2a * 0.25F;
            arg0_m95d5a7d030a82d2a.end = local6_3_m95d5a7d030a82d2a;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class DarknessFogFunction implements FogRenderer.MobEffectFogFunction {
      @Override
      public void setupFog(
         FogRenderer.FogData arg0_mca97cf8ccb9589dc,
         LivingEntity arg1_mca97cf8ccb9589dc,
         MobEffectInstance arg2_mca97cf8ccb9589dc,
         float arg3_mca97cf8ccb9589dc,
         float arg4_mca97cf8ccb9589dc
      ) {
         float local6_1_mca97cf8ccb9589dc = Mth.lerp(
            arg2_mca97cf8ccb9589dc.getBlendFactor(arg1_mca97cf8ccb9589dc, arg4_mca97cf8ccb9589dc), arg3_mca97cf8ccb9589dc, 15.0F
         );

         arg0_mca97cf8ccb9589dc.start = switch (arg0_mca97cf8ccb9589dc.mode) {
            case FOG_SKY -> 0.0F;
            case FOG_TERRAIN -> local6_1_mca97cf8ccb9589dc * 0.75F;
         };
         arg0_mca97cf8ccb9589dc.end = local6_1_mca97cf8ccb9589dc;
      }

      @Override
      public float getModifiedVoidDarkness(
         LivingEntity arg0_m82b04b7cf03cedd9, MobEffectInstance arg1_m82b04b7cf03cedd9, float arg2_m82b04b7cf03cedd9, float arg3_m82b04b7cf03cedd9
      ) {
         return 1.0F - arg1_m82b04b7cf03cedd9.getBlendFactor(arg0_m82b04b7cf03cedd9, arg3_m82b04b7cf03cedd9);
      }

      @Override
      public Holder<MobEffect> getMobEffect() {
         return MobEffects.DARKNESS;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class FogData {
      public final FogRenderer.FogMode mode;
      public float start;
      public float end;
      public FogShape shape = FogShape.SPHERE;

      public FogData(FogRenderer.FogMode var1) {
         this.mode = var1;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum FogMode {
      FOG_SKY,
      FOG_TERRAIN;
   }

   @OnlyIn(Dist.CLIENT)
   interface MobEffectFogFunction {
      Holder<MobEffect> getMobEffect();

      default boolean isEnabled(LivingEntity arg0_m2ee46afba6d105ee, float arg1_m2ee46afba6d105ee) {
         return arg0_m2ee46afba6d105ee.hasEffect(this.getMobEffect());
      }

      void setupFog(FogRenderer.FogData var1, LivingEntity var2, MobEffectInstance var3, float var4, float var5);

      default float getModifiedVoidDarkness(
         LivingEntity arg0_mb7e47c58fb5b860d, MobEffectInstance arg1_mb7e47c58fb5b860d, float arg2_mb7e47c58fb5b860d, float arg3_mb7e47c58fb5b860d
      ) {
         MobEffectInstance local5_1_mb7e47c58fb5b860d = arg0_mb7e47c58fb5b860d.getEffect(this.getMobEffect());
         if (local5_1_mb7e47c58fb5b860d != null) {
            if (local5_1_mb7e47c58fb5b860d.endsWithin(19)) {
               arg2_mb7e47c58fb5b860d = 1.0F - local5_1_mb7e47c58fb5b860d.getDuration() / 20.0F;
            } else {
               arg2_mb7e47c58fb5b860d = 0.0F;
            }
         }

         return arg2_mb7e47c58fb5b860d;
      }
   }
}
