package net.minecraft.client.model.geom;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record PartPose(float x, float y, float z, float xRot, float yRot, float zRot, float xScale, float yScale, float zScale) {
   public static final PartPose ZERO = offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

   public PartPose translated(float arg0_md5e1ac81d9626826, float arg1_md5e1ac81d9626826, float arg2_md5e1ac81d9626826) {
      return new PartPose(
         this.x + arg0_md5e1ac81d9626826,
         this.y + arg1_md5e1ac81d9626826,
         this.z + arg2_md5e1ac81d9626826,
         this.xRot,
         this.yRot,
         this.zRot,
         this.xScale,
         this.yScale,
         this.zScale
      );
   }

   public static PartPose rotation(float arg0_m7d2a611e3c29a83b, float arg1_m7d2a611e3c29a83b, float arg2_m7d2a611e3c29a83b) {
      return offsetAndRotation(0.0F, 0.0F, 0.0F, arg0_m7d2a611e3c29a83b, arg1_m7d2a611e3c29a83b, arg2_m7d2a611e3c29a83b);
   }

   public PartPose scaled(float arg0_m0d0fcae111b846b5) {
      return arg0_m0d0fcae111b846b5 == 1.0F ? this : this.scaled(arg0_m0d0fcae111b846b5, arg0_m0d0fcae111b846b5, arg0_m0d0fcae111b846b5);
   }

   public PartPose withScale(float arg0_me9a63564c7cee853) {
      return new PartPose(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot, arg0_me9a63564c7cee853, arg0_me9a63564c7cee853, arg0_me9a63564c7cee853);
   }

   public static PartPose offsetAndRotation(
      float arg0_m2e8ac51c1140a878,
      float arg1_m2e8ac51c1140a878,
      float arg2_m2e8ac51c1140a878,
      float arg3_m2e8ac51c1140a878,
      float arg4_m2e8ac51c1140a878,
      float arg5_m2e8ac51c1140a878
   ) {
      return new PartPose(
         arg0_m2e8ac51c1140a878,
         arg1_m2e8ac51c1140a878,
         arg2_m2e8ac51c1140a878,
         arg3_m2e8ac51c1140a878,
         arg4_m2e8ac51c1140a878,
         arg5_m2e8ac51c1140a878,
         1.0F,
         1.0F,
         1.0F
      );
   }

   public static PartPose offset(float arg0_m9e9e4bad7252a9e0, float arg1_m9e9e4bad7252a9e0, float arg2_m9e9e4bad7252a9e0) {
      return offsetAndRotation(arg0_m9e9e4bad7252a9e0, arg1_m9e9e4bad7252a9e0, arg2_m9e9e4bad7252a9e0, 0.0F, 0.0F, 0.0F);
   }

   public PartPose scaled(float arg0_m6e27d3f72676cd98, float arg1_m6e27d3f72676cd98, float arg2_m6e27d3f72676cd98) {
      return new PartPose(
         this.x * arg0_m6e27d3f72676cd98,
         this.y * arg1_m6e27d3f72676cd98,
         this.z * arg2_m6e27d3f72676cd98,
         this.xRot,
         this.yRot,
         this.zRot,
         this.xScale * arg0_m6e27d3f72676cd98,
         this.yScale * arg1_m6e27d3f72676cd98,
         this.zScale * arg2_m6e27d3f72676cd98
      );
   }
}
