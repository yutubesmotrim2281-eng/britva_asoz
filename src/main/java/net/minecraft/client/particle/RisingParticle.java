package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RisingParticle extends TextureSheetParticle {
   protected RisingParticle(
      ClientLevel arg0_md7a88d844d9cc8f9,
      double arg1_md7a88d844d9cc8f9,
      double arg2_md7a88d844d9cc8f9,
      double arg3_md7a88d844d9cc8f9,
      double arg4_md7a88d844d9cc8f9,
      double arg5_md7a88d844d9cc8f9,
      double arg6_md7a88d844d9cc8f9
   ) {
      super(
         arg0_md7a88d844d9cc8f9,
         arg1_md7a88d844d9cc8f9,
         arg2_md7a88d844d9cc8f9,
         arg3_md7a88d844d9cc8f9,
         arg4_md7a88d844d9cc8f9,
         arg5_md7a88d844d9cc8f9,
         arg6_md7a88d844d9cc8f9
      );
      this.friction = 0.96F;
      this.xd = this.xd * 0.01F + arg4_md7a88d844d9cc8f9;
      this.yd = this.yd * 0.01F + arg5_md7a88d844d9cc8f9;
      this.zd = this.zd * 0.01F + arg6_md7a88d844d9cc8f9;
      this.x = this.x + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      this.y = this.y + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      this.z = this.z + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
   }
}
