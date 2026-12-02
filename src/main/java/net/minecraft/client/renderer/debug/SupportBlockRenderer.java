package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collections;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SupportBlockRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private double lastUpdateTime = Double.MIN_VALUE;
   private List<Entity> surroundEntities = Collections.emptyList();

   private void drawHighlights(
      PoseStack arg0_m429f41cae83a342a,
      MultiBufferSource arg1_m429f41cae83a342a,
      double arg2_m429f41cae83a342a,
      double arg3_m429f41cae83a342a,
      double arg4_m429f41cae83a342a,
      Entity arg5_m429f41cae83a342a,
      DoubleSupplier arg6_m429f41cae83a342a,
      float arg7_m429f41cae83a342a,
      float arg8_m429f41cae83a342a,
      float arg9_m429f41cae83a342a
   ) {
      arg5_m429f41cae83a342a.mainSupportingBlockPos
         .ifPresent(
            arg10_m26dbbf4cc8531c4a -> {
               double local15_1_m26dbbf4cc8531c4a = arg6_m429f41cae83a342a.getAsDouble();
               BlockPos local17_2_m26dbbf4cc8531c4a = arg5_m429f41cae83a342a.getOnPos();
               this.highlightPosition(
                  local17_2_m26dbbf4cc8531c4a,
                  arg0_m429f41cae83a342a,
                  arg2_m429f41cae83a342a,
                  arg3_m429f41cae83a342a,
                  arg4_m429f41cae83a342a,
                  arg1_m429f41cae83a342a,
                  0.02 + local15_1_m26dbbf4cc8531c4a,
                  arg7_m429f41cae83a342a,
                  arg8_m429f41cae83a342a,
                  arg9_m429f41cae83a342a
               );
               BlockPos local18_3_m26dbbf4cc8531c4a = arg5_m429f41cae83a342a.getOnPosLegacy();
               if (!local18_3_m26dbbf4cc8531c4a.equals(local17_2_m26dbbf4cc8531c4a)) {
                  this.highlightPosition(
                     local18_3_m26dbbf4cc8531c4a,
                     arg0_m429f41cae83a342a,
                     arg2_m429f41cae83a342a,
                     arg3_m429f41cae83a342a,
                     arg4_m429f41cae83a342a,
                     arg1_m429f41cae83a342a,
                     0.04 + local15_1_m26dbbf4cc8531c4a,
                     0.0F,
                     1.0F,
                     1.0F
                  );
               }
            }
         );
   }

   private double getBias(Entity arg0_m4a7fe7376d7b23a0) {
      return 0.02 * (String.valueOf(arg0_m4a7fe7376d7b23a0.getId() + 0.132453657).hashCode() % 1000) / 1000.0;
   }

   private void highlightPosition(
      BlockPos arg0_m814a0b32b1838258,
      PoseStack arg1_m814a0b32b1838258,
      double arg2_m814a0b32b1838258,
      double arg3_m814a0b32b1838258,
      double arg4_m814a0b32b1838258,
      MultiBufferSource arg5_m814a0b32b1838258,
      double arg6_m814a0b32b1838258,
      float arg7_m814a0b32b1838258,
      float arg8_m814a0b32b1838258,
      float arg9_m814a0b32b1838258
   ) {
      double local15_1_m814a0b32b1838258 = arg0_m814a0b32b1838258.getX() - arg2_m814a0b32b1838258 - 2.0 * arg6_m814a0b32b1838258;
      double local17_2_m814a0b32b1838258 = arg0_m814a0b32b1838258.getY() - arg3_m814a0b32b1838258 - 2.0 * arg6_m814a0b32b1838258;
      double local19_3_m814a0b32b1838258 = arg0_m814a0b32b1838258.getZ() - arg4_m814a0b32b1838258 - 2.0 * arg6_m814a0b32b1838258;
      double local21_4_m814a0b32b1838258 = local15_1_m814a0b32b1838258 + 1.0 + 4.0 * arg6_m814a0b32b1838258;
      double local23_5_m814a0b32b1838258 = local17_2_m814a0b32b1838258 + 1.0 + 4.0 * arg6_m814a0b32b1838258;
      double local25_6_m814a0b32b1838258 = local19_3_m814a0b32b1838258 + 1.0 + 4.0 * arg6_m814a0b32b1838258;
      ShapeRenderer.renderLineBox(
         arg1_m814a0b32b1838258,
         arg5_m814a0b32b1838258.getBuffer(RenderType.lines()),
         local15_1_m814a0b32b1838258,
         local17_2_m814a0b32b1838258,
         local19_3_m814a0b32b1838258,
         local21_4_m814a0b32b1838258,
         local23_5_m814a0b32b1838258,
         local25_6_m814a0b32b1838258,
         arg7_m814a0b32b1838258,
         arg8_m814a0b32b1838258,
         arg9_m814a0b32b1838258,
         0.4F
      );
      DebugRenderer.renderVoxelShape(
         arg1_m814a0b32b1838258,
         arg5_m814a0b32b1838258.getBuffer(RenderType.lines()),
         this.minecraft
            .level
            .getBlockState(arg0_m814a0b32b1838258)
            .getCollisionShape(this.minecraft.level, arg0_m814a0b32b1838258, CollisionContext.empty())
            .move(arg0_m814a0b32b1838258.getX(), arg0_m814a0b32b1838258.getY(), arg0_m814a0b32b1838258.getZ()),
         -arg2_m814a0b32b1838258,
         -arg3_m814a0b32b1838258,
         -arg4_m814a0b32b1838258,
         arg7_m814a0b32b1838258,
         arg8_m814a0b32b1838258,
         arg9_m814a0b32b1838258,
         1.0F,
         false
      );
   }

   public SupportBlockRenderer(Minecraft arg0_m7097fa30a9e74cef) {
      this.minecraft = arg0_m7097fa30a9e74cef;
   }

   @Override
   public void render(
      PoseStack arg0_md7bc231c1f9a0f25,
      MultiBufferSource arg1_md7bc231c1f9a0f25,
      double arg2_md7bc231c1f9a0f25,
      double arg3_md7bc231c1f9a0f25,
      double arg4_md7bc231c1f9a0f25
   ) {
      double local9_1_md7bc231c1f9a0f25 = Util.getNanos();
      if (local9_1_md7bc231c1f9a0f25 - this.lastUpdateTime > 1.0E8) {
         this.lastUpdateTime = local9_1_md7bc231c1f9a0f25;
         Entity local11_2_md7bc231c1f9a0f25 = this.minecraft.gameRenderer.getMainCamera().getEntity();
         this.surroundEntities = ImmutableList.copyOf(
            local11_2_md7bc231c1f9a0f25.level().getEntities(local11_2_md7bc231c1f9a0f25, local11_2_md7bc231c1f9a0f25.getBoundingBox().inflate(16.0))
         );
      }

      Player local11_4_md7bc231c1f9a0f25 = this.minecraft.player;
      if (local11_4_md7bc231c1f9a0f25 != null && local11_4_md7bc231c1f9a0f25.mainSupportingBlockPos.isPresent()) {
         this.drawHighlights(
            arg0_md7bc231c1f9a0f25,
            arg1_md7bc231c1f9a0f25,
            arg2_md7bc231c1f9a0f25,
            arg3_md7bc231c1f9a0f25,
            arg4_md7bc231c1f9a0f25,
            local11_4_md7bc231c1f9a0f25,
            () -> 0.0,
            1.0F,
            0.0F,
            0.0F
         );
      }

      for (Entity local13_7_md7bc231c1f9a0f25 : this.surroundEntities) {
         if (local13_7_md7bc231c1f9a0f25 != local11_4_md7bc231c1f9a0f25) {
            this.drawHighlights(
               arg0_md7bc231c1f9a0f25,
               arg1_md7bc231c1f9a0f25,
               arg2_md7bc231c1f9a0f25,
               arg3_md7bc231c1f9a0f25,
               arg4_md7bc231c1f9a0f25,
               local13_7_md7bc231c1f9a0f25,
               () -> this.getBias(local13_7_md7bc231c1f9a0f25),
               0.0F,
               1.0F,
               0.0F
            );
         }
      }
   }
}
