package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpellParticle extends TextureSheetParticle {
   private static final RandomSource RANDOM = RandomSource.create();
   private final SpriteSet sprites;
   private float originalAlpha = 1.0F;

   @Override
   protected void setAlpha(float arg0_m479001b3a188a990) {
      super.setAlpha(arg0_m479001b3a188a990);
      this.originalAlpha = arg0_m479001b3a188a990;
   }

   SpellParticle(
      ClientLevel arg0_m881203aea97917af,
      double arg1_m881203aea97917af,
      double arg2_m881203aea97917af,
      double arg3_m881203aea97917af,
      double arg4_m881203aea97917af,
      double arg5_m881203aea97917af,
      double arg6_m881203aea97917af,
      SpriteSet arg7_m881203aea97917af
   ) {
      super(
         arg0_m881203aea97917af,
         arg1_m881203aea97917af,
         arg2_m881203aea97917af,
         arg3_m881203aea97917af,
         0.5 - RANDOM.nextDouble(),
         arg5_m881203aea97917af,
         0.5 - RANDOM.nextDouble()
      );
      this.friction = 0.96F;
      this.gravity = -0.1F;
      this.speedUpWhenYMotionIsBlocked = true;
      this.sprites = arg7_m881203aea97917af;
      this.yd *= 0.2F;
      if (arg4_m881203aea97917af == 0.0 && arg6_m881203aea97917af == 0.0) {
         this.xd *= 0.1F;
         this.zd *= 0.1F;
      }

      this.quadSize *= 0.75F;
      this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.setSpriteFromAge(arg7_m881203aea97917af);
      if (this.isCloseToScopingPlayer()) {
         this.setAlpha(0.0F);
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (this.isCloseToScopingPlayer()) {
         this.alpha = 0.0F;
      } else {
         this.alpha = Mth.lerp(0.05F, this.alpha, this.originalAlpha);
      }
   }

   private boolean isCloseToScopingPlayer() {
      Minecraft local1_1_mc53d708da028d924 = Minecraft.getInstance();
      LocalPlayer local2_2_mc53d708da028d924 = local1_1_mc53d708da028d924.player;
      return local2_2_mc53d708da028d924 != null
         && local2_2_mc53d708da028d924.getEyePosition().distanceToSqr(this.x, this.y, this.z) <= 9.0
         && local1_1_mc53d708da028d924.options.getCameraType().isFirstPerson()
         && local2_2_mc53d708da028d924.isScoping();
   }

   @OnlyIn(Dist.CLIENT)
   public static class InstantProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m4d78e407f680a96c,
         ClientLevel arg1_m4d78e407f680a96c,
         double arg2_m4d78e407f680a96c,
         double arg3_m4d78e407f680a96c,
         double arg4_m4d78e407f680a96c,
         double arg5_m4d78e407f680a96c,
         double arg6_m4d78e407f680a96c,
         double arg7_m4d78e407f680a96c
      ) {
         return new SpellParticle(
            arg1_m4d78e407f680a96c,
            arg2_m4d78e407f680a96c,
            arg3_m4d78e407f680a96c,
            arg4_m4d78e407f680a96c,
            arg5_m4d78e407f680a96c,
            arg6_m4d78e407f680a96c,
            arg7_m4d78e407f680a96c,
            this.sprite
         );
      }

      public InstantProvider(SpriteSet arg0_mc82409f42f8726f7) {
         this.sprite = arg0_mc82409f42f8726f7;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class MobEffectProvider implements ParticleProvider<ColorParticleOption> {
      private final SpriteSet sprite;

      public Particle createParticle(
         ColorParticleOption arg0_m4e79cd011a9b6f51,
         ClientLevel arg1_m4e79cd011a9b6f51,
         double arg2_m4e79cd011a9b6f51,
         double arg3_m4e79cd011a9b6f51,
         double arg4_m4e79cd011a9b6f51,
         double arg5_m4e79cd011a9b6f51,
         double arg6_m4e79cd011a9b6f51,
         double arg7_m4e79cd011a9b6f51
      ) {
         Particle local15_1_m4e79cd011a9b6f51 = new SpellParticle(
            arg1_m4e79cd011a9b6f51,
            arg2_m4e79cd011a9b6f51,
            arg3_m4e79cd011a9b6f51,
            arg4_m4e79cd011a9b6f51,
            arg5_m4e79cd011a9b6f51,
            arg6_m4e79cd011a9b6f51,
            arg7_m4e79cd011a9b6f51,
            this.sprite
         );
         local15_1_m4e79cd011a9b6f51.setColor(arg0_m4e79cd011a9b6f51.getRed(), arg0_m4e79cd011a9b6f51.getGreen(), arg0_m4e79cd011a9b6f51.getBlue());
         local15_1_m4e79cd011a9b6f51.setAlpha(arg0_m4e79cd011a9b6f51.getAlpha());
         return local15_1_m4e79cd011a9b6f51;
      }

      public MobEffectProvider(SpriteSet arg0_m6ef864cfb180c9de) {
         this.sprite = arg0_m6ef864cfb180c9de;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet arg0_mf83973e38854b11f) {
         this.sprite = arg0_mf83973e38854b11f;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m742601383db8a90a,
         ClientLevel arg1_m742601383db8a90a,
         double arg2_m742601383db8a90a,
         double arg3_m742601383db8a90a,
         double arg4_m742601383db8a90a,
         double arg5_m742601383db8a90a,
         double arg6_m742601383db8a90a,
         double arg7_m742601383db8a90a
      ) {
         return new SpellParticle(
            arg1_m742601383db8a90a,
            arg2_m742601383db8a90a,
            arg3_m742601383db8a90a,
            arg4_m742601383db8a90a,
            arg5_m742601383db8a90a,
            arg6_m742601383db8a90a,
            arg7_m742601383db8a90a,
            this.sprite
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class WitchProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WitchProvider(SpriteSet arg0_m5d6565925af20bbe) {
         this.sprite = arg0_m5d6565925af20bbe;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m9fb87aa868210b8b,
         ClientLevel arg1_m9fb87aa868210b8b,
         double arg2_m9fb87aa868210b8b,
         double arg3_m9fb87aa868210b8b,
         double arg4_m9fb87aa868210b8b,
         double arg5_m9fb87aa868210b8b,
         double arg6_m9fb87aa868210b8b,
         double arg7_m9fb87aa868210b8b
      ) {
         SpellParticle local15_1_m9fb87aa868210b8b = new SpellParticle(
            arg1_m9fb87aa868210b8b,
            arg2_m9fb87aa868210b8b,
            arg3_m9fb87aa868210b8b,
            arg4_m9fb87aa868210b8b,
            arg5_m9fb87aa868210b8b,
            arg6_m9fb87aa868210b8b,
            arg7_m9fb87aa868210b8b,
            this.sprite
         );
         float local16_2_m9fb87aa868210b8b = arg1_m9fb87aa868210b8b.random.nextFloat() * 0.5F + 0.35F;
         local15_1_m9fb87aa868210b8b.setColor(1.0F * local16_2_m9fb87aa868210b8b, 0.0F * local16_2_m9fb87aa868210b8b, 1.0F * local16_2_m9fb87aa868210b8b);
         return local15_1_m9fb87aa868210b8b;
      }
   }
}
