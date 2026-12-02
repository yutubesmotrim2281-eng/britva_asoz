package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Map<Integer, Path> pathMap = Maps.newHashMap();
   private final Map<Integer, Float> pathMaxDist = Maps.newHashMap();
   private final Map<Integer, Long> creationMap = Maps.newHashMap();
   private static final long TIMEOUT = 5000L;
   private static final float MAX_RENDER_DIST = 80.0F;
   private static final boolean SHOW_OPEN_CLOSED = true;
   private static final boolean SHOW_OPEN_CLOSED_COST_MALUS = false;
   private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_TEXT = false;
   private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_BOX = true;
   private static final boolean SHOW_GROUND_LABELS = true;
   private static final float TEXT_SCALE = 0.02F;

   public static void renderPathLine(
      PoseStack arg0_mc22855dc5e6f50f1,
      VertexConsumer arg1_mc22855dc5e6f50f1,
      Path arg2_mc22855dc5e6f50f1,
      double arg3_mc22855dc5e6f50f1,
      double arg4_mc22855dc5e6f50f1,
      double arg5_mc22855dc5e6f50f1
   ) {
      for (int local9_1_mc22855dc5e6f50f1 = 0; local9_1_mc22855dc5e6f50f1 < arg2_mc22855dc5e6f50f1.getNodeCount(); local9_1_mc22855dc5e6f50f1++) {
         Node local10_2_mc22855dc5e6f50f1 = arg2_mc22855dc5e6f50f1.getNode(local9_1_mc22855dc5e6f50f1);
         if (!(distanceToCamera(local10_2_mc22855dc5e6f50f1.asBlockPos(), arg3_mc22855dc5e6f50f1, arg4_mc22855dc5e6f50f1, arg5_mc22855dc5e6f50f1) > 80.0F)) {
            float local11_3_mc22855dc5e6f50f1 = (float)local9_1_mc22855dc5e6f50f1 / arg2_mc22855dc5e6f50f1.getNodeCount() * 0.33F;
            int local12_6_mc22855dc5e6f50f1 = local9_1_mc22855dc5e6f50f1 == 0 ? 0 : Mth.hsvToRgb(local11_3_mc22855dc5e6f50f1, 0.9F, 0.9F);
            int local13_7_mc22855dc5e6f50f1 = local12_6_mc22855dc5e6f50f1 >> 16 & 0xFF;
            int local14_8_mc22855dc5e6f50f1 = local12_6_mc22855dc5e6f50f1 >> 8 & 0xFF;
            int local15_9_mc22855dc5e6f50f1 = local12_6_mc22855dc5e6f50f1 & 0xFF;
            arg1_mc22855dc5e6f50f1.addVertex(
                  arg0_mc22855dc5e6f50f1.last(),
                  (float)(local10_2_mc22855dc5e6f50f1.x - arg3_mc22855dc5e6f50f1 + 0.5),
                  (float)(local10_2_mc22855dc5e6f50f1.y - arg4_mc22855dc5e6f50f1 + 0.5),
                  (float)(local10_2_mc22855dc5e6f50f1.z - arg5_mc22855dc5e6f50f1 + 0.5)
               )
               .setColor(local13_7_mc22855dc5e6f50f1, local14_8_mc22855dc5e6f50f1, local15_9_mc22855dc5e6f50f1, 255);
         }
      }
   }

   public void addPath(int arg0_m58d779b66be609ce, Path arg1_m58d779b66be609ce, float arg2_m58d779b66be609ce) {
      this.pathMap.put(arg0_m58d779b66be609ce, arg1_m58d779b66be609ce);
      this.creationMap.put(arg0_m58d779b66be609ce, Util.getMillis());
      this.pathMaxDist.put(arg0_m58d779b66be609ce, arg2_m58d779b66be609ce);
   }

   public static void renderPath(
      PoseStack arg0_m688b8933d6f66974,
      MultiBufferSource arg1_m688b8933d6f66974,
      Path arg2_m688b8933d6f66974,
      float arg3_m688b8933d6f66974,
      boolean arg4_m688b8933d6f66974,
      boolean arg5_m688b8933d6f66974,
      double arg6_m688b8933d6f66974,
      double arg7_m688b8933d6f66974,
      double arg8_m688b8933d6f66974
   ) {
      renderPathLine(
         arg0_m688b8933d6f66974,
         arg1_m688b8933d6f66974.getBuffer(RenderType.debugLineStrip(6.0)),
         arg2_m688b8933d6f66974,
         arg6_m688b8933d6f66974,
         arg7_m688b8933d6f66974,
         arg8_m688b8933d6f66974
      );
      BlockPos local12_1_m688b8933d6f66974 = arg2_m688b8933d6f66974.getTarget();
      if (distanceToCamera(local12_1_m688b8933d6f66974, arg6_m688b8933d6f66974, arg7_m688b8933d6f66974, arg8_m688b8933d6f66974) <= 80.0F) {
         DebugRenderer.renderFilledBox(
            arg0_m688b8933d6f66974,
            arg1_m688b8933d6f66974,
            new AABB(
                  local12_1_m688b8933d6f66974.getX() + 0.25F,
                  local12_1_m688b8933d6f66974.getY() + 0.25F,
                  local12_1_m688b8933d6f66974.getZ() + 0.25,
                  local12_1_m688b8933d6f66974.getX() + 0.75F,
                  local12_1_m688b8933d6f66974.getY() + 0.75F,
                  local12_1_m688b8933d6f66974.getZ() + 0.75F
               )
               .move(-arg6_m688b8933d6f66974, -arg7_m688b8933d6f66974, -arg8_m688b8933d6f66974),
            0.0F,
            1.0F,
            0.0F,
            0.5F
         );

         for (int local13_2_m688b8933d6f66974 = 0; local13_2_m688b8933d6f66974 < arg2_m688b8933d6f66974.getNodeCount(); local13_2_m688b8933d6f66974++) {
            Node local14_3_m688b8933d6f66974 = arg2_m688b8933d6f66974.getNode(local13_2_m688b8933d6f66974);
            if (distanceToCamera(local14_3_m688b8933d6f66974.asBlockPos(), arg6_m688b8933d6f66974, arg7_m688b8933d6f66974, arg8_m688b8933d6f66974) <= 80.0F) {
               float local15_6_m688b8933d6f66974 = local13_2_m688b8933d6f66974 == arg2_m688b8933d6f66974.getNextNodeIndex() ? 1.0F : 0.0F;
               float local16_9_m688b8933d6f66974 = local13_2_m688b8933d6f66974 == arg2_m688b8933d6f66974.getNextNodeIndex() ? 0.0F : 1.0F;
               DebugRenderer.renderFilledBox(
                  arg0_m688b8933d6f66974,
                  arg1_m688b8933d6f66974,
                  new AABB(
                        local14_3_m688b8933d6f66974.x + 0.5F - arg3_m688b8933d6f66974,
                        local14_3_m688b8933d6f66974.y + 0.01F * local13_2_m688b8933d6f66974,
                        local14_3_m688b8933d6f66974.z + 0.5F - arg3_m688b8933d6f66974,
                        local14_3_m688b8933d6f66974.x + 0.5F + arg3_m688b8933d6f66974,
                        local14_3_m688b8933d6f66974.y + 0.25F + 0.01F * local13_2_m688b8933d6f66974,
                        local14_3_m688b8933d6f66974.z + 0.5F + arg3_m688b8933d6f66974
                     )
                     .move(-arg6_m688b8933d6f66974, -arg7_m688b8933d6f66974, -arg8_m688b8933d6f66974),
                  local15_6_m688b8933d6f66974,
                  0.0F,
                  local16_9_m688b8933d6f66974,
                  0.5F
               );
            }
         }
      }

      Path.DebugData local13_12_m688b8933d6f66974 = arg2_m688b8933d6f66974.debugData();
      if (arg4_m688b8933d6f66974 && local13_12_m688b8933d6f66974 != null) {
         for (Node local17_14_m688b8933d6f66974 : local13_12_m688b8933d6f66974.closedSet()) {
            if (distanceToCamera(local17_14_m688b8933d6f66974.asBlockPos(), arg6_m688b8933d6f66974, arg7_m688b8933d6f66974, arg8_m688b8933d6f66974) <= 80.0F) {
               DebugRenderer.renderFilledBox(
                  arg0_m688b8933d6f66974,
                  arg1_m688b8933d6f66974,
                  new AABB(
                        local17_14_m688b8933d6f66974.x + 0.5F - arg3_m688b8933d6f66974 / 2.0F,
                        local17_14_m688b8933d6f66974.y + 0.01F,
                        local17_14_m688b8933d6f66974.z + 0.5F - arg3_m688b8933d6f66974 / 2.0F,
                        local17_14_m688b8933d6f66974.x + 0.5F + arg3_m688b8933d6f66974 / 2.0F,
                        local17_14_m688b8933d6f66974.y + 0.1,
                        local17_14_m688b8933d6f66974.z + 0.5F + arg3_m688b8933d6f66974 / 2.0F
                     )
                     .move(-arg6_m688b8933d6f66974, -arg7_m688b8933d6f66974, -arg8_m688b8933d6f66974),
                  1.0F,
                  0.8F,
                  0.8F,
                  0.5F
               );
            }
         }

         for (Node local17_18_m688b8933d6f66974 : local13_12_m688b8933d6f66974.openSet()) {
            if (distanceToCamera(local17_18_m688b8933d6f66974.asBlockPos(), arg6_m688b8933d6f66974, arg7_m688b8933d6f66974, arg8_m688b8933d6f66974) <= 80.0F) {
               DebugRenderer.renderFilledBox(
                  arg0_m688b8933d6f66974,
                  arg1_m688b8933d6f66974,
                  new AABB(
                        local17_18_m688b8933d6f66974.x + 0.5F - arg3_m688b8933d6f66974 / 2.0F,
                        local17_18_m688b8933d6f66974.y + 0.01F,
                        local17_18_m688b8933d6f66974.z + 0.5F - arg3_m688b8933d6f66974 / 2.0F,
                        local17_18_m688b8933d6f66974.x + 0.5F + arg3_m688b8933d6f66974 / 2.0F,
                        local17_18_m688b8933d6f66974.y + 0.1,
                        local17_18_m688b8933d6f66974.z + 0.5F + arg3_m688b8933d6f66974 / 2.0F
                     )
                     .move(-arg6_m688b8933d6f66974, -arg7_m688b8933d6f66974, -arg8_m688b8933d6f66974),
                  0.8F,
                  1.0F,
                  1.0F,
                  0.5F
               );
            }
         }
      }

      if (arg5_m688b8933d6f66974) {
         for (int local14_21_m688b8933d6f66974 = 0; local14_21_m688b8933d6f66974 < arg2_m688b8933d6f66974.getNodeCount(); local14_21_m688b8933d6f66974++) {
            Node local15_22_m688b8933d6f66974 = arg2_m688b8933d6f66974.getNode(local14_21_m688b8933d6f66974);
            if (distanceToCamera(local15_22_m688b8933d6f66974.asBlockPos(), arg6_m688b8933d6f66974, arg7_m688b8933d6f66974, arg8_m688b8933d6f66974) <= 80.0F) {
               DebugRenderer.renderFloatingText(
                  arg0_m688b8933d6f66974,
                  arg1_m688b8933d6f66974,
                  String.valueOf(local15_22_m688b8933d6f66974.type),
                  local15_22_m688b8933d6f66974.x + 0.5,
                  local15_22_m688b8933d6f66974.y + 0.75,
                  local15_22_m688b8933d6f66974.z + 0.5,
                  -1,
                  0.02F,
                  true,
                  0.0F,
                  true
               );
               DebugRenderer.renderFloatingText(
                  arg0_m688b8933d6f66974,
                  arg1_m688b8933d6f66974,
                  String.format(Locale.ROOT, "%.2f", local15_22_m688b8933d6f66974.costMalus),
                  local15_22_m688b8933d6f66974.x + 0.5,
                  local15_22_m688b8933d6f66974.y + 0.25,
                  local15_22_m688b8933d6f66974.z + 0.5,
                  -1,
                  0.02F,
                  true,
                  0.0F,
                  true
               );
            }
         }
      }
   }

   @Override
   public void render(
      PoseStack arg0_md2c3d94d044abd36,
      MultiBufferSource arg1_md2c3d94d044abd36,
      double arg2_md2c3d94d044abd36,
      double arg3_md2c3d94d044abd36,
      double arg4_md2c3d94d044abd36
   ) {
      if (!this.pathMap.isEmpty()) {
         long local9_1_md2c3d94d044abd36 = Util.getMillis();

         for (Integer local12_3_md2c3d94d044abd36 : this.pathMap.keySet()) {
            Path local13_4_md2c3d94d044abd36 = this.pathMap.get(local12_3_md2c3d94d044abd36);
            float local14_5_md2c3d94d044abd36 = this.pathMaxDist.get(local12_3_md2c3d94d044abd36);
            renderPath(
               arg0_md2c3d94d044abd36,
               arg1_md2c3d94d044abd36,
               local13_4_md2c3d94d044abd36,
               local14_5_md2c3d94d044abd36,
               true,
               true,
               arg2_md2c3d94d044abd36,
               arg3_md2c3d94d044abd36,
               arg4_md2c3d94d044abd36
            );
         }

         for (Integer local14_9_md2c3d94d044abd36 : this.creationMap.keySet().toArray(new Integer[0])) {
            if (local9_1_md2c3d94d044abd36 - this.creationMap.get(local14_9_md2c3d94d044abd36) > 5000L) {
               this.pathMap.remove(local14_9_md2c3d94d044abd36);
               this.creationMap.remove(local14_9_md2c3d94d044abd36);
            }
         }
      }
   }

   private static float distanceToCamera(
      BlockPos arg0_m216480158d29199e, double arg1_m216480158d29199e, double arg2_m216480158d29199e, double arg3_m216480158d29199e
   ) {
      return (float)(
         Math.abs(arg0_m216480158d29199e.getX() - arg1_m216480158d29199e)
            + Math.abs(arg0_m216480158d29199e.getY() - arg2_m216480158d29199e)
            + Math.abs(arg0_m216480158d29199e.getZ() - arg3_m216480158d29199e)
      );
   }
}
