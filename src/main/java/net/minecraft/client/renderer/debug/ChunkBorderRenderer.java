package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private static final int CELL_BORDER = ARGB.color(255, 0, 155, 155);
   private static final int YELLOW = ARGB.color(255, 255, 255, 0);

   public ChunkBorderRenderer(Minecraft arg0_m016e1a0c823e2804) {
      this.minecraft = arg0_m016e1a0c823e2804;
   }

   @Override
   public void render(
      PoseStack arg0_m37e5cfc45a3dfc1b,
      MultiBufferSource arg1_m37e5cfc45a3dfc1b,
      double arg2_m37e5cfc45a3dfc1b,
      double arg3_m37e5cfc45a3dfc1b,
      double arg4_m37e5cfc45a3dfc1b
   ) {
      Entity local9_1_m37e5cfc45a3dfc1b = this.minecraft.gameRenderer.getMainCamera().getEntity();
      float local10_2_m37e5cfc45a3dfc1b = (float)(this.minecraft.level.getMinY() - arg3_m37e5cfc45a3dfc1b);
      float local11_3_m37e5cfc45a3dfc1b = (float)(this.minecraft.level.getMaxY() + 1 - arg3_m37e5cfc45a3dfc1b);
      ChunkPos local12_4_m37e5cfc45a3dfc1b = local9_1_m37e5cfc45a3dfc1b.chunkPosition();
      float local13_5_m37e5cfc45a3dfc1b = (float)(local12_4_m37e5cfc45a3dfc1b.getMinBlockX() - arg2_m37e5cfc45a3dfc1b);
      float local14_6_m37e5cfc45a3dfc1b = (float)(local12_4_m37e5cfc45a3dfc1b.getMinBlockZ() - arg4_m37e5cfc45a3dfc1b);
      VertexConsumer local15_7_m37e5cfc45a3dfc1b = arg1_m37e5cfc45a3dfc1b.getBuffer(RenderType.debugLineStrip(1.0));
      Matrix4f local16_8_m37e5cfc45a3dfc1b = arg0_m37e5cfc45a3dfc1b.last().pose();

      for (int local17_9_m37e5cfc45a3dfc1b = -16; local17_9_m37e5cfc45a3dfc1b <= 32; local17_9_m37e5cfc45a3dfc1b += 16) {
         for (int local18_10_m37e5cfc45a3dfc1b = -16; local18_10_m37e5cfc45a3dfc1b <= 32; local18_10_m37e5cfc45a3dfc1b += 16) {
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_9_m37e5cfc45a3dfc1b,
                  local10_2_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_10_m37e5cfc45a3dfc1b
               )
               .setColor(1.0F, 0.0F, 0.0F, 0.0F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_9_m37e5cfc45a3dfc1b,
                  local10_2_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_10_m37e5cfc45a3dfc1b
               )
               .setColor(1.0F, 0.0F, 0.0F, 0.5F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_9_m37e5cfc45a3dfc1b,
                  local11_3_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_10_m37e5cfc45a3dfc1b
               )
               .setColor(1.0F, 0.0F, 0.0F, 0.5F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_9_m37e5cfc45a3dfc1b,
                  local11_3_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_10_m37e5cfc45a3dfc1b
               )
               .setColor(1.0F, 0.0F, 0.0F, 0.0F);
         }
      }

      for (int local17_13_m37e5cfc45a3dfc1b = 2; local17_13_m37e5cfc45a3dfc1b < 16; local17_13_m37e5cfc45a3dfc1b += 2) {
         int local18_16_m37e5cfc45a3dfc1b = local17_13_m37e5cfc45a3dfc1b % 4 == 0 ? CELL_BORDER : YELLOW;
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(local18_16_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(local18_16_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(local18_16_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(local18_16_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + local17_13_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      for (int local17_19_m37e5cfc45a3dfc1b = 2; local17_19_m37e5cfc45a3dfc1b < 16; local17_19_m37e5cfc45a3dfc1b += 2) {
         int local18_22_m37e5cfc45a3dfc1b = local17_19_m37e5cfc45a3dfc1b % 4 == 0 ? CELL_BORDER : YELLOW;
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(local18_22_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(local18_22_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + 16.0F,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + 16.0F,
               local10_2_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(local18_22_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + 16.0F,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(local18_22_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b,
               local13_5_m37e5cfc45a3dfc1b + 16.0F,
               local11_3_m37e5cfc45a3dfc1b,
               local14_6_m37e5cfc45a3dfc1b + local17_19_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      for (int local17_25_m37e5cfc45a3dfc1b = this.minecraft.level.getMinY();
         local17_25_m37e5cfc45a3dfc1b <= this.minecraft.level.getMaxY() + 1;
         local17_25_m37e5cfc45a3dfc1b += 2
      ) {
         float local18_26_m37e5cfc45a3dfc1b = (float)(local17_25_m37e5cfc45a3dfc1b - arg3_m37e5cfc45a3dfc1b);
         int local19_29_m37e5cfc45a3dfc1b = local17_25_m37e5cfc45a3dfc1b % 8 == 0 ? CELL_BORDER : YELLOW;
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(local19_29_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(local19_29_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b + 16.0F, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(local19_29_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b + 16.0F, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(local19_29_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(local19_29_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_26_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(1.0F, 1.0F, 0.0F, 0.0F);
      }

      local15_7_m37e5cfc45a3dfc1b = arg1_m37e5cfc45a3dfc1b.getBuffer(RenderType.debugLineStrip(2.0));

      for (int local17_32_m37e5cfc45a3dfc1b = 0; local17_32_m37e5cfc45a3dfc1b <= 16; local17_32_m37e5cfc45a3dfc1b += 16) {
         for (int local18_33_m37e5cfc45a3dfc1b = 0; local18_33_m37e5cfc45a3dfc1b <= 16; local18_33_m37e5cfc45a3dfc1b += 16) {
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_32_m37e5cfc45a3dfc1b,
                  local10_2_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_33_m37e5cfc45a3dfc1b
               )
               .setColor(0.25F, 0.25F, 1.0F, 0.0F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_32_m37e5cfc45a3dfc1b,
                  local10_2_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_33_m37e5cfc45a3dfc1b
               )
               .setColor(0.25F, 0.25F, 1.0F, 1.0F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_32_m37e5cfc45a3dfc1b,
                  local11_3_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_33_m37e5cfc45a3dfc1b
               )
               .setColor(0.25F, 0.25F, 1.0F, 1.0F);
            local15_7_m37e5cfc45a3dfc1b.addVertex(
                  local16_8_m37e5cfc45a3dfc1b,
                  local13_5_m37e5cfc45a3dfc1b + local17_32_m37e5cfc45a3dfc1b,
                  local11_3_m37e5cfc45a3dfc1b,
                  local14_6_m37e5cfc45a3dfc1b + local18_33_m37e5cfc45a3dfc1b
               )
               .setColor(0.25F, 0.25F, 1.0F, 0.0F);
         }
      }

      for (int local17_36_m37e5cfc45a3dfc1b = this.minecraft.level.getMinY();
         local17_36_m37e5cfc45a3dfc1b <= this.minecraft.level.getMaxY() + 1;
         local17_36_m37e5cfc45a3dfc1b += 16
      ) {
         float local18_37_m37e5cfc45a3dfc1b = (float)(local17_36_m37e5cfc45a3dfc1b - arg3_m37e5cfc45a3dfc1b);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(0.25F, 0.25F, 1.0F, 0.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(0.25F, 0.25F, 1.0F, 1.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(0.25F, 0.25F, 1.0F, 1.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b + 16.0F, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b + 16.0F
            )
            .setColor(0.25F, 0.25F, 1.0F, 1.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b + 16.0F, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(0.25F, 0.25F, 1.0F, 1.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(0.25F, 0.25F, 1.0F, 1.0F);
         local15_7_m37e5cfc45a3dfc1b.addVertex(
               local16_8_m37e5cfc45a3dfc1b, local13_5_m37e5cfc45a3dfc1b, local18_37_m37e5cfc45a3dfc1b, local14_6_m37e5cfc45a3dfc1b
            )
            .setColor(0.25F, 0.25F, 1.0F, 0.0F);
      }
   }
}
