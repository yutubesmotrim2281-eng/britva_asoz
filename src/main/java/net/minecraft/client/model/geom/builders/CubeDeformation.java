package net.minecraft.client.model.geom.builders;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CubeDeformation {
   public static final CubeDeformation NONE = new CubeDeformation(0.0F);
   final float growX;
   final float growY;
   final float growZ;

   public CubeDeformation(float arg0_m5a6ca11ba0a42558, float arg1_m5a6ca11ba0a42558, float arg2_m5a6ca11ba0a42558) {
      this.growX = arg0_m5a6ca11ba0a42558;
      this.growY = arg1_m5a6ca11ba0a42558;
      this.growZ = arg2_m5a6ca11ba0a42558;
   }

   public CubeDeformation extend(float arg0_mcff6cf92186293cb, float arg1_mcff6cf92186293cb, float arg2_mcff6cf92186293cb) {
      return new CubeDeformation(this.growX + arg0_mcff6cf92186293cb, this.growY + arg1_mcff6cf92186293cb, this.growZ + arg2_mcff6cf92186293cb);
   }

   public CubeDeformation(float arg0_md16b23af8a7570c6) {
      this(arg0_md16b23af8a7570c6, arg0_md16b23af8a7570c6, arg0_md16b23af8a7570c6);
   }

   public CubeDeformation extend(float arg0_ma56a2792c3502145) {
      return new CubeDeformation(this.growX + arg0_ma56a2792c3502145, this.growY + arg0_ma56a2792c3502145, this.growZ + arg0_ma56a2792c3502145);
   }
}
