package net.minecraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DripParticle extends TextureSheetParticle {
   private final Fluid type;
   protected boolean isGlowing;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @Override
   public int getLightColor(float arg0_m9a243c03e2b4ad00) {
      return this.isGlowing ? 240 : super.getLightColor(arg0_m9a243c03e2b4ad00);
   }

   public static TextureSheetParticle createLavaFallParticle(
      SimpleParticleType arg0_meb2847a7a64d0298,
      ClientLevel arg1_meb2847a7a64d0298,
      double arg2_meb2847a7a64d0298,
      double arg3_meb2847a7a64d0298,
      double arg4_meb2847a7a64d0298,
      double arg5_meb2847a7a64d0298,
      double arg6_meb2847a7a64d0298,
      double arg7_meb2847a7a64d0298
   ) {
      DripParticle local14_1_meb2847a7a64d0298 = new DripParticle.FallAndLandParticle(
         arg1_meb2847a7a64d0298, arg2_meb2847a7a64d0298, arg3_meb2847a7a64d0298, arg4_meb2847a7a64d0298, Fluids.LAVA, ParticleTypes.LANDING_LAVA
      );
      local14_1_meb2847a7a64d0298.setColor(1.0F, 0.2857143F, 0.083333336F);
      return local14_1_meb2847a7a64d0298;
   }

   public static TextureSheetParticle createWaterHangParticle(
      SimpleParticleType arg0_m93293b390316fb4f,
      ClientLevel arg1_m93293b390316fb4f,
      double arg2_m93293b390316fb4f,
      double arg3_m93293b390316fb4f,
      double arg4_m93293b390316fb4f,
      double arg5_m93293b390316fb4f,
      double arg6_m93293b390316fb4f,
      double arg7_m93293b390316fb4f
   ) {
      DripParticle local14_1_m93293b390316fb4f = new DripParticle.DripHangParticle(
         arg1_m93293b390316fb4f, arg2_m93293b390316fb4f, arg3_m93293b390316fb4f, arg4_m93293b390316fb4f, Fluids.WATER, ParticleTypes.FALLING_WATER
      );
      local14_1_m93293b390316fb4f.setColor(0.2F, 0.3F, 1.0F);
      return local14_1_m93293b390316fb4f;
   }

   protected void postMoveUpdate() {
   }

   public static TextureSheetParticle createObsidianTearFallParticle(
      SimpleParticleType arg0_m06609db973fba279,
      ClientLevel arg1_m06609db973fba279,
      double arg2_m06609db973fba279,
      double arg3_m06609db973fba279,
      double arg4_m06609db973fba279,
      double arg5_m06609db973fba279,
      double arg6_m06609db973fba279,
      double arg7_m06609db973fba279
   ) {
      DripParticle local14_1_m06609db973fba279 = new DripParticle.FallAndLandParticle(
         arg1_m06609db973fba279, arg2_m06609db973fba279, arg3_m06609db973fba279, arg4_m06609db973fba279, Fluids.EMPTY, ParticleTypes.LANDING_OBSIDIAN_TEAR
      );
      local14_1_m06609db973fba279.isGlowing = true;
      local14_1_m06609db973fba279.gravity = 0.01F;
      local14_1_m06609db973fba279.setColor(0.51171875F, 0.03125F, 0.890625F);
      return local14_1_m06609db973fba279;
   }

   DripParticle(
      ClientLevel arg0_mbc764a267950a27a,
      double arg1_mbc764a267950a27a,
      double arg2_mbc764a267950a27a,
      double arg3_mbc764a267950a27a,
      Fluid arg4_mbc764a267950a27a
   ) {
      super(arg0_mbc764a267950a27a, arg1_mbc764a267950a27a, arg2_mbc764a267950a27a, arg3_mbc764a267950a27a);
      this.setSize(0.01F, 0.01F);
      this.gravity = 0.06F;
      this.type = arg4_mbc764a267950a27a;
   }

   protected Fluid getType() {
      return this.type;
   }

   public static TextureSheetParticle createHoneyLandParticle(
      SimpleParticleType arg0_m80ab02db019b85c3,
      ClientLevel arg1_m80ab02db019b85c3,
      double arg2_m80ab02db019b85c3,
      double arg3_m80ab02db019b85c3,
      double arg4_m80ab02db019b85c3,
      double arg5_m80ab02db019b85c3,
      double arg6_m80ab02db019b85c3,
      double arg7_m80ab02db019b85c3
   ) {
      DripParticle local14_1_m80ab02db019b85c3 = new DripParticle.DripLandParticle(
         arg1_m80ab02db019b85c3, arg2_m80ab02db019b85c3, arg3_m80ab02db019b85c3, arg4_m80ab02db019b85c3, Fluids.EMPTY
      );
      local14_1_m80ab02db019b85c3.lifetime = (int)(128.0 / (Math.random() * 0.8 + 0.2));
      local14_1_m80ab02db019b85c3.setColor(0.522F, 0.408F, 0.082F);
      return local14_1_m80ab02db019b85c3;
   }

   public static TextureSheetParticle createNectarFallParticle(
      SimpleParticleType arg0_mfae489dbac9d21af,
      ClientLevel arg1_mfae489dbac9d21af,
      double arg2_mfae489dbac9d21af,
      double arg3_mfae489dbac9d21af,
      double arg4_mfae489dbac9d21af,
      double arg5_mfae489dbac9d21af,
      double arg6_mfae489dbac9d21af,
      double arg7_mfae489dbac9d21af
   ) {
      DripParticle local14_1_mfae489dbac9d21af = new DripParticle.FallingParticle(
         arg1_mfae489dbac9d21af, arg2_mfae489dbac9d21af, arg3_mfae489dbac9d21af, arg4_mfae489dbac9d21af, Fluids.EMPTY
      );
      local14_1_mfae489dbac9d21af.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      local14_1_mfae489dbac9d21af.gravity = 0.007F;
      local14_1_mfae489dbac9d21af.setColor(0.92F, 0.782F, 0.72F);
      return local14_1_mfae489dbac9d21af;
   }

   public static TextureSheetParticle createDripstoneLavaHangParticle(
      SimpleParticleType arg0_m201cfe3e4cb3f97e,
      ClientLevel arg1_m201cfe3e4cb3f97e,
      double arg2_m201cfe3e4cb3f97e,
      double arg3_m201cfe3e4cb3f97e,
      double arg4_m201cfe3e4cb3f97e,
      double arg5_m201cfe3e4cb3f97e,
      double arg6_m201cfe3e4cb3f97e,
      double arg7_m201cfe3e4cb3f97e
   ) {
      return new DripParticle.CoolingDripHangParticle(
         arg1_m201cfe3e4cb3f97e, arg2_m201cfe3e4cb3f97e, arg3_m201cfe3e4cb3f97e, arg4_m201cfe3e4cb3f97e, Fluids.LAVA, ParticleTypes.FALLING_DRIPSTONE_LAVA
      );
   }

   protected void preMoveUpdate() {
      if (this.lifetime-- <= 0) {
         this.remove();
      }
   }

   public static TextureSheetParticle createDripstoneWaterHangParticle(
      SimpleParticleType arg0_m5ce697cda0a94cb8,
      ClientLevel arg1_m5ce697cda0a94cb8,
      double arg2_m5ce697cda0a94cb8,
      double arg3_m5ce697cda0a94cb8,
      double arg4_m5ce697cda0a94cb8,
      double arg5_m5ce697cda0a94cb8,
      double arg6_m5ce697cda0a94cb8,
      double arg7_m5ce697cda0a94cb8
   ) {
      DripParticle local14_1_m5ce697cda0a94cb8 = new DripParticle.DripHangParticle(
         arg1_m5ce697cda0a94cb8, arg2_m5ce697cda0a94cb8, arg3_m5ce697cda0a94cb8, arg4_m5ce697cda0a94cb8, Fluids.WATER, ParticleTypes.FALLING_DRIPSTONE_WATER
      );
      local14_1_m5ce697cda0a94cb8.setColor(0.2F, 0.3F, 1.0F);
      return local14_1_m5ce697cda0a94cb8;
   }

   public static TextureSheetParticle createObsidianTearLandParticle(
      SimpleParticleType arg0_m8dd0204939feee67,
      ClientLevel arg1_m8dd0204939feee67,
      double arg2_m8dd0204939feee67,
      double arg3_m8dd0204939feee67,
      double arg4_m8dd0204939feee67,
      double arg5_m8dd0204939feee67,
      double arg6_m8dd0204939feee67,
      double arg7_m8dd0204939feee67
   ) {
      DripParticle local14_1_m8dd0204939feee67 = new DripParticle.DripLandParticle(
         arg1_m8dd0204939feee67, arg2_m8dd0204939feee67, arg3_m8dd0204939feee67, arg4_m8dd0204939feee67, Fluids.EMPTY
      );
      local14_1_m8dd0204939feee67.isGlowing = true;
      local14_1_m8dd0204939feee67.lifetime = (int)(28.0 / (Math.random() * 0.8 + 0.2));
      local14_1_m8dd0204939feee67.setColor(0.51171875F, 0.03125F, 0.890625F);
      return local14_1_m8dd0204939feee67;
   }

   public static TextureSheetParticle createLavaLandParticle(
      SimpleParticleType arg0_m519393bcbdf8ef95,
      ClientLevel arg1_m519393bcbdf8ef95,
      double arg2_m519393bcbdf8ef95,
      double arg3_m519393bcbdf8ef95,
      double arg4_m519393bcbdf8ef95,
      double arg5_m519393bcbdf8ef95,
      double arg6_m519393bcbdf8ef95,
      double arg7_m519393bcbdf8ef95
   ) {
      DripParticle local14_1_m519393bcbdf8ef95 = new DripParticle.DripLandParticle(
         arg1_m519393bcbdf8ef95, arg2_m519393bcbdf8ef95, arg3_m519393bcbdf8ef95, arg4_m519393bcbdf8ef95, Fluids.LAVA
      );
      local14_1_m519393bcbdf8ef95.setColor(1.0F, 0.2857143F, 0.083333336F);
      return local14_1_m519393bcbdf8ef95;
   }

   public static TextureSheetParticle createSporeBlossomFallParticle(
      SimpleParticleType arg0_mb920f6e5e6841066,
      ClientLevel arg1_mb920f6e5e6841066,
      double arg2_mb920f6e5e6841066,
      double arg3_mb920f6e5e6841066,
      double arg4_mb920f6e5e6841066,
      double arg5_mb920f6e5e6841066,
      double arg6_mb920f6e5e6841066,
      double arg7_mb920f6e5e6841066
   ) {
      int local14_1_mb920f6e5e6841066 = (int)(64.0F / Mth.randomBetween(arg1_mb920f6e5e6841066.getRandom(), 0.1F, 0.9F));
      DripParticle local15_2_mb920f6e5e6841066 = new DripParticle.FallingParticle(
         arg1_mb920f6e5e6841066, arg2_mb920f6e5e6841066, arg3_mb920f6e5e6841066, arg4_mb920f6e5e6841066, Fluids.EMPTY, local14_1_mb920f6e5e6841066
      );
      local15_2_mb920f6e5e6841066.gravity = 0.005F;
      local15_2_mb920f6e5e6841066.setColor(0.32F, 0.5F, 0.22F);
      return local15_2_mb920f6e5e6841066;
   }

   public static TextureSheetParticle createWaterFallParticle(
      SimpleParticleType arg0_m33e1a511ff53e05f,
      ClientLevel arg1_m33e1a511ff53e05f,
      double arg2_m33e1a511ff53e05f,
      double arg3_m33e1a511ff53e05f,
      double arg4_m33e1a511ff53e05f,
      double arg5_m33e1a511ff53e05f,
      double arg6_m33e1a511ff53e05f,
      double arg7_m33e1a511ff53e05f
   ) {
      DripParticle local14_1_m33e1a511ff53e05f = new DripParticle.FallAndLandParticle(
         arg1_m33e1a511ff53e05f, arg2_m33e1a511ff53e05f, arg3_m33e1a511ff53e05f, arg4_m33e1a511ff53e05f, Fluids.WATER, ParticleTypes.SPLASH
      );
      local14_1_m33e1a511ff53e05f.setColor(0.2F, 0.3F, 1.0F);
      return local14_1_m33e1a511ff53e05f;
   }

   public static TextureSheetParticle createObsidianTearHangParticle(
      SimpleParticleType arg0_m1ec569dbcf8a91d7,
      ClientLevel arg1_m1ec569dbcf8a91d7,
      double arg2_m1ec569dbcf8a91d7,
      double arg3_m1ec569dbcf8a91d7,
      double arg4_m1ec569dbcf8a91d7,
      double arg5_m1ec569dbcf8a91d7,
      double arg6_m1ec569dbcf8a91d7,
      double arg7_m1ec569dbcf8a91d7
   ) {
      DripParticle.DripHangParticle local14_1_m1ec569dbcf8a91d7 = new DripParticle.DripHangParticle(
         arg1_m1ec569dbcf8a91d7, arg2_m1ec569dbcf8a91d7, arg3_m1ec569dbcf8a91d7, arg4_m1ec569dbcf8a91d7, Fluids.EMPTY, ParticleTypes.FALLING_OBSIDIAN_TEAR
      );
      local14_1_m1ec569dbcf8a91d7.isGlowing = true;
      local14_1_m1ec569dbcf8a91d7.gravity *= 0.01F;
      local14_1_m1ec569dbcf8a91d7.lifetime = 100;
      local14_1_m1ec569dbcf8a91d7.setColor(0.51171875F, 0.03125F, 0.890625F);
      return local14_1_m1ec569dbcf8a91d7;
   }

   public static TextureSheetParticle createHoneyHangParticle(
      SimpleParticleType arg0_m1d76ef70accc26bb,
      ClientLevel arg1_m1d76ef70accc26bb,
      double arg2_m1d76ef70accc26bb,
      double arg3_m1d76ef70accc26bb,
      double arg4_m1d76ef70accc26bb,
      double arg5_m1d76ef70accc26bb,
      double arg6_m1d76ef70accc26bb,
      double arg7_m1d76ef70accc26bb
   ) {
      DripParticle.DripHangParticle local14_1_m1d76ef70accc26bb = new DripParticle.DripHangParticle(
         arg1_m1d76ef70accc26bb, arg2_m1d76ef70accc26bb, arg3_m1d76ef70accc26bb, arg4_m1d76ef70accc26bb, Fluids.EMPTY, ParticleTypes.FALLING_HONEY
      );
      local14_1_m1d76ef70accc26bb.gravity *= 0.01F;
      local14_1_m1d76ef70accc26bb.lifetime = 100;
      local14_1_m1d76ef70accc26bb.setColor(0.622F, 0.508F, 0.082F);
      return local14_1_m1d76ef70accc26bb;
   }

   public static TextureSheetParticle createHoneyFallParticle(
      SimpleParticleType arg0_ma0734f335409ede5,
      ClientLevel arg1_ma0734f335409ede5,
      double arg2_ma0734f335409ede5,
      double arg3_ma0734f335409ede5,
      double arg4_ma0734f335409ede5,
      double arg5_ma0734f335409ede5,
      double arg6_ma0734f335409ede5,
      double arg7_ma0734f335409ede5
   ) {
      DripParticle local14_1_ma0734f335409ede5 = new DripParticle.HoneyFallAndLandParticle(
         arg1_ma0734f335409ede5, arg2_ma0734f335409ede5, arg3_ma0734f335409ede5, arg4_ma0734f335409ede5, Fluids.EMPTY, ParticleTypes.LANDING_HONEY
      );
      local14_1_ma0734f335409ede5.gravity = 0.01F;
      local14_1_ma0734f335409ede5.setColor(0.582F, 0.448F, 0.082F);
      return local14_1_ma0734f335409ede5;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.preMoveUpdate();
      if (!this.removed) {
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.postMoveUpdate();
         if (!this.removed) {
            this.xd *= 0.98F;
            this.yd *= 0.98F;
            this.zd *= 0.98F;
            if (this.type != Fluids.EMPTY) {
               BlockPos local1_1_m3d43f529f032ea42 = BlockPos.containing(this.x, this.y, this.z);
               FluidState local2_2_m3d43f529f032ea42 = this.level.getFluidState(local1_1_m3d43f529f032ea42);
               if (local2_2_m3d43f529f032ea42.getType() == this.type
                  && this.y < local1_1_m3d43f529f032ea42.getY() + local2_2_m3d43f529f032ea42.getHeight(this.level, local1_1_m3d43f529f032ea42)) {
                  this.remove();
               }
            }
         }
      }
   }

   public static TextureSheetParticle createDripstoneWaterFallParticle(
      SimpleParticleType arg0_m8d969fd556a3439b,
      ClientLevel arg1_m8d969fd556a3439b,
      double arg2_m8d969fd556a3439b,
      double arg3_m8d969fd556a3439b,
      double arg4_m8d969fd556a3439b,
      double arg5_m8d969fd556a3439b,
      double arg6_m8d969fd556a3439b,
      double arg7_m8d969fd556a3439b
   ) {
      DripParticle local14_1_m8d969fd556a3439b = new DripParticle.DripstoneFallAndLandParticle(
         arg1_m8d969fd556a3439b, arg2_m8d969fd556a3439b, arg3_m8d969fd556a3439b, arg4_m8d969fd556a3439b, Fluids.WATER, ParticleTypes.SPLASH
      );
      local14_1_m8d969fd556a3439b.setColor(0.2F, 0.3F, 1.0F);
      return local14_1_m8d969fd556a3439b;
   }

   public static TextureSheetParticle createLavaHangParticle(
      SimpleParticleType arg0_m9c14f556218efce4,
      ClientLevel arg1_m9c14f556218efce4,
      double arg2_m9c14f556218efce4,
      double arg3_m9c14f556218efce4,
      double arg4_m9c14f556218efce4,
      double arg5_m9c14f556218efce4,
      double arg6_m9c14f556218efce4,
      double arg7_m9c14f556218efce4
   ) {
      return new DripParticle.CoolingDripHangParticle(
         arg1_m9c14f556218efce4, arg2_m9c14f556218efce4, arg3_m9c14f556218efce4, arg4_m9c14f556218efce4, Fluids.LAVA, ParticleTypes.FALLING_LAVA
      );
   }

   public static TextureSheetParticle createDripstoneLavaFallParticle(
      SimpleParticleType arg0_m2534c3f5ac217d82,
      ClientLevel arg1_m2534c3f5ac217d82,
      double arg2_m2534c3f5ac217d82,
      double arg3_m2534c3f5ac217d82,
      double arg4_m2534c3f5ac217d82,
      double arg5_m2534c3f5ac217d82,
      double arg6_m2534c3f5ac217d82,
      double arg7_m2534c3f5ac217d82
   ) {
      DripParticle local14_1_m2534c3f5ac217d82 = new DripParticle.DripstoneFallAndLandParticle(
         arg1_m2534c3f5ac217d82, arg2_m2534c3f5ac217d82, arg3_m2534c3f5ac217d82, arg4_m2534c3f5ac217d82, Fluids.LAVA, ParticleTypes.LANDING_LAVA
      );
      local14_1_m2534c3f5ac217d82.setColor(1.0F, 0.2857143F, 0.083333336F);
      return local14_1_m2534c3f5ac217d82;
   }

   @OnlyIn(Dist.CLIENT)
   static class CoolingDripHangParticle extends DripParticle.DripHangParticle {
      @Override
      protected void preMoveUpdate() {
         this.rCol = 1.0F;
         this.gCol = 16.0F / (40 - this.lifetime + 16);
         this.bCol = 4.0F / (40 - this.lifetime + 8);
         super.preMoveUpdate();
      }

      CoolingDripHangParticle(
         ClientLevel arg0_ma6e5abac8bcce764,
         double arg1_ma6e5abac8bcce764,
         double arg2_ma6e5abac8bcce764,
         double arg3_ma6e5abac8bcce764,
         Fluid arg4_ma6e5abac8bcce764,
         ParticleOptions arg5_ma6e5abac8bcce764
      ) {
         super(arg0_ma6e5abac8bcce764, arg1_ma6e5abac8bcce764, arg2_ma6e5abac8bcce764, arg3_ma6e5abac8bcce764, arg4_ma6e5abac8bcce764, arg5_ma6e5abac8bcce764);
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class DripHangParticle extends DripParticle {
      private final ParticleOptions fallingParticle;

      @Override
      protected void postMoveUpdate() {
         this.xd *= 0.02;
         this.yd *= 0.02;
         this.zd *= 0.02;
      }

      DripHangParticle(
         ClientLevel arg0_m94859a040692eea6,
         double arg1_m94859a040692eea6,
         double arg2_m94859a040692eea6,
         double arg3_m94859a040692eea6,
         Fluid arg4_m94859a040692eea6,
         ParticleOptions arg5_m94859a040692eea6
      ) {
         super(arg0_m94859a040692eea6, arg1_m94859a040692eea6, arg2_m94859a040692eea6, arg3_m94859a040692eea6, arg4_m94859a040692eea6);
         this.fallingParticle = arg5_m94859a040692eea6;
         this.gravity *= 0.02F;
         this.lifetime = 40;
      }

      @Override
      protected void preMoveUpdate() {
         if (this.lifetime-- <= 0) {
            this.remove();
            this.level.addParticle(this.fallingParticle, this.x, this.y, this.z, this.xd, this.yd, this.zd);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class DripLandParticle extends DripParticle {
      DripLandParticle(
         ClientLevel arg0_m465e2bb15b0330e6,
         double arg1_m465e2bb15b0330e6,
         double arg2_m465e2bb15b0330e6,
         double arg3_m465e2bb15b0330e6,
         Fluid arg4_m465e2bb15b0330e6
      ) {
         super(arg0_m465e2bb15b0330e6, arg1_m465e2bb15b0330e6, arg2_m465e2bb15b0330e6, arg3_m465e2bb15b0330e6, arg4_m465e2bb15b0330e6);
         this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class DripstoneFallAndLandParticle extends DripParticle.FallAndLandParticle {
      DripstoneFallAndLandParticle(
         ClientLevel arg0_mf60f512ff6260cae,
         double arg1_mf60f512ff6260cae,
         double arg2_mf60f512ff6260cae,
         double arg3_mf60f512ff6260cae,
         Fluid arg4_mf60f512ff6260cae,
         ParticleOptions arg5_mf60f512ff6260cae
      ) {
         super(arg0_mf60f512ff6260cae, arg1_mf60f512ff6260cae, arg2_mf60f512ff6260cae, arg3_mf60f512ff6260cae, arg4_mf60f512ff6260cae, arg5_mf60f512ff6260cae);
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            SoundEvent local1_3_m08a2ade01f997a56 = this.getType() == Fluids.LAVA
               ? SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA
               : SoundEvents.POINTED_DRIPSTONE_DRIP_WATER;
            float local2_4_m08a2ade01f997a56 = Mth.randomBetween(this.random, 0.3F, 1.0F);
            this.level.playLocalSound(this.x, this.y, this.z, local1_3_m08a2ade01f997a56, SoundSource.BLOCKS, local2_4_m08a2ade01f997a56, 1.0F, false);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class FallAndLandParticle extends DripParticle.FallingParticle {
      protected final ParticleOptions landParticle;

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
         }
      }

      FallAndLandParticle(
         ClientLevel arg0_m73f625eafe5f5eca,
         double arg1_m73f625eafe5f5eca,
         double arg2_m73f625eafe5f5eca,
         double arg3_m73f625eafe5f5eca,
         Fluid arg4_m73f625eafe5f5eca,
         ParticleOptions arg5_m73f625eafe5f5eca
      ) {
         super(arg0_m73f625eafe5f5eca, arg1_m73f625eafe5f5eca, arg2_m73f625eafe5f5eca, arg3_m73f625eafe5f5eca, arg4_m73f625eafe5f5eca);
         this.landParticle = arg5_m73f625eafe5f5eca;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class FallingParticle extends DripParticle {
      FallingParticle(
         ClientLevel arg0_m72a2921a5988a190,
         double arg1_m72a2921a5988a190,
         double arg2_m72a2921a5988a190,
         double arg3_m72a2921a5988a190,
         Fluid arg4_m72a2921a5988a190,
         int arg5_m72a2921a5988a190
      ) {
         super(arg0_m72a2921a5988a190, arg1_m72a2921a5988a190, arg2_m72a2921a5988a190, arg3_m72a2921a5988a190, arg4_m72a2921a5988a190);
         this.lifetime = arg5_m72a2921a5988a190;
      }

      FallingParticle(
         ClientLevel arg0_mb05a2fffbb239673,
         double arg1_mb05a2fffbb239673,
         double arg2_mb05a2fffbb239673,
         double arg3_mb05a2fffbb239673,
         Fluid arg4_mb05a2fffbb239673
      ) {
         this(
            arg0_mb05a2fffbb239673,
            arg1_mb05a2fffbb239673,
            arg2_mb05a2fffbb239673,
            arg3_mb05a2fffbb239673,
            arg4_mb05a2fffbb239673,
            (int)(64.0 / (Math.random() * 0.8 + 0.2))
         );
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class HoneyFallAndLandParticle extends DripParticle.FallAndLandParticle {
      HoneyFallAndLandParticle(
         ClientLevel arg0_ma8ed35f76f24e123,
         double arg1_ma8ed35f76f24e123,
         double arg2_ma8ed35f76f24e123,
         double arg3_ma8ed35f76f24e123,
         Fluid arg4_ma8ed35f76f24e123,
         ParticleOptions arg5_ma8ed35f76f24e123
      ) {
         super(arg0_ma8ed35f76f24e123, arg1_ma8ed35f76f24e123, arg2_ma8ed35f76f24e123, arg3_ma8ed35f76f24e123, arg4_ma8ed35f76f24e123, arg5_ma8ed35f76f24e123);
      }

      @Override
      protected void postMoveUpdate() {
         if (this.onGround) {
            this.remove();
            this.level.addParticle(this.landParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            float local1_1_m91b9a74dc0283efa = Mth.randomBetween(this.random, 0.3F, 1.0F);
            this.level.playLocalSound(this.x, this.y, this.z, SoundEvents.BEEHIVE_DRIP, SoundSource.BLOCKS, local1_1_m91b9a74dc0283efa, 1.0F, false);
         }
      }
   }
}
