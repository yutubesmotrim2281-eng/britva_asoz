package net.minecraft.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public record AnimationChannel(AnimationChannel.Target target, Keyframe... keyframes) {
   @OnlyIn(Dist.CLIENT)
   public interface Interpolation {
      Vector3f apply(Vector3f var1, float var2, Keyframe[] var3, int var4, int var5, float var6);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Interpolations {
      public static final AnimationChannel.Interpolation LINEAR = (arg0_mc78895f9685beb61, arg1_mc78895f9685beb61, arg2_mc78895f9685beb61, arg3_mc78895f9685beb61, arg4_mc78895f9685beb61, arg5_mc78895f9685beb61) -> {
         Vector3f local6_1_mc78895f9685beb61 = arg2_mc78895f9685beb61[arg3_mc78895f9685beb61].target();
         Vector3f local7_2_mc78895f9685beb61 = arg2_mc78895f9685beb61[arg4_mc78895f9685beb61].target();
         return local6_1_mc78895f9685beb61.lerp(local7_2_mc78895f9685beb61, arg1_mc78895f9685beb61, arg0_mc78895f9685beb61).mul(arg5_mc78895f9685beb61);
      };
      public static final AnimationChannel.Interpolation CATMULLROM = (arg0_m6eacf893a728e2ed, arg1_m6eacf893a728e2ed, arg2_m6eacf893a728e2ed, arg3_m6eacf893a728e2ed, arg4_m6eacf893a728e2ed, arg5_m6eacf893a728e2ed) -> {
         Vector3f local6_1_m6eacf893a728e2ed = arg2_m6eacf893a728e2ed[Math.max(0, arg3_m6eacf893a728e2ed - 1)].target();
         Vector3f local7_2_m6eacf893a728e2ed = arg2_m6eacf893a728e2ed[arg3_m6eacf893a728e2ed].target();
         Vector3f local8_3_m6eacf893a728e2ed = arg2_m6eacf893a728e2ed[arg4_m6eacf893a728e2ed].target();
         Vector3f local9_4_m6eacf893a728e2ed = arg2_m6eacf893a728e2ed[Math.min(arg2_m6eacf893a728e2ed.length - 1, arg4_m6eacf893a728e2ed + 1)].target();
         arg0_m6eacf893a728e2ed.set(
            Mth.catmullrom(
                  arg1_m6eacf893a728e2ed,
                  local6_1_m6eacf893a728e2ed.x(),
                  local7_2_m6eacf893a728e2ed.x(),
                  local8_3_m6eacf893a728e2ed.x(),
                  local9_4_m6eacf893a728e2ed.x()
               )
               * arg5_m6eacf893a728e2ed,
            Mth.catmullrom(
                  arg1_m6eacf893a728e2ed,
                  local6_1_m6eacf893a728e2ed.y(),
                  local7_2_m6eacf893a728e2ed.y(),
                  local8_3_m6eacf893a728e2ed.y(),
                  local9_4_m6eacf893a728e2ed.y()
               )
               * arg5_m6eacf893a728e2ed,
            Mth.catmullrom(
                  arg1_m6eacf893a728e2ed,
                  local6_1_m6eacf893a728e2ed.z(),
                  local7_2_m6eacf893a728e2ed.z(),
                  local8_3_m6eacf893a728e2ed.z(),
                  local9_4_m6eacf893a728e2ed.z()
               )
               * arg5_m6eacf893a728e2ed
         );
         return arg0_m6eacf893a728e2ed;
      };
   }

   @OnlyIn(Dist.CLIENT)
   public interface Target {
      void apply(ModelPart var1, Vector3f var2);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Targets {
      public static final AnimationChannel.Target POSITION = ModelPart::offsetPos;
      public static final AnimationChannel.Target ROTATION = ModelPart::offsetRotation;
      public static final AnimationChannel.Target SCALE = ModelPart::offsetScale;
   }
}
