package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class DustColorTransitionParticle extends DustParticleBase<DustColorTransitionOptions> {
   private final Vector3f fromColor;
   private final Vector3f toColor;

   private Vector3f randomizeColor(Vector3f arg0_me372b80fbd1fd94d, float arg1_me372b80fbd1fd94d) {
      return new Vector3f(
         this.randomizeColor(arg0_me372b80fbd1fd94d.x(), arg1_me372b80fbd1fd94d),
         this.randomizeColor(arg0_me372b80fbd1fd94d.y(), arg1_me372b80fbd1fd94d),
         this.randomizeColor(arg0_me372b80fbd1fd94d.z(), arg1_me372b80fbd1fd94d)
      );
   }

   @Override
   public void render(VertexConsumer arg0_m9021c2c51e275597, Camera arg1_m9021c2c51e275597, float arg2_m9021c2c51e275597) {
      this.lerpColors(arg2_m9021c2c51e275597);
      super.render(arg0_m9021c2c51e275597, arg1_m9021c2c51e275597, arg2_m9021c2c51e275597);
   }

   protected DustColorTransitionParticle(
      ClientLevel arg0_mff93a67acf130bbc,
      double arg1_mff93a67acf130bbc,
      double arg2_mff93a67acf130bbc,
      double arg3_mff93a67acf130bbc,
      double arg4_mff93a67acf130bbc,
      double arg5_mff93a67acf130bbc,
      double arg6_mff93a67acf130bbc,
      DustColorTransitionOptions arg7_mff93a67acf130bbc,
      SpriteSet arg8_mff93a67acf130bbc
   ) {
      super(
         arg0_mff93a67acf130bbc,
         arg1_mff93a67acf130bbc,
         arg2_mff93a67acf130bbc,
         arg3_mff93a67acf130bbc,
         arg4_mff93a67acf130bbc,
         arg5_mff93a67acf130bbc,
         arg6_mff93a67acf130bbc,
         arg7_mff93a67acf130bbc,
         arg8_mff93a67acf130bbc
      );
      float local16_1_mff93a67acf130bbc = this.random.nextFloat() * 0.4F + 0.6F;
      this.fromColor = this.randomizeColor(arg7_mff93a67acf130bbc.getFromColor(), local16_1_mff93a67acf130bbc);
      this.toColor = this.randomizeColor(arg7_mff93a67acf130bbc.getToColor(), local16_1_mff93a67acf130bbc);
   }

   private void lerpColors(float arg0_me52b2fac2f22e293) {
      float local2_1_me52b2fac2f22e293 = (this.age + arg0_me52b2fac2f22e293) / (this.lifetime + 1.0F);
      Vector3f local3_2_me52b2fac2f22e293 = new Vector3f(this.fromColor).lerp(this.toColor, local2_1_me52b2fac2f22e293);
      this.rCol = local3_2_me52b2fac2f22e293.x();
      this.gCol = local3_2_me52b2fac2f22e293.y();
      this.bCol = local3_2_me52b2fac2f22e293.z();
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<DustColorTransitionOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet arg0_m95a1bd786bfaf6df) {
         this.sprites = arg0_m95a1bd786bfaf6df;
      }

      public Particle createParticle(
         DustColorTransitionOptions arg0_ma40576368eab19d1,
         ClientLevel arg1_ma40576368eab19d1,
         double arg2_ma40576368eab19d1,
         double arg3_ma40576368eab19d1,
         double arg4_ma40576368eab19d1,
         double arg5_ma40576368eab19d1,
         double arg6_ma40576368eab19d1,
         double arg7_ma40576368eab19d1
      ) {
         return new DustColorTransitionParticle(
            arg1_ma40576368eab19d1,
            arg2_ma40576368eab19d1,
            arg3_ma40576368eab19d1,
            arg4_ma40576368eab19d1,
            arg5_ma40576368eab19d1,
            arg6_ma40576368eab19d1,
            arg7_ma40576368eab19d1,
            arg0_ma40576368eab19d1,
            this.sprites
         );
      }
   }
}
