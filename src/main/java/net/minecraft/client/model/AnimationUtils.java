package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnimationUtils {
   public static void animateZombieArms(
      ModelPart arg0_md1e336c401e79dbb,
      ModelPart arg1_md1e336c401e79dbb,
      boolean arg2_md1e336c401e79dbb,
      float arg3_md1e336c401e79dbb,
      float arg4_md1e336c401e79dbb
   ) {
      float local5_1_md1e336c401e79dbb = Mth.sin(arg3_md1e336c401e79dbb * (float) Math.PI);
      float local6_2_md1e336c401e79dbb = Mth.sin((1.0F - (1.0F - arg3_md1e336c401e79dbb) * (1.0F - arg3_md1e336c401e79dbb)) * (float) Math.PI);
      arg1_md1e336c401e79dbb.zRot = 0.0F;
      arg0_md1e336c401e79dbb.zRot = 0.0F;
      arg1_md1e336c401e79dbb.yRot = -(0.1F - local5_1_md1e336c401e79dbb * 0.6F);
      arg0_md1e336c401e79dbb.yRot = 0.1F - local5_1_md1e336c401e79dbb * 0.6F;
      float local7_5_md1e336c401e79dbb = (float) -Math.PI / (arg2_md1e336c401e79dbb ? 1.5F : 2.25F);
      arg1_md1e336c401e79dbb.xRot = local7_5_md1e336c401e79dbb;
      arg0_md1e336c401e79dbb.xRot = local7_5_md1e336c401e79dbb;
      arg1_md1e336c401e79dbb.xRot += local5_1_md1e336c401e79dbb * 1.2F - local6_2_md1e336c401e79dbb * 0.4F;
      arg0_md1e336c401e79dbb.xRot += local5_1_md1e336c401e79dbb * 1.2F - local6_2_md1e336c401e79dbb * 0.4F;
      bobArms(arg1_md1e336c401e79dbb, arg0_md1e336c401e79dbb, arg4_md1e336c401e79dbb);
   }

   public static void swingWeaponDown(
      ModelPart arg0_m7fb0046f4834215e,
      ModelPart arg1_m7fb0046f4834215e,
      HumanoidArm arg2_m7fb0046f4834215e,
      float arg3_m7fb0046f4834215e,
      float arg4_m7fb0046f4834215e
   ) {
      float local5_1_m7fb0046f4834215e = Mth.sin(arg3_m7fb0046f4834215e * (float) Math.PI);
      float local6_2_m7fb0046f4834215e = Mth.sin((1.0F - (1.0F - arg3_m7fb0046f4834215e) * (1.0F - arg3_m7fb0046f4834215e)) * (float) Math.PI);
      arg0_m7fb0046f4834215e.zRot = 0.0F;
      arg1_m7fb0046f4834215e.zRot = 0.0F;
      arg0_m7fb0046f4834215e.yRot = (float) (Math.PI / 20);
      arg1_m7fb0046f4834215e.yRot = (float) (-Math.PI / 20);
      if (arg2_m7fb0046f4834215e == HumanoidArm.RIGHT) {
         arg0_m7fb0046f4834215e.xRot = -1.8849558F + Mth.cos(arg4_m7fb0046f4834215e * 0.09F) * 0.15F;
         arg1_m7fb0046f4834215e.xRot = -0.0F + Mth.cos(arg4_m7fb0046f4834215e * 0.19F) * 0.5F;
         arg0_m7fb0046f4834215e.xRot += local5_1_m7fb0046f4834215e * 2.2F - local6_2_m7fb0046f4834215e * 0.4F;
         arg1_m7fb0046f4834215e.xRot += local5_1_m7fb0046f4834215e * 1.2F - local6_2_m7fb0046f4834215e * 0.4F;
      } else {
         arg0_m7fb0046f4834215e.xRot = -0.0F + Mth.cos(arg4_m7fb0046f4834215e * 0.19F) * 0.5F;
         arg1_m7fb0046f4834215e.xRot = -1.8849558F + Mth.cos(arg4_m7fb0046f4834215e * 0.09F) * 0.15F;
         arg0_m7fb0046f4834215e.xRot += local5_1_m7fb0046f4834215e * 1.2F - local6_2_m7fb0046f4834215e * 0.4F;
         arg1_m7fb0046f4834215e.xRot += local5_1_m7fb0046f4834215e * 2.2F - local6_2_m7fb0046f4834215e * 0.4F;
      }

      bobArms(arg0_m7fb0046f4834215e, arg1_m7fb0046f4834215e, arg4_m7fb0046f4834215e);
   }

   public static void bobModelPart(ModelPart arg0_m948e2b9b40410ad2, float arg1_m948e2b9b40410ad2, float arg2_m948e2b9b40410ad2) {
      arg0_m948e2b9b40410ad2.zRot = arg0_m948e2b9b40410ad2.zRot + arg2_m948e2b9b40410ad2 * (Mth.cos(arg1_m948e2b9b40410ad2 * 0.09F) * 0.05F + 0.05F);
      arg0_m948e2b9b40410ad2.xRot = arg0_m948e2b9b40410ad2.xRot + arg2_m948e2b9b40410ad2 * Mth.sin(arg1_m948e2b9b40410ad2 * 0.067F) * 0.05F;
   }

   public static void animateCrossbowHold(
      ModelPart arg0_m9dba2c4c138b3871, ModelPart arg1_m9dba2c4c138b3871, ModelPart arg2_m9dba2c4c138b3871, boolean arg3_m9dba2c4c138b3871
   ) {
      ModelPart local4_3_m9dba2c4c138b3871 = arg3_m9dba2c4c138b3871 ? arg0_m9dba2c4c138b3871 : arg1_m9dba2c4c138b3871;
      ModelPart local5_6_m9dba2c4c138b3871 = arg3_m9dba2c4c138b3871 ? arg1_m9dba2c4c138b3871 : arg0_m9dba2c4c138b3871;
      local4_3_m9dba2c4c138b3871.yRot = (arg3_m9dba2c4c138b3871 ? -0.3F : 0.3F) + arg2_m9dba2c4c138b3871.yRot;
      local5_6_m9dba2c4c138b3871.yRot = (arg3_m9dba2c4c138b3871 ? 0.6F : -0.6F) + arg2_m9dba2c4c138b3871.yRot;
      local4_3_m9dba2c4c138b3871.xRot = (float) (-Math.PI / 2) + arg2_m9dba2c4c138b3871.xRot + 0.1F;
      local5_6_m9dba2c4c138b3871.xRot = -1.5F + arg2_m9dba2c4c138b3871.xRot;
   }

   public static void animateCrossbowCharge(
      ModelPart arg0_m9ec783b2650aae45,
      ModelPart arg1_m9ec783b2650aae45,
      float arg2_m9ec783b2650aae45,
      int arg3_m9ec783b2650aae45,
      boolean arg4_m9ec783b2650aae45
   ) {
      ModelPart local5_3_m9ec783b2650aae45 = arg4_m9ec783b2650aae45 ? arg0_m9ec783b2650aae45 : arg1_m9ec783b2650aae45;
      ModelPart local6_6_m9ec783b2650aae45 = arg4_m9ec783b2650aae45 ? arg1_m9ec783b2650aae45 : arg0_m9ec783b2650aae45;
      local5_3_m9ec783b2650aae45.yRot = arg4_m9ec783b2650aae45 ? -0.8F : 0.8F;
      local5_3_m9ec783b2650aae45.xRot = -0.97079635F;
      local6_6_m9ec783b2650aae45.xRot = local5_3_m9ec783b2650aae45.xRot;
      float local7_9_m9ec783b2650aae45 = Mth.clamp(arg3_m9ec783b2650aae45, 0.0F, arg2_m9ec783b2650aae45);
      float local8_10_m9ec783b2650aae45 = local7_9_m9ec783b2650aae45 / arg2_m9ec783b2650aae45;
      local6_6_m9ec783b2650aae45.yRot = Mth.lerp(local8_10_m9ec783b2650aae45, 0.4F, 0.85F) * (arg4_m9ec783b2650aae45 ? 1 : -1);
      local6_6_m9ec783b2650aae45.xRot = Mth.lerp(local8_10_m9ec783b2650aae45, local6_6_m9ec783b2650aae45.xRot, (float) (-Math.PI / 2));
   }

   public static void bobArms(ModelPart arg0_m3bbadc329d396ee8, ModelPart arg1_m3bbadc329d396ee8, float arg2_m3bbadc329d396ee8) {
      bobModelPart(arg0_m3bbadc329d396ee8, arg2_m3bbadc329d396ee8, 1.0F);
      bobModelPart(arg1_m3bbadc329d396ee8, arg2_m3bbadc329d396ee8, -1.0F);
   }
}
