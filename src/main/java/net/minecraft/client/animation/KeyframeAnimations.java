package net.minecraft.client.animation;

import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class KeyframeAnimations {
   public static Vector3f scaleVec(double arg0_mb9c640b59812103f, double arg1_mb9c640b59812103f, double arg2_mb9c640b59812103f) {
      return new Vector3f((float)(arg0_mb9c640b59812103f - 1.0), (float)(arg1_mb9c640b59812103f - 1.0), (float)(arg2_mb9c640b59812103f - 1.0));
   }

   public static void animate(
      Model arg0_m035c6ca681d9d92c,
      AnimationDefinition arg1_m035c6ca681d9d92c,
      long arg2_m035c6ca681d9d92c,
      float arg3_m035c6ca681d9d92c,
      Vector3f arg4_m035c6ca681d9d92c
   ) {
      float local6_1_m035c6ca681d9d92c = getElapsedSeconds(arg1_m035c6ca681d9d92c, arg2_m035c6ca681d9d92c);

      for (Entry<String, List<AnimationChannel>> local8_3_m035c6ca681d9d92c : arg1_m035c6ca681d9d92c.boneAnimations().entrySet()) {
         Optional<ModelPart> local9_4_m035c6ca681d9d92c = arg0_m035c6ca681d9d92c.getAnyDescendantWithName(local8_3_m035c6ca681d9d92c.getKey());
         List<AnimationChannel> local10_5_m035c6ca681d9d92c = local8_3_m035c6ca681d9d92c.getValue();
         local9_4_m035c6ca681d9d92c.ifPresent(
            arg4_m86fdb5dfb40689a0 -> local10_5_m035c6ca681d9d92c.forEach(
               arg4_m68f8989c799e51e3 -> {
                  Keyframe[] local5_1_m68f8989c799e51e3 = arg4_m68f8989c799e51e3.keyframes();
                  int local6_2_m68f8989c799e51e3 = Math.max(
                     0,
                     Mth.binarySearch(
                           0,
                           local5_1_m68f8989c799e51e3.length,
                           arg2_m66c514e821b0b269 -> local6_1_m035c6ca681d9d92c <= local5_1_m68f8989c799e51e3[arg2_m66c514e821b0b269].timestamp()
                        )
                        - 1
                  );
                  int local7_3_m68f8989c799e51e3 = Math.min(local5_1_m68f8989c799e51e3.length - 1, local6_2_m68f8989c799e51e3 + 1);
                  Keyframe local8_4_m68f8989c799e51e3 = local5_1_m68f8989c799e51e3[local6_2_m68f8989c799e51e3];
                  Keyframe local9_5_m68f8989c799e51e3 = local5_1_m68f8989c799e51e3[local7_3_m68f8989c799e51e3];
                  float local10_6_m68f8989c799e51e3 = local6_1_m035c6ca681d9d92c - local8_4_m68f8989c799e51e3.timestamp();
                  float local11_7_m68f8989c799e51e3;
                  if (local7_3_m68f8989c799e51e3 != local6_2_m68f8989c799e51e3) {
                     local11_7_m68f8989c799e51e3 = Mth.clamp(
                        local10_6_m68f8989c799e51e3 / (local9_5_m68f8989c799e51e3.timestamp() - local8_4_m68f8989c799e51e3.timestamp()), 0.0F, 1.0F
                     );
                  } else {
                     local11_7_m68f8989c799e51e3 = 0.0F;
                  }

                  local9_5_m68f8989c799e51e3.interpolation()
                     .apply(
                        arg4_m035c6ca681d9d92c,
                        local11_7_m68f8989c799e51e3,
                        local5_1_m68f8989c799e51e3,
                        local6_2_m68f8989c799e51e3,
                        local7_3_m68f8989c799e51e3,
                        arg3_m035c6ca681d9d92c
                     );
                  arg4_m68f8989c799e51e3.target().apply(arg4_m86fdb5dfb40689a0, arg4_m035c6ca681d9d92c);
               }
            )
         );
      }
   }

   public static Vector3f degreeVec(float arg0_m65053ba1a0f13626, float arg1_m65053ba1a0f13626, float arg2_m65053ba1a0f13626) {
      return new Vector3f(
         arg0_m65053ba1a0f13626 * (float) (Math.PI / 180.0),
         arg1_m65053ba1a0f13626 * (float) (Math.PI / 180.0),
         arg2_m65053ba1a0f13626 * (float) (Math.PI / 180.0)
      );
   }

   public static Vector3f posVec(float arg0_m3c546feaae48ba26, float arg1_m3c546feaae48ba26, float arg2_m3c546feaae48ba26) {
      return new Vector3f(arg0_m3c546feaae48ba26, -arg1_m3c546feaae48ba26, arg2_m3c546feaae48ba26);
   }

   private static float getElapsedSeconds(AnimationDefinition arg0_mc0f7c51eeac459f4, long arg1_mc0f7c51eeac459f4) {
      float local3_1_mc0f7c51eeac459f4 = (float)arg1_mc0f7c51eeac459f4 / 1000.0F;
      return arg0_mc0f7c51eeac459f4.looping() ? local3_1_mc0f7c51eeac459f4 % arg0_mc0f7c51eeac459f4.lengthInSeconds() : local3_1_mc0f7c51eeac459f4;
   }
}
