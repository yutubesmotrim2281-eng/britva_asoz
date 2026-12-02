package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class SpawnerRenderer implements BlockEntityRenderer<SpawnerBlockEntity> {
   private final EntityRenderDispatcher entityRenderer;

   public SpawnerRenderer(BlockEntityRendererProvider.Context arg0_m2e5ccc177277c3e8) {
      this.entityRenderer = arg0_m2e5ccc177277c3e8.getEntityRenderer();
   }

   public static void renderEntityInSpawner(
      float arg0_m55c936bec40be53f,
      PoseStack arg1_m55c936bec40be53f,
      MultiBufferSource arg2_m55c936bec40be53f,
      int arg3_m55c936bec40be53f,
      Entity arg4_m55c936bec40be53f,
      EntityRenderDispatcher arg5_m55c936bec40be53f,
      double arg6_m55c936bec40be53f,
      double arg7_m55c936bec40be53f
   ) {
      arg1_m55c936bec40be53f.pushPose();
      arg1_m55c936bec40be53f.translate(0.5F, 0.0F, 0.5F);
      float local10_1_m55c936bec40be53f = 0.53125F;
      float local11_2_m55c936bec40be53f = Math.max(arg4_m55c936bec40be53f.getBbWidth(), arg4_m55c936bec40be53f.getBbHeight());
      if (local11_2_m55c936bec40be53f > 1.0) {
         local10_1_m55c936bec40be53f /= local11_2_m55c936bec40be53f;
      }

      arg1_m55c936bec40be53f.translate(0.0F, 0.4F, 0.0F);
      arg1_m55c936bec40be53f.mulPose(com.mojang.math.Axis.YP.rotationDegrees((float)Mth.lerp(arg0_m55c936bec40be53f, arg6_m55c936bec40be53f, arg7_m55c936bec40be53f) * 10.0F));
      arg1_m55c936bec40be53f.translate(0.0F, -0.2F, 0.0F);
      arg1_m55c936bec40be53f.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-30.0F));
      arg1_m55c936bec40be53f.scale(local10_1_m55c936bec40be53f, local10_1_m55c936bec40be53f, local10_1_m55c936bec40be53f);
      arg5_m55c936bec40be53f.render(
         arg4_m55c936bec40be53f, 0.0, 0.0, 0.0, arg0_m55c936bec40be53f, arg1_m55c936bec40be53f, arg2_m55c936bec40be53f, arg3_m55c936bec40be53f
      );
      arg1_m55c936bec40be53f.popPose();
   }

   public void render(
      SpawnerBlockEntity arg0_m3f6f426474d994ce,
      float arg1_m3f6f426474d994ce,
      PoseStack arg2_m3f6f426474d994ce,
      MultiBufferSource arg3_m3f6f426474d994ce,
      int arg4_m3f6f426474d994ce,
      int arg5_m3f6f426474d994ce
   ) {
      Level local7_1_m3f6f426474d994ce = arg0_m3f6f426474d994ce.getLevel();
      if (local7_1_m3f6f426474d994ce != null) {
         BaseSpawner local8_2_m3f6f426474d994ce = arg0_m3f6f426474d994ce.getSpawner();
         Entity local9_3_m3f6f426474d994ce = local8_2_m3f6f426474d994ce.getOrCreateDisplayEntity(
            local7_1_m3f6f426474d994ce, arg0_m3f6f426474d994ce.getBlockPos()
         );
         if (local9_3_m3f6f426474d994ce != null) {
            renderEntityInSpawner(
               arg1_m3f6f426474d994ce,
               arg2_m3f6f426474d994ce,
               arg3_m3f6f426474d994ce,
               arg4_m3f6f426474d994ce,
               local9_3_m3f6f426474d994ce,
               this.entityRenderer,
               local8_2_m3f6f426474d994ce.getoSpin(),
               local8_2_m3f6f426474d994ce.getSpin()
            );
         }
      }
   }
}
