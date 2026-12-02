package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SuspendedTownParticle extends TextureSheetParticle {
   @Override
   public void move(double arg0_mda57397448eeec10, double arg1_mda57397448eeec10, double arg2_mda57397448eeec10) {
      this.setBoundingBox(this.getBoundingBox().move(arg0_mda57397448eeec10, arg1_mda57397448eeec10, arg2_mda57397448eeec10));
      this.setLocationFromBoundingbox();
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.lifetime-- <= 0) {
         this.remove();
      } else {
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.99;
         this.yd *= 0.99;
         this.zd *= 0.99;
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   SuspendedTownParticle(
      ClientLevel arg0_me4bc7a778e706931,
      double arg1_me4bc7a778e706931,
      double arg2_me4bc7a778e706931,
      double arg3_me4bc7a778e706931,
      double arg4_me4bc7a778e706931,
      double arg5_me4bc7a778e706931,
      double arg6_me4bc7a778e706931
   ) {
      super(
         arg0_me4bc7a778e706931,
         arg1_me4bc7a778e706931,
         arg2_me4bc7a778e706931,
         arg3_me4bc7a778e706931,
         arg4_me4bc7a778e706931,
         arg5_me4bc7a778e706931,
         arg6_me4bc7a778e706931
      );
      float local14_1_me4bc7a778e706931 = this.random.nextFloat() * 0.1F + 0.2F;
      this.rCol = local14_1_me4bc7a778e706931;
      this.gCol = local14_1_me4bc7a778e706931;
      this.bCol = local14_1_me4bc7a778e706931;
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.5F);
      this.xd *= 0.02F;
      this.yd *= 0.02F;
      this.zd *= 0.02F;
      this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
   }

   @OnlyIn(Dist.CLIENT)
   public static class ComposterFillProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public ComposterFillProvider(SpriteSet arg0_m6f78f69addb41ad7) {
         this.sprite = arg0_m6f78f69addb41ad7;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m3660e5e3ef0065b5,
         ClientLevel arg1_m3660e5e3ef0065b5,
         double arg2_m3660e5e3ef0065b5,
         double arg3_m3660e5e3ef0065b5,
         double arg4_m3660e5e3ef0065b5,
         double arg5_m3660e5e3ef0065b5,
         double arg6_m3660e5e3ef0065b5,
         double arg7_m3660e5e3ef0065b5
      ) {
         SuspendedTownParticle local15_1_m3660e5e3ef0065b5 = new SuspendedTownParticle(
            arg1_m3660e5e3ef0065b5,
            arg2_m3660e5e3ef0065b5,
            arg3_m3660e5e3ef0065b5,
            arg4_m3660e5e3ef0065b5,
            arg5_m3660e5e3ef0065b5,
            arg6_m3660e5e3ef0065b5,
            arg7_m3660e5e3ef0065b5
         );
         local15_1_m3660e5e3ef0065b5.pickSprite(this.sprite);
         local15_1_m3660e5e3ef0065b5.setColor(1.0F, 1.0F, 1.0F);
         local15_1_m3660e5e3ef0065b5.setLifetime(3 + arg1_m3660e5e3ef0065b5.getRandom().nextInt(5));
         return local15_1_m3660e5e3ef0065b5;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class DolphinSpeedProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public DolphinSpeedProvider(SpriteSet arg0_mc1eb47eaf9d4c33a) {
         this.sprite = arg0_mc1eb47eaf9d4c33a;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mdda20f599b390a58,
         ClientLevel arg1_mdda20f599b390a58,
         double arg2_mdda20f599b390a58,
         double arg3_mdda20f599b390a58,
         double arg4_mdda20f599b390a58,
         double arg5_mdda20f599b390a58,
         double arg6_mdda20f599b390a58,
         double arg7_mdda20f599b390a58
      ) {
         SuspendedTownParticle local15_1_mdda20f599b390a58 = new SuspendedTownParticle(
            arg1_mdda20f599b390a58,
            arg2_mdda20f599b390a58,
            arg3_mdda20f599b390a58,
            arg4_mdda20f599b390a58,
            arg5_mdda20f599b390a58,
            arg6_mdda20f599b390a58,
            arg7_mdda20f599b390a58
         );
         local15_1_mdda20f599b390a58.setColor(0.3F, 0.5F, 1.0F);
         local15_1_mdda20f599b390a58.pickSprite(this.sprite);
         local15_1_mdda20f599b390a58.setAlpha(1.0F - arg1_mdda20f599b390a58.random.nextFloat() * 0.7F);
         local15_1_mdda20f599b390a58.setLifetime(local15_1_mdda20f599b390a58.getLifetime() / 2);
         return local15_1_mdda20f599b390a58;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class EggCrackProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public EggCrackProvider(SpriteSet arg0_mb6ccf06e36dca675) {
         this.sprite = arg0_mb6ccf06e36dca675;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m3580d3801088c7d3,
         ClientLevel arg1_m3580d3801088c7d3,
         double arg2_m3580d3801088c7d3,
         double arg3_m3580d3801088c7d3,
         double arg4_m3580d3801088c7d3,
         double arg5_m3580d3801088c7d3,
         double arg6_m3580d3801088c7d3,
         double arg7_m3580d3801088c7d3
      ) {
         SuspendedTownParticle local15_1_m3580d3801088c7d3 = new SuspendedTownParticle(
            arg1_m3580d3801088c7d3,
            arg2_m3580d3801088c7d3,
            arg3_m3580d3801088c7d3,
            arg4_m3580d3801088c7d3,
            arg5_m3580d3801088c7d3,
            arg6_m3580d3801088c7d3,
            arg7_m3580d3801088c7d3
         );
         local15_1_m3580d3801088c7d3.pickSprite(this.sprite);
         local15_1_m3580d3801088c7d3.setColor(1.0F, 1.0F, 1.0F);
         return local15_1_m3580d3801088c7d3;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class HappyVillagerProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_mcc2fd41a84a2eded,
         ClientLevel arg1_mcc2fd41a84a2eded,
         double arg2_mcc2fd41a84a2eded,
         double arg3_mcc2fd41a84a2eded,
         double arg4_mcc2fd41a84a2eded,
         double arg5_mcc2fd41a84a2eded,
         double arg6_mcc2fd41a84a2eded,
         double arg7_mcc2fd41a84a2eded
      ) {
         SuspendedTownParticle local15_1_mcc2fd41a84a2eded = new SuspendedTownParticle(
            arg1_mcc2fd41a84a2eded,
            arg2_mcc2fd41a84a2eded,
            arg3_mcc2fd41a84a2eded,
            arg4_mcc2fd41a84a2eded,
            arg5_mcc2fd41a84a2eded,
            arg6_mcc2fd41a84a2eded,
            arg7_mcc2fd41a84a2eded
         );
         local15_1_mcc2fd41a84a2eded.pickSprite(this.sprite);
         local15_1_mcc2fd41a84a2eded.setColor(1.0F, 1.0F, 1.0F);
         return local15_1_mcc2fd41a84a2eded;
      }

      public HappyVillagerProvider(SpriteSet arg0_mf687352b9aedb788) {
         this.sprite = arg0_mf687352b9aedb788;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m54b73f1147ac3649,
         ClientLevel arg1_m54b73f1147ac3649,
         double arg2_m54b73f1147ac3649,
         double arg3_m54b73f1147ac3649,
         double arg4_m54b73f1147ac3649,
         double arg5_m54b73f1147ac3649,
         double arg6_m54b73f1147ac3649,
         double arg7_m54b73f1147ac3649
      ) {
         SuspendedTownParticle local15_1_m54b73f1147ac3649 = new SuspendedTownParticle(
            arg1_m54b73f1147ac3649,
            arg2_m54b73f1147ac3649,
            arg3_m54b73f1147ac3649,
            arg4_m54b73f1147ac3649,
            arg5_m54b73f1147ac3649,
            arg6_m54b73f1147ac3649,
            arg7_m54b73f1147ac3649
         );
         local15_1_m54b73f1147ac3649.pickSprite(this.sprite);
         return local15_1_m54b73f1147ac3649;
      }

      public Provider(SpriteSet arg0_m4a3f71d148eb0a15) {
         this.sprite = arg0_m4a3f71d148eb0a15;
      }
   }
}
