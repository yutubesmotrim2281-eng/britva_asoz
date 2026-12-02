package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class SolidFaceRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;

   @Override
   public void render(
      PoseStack arg0_mb3aa932887313e14,
      MultiBufferSource arg1_mb3aa932887313e14,
      double arg2_mb3aa932887313e14,
      double arg3_mb3aa932887313e14,
      double arg4_mb3aa932887313e14
   ) {
      Matrix4f local9_1_mb3aa932887313e14 = arg0_mb3aa932887313e14.last().pose();
      BlockGetter local10_2_mb3aa932887313e14 = this.minecraft.player.level();
      BlockPos local11_3_mb3aa932887313e14 = BlockPos.containing(arg2_mb3aa932887313e14, arg3_mb3aa932887313e14, arg4_mb3aa932887313e14);

      for (BlockPos local13_5_mb3aa932887313e14 : BlockPos.betweenClosed(
         local11_3_mb3aa932887313e14.offset(-6, -6, -6), local11_3_mb3aa932887313e14.offset(6, 6, 6)
      )) {
         BlockState local14_6_mb3aa932887313e14 = local10_2_mb3aa932887313e14.getBlockState(local13_5_mb3aa932887313e14);
         if (!local14_6_mb3aa932887313e14.is(Blocks.AIR)) {
            VoxelShape local15_7_mb3aa932887313e14 = local14_6_mb3aa932887313e14.getShape(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14);

            for (AABB local17_9_mb3aa932887313e14 : local15_7_mb3aa932887313e14.toAabbs()) {
               AABB local18_10_mb3aa932887313e14 = local17_9_mb3aa932887313e14.move(local13_5_mb3aa932887313e14).inflate(0.002);
               float local19_11_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.minX - arg2_mb3aa932887313e14);
               float local20_12_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.minY - arg3_mb3aa932887313e14);
               float local21_13_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.minZ - arg4_mb3aa932887313e14);
               float local22_14_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.maxX - arg2_mb3aa932887313e14);
               float local23_15_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.maxY - arg3_mb3aa932887313e14);
               float local24_16_mb3aa932887313e14 = (float)(local18_10_mb3aa932887313e14.maxZ - arg4_mb3aa932887313e14);
               int local25_17_mb3aa932887313e14 = -2130771968;
               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.WEST)) {
                  VertexConsumer local26_18_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_18_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_18_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_18_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_18_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }

               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.SOUTH)) {
                  VertexConsumer local26_20_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_20_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_20_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_20_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_20_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }

               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.EAST)) {
                  VertexConsumer local26_22_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_22_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_22_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_22_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_22_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }

               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.NORTH)) {
                  VertexConsumer local26_24_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_24_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_24_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_24_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_24_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }

               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.DOWN)) {
                  VertexConsumer local26_26_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_26_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_26_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_26_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_26_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local20_12_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }

               if (local14_6_mb3aa932887313e14.isFaceSturdy(local10_2_mb3aa932887313e14, local13_5_mb3aa932887313e14, Direction.UP)) {
                  VertexConsumer local26_28_mb3aa932887313e14 = arg1_mb3aa932887313e14.getBuffer(RenderType.debugFilledBox());
                  local26_28_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_28_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local19_11_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_28_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local21_13_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
                  local26_28_mb3aa932887313e14.addVertex(
                        local9_1_mb3aa932887313e14, local22_14_mb3aa932887313e14, local23_15_mb3aa932887313e14, local24_16_mb3aa932887313e14
                     )
                     .setColor(-2130771968);
               }
            }
         }
      }
   }

   public SolidFaceRenderer(Minecraft arg0_m22d4b09c2e0f4790) {
      this.minecraft = arg0_m22d4b09c2e0f4790;
   }
}
