package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import sg.ShaderPackManager;

@OnlyIn(Dist.CLIENT)
public class TheEndPortalRenderer<T extends TheEndPortalBlockEntity> implements BlockEntityRenderer<T> {
   public static final ResourceLocation END_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
   public static final ResourceLocation END_PORTAL_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_portal.png");

   public void render(
      T arg0_m264364eeb47f72a9,
      float arg1_m264364eeb47f72a9,
      PoseStack arg2_m264364eeb47f72a9,
      MultiBufferSource arg3_m264364eeb47f72a9,
      int arg4_m264364eeb47f72a9,
      int arg5_m264364eeb47f72a9
   ) {
      if (sg.ShaderPackManager.hasActivePipeline()) {
         this.renderShaded(arg0_m264364eeb47f72a9, arg2_m264364eeb47f72a9.last(), arg3_m264364eeb47f72a9.getBuffer(RenderType.entitySolid(END_PORTAL_LOCATION)));
      } else {
         Matrix4f local7_2_m264364eeb47f72a9 = arg2_m264364eeb47f72a9.last().pose();
         this.renderCube(arg0_m264364eeb47f72a9, local7_2_m264364eeb47f72a9, arg3_m264364eeb47f72a9.getBuffer(this.renderType()));
      }
   }

   private void renderFace(
      T arg0_ma969e8a9bb797e54,
      Matrix4f arg1_ma969e8a9bb797e54,
      VertexConsumer arg2_ma969e8a9bb797e54,
      float arg3_ma969e8a9bb797e54,
      float arg4_ma969e8a9bb797e54,
      float arg5_ma969e8a9bb797e54,
      float arg6_ma969e8a9bb797e54,
      float arg7_ma969e8a9bb797e54,
      float arg8_ma969e8a9bb797e54,
      float arg9_ma969e8a9bb797e54,
      float arg10_ma969e8a9bb797e54,
      Direction arg11_ma969e8a9bb797e54
   ) {
      if (arg0_ma969e8a9bb797e54.shouldRenderFace(arg11_ma969e8a9bb797e54)) {
         arg2_ma969e8a9bb797e54.addVertex(arg1_ma969e8a9bb797e54, arg3_ma969e8a9bb797e54, arg5_ma969e8a9bb797e54, arg7_ma969e8a9bb797e54);
         arg2_ma969e8a9bb797e54.addVertex(arg1_ma969e8a9bb797e54, arg4_ma969e8a9bb797e54, arg5_ma969e8a9bb797e54, arg8_ma969e8a9bb797e54);
         arg2_ma969e8a9bb797e54.addVertex(arg1_ma969e8a9bb797e54, arg4_ma969e8a9bb797e54, arg6_ma969e8a9bb797e54, arg9_ma969e8a9bb797e54);
         arg2_ma969e8a9bb797e54.addVertex(arg1_ma969e8a9bb797e54, arg3_ma969e8a9bb797e54, arg6_ma969e8a9bb797e54, arg10_ma969e8a9bb797e54);
      }
   }

   private void shadedFace(
      T arg0_m8b2ae4bf71a687cf,
      PoseStack.Pose arg1_m8b2ae4bf71a687cf,
      VertexConsumer arg2_m8b2ae4bf71a687cf,
      float arg3_m8b2ae4bf71a687cf,
      float arg4_m8b2ae4bf71a687cf,
      float arg5_m8b2ae4bf71a687cf,
      float arg6_m8b2ae4bf71a687cf,
      float arg7_m8b2ae4bf71a687cf,
      float arg8_m8b2ae4bf71a687cf,
      float arg9_m8b2ae4bf71a687cf,
      float arg10_m8b2ae4bf71a687cf,
      float arg11_m8b2ae4bf71a687cf,
      Direction arg12_m8b2ae4bf71a687cf
   ) {
      if (arg0_m8b2ae4bf71a687cf.shouldRenderFace(arg12_m8b2ae4bf71a687cf)) {
         float[][] local14_2_m8b2ae4bf71a687cf = new float[][]{
            {arg4_m8b2ae4bf71a687cf, arg6_m8b2ae4bf71a687cf, arg8_m8b2ae4bf71a687cf},
            {arg5_m8b2ae4bf71a687cf, arg6_m8b2ae4bf71a687cf, arg9_m8b2ae4bf71a687cf},
            {arg5_m8b2ae4bf71a687cf, arg7_m8b2ae4bf71a687cf, arg10_m8b2ae4bf71a687cf},
            {arg4_m8b2ae4bf71a687cf, arg7_m8b2ae4bf71a687cf, arg11_m8b2ae4bf71a687cf}
         };
         Vec3i local15_3_m8b2ae4bf71a687cf = arg12_m8b2ae4bf71a687cf.getUnitVec3i();

         for (float[] local19_5_m8b2ae4bf71a687cf : local14_2_m8b2ae4bf71a687cf) {
            float local20_6_m8b2ae4bf71a687cf;
            float local21_7_m8b2ae4bf71a687cf;
            if (arg12_m8b2ae4bf71a687cf.getAxis() == Direction.Axis.Y) {
               local20_6_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[0];
               local21_7_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[2];
            } else if (arg12_m8b2ae4bf71a687cf.getAxis() == Direction.Axis.Z) {
               local20_6_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[0];
               local21_7_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[1];
            } else {
               local20_6_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[2];
               local21_7_m8b2ae4bf71a687cf = local19_5_m8b2ae4bf71a687cf[1];
            }

            arg2_m8b2ae4bf71a687cf.addVertex(
                  arg1_m8b2ae4bf71a687cf, local19_5_m8b2ae4bf71a687cf[0], local19_5_m8b2ae4bf71a687cf[1], local19_5_m8b2ae4bf71a687cf[2]
               )
               .setColor(-1)
               .setUv(local20_6_m8b2ae4bf71a687cf * 0.5F + arg3_m8b2ae4bf71a687cf, local21_7_m8b2ae4bf71a687cf * 0.5F + arg3_m8b2ae4bf71a687cf * 0.5F)
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(15728880)
               .setNormal(arg1_m8b2ae4bf71a687cf, local15_3_m8b2ae4bf71a687cf.getX(), local15_3_m8b2ae4bf71a687cf.getY(), local15_3_m8b2ae4bf71a687cf.getZ());
         }
      }
   }

