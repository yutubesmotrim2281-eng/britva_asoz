package net.minecraft.client.particle;

import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SuspendedParticle extends TextureSheetParticle {
   SuspendedParticle(
      ClientLevel arg0_m45f498f1fff0eb39,
      SpriteSet arg1_m45f498f1fff0eb39,
      double arg2_m45f498f1fff0eb39,
      double arg3_m45f498f1fff0eb39,
      double arg4_m45f498f1fff0eb39,
      double arg5_m45f498f1fff0eb39,
      double arg6_m45f498f1fff0eb39,
      double arg7_m45f498f1fff0eb39
   ) {
      super(
         arg0_m45f498f1fff0eb39,
         arg2_m45f498f1fff0eb39,
         arg3_m45f498f1fff0eb39 - 0.125,
         arg4_m45f498f1fff0eb39,
         arg5_m45f498f1fff0eb39,
         arg6_m45f498f1fff0eb39,
         arg7_m45f498f1fff0eb39
      );
      this.setSize(0.01F, 0.01F);
      this.pickSprite(arg1_m45f498f1fff0eb39);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.6F);
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.friction = 1.0F;
      this.gravity = 0.0F;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   SuspendedParticle(
      ClientLevel arg0_m82d3f2154024987a,
      SpriteSet arg1_m82d3f2154024987a,
      double arg2_m82d3f2154024987a,
      double arg3_m82d3f2154024987a,
      double arg4_m82d3f2154024987a
   ) {
      super(arg0_m82d3f2154024987a, arg2_m82d3f2154024987a, arg3_m82d3f2154024987a - 0.125, arg4_m82d3f2154024987a);
      this.setSize(0.01F, 0.01F);
      this.pickSprite(arg1_m82d3f2154024987a);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
      this.hasPhysics = false;
      this.friction = 1.0F;
      this.gravity = 0.0F;
   }

   @OnlyIn(Dist.CLIENT)
   public static class CrimsonSporeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_m85966dbba4c145c1,
         ClientLevel arg1_m85966dbba4c145c1,
         double arg2_m85966dbba4c145c1,
         double arg3_m85966dbba4c145c1,
         double arg4_m85966dbba4c145c1,
         double arg5_m85966dbba4c145c1,
         double arg6_m85966dbba4c145c1,
         double arg7_m85966dbba4c145c1
      ) {
         RandomSource local15_1_m85966dbba4c145c1 = arg1_m85966dbba4c145c1.random;
         double local16_2_m85966dbba4c145c1 = local15_1_m85966dbba4c145c1.nextGaussian() * 1.0E-6F;
         double local18_3_m85966dbba4c145c1 = local15_1_m85966dbba4c145c1.nextGaussian() * 1.0E-4F;
         double local20_4_m85966dbba4c145c1 = local15_1_m85966dbba4c145c1.nextGaussian() * 1.0E-6F;
         SuspendedParticle local22_5_m85966dbba4c145c1 = new SuspendedParticle(
            arg1_m85966dbba4c145c1,
            this.sprite,
            arg2_m85966dbba4c145c1,
            arg3_m85966dbba4c145c1,
            arg4_m85966dbba4c145c1,
            local16_2_m85966dbba4c145c1,
            local18_3_m85966dbba4c145c1,
            local20_4_m85966dbba4c145c1
         );
         local22_5_m85966dbba4c145c1.setColor(0.9F, 0.4F, 0.5F);
         return local22_5_m85966dbba4c145c1;
      }

      public CrimsonSporeProvider(SpriteSet arg0_m498d50162b467bca) {
         this.sprite = arg0_m498d50162b467bca;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class SporeBlossomAirProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public SporeBlossomAirProvider(SpriteSet arg0_mfcc33850e6139522) {
         this.sprite = arg0_mfcc33850e6139522;
      }

      public Particle createParticle(
         SimpleParticleType arg0_mb99f3ca153431e09,
         ClientLevel arg1_mb99f3ca153431e09,
         double arg2_mb99f3ca153431e09,
         double arg3_mb99f3ca153431e09,
         double arg4_mb99f3ca153431e09,
         double arg5_mb99f3ca153431e09,
         double arg6_mb99f3ca153431e09,
         double arg7_mb99f3ca153431e09
      ) {
         SuspendedParticle local15_1_mb99f3ca153431e09 = new SuspendedParticle(
            arg1_mb99f3ca153431e09, this.sprite, arg2_mb99f3ca153431e09, arg3_mb99f3ca153431e09, arg4_mb99f3ca153431e09, 0.0, -0.8F, 0.0
         ) {
            @Override
            public Optional<ParticleGroup> getParticleGroup() {
               return Optional.of(ParticleGroup.SPORE_BLOSSOM);
            }
         };
         local15_1_mb99f3ca153431e09.lifetime = Mth.randomBetweenInclusive(arg1_mb99f3ca153431e09.random, 500, 1000);
         local15_1_mb99f3ca153431e09.gravity = 0.01F;
         local15_1_mb99f3ca153431e09.setColor(0.32F, 0.5F, 0.22F);
         return local15_1_mb99f3ca153431e09;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class UnderwaterProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Particle createParticle(
         SimpleParticleType arg0_mdb6e586371d9eba7,
         ClientLevel arg1_mdb6e586371d9eba7,
         double arg2_mdb6e586371d9eba7,
         double arg3_mdb6e586371d9eba7,
         double arg4_mdb6e586371d9eba7,
         double arg5_mdb6e586371d9eba7,
         double arg6_mdb6e586371d9eba7,
         double arg7_mdb6e586371d9eba7
      ) {
         SuspendedParticle local15_1_mdb6e586371d9eba7 = new SuspendedParticle(
            arg1_mdb6e586371d9eba7, this.sprite, arg2_mdb6e586371d9eba7, arg3_mdb6e586371d9eba7, arg4_mdb6e586371d9eba7
         );
         local15_1_mdb6e586371d9eba7.setColor(0.4F, 0.4F, 0.7F);
         return local15_1_mdb6e586371d9eba7;
      }

      public UnderwaterProvider(SpriteSet arg0_m9b5b7103db5b84eb) {
         this.sprite = arg0_m9b5b7103db5b84eb;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class WarpedSporeProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public WarpedSporeProvider(SpriteSet arg0_mb4080a843c537bec) {
         this.sprite = arg0_mb4080a843c537bec;
      }

      public Particle createParticle(
         SimpleParticleType arg0_m536813b8622d015d,
         ClientLevel arg1_m536813b8622d015d,
         double arg2_m536813b8622d015d,
         double arg3_m536813b8622d015d,
         double arg4_m536813b8622d015d,
         double arg5_m536813b8622d015d,
         double arg6_m536813b8622d015d,
         double arg7_m536813b8622d015d
      ) {
         double local15_1_m536813b8622d015d = arg1_m536813b8622d015d.random.nextFloat() * -1.9 * arg1_m536813b8622d015d.random.nextFloat() * 0.1;
         SuspendedParticle local17_2_m536813b8622d015d = new SuspendedParticle(
            arg1_m536813b8622d015d, this.sprite, arg2_m536813b8622d015d, arg3_m536813b8622d015d, arg4_m536813b8622d015d, 0.0, local15_1_m536813b8622d015d, 0.0
         );
         local17_2_m536813b8622d015d.setColor(0.1F, 0.1F, 0.3F);
         local17_2_m536813b8622d015d.setSize(0.001F, 0.001F);
         return local17_2_m536813b8622d015d;
      }
   }
}
