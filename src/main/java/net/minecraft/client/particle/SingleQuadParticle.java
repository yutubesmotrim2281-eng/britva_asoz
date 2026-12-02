package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public abstract class SingleQuadParticle extends Particle {
   protected float quadSize = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;

   protected void renderRotatedQuad(
      VertexConsumer arg0_me7278e7f7cdeac7d,
      Quaternionf arg1_me7278e7f7cdeac7d,
      float arg2_me7278e7f7cdeac7d,
      float arg3_me7278e7f7cdeac7d,
      float arg4_me7278e7f7cdeac7d,
      float arg5_me7278e7f7cdeac7d
   ) {
      float local7_1_me7278e7f7cdeac7d = this.getQuadSize(arg5_me7278e7f7cdeac7d);
      float local8_2_me7278e7f7cdeac7d = this.getU0();
      float local9_3_me7278e7f7cdeac7d = this.getU1();
      float local10_4_me7278e7f7cdeac7d = this.getV0();
      float local11_5_me7278e7f7cdeac7d = this.getV1();
      int local12_6_me7278e7f7cdeac7d = this.getLightColor(arg5_me7278e7f7cdeac7d);
      this.renderVertex(
         arg0_me7278e7f7cdeac7d,
         arg1_me7278e7f7cdeac7d,
         arg2_me7278e7f7cdeac7d,
         arg3_me7278e7f7cdeac7d,
         arg4_me7278e7f7cdeac7d,
         1.0F,
         -1.0F,
         local7_1_me7278e7f7cdeac7d,
         local9_3_me7278e7f7cdeac7d,
         local11_5_me7278e7f7cdeac7d,
         local12_6_me7278e7f7cdeac7d
      );
      this.renderVertex(
         arg0_me7278e7f7cdeac7d,
         arg1_me7278e7f7cdeac7d,
         arg2_me7278e7f7cdeac7d,
         arg3_me7278e7f7cdeac7d,
         arg4_me7278e7f7cdeac7d,
         1.0F,
         1.0F,
         local7_1_me7278e7f7cdeac7d,
         local9_3_me7278e7f7cdeac7d,
         local10_4_me7278e7f7cdeac7d,
         local12_6_me7278e7f7cdeac7d
      );
      this.renderVertex(
         arg0_me7278e7f7cdeac7d,
         arg1_me7278e7f7cdeac7d,
         arg2_me7278e7f7cdeac7d,
         arg3_me7278e7f7cdeac7d,
         arg4_me7278e7f7cdeac7d,
         -1.0F,
         1.0F,
         local7_1_me7278e7f7cdeac7d,
         local8_2_me7278e7f7cdeac7d,
         local10_4_me7278e7f7cdeac7d,
         local12_6_me7278e7f7cdeac7d
      );
      this.renderVertex(
         arg0_me7278e7f7cdeac7d,
         arg1_me7278e7f7cdeac7d,
         arg2_me7278e7f7cdeac7d,
         arg3_me7278e7f7cdeac7d,
         arg4_me7278e7f7cdeac7d,
         -1.0F,
         -1.0F,
         local7_1_me7278e7f7cdeac7d,
         local8_2_me7278e7f7cdeac7d,
         local11_5_me7278e7f7cdeac7d,
         local12_6_me7278e7f7cdeac7d
      );
   }

   protected abstract float getV1();

   @Override
   public void render(VertexConsumer arg0_mcb26291c66abf5bc, Camera arg1_mcb26291c66abf5bc, float arg2_mcb26291c66abf5bc) {
      Quaternionf local4_1_mcb26291c66abf5bc = new Quaternionf();
      this.getFacingCameraMode().setRotation(local4_1_mcb26291c66abf5bc, arg1_mcb26291c66abf5bc, arg2_mcb26291c66abf5bc);
      if (this.roll != 0.0F) {
         local4_1_mcb26291c66abf5bc.rotateZ(Mth.lerp(arg2_mcb26291c66abf5bc, this.oRoll, this.roll));
      }

      this.renderRotatedQuad(arg0_mcb26291c66abf5bc, arg1_mcb26291c66abf5bc, local4_1_mcb26291c66abf5bc, arg2_mcb26291c66abf5bc);
   }

   protected SingleQuadParticle(
      ClientLevel arg0_m1473b8cba22687df,
      double arg1_m1473b8cba22687df,
      double arg2_m1473b8cba22687df,
      double arg3_m1473b8cba22687df,
      double arg4_m1473b8cba22687df,
      double arg5_m1473b8cba22687df,
      double arg6_m1473b8cba22687df
   ) {
      super(
         arg0_m1473b8cba22687df,
         arg1_m1473b8cba22687df,
         arg2_m1473b8cba22687df,
         arg3_m1473b8cba22687df,
         arg4_m1473b8cba22687df,
         arg5_m1473b8cba22687df,
         arg6_m1473b8cba22687df
      );
   }

   private void renderVertex(
      VertexConsumer arg0_m353859a1e0d0b249,
      Quaternionf arg1_m353859a1e0d0b249,
      float arg2_m353859a1e0d0b249,
      float arg3_m353859a1e0d0b249,
      float arg4_m353859a1e0d0b249,
      float arg5_m353859a1e0d0b249,
      float arg6_m353859a1e0d0b249,
      float arg7_m353859a1e0d0b249,
      float arg8_m353859a1e0d0b249,
      float arg9_m353859a1e0d0b249,
      int arg10_m353859a1e0d0b249
   ) {
      Vector3f local12_1_m353859a1e0d0b249 = new Vector3f(arg5_m353859a1e0d0b249, arg6_m353859a1e0d0b249, 0.0F)
         .rotate(arg1_m353859a1e0d0b249)
         .mul(arg7_m353859a1e0d0b249)
         .add(arg2_m353859a1e0d0b249, arg3_m353859a1e0d0b249, arg4_m353859a1e0d0b249);
      arg0_m353859a1e0d0b249.addVertex(local12_1_m353859a1e0d0b249.x(), local12_1_m353859a1e0d0b249.y(), local12_1_m353859a1e0d0b249.z())
         .setUv(arg8_m353859a1e0d0b249, arg9_m353859a1e0d0b249)
         .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
         .setLight(arg10_m353859a1e0d0b249);
   }

   protected abstract float getV0();

   public float getQuadSize(float arg0_mb98c5bed85b9a867) {
      return this.quadSize;
   }

   protected void renderRotatedQuad(
      VertexConsumer arg0_mecb7d900c1a9b739, Camera arg1_mecb7d900c1a9b739, Quaternionf arg2_mecb7d900c1a9b739, float arg3_mecb7d900c1a9b739
   ) {
      Vec3 local5_1_mecb7d900c1a9b739 = arg1_mecb7d900c1a9b739.getPosition();
      float local6_2_mecb7d900c1a9b739 = (float)(Mth.lerp(arg3_mecb7d900c1a9b739, this.xo, this.x) - local5_1_mecb7d900c1a9b739.x());
      float local7_3_mecb7d900c1a9b739 = (float)(Mth.lerp(arg3_mecb7d900c1a9b739, this.yo, this.y) - local5_1_mecb7d900c1a9b739.y());
      float local8_4_mecb7d900c1a9b739 = (float)(Mth.lerp(arg3_mecb7d900c1a9b739, this.zo, this.z) - local5_1_mecb7d900c1a9b739.z());
      this.renderRotatedQuad(
         arg0_mecb7d900c1a9b739,
         arg2_mecb7d900c1a9b739,
         local6_2_mecb7d900c1a9b739,
         local7_3_mecb7d900c1a9b739,
         local8_4_mecb7d900c1a9b739,
         arg3_mecb7d900c1a9b739
      );
   }

   public SingleQuadParticle.FacingCameraMode getFacingCameraMode() {
      return SingleQuadParticle.FacingCameraMode.LOOKAT_XYZ;
   }

   @Override
   public Particle scale(float arg0_me544ea0b2fc307e5) {
      this.quadSize *= arg0_me544ea0b2fc307e5;
      return super.scale(arg0_me544ea0b2fc307e5);
   }

   protected abstract float getU0();

   protected SingleQuadParticle(ClientLevel arg0_mcfdfa80ba24ce82c, double arg1_mcfdfa80ba24ce82c, double arg2_mcfdfa80ba24ce82c, double arg3_mcfdfa80ba24ce82c) {
      super(arg0_mcfdfa80ba24ce82c, arg1_mcfdfa80ba24ce82c, arg2_mcfdfa80ba24ce82c, arg3_mcfdfa80ba24ce82c);
   }

   protected abstract float getU1();

   @OnlyIn(Dist.CLIENT)
   public interface FacingCameraMode {
      SingleQuadParticle.FacingCameraMode LOOKAT_XYZ = (arg0_m919c12c14123196f, arg1_m919c12c14123196f, arg2_m919c12c14123196f) -> arg0_m919c12c14123196f.set(
         arg1_m919c12c14123196f.rotation()
      );
      SingleQuadParticle.FacingCameraMode LOOKAT_Y = (arg0_m17971e2914eaa741, arg1_m17971e2914eaa741, arg2_m17971e2914eaa741) -> arg0_m17971e2914eaa741.set(
         0.0F, arg1_m17971e2914eaa741.rotation().y, 0.0F, arg1_m17971e2914eaa741.rotation().w
      );

      void setRotation(Quaternionf var1, Camera var2, float var3);
   }
}