   public TheEndPortalRenderer(BlockEntityRendererProvider.Context arg0_m4c2cdd1e63ffee2e) {
   }

   private void renderShaded(T arg0_me40c4de2154d9bac, PoseStack.Pose arg1_me40c4de2154d9bac, VertexConsumer arg2_me40c4de2154d9bac) {
      float local4_1_me40c4de2154d9bac = (float)(Util.getMillis() % 120000L) / 120000.0F;
      float local5_2_me40c4de2154d9bac = this.getOffsetDown();
      float local6_3_me40c4de2154d9bac = this.getOffsetUp();
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         0.0F,
         1.0F,
         0.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         1.0F,
         Direction.SOUTH
      );
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         0.0F,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         0.0F,
         0.0F,
         0.0F,
         Direction.NORTH
      );
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         1.0F,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         1.0F,
         1.0F,
         0.0F,
         Direction.EAST
      );
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         0.0F,
         0.0F,
         0.0F,
         1.0F,
         0.0F,
         1.0F,
         1.0F,
         0.0F,
         Direction.WEST
      );
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         0.0F,
         1.0F,
         local5_2_me40c4de2154d9bac,
         local5_2_me40c4de2154d9bac,
         0.0F,
         0.0F,
         1.0F,
         1.0F,
         Direction.DOWN
      );
      this.shadedFace(
         arg0_me40c4de2154d9bac,
         arg1_me40c4de2154d9bac,
         arg2_me40c4de2154d9bac,
         local4_1_me40c4de2154d9bac,
         0.0F,
         1.0F,
         local6_3_me40c4de2154d9bac,
         local6_3_me40c4de2154d9bac,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         Direction.UP
      );
   }

   protected float getOffsetDown() {
      return 0.375F;
   }

   protected RenderType renderType() {
      return RenderType.endPortal();
   }

   protected float getOffsetUp() {
      return 0.75F;
   }

   private void renderCube(T arg0_m637cd19eb2118339, Matrix4f arg1_m637cd19eb2118339, VertexConsumer arg2_m637cd19eb2118339) {
      float local4_1_m637cd19eb2118339 = this.getOffsetDown();
      float local5_2_m637cd19eb2118339 = this.getOffsetUp();
      this.renderFace(arg0_m637cd19eb2118339, arg1_m637cd19eb2118339, arg2_m637cd19eb2118339, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, Direction.SOUTH);
      this.renderFace(arg0_m637cd19eb2118339, arg1_m637cd19eb2118339, arg2_m637cd19eb2118339, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, Direction.NORTH);
      this.renderFace(arg0_m637cd19eb2118339, arg1_m637cd19eb2118339, arg2_m637cd19eb2118339, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.EAST);
      this.renderFace(arg0_m637cd19eb2118339, arg1_m637cd19eb2118339, arg2_m637cd19eb2118339, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, Direction.WEST);
      this.renderFace(
         arg0_m637cd19eb2118339,
         arg1_m637cd19eb2118339,
         arg2_m637cd19eb2118339,
         0.0F,
         1.0F,
         local4_1_m637cd19eb2118339,
         local4_1_m637cd19eb2118339,
         0.0F,
         0.0F,
         1.0F,
         1.0F,
         Direction.DOWN
      );
      this.renderFace(
         arg0_m637cd19eb2118339,
         arg1_m637cd19eb2118339,
         arg2_m637cd19eb2118339,
         0.0F,
         1.0F,
         local5_2_m637cd19eb2118339,
         local5_2_m637cd19eb2118339,
         1.0F,
         1.0F,
         0.0F,
         0.0F,
         Direction.UP
      );
   }
}
