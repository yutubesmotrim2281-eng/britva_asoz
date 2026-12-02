package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PortalParticle extends TextureSheetParticle {
   private final double xStart;
   private final double yStart;
   private final double zStart;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public void move(double arg0_mc00af81f3cb64390, double arg1_mc00af81f3cb64390, double arg2_mc00af81f3cb64390) {
      this.setBoundingBox(this.getBoundingBox().move(arg0_mc00af81f3cb64390, arg1_mc00af81f3cb64390, arg2_mc00af81f3cb64390));
      this.setLocationFromBoundingbox();
   }

   @Override
   public float getQuadSize(float arg0_m689834c26572abdb) {
      float local2_1_m689834c26572abdb = (this.age + arg0_m689834c26572abdb) / this.lifetime;
      local2_1_m689834c26572abdb = 1.0F - local2_1_m689834c26572abdb;
      local2_1_m689834c26572abdb *= local2_1_m689834c26572abdb;
      local2_1_m689834c26572abdb = 1.0F - local2_1_m689834c26572abdb;
      return this.quadSize * local2_1_m689834c26572abdb;
   }

   protected PortalParticle(
      ClientLevel arg0_meb2583493a5035b0,
      double arg1_meb2583493a5035b0,
      double arg2_meb2583493a5035b0,
      double arg3_meb2583493a5035b0,
      double arg4_meb2583493a5035b0,
      double arg5_meb2583493a5035b0,
      double arg6_meb2583493a5035b0
   ) {
      super(arg0_meb2583493a5035b0, arg1_meb2583493a5035b0, arg2_meb2583493a5035b0, arg3_meb2583493a5035b0);
      this.xd = arg4_meb2583493a5035b0;
      this.yd = arg5_meb2583493a5035b0;
      this.zd = arg6_meb2583493a5035b0;
      this.x = arg1_meb2583493a5035b0;
      this.y = arg2_meb2583493a5035b0;
      this.z = arg3_meb2583493a5035b0;
      this.xStart = this.x;
      this.yStart = this.y;
      this.zStart = this.z;
      this.quadSize = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
      float local14_1_meb2583493a5035b0 = this.random.nextFloat() * 0.6F + 0.4F;
      this.rCol = local14_1_meb2583493a5035b0 * 0.9F;
      this.gCol = local14_1_meb2583493a5035b0 * 0.3F;
      this.bCol = local14_1_meb2583493a5035b0;
      this.lifetime = (int)(Math.random() * 10.0) + 40;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         float local1_2_m44c41abf69769717 = (float)this.age / this.lifetime;
         float local2_3_m44c41abf69769717 = -local1_2_m44c41abf69769717 + local1_2_m44c41abf69769717 * local1_2_m44c41abf69769717 * 2.0F;
         float local3_4_m44c41abf69769717 = 1.0F - local2_3_m44c41abf69769717;
         this.x = this.xStart + this.xd * local3_4_m44c41abf69769717;
         this.y = this.yStart + this.yd * local3_4_m44c41abf69769717 + (1.0F - local1_2_m44c41abf69769717);
         this.z = this.zStart + this.zd * local3_4_m44c41abf69769717;
      }
   }

   @Override
   public int getLightColor(float arg0_mb85d580d20704917) {
      int local2_1_mb85d580d20704917 = super.getLightColor(arg0_mb85d580d20704917);
      float local3_2_mb85d580d20704917 = (float)this.age / this.lifetime;
      local3_2_mb85d580d20704917 *= local3_2_mb85d580d20704917;
      local3_2_mb85d580d20704917 *= local3_2_mb85d580d20704917;
      int local4_3_mb85d580d20704917 = local2_1_mb85d580d20704917 & 0xFF;
      int local5_4_mb85d580d20704917 = local2_1_mb85d580d20704917 >> 16 & 0xFF;
      local5_4_mb85d580d20704917 += (int)(local3_2_mb85d580d20704917 * 15.0F * 16.0F);
      if (local5_4_mb85d580d20704917 > 240) {
         local5_4_mb85d580d20704917 = 240;
      }

      return local4_3_mb85d580d20704917 | local5_4_mb85d580d20704917 << 16;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_mf180e8a2fed65f3f) {
         this.sprite = arg0_mf180e8a2fed65f3f;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m5feeeeee3c04e615,
         ClientLevel arg1_m5feeeeee3c04e615,
         double arg2_m5feeeeee3c04e615,
         double arg3_m5feeeeee3c04e615,
         double arg4_m5feeeeee3c04e615,
         double arg5_m5feeeeee3c04e615,
         double arg6_m5feeeeee3c04e615,
         double arg7_m5feeeeee3c04e615
      ) {
         PortalParticle local15_1_m5feeeeee3c04e615 = new PortalParticle(
            arg1_m5feeeeee3c04e615,
            arg2_m5feeeeee3c04e615,
            arg3_m5feeeeee3c04e615,
            arg4_m5feeeeee3c04e615,
            arg5_m5feeeeee3c04e615,
            arg6_m5feeeeee3c04e615,
            arg7_m5feeeeee3c04e615
         );
         local15_1_m5feeeeee3c04e615.pickSprite(this.sprite);
         return local15_1_m5feeeeee3c04e615;
      }
   }
}
