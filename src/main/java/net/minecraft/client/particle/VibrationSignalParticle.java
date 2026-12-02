package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.VibrationParticleOption;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public class VibrationSignalParticle extends TextureSheetParticle {
   private final PositionSource target;
   private float rot;
   private float rotO;
   private float pitch;
   private float pitchO;

   @Override
   public int getLightColor(float arg0_m18db06eba9af6d5b) {
      return 240;
   }

   @Override
   public void render(VertexConsumer arg0_me9a3f6a43521263f, Camera arg1_me9a3f6a43521263f, float arg2_me9a3f6a43521263f) {
      float local4_1_me9a3f6a43521263f = Mth.sin((this.age + arg2_me9a3f6a43521263f - (float) (Math.PI * 2)) * 0.05F) * 2.0F;
      float local5_2_me9a3f6a43521263f = Mth.lerp(arg2_me9a3f6a43521263f, this.rotO, this.rot);
      float local6_3_me9a3f6a43521263f = Mth.lerp(arg2_me9a3f6a43521263f, this.pitchO, this.pitch) + (float) (Math.PI / 2);
      Quaternionf local7_4_me9a3f6a43521263f = new Quaternionf();
      local7_4_me9a3f6a43521263f.rotationY(local5_2_me9a3f6a43521263f).rotateX(-local6_3_me9a3f6a43521263f).rotateY(local4_1_me9a3f6a43521263f);
      this.renderRotatedQuad(arg0_me9a3f6a43521263f, arg1_me9a3f6a43521263f, local7_4_me9a3f6a43521263f, arg2_me9a3f6a43521263f);
      local7_4_me9a3f6a43521263f.rotationY((float) -Math.PI + local5_2_me9a3f6a43521263f)
         .rotateX(local6_3_me9a3f6a43521263f)
         .rotateY(local4_1_me9a3f6a43521263f);
      this.renderRotatedQuad(arg0_me9a3f6a43521263f, arg1_me9a3f6a43521263f, local7_4_me9a3f6a43521263f, arg2_me9a3f6a43521263f);
   }

   VibrationSignalParticle(
      ClientLevel arg0_m3e129869a26362ac,
      double arg1_m3e129869a26362ac,
      double arg2_m3e129869a26362ac,
      double arg3_m3e129869a26362ac,
      PositionSource arg4_m3e129869a26362ac,
      int arg5_m3e129869a26362ac
   ) {
      super(arg0_m3e129869a26362ac, arg1_m3e129869a26362ac, arg2_m3e129869a26362ac, arg3_m3e129869a26362ac, 0.0, 0.0, 0.0);
      this.quadSize = 0.3F;
      this.target = arg4_m3e129869a26362ac;
      this.lifetime = arg5_m3e129869a26362ac;
      Optional<Vec3> local10_1_m3e129869a26362ac = arg4_m3e129869a26362ac.getPosition(arg0_m3e129869a26362ac);
      if (local10_1_m3e129869a26362ac.isPresent()) {
         Vec3 local11_2_m3e129869a26362ac = local10_1_m3e129869a26362ac.get();
         double local12_3_m3e129869a26362ac = arg1_m3e129869a26362ac - local11_2_m3e129869a26362ac.x();
         double local14_4_m3e129869a26362ac = arg2_m3e129869a26362ac - local11_2_m3e129869a26362ac.y();
         double local16_5_m3e129869a26362ac = arg3_m3e129869a26362ac - local11_2_m3e129869a26362ac.z();
         this.rotO = this.rot = (float)Mth.atan2(local12_3_m3e129869a26362ac, local16_5_m3e129869a26362ac);
         this.pitchO = this.pitch = (float)Mth.atan2(
            local14_4_m3e129869a26362ac,
            Math.sqrt(local12_3_m3e129869a26362ac * local12_3_m3e129869a26362ac + local16_5_m3e129869a26362ac * local16_5_m3e129869a26362ac)
         );
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         Optional<Vec3> local1_2_m6179153fff697b39 = this.target.getPosition(this.level);
         if (local1_2_m6179153fff697b39.isEmpty()) {
            this.remove();
         } else {
            int local2_4_m6179153fff697b39 = this.lifetime - this.age;
            double local3_5_m6179153fff697b39 = 1.0 / local2_4_m6179153fff697b39;
            Vec3 local5_6_m6179153fff697b39 = local1_2_m6179153fff697b39.get();
            this.x = Mth.lerp(local3_5_m6179153fff697b39, this.x, local5_6_m6179153fff697b39.x());
            this.y = Mth.lerp(local3_5_m6179153fff697b39, this.y, local5_6_m6179153fff697b39.y());
            this.z = Mth.lerp(local3_5_m6179153fff697b39, this.z, local5_6_m6179153fff697b39.z());
            double local6_7_m6179153fff697b39 = this.x - local5_6_m6179153fff697b39.x();
            double local8_8_m6179153fff697b39 = this.y - local5_6_m6179153fff697b39.y();
            double local10_9_m6179153fff697b39 = this.z - local5_6_m6179153fff697b39.z();
            this.rotO = this.rot;
            this.rot = (float)Mth.atan2(local6_7_m6179153fff697b39, local10_9_m6179153fff697b39);
            this.pitchO = this.pitch;
            this.pitch = (float)Mth.atan2(
               local8_8_m6179153fff697b39,
               Math.sqrt(local6_7_m6179153fff697b39 * local6_7_m6179153fff697b39 + local10_9_m6179153fff697b39 * local10_9_m6179153fff697b39)
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class Provider implements ParticleProvider<VibrationParticleOption> {
      private final SpriteSet sprite;

      public Particle createParticle(
         VibrationParticleOption arg0_m6b5a77aa691e6ffc,
         ClientLevel arg1_m6b5a77aa691e6ffc,
         double arg2_m6b5a77aa691e6ffc,
         double arg3_m6b5a77aa691e6ffc,
         double arg4_m6b5a77aa691e6ffc,
         double arg5_m6b5a77aa691e6ffc,
         double arg6_m6b5a77aa691e6ffc,
         double arg7_m6b5a77aa691e6ffc
      ) {
         VibrationSignalParticle local15_1_m6b5a77aa691e6ffc = new VibrationSignalParticle(
            arg1_m6b5a77aa691e6ffc,
            arg2_m6b5a77aa691e6ffc,
            arg3_m6b5a77aa691e6ffc,
            arg4_m6b5a77aa691e6ffc,
            arg0_m6b5a77aa691e6ffc.getDestination(),
            arg0_m6b5a77aa691e6ffc.getArrivalInTicks()
         );
         local15_1_m6b5a77aa691e6ffc.pickSprite(this.sprite);
         local15_1_m6b5a77aa691e6ffc.setAlpha(1.0F);
         return local15_1_m6b5a77aa691e6ffc;
      }

      public Provider(SpriteSet arg0_mbddf9abfc9c59f6b) {
         this.sprite = arg0_mbddf9abfc9c59f6b;
      }
   }
}
