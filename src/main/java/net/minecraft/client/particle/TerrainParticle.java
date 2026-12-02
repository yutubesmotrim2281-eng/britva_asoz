package net.minecraft.client.particle;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TerrainParticle extends TextureSheetParticle {
   private final BlockPos pos;
   private final float uo;
   private final float vo;

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.TERRAIN_SHEET;
   }

   public TerrainParticle(
      ClientLevel arg0_mc57a56e138965d22,
      double arg1_mc57a56e138965d22,
      double arg2_mc57a56e138965d22,
      double arg3_mc57a56e138965d22,
      double arg4_mc57a56e138965d22,
      double arg5_mc57a56e138965d22,
      double arg6_mc57a56e138965d22,
      BlockState arg7_mc57a56e138965d22,
      BlockPos arg8_mc57a56e138965d22
   ) {
      super(
         arg0_mc57a56e138965d22,
         arg1_mc57a56e138965d22,
         arg2_mc57a56e138965d22,
         arg3_mc57a56e138965d22,
         arg4_mc57a56e138965d22,
         arg5_mc57a56e138965d22,
         arg6_mc57a56e138965d22
      );
      this.pos = arg8_mc57a56e138965d22;
      this.setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(arg7_mc57a56e138965d22));
      this.gravity = 1.0F;
      this.rCol = 0.6F;
      this.gCol = 0.6F;
      this.bCol = 0.6F;
      if (!arg7_mc57a56e138965d22.is(Blocks.GRASS_BLOCK)) {
         int local16_1_mc57a56e138965d22 = Minecraft.getInstance()
            .getBlockColors()
            .getColor(arg7_mc57a56e138965d22, arg0_mc57a56e138965d22, arg8_mc57a56e138965d22, 0);
         this.rCol *= (local16_1_mc57a56e138965d22 >> 16 & 0xFF) / 255.0F;
         this.gCol *= (local16_1_mc57a56e138965d22 >> 8 & 0xFF) / 255.0F;
         this.bCol *= (local16_1_mc57a56e138965d22 & 0xFF) / 255.0F;
      }

      this.quadSize /= 2.0F;
      this.uo = this.random.nextFloat() * 3.0F;
      this.vo = this.random.nextFloat() * 3.0F;
   }

   @Override
   protected float getV1() {
      return this.sprite.getV((this.vo + 1.0F) / 4.0F);
   }

   @Override
   protected float getU0() {
      return this.sprite.getU((this.uo + 1.0F) / 4.0F);
   }

   public TerrainParticle(
      ClientLevel arg0_m1ccbc3d4d2238e7f,
      double arg1_m1ccbc3d4d2238e7f,
      double arg2_m1ccbc3d4d2238e7f,
      double arg3_m1ccbc3d4d2238e7f,
      double arg4_m1ccbc3d4d2238e7f,
      double arg5_m1ccbc3d4d2238e7f,
      double arg6_m1ccbc3d4d2238e7f,
      BlockState arg7_m1ccbc3d4d2238e7f
   ) {
      this(
         arg0_m1ccbc3d4d2238e7f,
         arg1_m1ccbc3d4d2238e7f,
         arg2_m1ccbc3d4d2238e7f,
         arg3_m1ccbc3d4d2238e7f,
         arg4_m1ccbc3d4d2238e7f,
         arg5_m1ccbc3d4d2238e7f,
         arg6_m1ccbc3d4d2238e7f,
         arg7_m1ccbc3d4d2238e7f,
         BlockPos.containing(arg1_m1ccbc3d4d2238e7f, arg2_m1ccbc3d4d2238e7f, arg3_m1ccbc3d4d2238e7f)
      );
   }

   @Override
   public int getLightColor(float arg0_mb5d0415d59fc973b) {
      int local2_1_mb5d0415d59fc973b = super.getLightColor(arg0_mb5d0415d59fc973b);
      return local2_1_mb5d0415d59fc973b == 0 && this.level.hasChunkAt(this.pos)
         ? LevelRenderer.getLightColor(this.level, this.pos)
         : local2_1_mb5d0415d59fc973b;
   }

   @Override
   protected float getU1() {
      return this.sprite.getU(this.uo / 4.0F);
   }

   @Override
   protected float getV0() {
      return this.sprite.getV(this.vo / 4.0F);
   }

   @Nullable
   static TerrainParticle createTerrainParticle(
      BlockParticleOption arg0_m0cc8d541973fb0e9,
      ClientLevel arg1_m0cc8d541973fb0e9,
      double arg2_m0cc8d541973fb0e9,
      double arg3_m0cc8d541973fb0e9,
      double arg4_m0cc8d541973fb0e9,
      double arg5_m0cc8d541973fb0e9,
      double arg6_m0cc8d541973fb0e9,
      double arg7_m0cc8d541973fb0e9
   ) {
      BlockState local14_1_m0cc8d541973fb0e9 = arg0_m0cc8d541973fb0e9.getState();
      return !local14_1_m0cc8d541973fb0e9.isAir()
            && !local14_1_m0cc8d541973fb0e9.is(Blocks.MOVING_PISTON)
            && local14_1_m0cc8d541973fb0e9.shouldSpawnTerrainParticles()
         ? new TerrainParticle(
            arg1_m0cc8d541973fb0e9,
            arg2_m0cc8d541973fb0e9,
            arg3_m0cc8d541973fb0e9,
            arg4_m0cc8d541973fb0e9,
            arg5_m0cc8d541973fb0e9,
            arg6_m0cc8d541973fb0e9,
            arg7_m0cc8d541973fb0e9,
            local14_1_m0cc8d541973fb0e9
         )
         : null;
   }

   @OnlyIn(Dist.CLIENT)
   public static class CrumblingProvider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption arg0_md55dde0e9a18a163,
         ClientLevel arg1_md55dde0e9a18a163,
         double arg2_md55dde0e9a18a163,
         double arg3_md55dde0e9a18a163,
         double arg4_md55dde0e9a18a163,
         double arg5_md55dde0e9a18a163,
         double arg6_md55dde0e9a18a163,
         double arg7_md55dde0e9a18a163
      ) {
         Particle local15_1_md55dde0e9a18a163 = TerrainParticle.createTerrainParticle(
            arg0_md55dde0e9a18a163,
            arg1_md55dde0e9a18a163,
            arg2_md55dde0e9a18a163,
            arg3_md55dde0e9a18a163,
            arg4_md55dde0e9a18a163,
            arg5_md55dde0e9a18a163,
            arg6_md55dde0e9a18a163,
            arg7_md55dde0e9a18a163
         );
         if (local15_1_md55dde0e9a18a163 != null) {
            local15_1_md55dde0e9a18a163.setParticleSpeed(0.0, 0.0, 0.0);
            local15_1_md55dde0e9a18a163.setLifetime(arg1_md55dde0e9a18a163.random.nextInt(10) + 1);
         }

         return local15_1_md55dde0e9a18a163;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class DustPillarProvider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption arg0_m0dc5670007dd4502,
         ClientLevel arg1_m0dc5670007dd4502,
         double arg2_m0dc5670007dd4502,
         double arg3_m0dc5670007dd4502,
         double arg4_m0dc5670007dd4502,
         double arg5_m0dc5670007dd4502,
         double arg6_m0dc5670007dd4502,
         double arg7_m0dc5670007dd4502
      ) {
         Particle local15_1_m0dc5670007dd4502 = TerrainParticle.createTerrainParticle(
            arg0_m0dc5670007dd4502,
            arg1_m0dc5670007dd4502,
            arg2_m0dc5670007dd4502,
            arg3_m0dc5670007dd4502,
            arg4_m0dc5670007dd4502,
            arg5_m0dc5670007dd4502,
            arg6_m0dc5670007dd4502,
            arg7_m0dc5670007dd4502
         );
         if (local15_1_m0dc5670007dd4502 != null) {
            local15_1_m0dc5670007dd4502.setParticleSpeed(
               arg1_m0dc5670007dd4502.random.nextGaussian() / 30.0,
               arg6_m0dc5670007dd4502 + arg1_m0dc5670007dd4502.random.nextGaussian() / 2.0,
               arg1_m0dc5670007dd4502.random.nextGaussian() / 30.0
            );
            local15_1_m0dc5670007dd4502.setLifetime(arg1_m0dc5670007dd4502.random.nextInt(20) + 20);
         }

         return local15_1_m0dc5670007dd4502;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<BlockParticleOption> {
      @Nullable
      public Particle createParticle(
         BlockParticleOption arg0_m583d5b2d378bf0f1,
         ClientLevel arg1_m583d5b2d378bf0f1,
         double arg2_m583d5b2d378bf0f1,
         double arg3_m583d5b2d378bf0f1,
         double arg4_m583d5b2d378bf0f1,
         double arg5_m583d5b2d378bf0f1,
         double arg6_m583d5b2d378bf0f1,
         double arg7_m583d5b2d378bf0f1
      ) {
         return TerrainParticle.createTerrainParticle(
            arg0_m583d5b2d378bf0f1,
            arg1_m583d5b2d378bf0f1,
            arg2_m583d5b2d378bf0f1,
            arg3_m583d5b2d378bf0f1,
            arg4_m583d5b2d378bf0f1,
            arg5_m583d5b2d378bf0f1,
            arg6_m583d5b2d378bf0f1,
            arg7_m583d5b2d378bf0f1
         );
      }
   }
}
