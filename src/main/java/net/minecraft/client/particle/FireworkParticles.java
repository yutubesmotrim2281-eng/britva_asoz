package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FireworkParticles {
   @OnlyIn(Dist.CLIENT)
   public static class FlashProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_md624b4323a1a09d1,
         ClientLevel arg1_md624b4323a1a09d1,
         double arg2_md624b4323a1a09d1,
         double arg3_md624b4323a1a09d1,
         double arg4_md624b4323a1a09d1,
         double arg5_md624b4323a1a09d1,
         double arg6_md624b4323a1a09d1,
         double arg7_md624b4323a1a09d1
      ) {
         FireworkParticles.OverlayParticle local15_1_md624b4323a1a09d1 = new FireworkParticles.OverlayParticle(
            arg1_md624b4323a1a09d1, arg2_md624b4323a1a09d1, arg3_md624b4323a1a09d1, arg4_md624b4323a1a09d1
         );
         local15_1_md624b4323a1a09d1.pickSprite(this.sprite);
         return local15_1_md624b4323a1a09d1;
      }

      public FlashProvider(SpriteSet arg0_m1453079140eb6f17) {
         this.sprite = arg0_m1453079140eb6f17;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class OverlayParticle extends TextureSheetParticle {
      @Override
      public float getQuadSize(float arg0_mc6dd4428b7dbc386) {
         return 7.1F * Mth.sin((this.age + arg0_mc6dd4428b7dbc386 - 1.0F) * 0.25F * (float) Math.PI);
      }

      @Override
      public ParticleRenderType getRenderType() {
         return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
      }

      OverlayParticle(ClientLevel arg0_m9bc737932b156405, double arg1_m9bc737932b156405, double arg2_m9bc737932b156405, double arg3_m9bc737932b156405) {
         super(arg0_m9bc737932b156405, arg1_m9bc737932b156405, arg2_m9bc737932b156405, arg3_m9bc737932b156405);
         this.lifetime = 4;
      }

      @Override
      public void render(VertexConsumer arg0_m968a79206728770d, Camera arg1_m968a79206728770d, float arg2_m968a79206728770d) {
         this.setAlpha(0.6F - (this.age + arg2_m968a79206728770d - 1.0F) * 0.25F * 0.5F);
         super.render(arg0_m968a79206728770d, arg1_m968a79206728770d, arg2_m968a79206728770d);
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class SparkParticle extends SimpleAnimatedParticle {
      private boolean trail;
      private boolean twinkle;
      private final ParticleEngine engine;
      private float fadeR;
      private float fadeG;
      private float fadeB;
      private boolean hasFade;

      @Override
      public void tick() {
         super.tick();
         if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
            FireworkParticles.SparkParticle local1_1_m56fcde5ce48681f4 = new FireworkParticles.SparkParticle(
               this.level, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.engine, this.sprites
            );
            local1_1_m56fcde5ce48681f4.setAlpha(0.99F);
            local1_1_m56fcde5ce48681f4.setColor(this.rCol, this.gCol, this.bCol);
            local1_1_m56fcde5ce48681f4.age = local1_1_m56fcde5ce48681f4.lifetime / 2;
            if (this.hasFade) {
               local1_1_m56fcde5ce48681f4.hasFade = true;
               local1_1_m56fcde5ce48681f4.fadeR = this.fadeR;
               local1_1_m56fcde5ce48681f4.fadeG = this.fadeG;
               local1_1_m56fcde5ce48681f4.fadeB = this.fadeB;
            }

            local1_1_m56fcde5ce48681f4.twinkle = this.twinkle;
            this.engine.add(local1_1_m56fcde5ce48681f4);
         }
      }

      public void setTwinkle(boolean arg0_mf0daab9b88d6263e) {
         this.twinkle = arg0_mf0daab9b88d6263e;
      }

      SparkParticle(
         ClientLevel arg0_mb6210762516246e9,
         double arg1_mb6210762516246e9,
         double arg2_mb6210762516246e9,
         double arg3_mb6210762516246e9,
         double arg4_mb6210762516246e9,
         double arg5_mb6210762516246e9,
         double arg6_mb6210762516246e9,
         ParticleEngine arg7_mb6210762516246e9,
         SpriteSet arg8_mb6210762516246e9
      ) {
         super(arg0_mb6210762516246e9, arg1_mb6210762516246e9, arg2_mb6210762516246e9, arg3_mb6210762516246e9, arg8_mb6210762516246e9, 0.1F);
         this.xd = arg4_mb6210762516246e9;
         this.yd = arg5_mb6210762516246e9;
         this.zd = arg6_mb6210762516246e9;
         this.engine = arg7_mb6210762516246e9;
         this.quadSize *= 0.75F;
         this.lifetime = 48 + this.random.nextInt(12);
         this.setSpriteFromAge(arg8_mb6210762516246e9);
      }

      @Override
      public void render(VertexConsumer arg0_m0888cc3fa0f04453, Camera arg1_m0888cc3fa0f04453, float arg2_m0888cc3fa0f04453) {
         if (!this.twinkle || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
            super.render(arg0_m0888cc3fa0f04453, arg1_m0888cc3fa0f04453, arg2_m0888cc3fa0f04453);
         }
      }

      public void setTrail(boolean arg0_mc2e9704b4878c6d6) {
         this.trail = arg0_mc2e9704b4878c6d6;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SparkProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Particle createParticle(
         SimpleParticleType arg0_m6b245fd45657dcf4,
         ClientLevel arg1_m6b245fd45657dcf4,
         double arg2_m6b245fd45657dcf4,
         double arg3_m6b245fd45657dcf4,
         double arg4_m6b245fd45657dcf4,
         double arg5_m6b245fd45657dcf4,
         double arg6_m6b245fd45657dcf4,
         double arg7_m6b245fd45657dcf4
      ) {
         FireworkParticles.SparkParticle local15_1_m6b245fd45657dcf4 = new FireworkParticles.SparkParticle(
            arg1_m6b245fd45657dcf4,
            arg2_m6b245fd45657dcf4,
            arg3_m6b245fd45657dcf4,
            arg4_m6b245fd45657dcf4,
            arg5_m6b245fd45657dcf4,
            arg6_m6b245fd45657dcf4,
            arg7_m6b245fd45657dcf4,
            Minecraft.getInstance().particleEngine,
            this.sprites
         );
         local15_1_m6b245fd45657dcf4.setAlpha(0.99F);
         return local15_1_m6b245fd45657dcf4;
      }

      public SparkProvider(SpriteSet arg0_mc07adffbe05f71ba) {
         this.sprites = arg0_mc07adffbe05f71ba;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Starter extends NoRenderParticle {
      private static final double[][] CREEPER_PARTICLE_COORDS = new double[][]{
         {0.0, 0.2}, {0.2, 0.2}, {0.2, 0.6}, {0.6, 0.6}, {0.6, 0.2}, {0.2, 0.2}, {0.2, 0.0}, {0.4, 0.0}, {0.4, -0.6}, {0.2, -0.6}, {0.2, -0.4}, {0.0, -0.4}
      };
      private static final double[][] STAR_PARTICLE_COORDS = new double[][]{
         {0.0, 1.0},
         {0.3455, 0.309},
         {0.9511, 0.309},
         {0.3795918367346939, -0.12653061224489795},
         {0.6122448979591837, -0.8040816326530612},
         {0.0, -0.35918367346938773}
      };
      private int life;
      private final ParticleEngine engine;
      private final List<FireworkExplosion> explosions;
      private boolean twinkleDelay;

      private void createParticleBall(
         double arg0_mb09f887c3077ae85,
         int arg1_mb09f887c3077ae85,
         IntList arg2_mb09f887c3077ae85,
         IntList arg3_mb09f887c3077ae85,
         boolean arg4_mb09f887c3077ae85,
         boolean arg5_mb09f887c3077ae85
      ) {
         double local8_1_mb09f887c3077ae85 = this.x;
         double local10_2_mb09f887c3077ae85 = this.y;
         double local12_3_mb09f887c3077ae85 = this.z;

         for (int local14_4_mb09f887c3077ae85 = -arg1_mb09f887c3077ae85; local14_4_mb09f887c3077ae85 <= arg1_mb09f887c3077ae85; local14_4_mb09f887c3077ae85++) {
            for (int local15_5_mb09f887c3077ae85 = -arg1_mb09f887c3077ae85;
               local15_5_mb09f887c3077ae85 <= arg1_mb09f887c3077ae85;
               local15_5_mb09f887c3077ae85++
            ) {
               for (int local16_6_mb09f887c3077ae85 = -arg1_mb09f887c3077ae85;
                  local16_6_mb09f887c3077ae85 <= arg1_mb09f887c3077ae85;
                  local16_6_mb09f887c3077ae85++
               ) {
                  double local17_7_mb09f887c3077ae85 = local15_5_mb09f887c3077ae85 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                  double local19_8_mb09f887c3077ae85 = local14_4_mb09f887c3077ae85 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                  double local21_9_mb09f887c3077ae85 = local16_6_mb09f887c3077ae85 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                  double local23_10_mb09f887c3077ae85 = Math.sqrt(
                           local17_7_mb09f887c3077ae85 * local17_7_mb09f887c3077ae85
                              + local19_8_mb09f887c3077ae85 * local19_8_mb09f887c3077ae85
                              + local21_9_mb09f887c3077ae85 * local21_9_mb09f887c3077ae85
                        )
                        / arg0_mb09f887c3077ae85
                     + this.random.nextGaussian() * 0.05;
                  this.createParticle(
                     local8_1_mb09f887c3077ae85,
                     local10_2_mb09f887c3077ae85,
                     local12_3_mb09f887c3077ae85,
                     local17_7_mb09f887c3077ae85 / local23_10_mb09f887c3077ae85,
                     local19_8_mb09f887c3077ae85 / local23_10_mb09f887c3077ae85,
                     local21_9_mb09f887c3077ae85 / local23_10_mb09f887c3077ae85,
                     arg2_mb09f887c3077ae85,
                     arg3_mb09f887c3077ae85,
                     arg4_mb09f887c3077ae85,
                     arg5_mb09f887c3077ae85
                  );
                  if (local14_4_mb09f887c3077ae85 != -arg1_mb09f887c3077ae85
                     && local14_4_mb09f887c3077ae85 != arg1_mb09f887c3077ae85
                     && local15_5_mb09f887c3077ae85 != -arg1_mb09f887c3077ae85
                     && local15_5_mb09f887c3077ae85 != arg1_mb09f887c3077ae85) {
                     local16_6_mb09f887c3077ae85 += arg1_mb09f887c3077ae85 * 2 - 1;
                  }
               }
            }
         }
      }

      private void createParticle(
         double arg0_m50820afc0d2557e2,
         double arg1_m50820afc0d2557e2,
         double arg2_m50820afc0d2557e2,
         double arg3_m50820afc0d2557e2,
         double arg4_m50820afc0d2557e2,
         double arg5_m50820afc0d2557e2,
         IntList arg6_m50820afc0d2557e2,
         IntList arg7_m50820afc0d2557e2,
         boolean arg8_m50820afc0d2557e2,
         boolean arg9_m50820afc0d2557e2
      ) {
         FireworkParticles.SparkParticle local17_1_m50820afc0d2557e2 = (FireworkParticles.SparkParticle)this.engine
            .createParticle(
               ParticleTypes.FIREWORK,
               arg0_m50820afc0d2557e2,
               arg1_m50820afc0d2557e2,
               arg2_m50820afc0d2557e2,
               arg3_m50820afc0d2557e2,
               arg4_m50820afc0d2557e2,
               arg5_m50820afc0d2557e2
            );
         local17_1_m50820afc0d2557e2.setTrail(arg8_m50820afc0d2557e2);
         local17_1_m50820afc0d2557e2.setTwinkle(arg9_m50820afc0d2557e2);
         local17_1_m50820afc0d2557e2.setAlpha(0.99F);
         local17_1_m50820afc0d2557e2.setColor(Util.getRandom(arg6_m50820afc0d2557e2, this.random));
         if (!arg7_m50820afc0d2557e2.isEmpty()) {
            local17_1_m50820afc0d2557e2.setFadeColor(Util.getRandom(arg7_m50820afc0d2557e2, this.random));
         }
      }

      @Override
      public void tick() {
         if (this.life == 0) {
            boolean local1_1_m1d2d3310ab4db09d = this.isFarAwayFromCamera();
            boolean local2_2_m1d2d3310ab4db09d = false;
            if (this.explosions.size() >= 3) {
               local2_2_m1d2d3310ab4db09d = true;
            } else {
               for (FireworkExplosion local4_5_m1d2d3310ab4db09d : this.explosions) {
                  if (local4_5_m1d2d3310ab4db09d.shape() == FireworkExplosion.Shape.LARGE_BALL) {
                     local2_2_m1d2d3310ab4db09d = true;
                     break;
                  }
               }
            }

            SoundEvent local3_10_m1d2d3310ab4db09d;
            if (local2_2_m1d2d3310ab4db09d) {
               local3_10_m1d2d3310ab4db09d = local1_1_m1d2d3310ab4db09d ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
            } else {
               local3_10_m1d2d3310ab4db09d = local1_1_m1d2d3310ab4db09d ? SoundEvents.FIREWORK_ROCKET_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_BLAST;
            }

            this.level
               .playLocalSound(this.x, this.y, this.z, local3_10_m1d2d3310ab4db09d, SoundSource.AMBIENT, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
         }

         if (this.life % 2 == 0 && this.life / 2 < this.explosions.size()) {
            int local1_16_m1d2d3310ab4db09d = this.life / 2;
            FireworkExplosion local2_17_m1d2d3310ab4db09d = this.explosions.get(local1_16_m1d2d3310ab4db09d);
            boolean local3_18_m1d2d3310ab4db09d = local2_17_m1d2d3310ab4db09d.hasTrail();
            boolean local4_19_m1d2d3310ab4db09d = local2_17_m1d2d3310ab4db09d.hasTwinkle();
            IntList local5_20_m1d2d3310ab4db09d = local2_17_m1d2d3310ab4db09d.colors();
            IntList local6_21_m1d2d3310ab4db09d = local2_17_m1d2d3310ab4db09d.fadeColors();
            if (local5_20_m1d2d3310ab4db09d.isEmpty()) {
               local5_20_m1d2d3310ab4db09d = IntList.of(DyeColor.BLACK.getFireworkColor());
            }

            switch (local2_17_m1d2d3310ab4db09d.shape()) {
               case SMALL_BALL:
                  this.createParticleBall(
                     0.25, 2, local5_20_m1d2d3310ab4db09d, local6_21_m1d2d3310ab4db09d, local3_18_m1d2d3310ab4db09d, local4_19_m1d2d3310ab4db09d
                  );
                  break;
               case LARGE_BALL:
                  this.createParticleBall(
                     0.5, 4, local5_20_m1d2d3310ab4db09d, local6_21_m1d2d3310ab4db09d, local3_18_m1d2d3310ab4db09d, local4_19_m1d2d3310ab4db09d
                  );
                  break;
               case STAR:
                  this.createParticleShape(
                     0.5,
                     STAR_PARTICLE_COORDS,
                     local5_20_m1d2d3310ab4db09d,
                     local6_21_m1d2d3310ab4db09d,
                     local3_18_m1d2d3310ab4db09d,
                     local4_19_m1d2d3310ab4db09d,
                     false
                  );
                  break;
               case CREEPER:
                  this.createParticleShape(
                     0.5,
                     CREEPER_PARTICLE_COORDS,
                     local5_20_m1d2d3310ab4db09d,
                     local6_21_m1d2d3310ab4db09d,
                     local3_18_m1d2d3310ab4db09d,
                     local4_19_m1d2d3310ab4db09d,
                     true
                  );
                  break;
               case BURST:
                  this.createParticleBurst(local5_20_m1d2d3310ab4db09d, local6_21_m1d2d3310ab4db09d, local3_18_m1d2d3310ab4db09d, local4_19_m1d2d3310ab4db09d);
            }

            int local7_29_m1d2d3310ab4db09d = local5_20_m1d2d3310ab4db09d.getInt(0);
            Particle local8_30_m1d2d3310ab4db09d = this.engine.createParticle(ParticleTypes.FLASH, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            local8_30_m1d2d3310ab4db09d.setColor(
               ARGB.red(local7_29_m1d2d3310ab4db09d) / 255.0F,
               ARGB.green(local7_29_m1d2d3310ab4db09d) / 255.0F,
               ARGB.blue(local7_29_m1d2d3310ab4db09d) / 255.0F
            );
         }

         this.life++;
         if (this.life > this.lifetime) {
            if (this.twinkleDelay) {
               boolean local1_32_m1d2d3310ab4db09d = this.isFarAwayFromCamera();
               SoundEvent local2_35_m1d2d3310ab4db09d = local1_32_m1d2d3310ab4db09d
                  ? SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR
                  : SoundEvents.FIREWORK_ROCKET_TWINKLE;
               this.level
                  .playLocalSound(this.x, this.y, this.z, local2_35_m1d2d3310ab4db09d, SoundSource.AMBIENT, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
            }

            this.remove();
         }
      }

      private void createParticleBurst(
         IntList arg0_med8871adc28d7f80, IntList arg1_med8871adc28d7f80, boolean arg2_med8871adc28d7f80, boolean arg3_med8871adc28d7f80
      ) {
         double local5_1_med8871adc28d7f80 = this.random.nextGaussian() * 0.05;
         double local7_2_med8871adc28d7f80 = this.random.nextGaussian() * 0.05;

         for (int local9_3_med8871adc28d7f80 = 0; local9_3_med8871adc28d7f80 < 70; local9_3_med8871adc28d7f80++) {
            double local10_4_med8871adc28d7f80 = this.xd * 0.5 + this.random.nextGaussian() * 0.15 + local5_1_med8871adc28d7f80;
            double local12_5_med8871adc28d7f80 = this.zd * 0.5 + this.random.nextGaussian() * 0.15 + local7_2_med8871adc28d7f80;
            double local14_6_med8871adc28d7f80 = this.yd * 0.5 + this.random.nextDouble() * 0.5;
            this.createParticle(
               this.x,
               this.y,
               this.z,
               local10_4_med8871adc28d7f80,
               local14_6_med8871adc28d7f80,
               local12_5_med8871adc28d7f80,
               arg0_med8871adc28d7f80,
               arg1_med8871adc28d7f80,
               arg2_med8871adc28d7f80,
               arg3_med8871adc28d7f80
            );
         }
      }

      private boolean isFarAwayFromCamera() {
         Minecraft local1_1_m72d144755d0d7bf1 = Minecraft.getInstance();
         return local1_1_m72d144755d0d7bf1.gameRenderer.getMainCamera().getPosition().distanceToSqr(this.x, this.y, this.z) >= 256.0;
      }

      public Starter(
         ClientLevel arg0_ma679210933d7815e,
         double arg1_ma679210933d7815e,
         double arg2_ma679210933d7815e,
         double arg3_ma679210933d7815e,
         double arg4_ma679210933d7815e,
         double arg5_ma679210933d7815e,
         double arg6_ma679210933d7815e,
         ParticleEngine arg7_ma679210933d7815e,
         List<FireworkExplosion> arg8_ma679210933d7815e
      ) {
         super(arg0_ma679210933d7815e, arg1_ma679210933d7815e, arg2_ma679210933d7815e, arg3_ma679210933d7815e);
         this.xd = arg4_ma679210933d7815e;
         this.yd = arg5_ma679210933d7815e;
         this.zd = arg6_ma679210933d7815e;
         this.engine = arg7_ma679210933d7815e;
         if (arg8_ma679210933d7815e.isEmpty()) {
            throw new IllegalArgumentException("Cannot create firework starter with no explosions");
         }

         this.explosions = arg8_ma679210933d7815e;
         this.lifetime = arg8_ma679210933d7815e.size() * 2 - 1;

         for (FireworkExplosion local17_3_ma679210933d7815e : arg8_ma679210933d7815e) {
            if (local17_3_ma679210933d7815e.hasTwinkle()) {
               this.twinkleDelay = true;
               this.lifetime += 15;
               break;
            }
         }
      }

      private void createParticleShape(
         double arg0_m3cd35e100854c47f,
         double[][] arg1_m3cd35e100854c47f,
         IntList arg2_m3cd35e100854c47f,
         IntList arg3_m3cd35e100854c47f,
         boolean arg4_m3cd35e100854c47f,
         boolean arg5_m3cd35e100854c47f,
         boolean arg6_m3cd35e100854c47f
      ) {
         double local9_1_m3cd35e100854c47f = arg1_m3cd35e100854c47f[0][0];
         double local11_2_m3cd35e100854c47f = arg1_m3cd35e100854c47f[0][1];
         this.createParticle(
            this.x,
            this.y,
            this.z,
            local9_1_m3cd35e100854c47f * arg0_m3cd35e100854c47f,
            local11_2_m3cd35e100854c47f * arg0_m3cd35e100854c47f,
            0.0,
            arg2_m3cd35e100854c47f,
            arg3_m3cd35e100854c47f,
            arg4_m3cd35e100854c47f,
            arg5_m3cd35e100854c47f
         );
         float local13_3_m3cd35e100854c47f = this.random.nextFloat() * (float) Math.PI;
         double local14_6_m3cd35e100854c47f = arg6_m3cd35e100854c47f ? 0.034 : 0.34;

         for (int local16_7_m3cd35e100854c47f = 0; local16_7_m3cd35e100854c47f < 3; local16_7_m3cd35e100854c47f++) {
            double local17_8_m3cd35e100854c47f = local13_3_m3cd35e100854c47f + local16_7_m3cd35e100854c47f * (float) Math.PI * local14_6_m3cd35e100854c47f;
            double local19_9_m3cd35e100854c47f = local9_1_m3cd35e100854c47f;
            double local21_10_m3cd35e100854c47f = local11_2_m3cd35e100854c47f;

            for (int local23_11_m3cd35e100854c47f = 1; local23_11_m3cd35e100854c47f < arg1_m3cd35e100854c47f.length; local23_11_m3cd35e100854c47f++) {
               double local24_12_m3cd35e100854c47f = arg1_m3cd35e100854c47f[local23_11_m3cd35e100854c47f][0];
               double local26_13_m3cd35e100854c47f = arg1_m3cd35e100854c47f[local23_11_m3cd35e100854c47f][1];

               for (double local28_14_m3cd35e100854c47f = 0.25; local28_14_m3cd35e100854c47f <= 1.0; local28_14_m3cd35e100854c47f += 0.25) {
                  double local30_15_m3cd35e100854c47f = Mth.lerp(local28_14_m3cd35e100854c47f, local19_9_m3cd35e100854c47f, local24_12_m3cd35e100854c47f)
                     * arg0_m3cd35e100854c47f;
                  double local32_16_m3cd35e100854c47f = Mth.lerp(local28_14_m3cd35e100854c47f, local21_10_m3cd35e100854c47f, local26_13_m3cd35e100854c47f)
                     * arg0_m3cd35e100854c47f;
                  double local34_17_m3cd35e100854c47f = local30_15_m3cd35e100854c47f * Math.sin(local17_8_m3cd35e100854c47f);
                  local30_15_m3cd35e100854c47f *= Math.cos(local17_8_m3cd35e100854c47f);

                  for (double local36_18_m3cd35e100854c47f = -1.0; local36_18_m3cd35e100854c47f <= 1.0; local36_18_m3cd35e100854c47f += 2.0) {
                     this.createParticle(
                        this.x,
                        this.y,
                        this.z,
                        local30_15_m3cd35e100854c47f * local36_18_m3cd35e100854c47f,
                        local32_16_m3cd35e100854c47f,
                        local34_17_m3cd35e100854c47f * local36_18_m3cd35e100854c47f,
                        arg2_m3cd35e100854c47f,
                        arg3_m3cd35e100854c47f,
                        arg4_m3cd35e100854c47f,
                        arg5_m3cd35e100854c47f
                     );
                  }
               }

               local19_9_m3cd35e100854c47f = local24_12_m3cd35e100854c47f;
               local21_10_m3cd35e100854c47f = local26_13_m3cd35e100854c47f;
            }
         }
      }
   }
}
