package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.protocol.common.custom.BreezeDebugPayload;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BreezeDebugRenderer {
   private static final int JUMP_TARGET_LINE_COLOR = ARGB.color(255, 255, 100, 255);
   private static final int TARGET_LINE_COLOR = ARGB.color(255, 100, 255, 255);
   private static final int INNER_CIRCLE_COLOR = ARGB.color(255, 0, 255, 0);
   private static final int MIDDLE_CIRCLE_COLOR = ARGB.color(255, 255, 165, 0);
   private static final int OUTER_CIRCLE_COLOR = ARGB.color(255, 255, 0, 0);
   private static final int CIRCLE_VERTICES = 20;
   private static final float SEGMENT_SIZE_RADIANS = (float) (Math.PI / 10);
   private final Minecraft minecraft;
   private final Map<Integer, BreezeDebugPayload.BreezeInfo> perEntity = new HashMap<>();

   private static void drawCircleVertex(
      int arg0_m5c2ca8498bde4ca1,
      Matrix4f arg1_m5c2ca8498bde4ca1,
      double arg2_m5c2ca8498bde4ca1,
      double arg3_m5c2ca8498bde4ca1,
      double arg4_m5c2ca8498bde4ca1,
      VertexConsumer arg5_m5c2ca8498bde4ca1,
      Vec3 arg6_m5c2ca8498bde4ca1,
      float arg7_m5c2ca8498bde4ca1,
      int arg8_m5c2ca8498bde4ca1
   ) {
      float local12_1_m5c2ca8498bde4ca1 = arg0_m5c2ca8498bde4ca1 * (float) (Math.PI / 10);
      Vec3 local13_2_m5c2ca8498bde4ca1 = arg6_m5c2ca8498bde4ca1.add(
         arg7_m5c2ca8498bde4ca1 * Math.cos(local12_1_m5c2ca8498bde4ca1), 0.0, arg7_m5c2ca8498bde4ca1 * Math.sin(local12_1_m5c2ca8498bde4ca1)
      );
      arg5_m5c2ca8498bde4ca1.addVertex(
            arg1_m5c2ca8498bde4ca1,
            (float)(local13_2_m5c2ca8498bde4ca1.x - arg2_m5c2ca8498bde4ca1),
            (float)(local13_2_m5c2ca8498bde4ca1.y - arg3_m5c2ca8498bde4ca1),
            (float)(local13_2_m5c2ca8498bde4ca1.z - arg4_m5c2ca8498bde4ca1)
         )
         .setColor(arg8_m5c2ca8498bde4ca1);
   }

   public void clear() {
      this.perEntity.clear();
   }

   public void add(BreezeDebugPayload.BreezeInfo arg0_mecb6f103841806b6) {
      this.perEntity.put(arg0_mecb6f103841806b6.id(), arg0_mecb6f103841806b6);
   }

   private static void drawLine(
      PoseStack arg0_m4a77861d7ee8b7ed,
      MultiBufferSource arg1_m4a77861d7ee8b7ed,
      double arg2_m4a77861d7ee8b7ed,
      double arg3_m4a77861d7ee8b7ed,
      double arg4_m4a77861d7ee8b7ed,
      Vec3 arg5_m4a77861d7ee8b7ed,
      Vec3 arg6_m4a77861d7ee8b7ed,
      int arg7_m4a77861d7ee8b7ed
   ) {
      VertexConsumer local11_1_m4a77861d7ee8b7ed = arg1_m4a77861d7ee8b7ed.getBuffer(RenderType.debugLineStrip(2.0));
      local11_1_m4a77861d7ee8b7ed.addVertex(
            arg0_m4a77861d7ee8b7ed.last(),
            (float)(arg5_m4a77861d7ee8b7ed.x - arg2_m4a77861d7ee8b7ed),
            (float)(arg5_m4a77861d7ee8b7ed.y - arg3_m4a77861d7ee8b7ed),
            (float)(arg5_m4a77861d7ee8b7ed.z - arg4_m4a77861d7ee8b7ed)
         )
         .setColor(arg7_m4a77861d7ee8b7ed);
      local11_1_m4a77861d7ee8b7ed.addVertex(
            arg0_m4a77861d7ee8b7ed.last(),
            (float)(arg6_m4a77861d7ee8b7ed.x - arg2_m4a77861d7ee8b7ed),
            (float)(arg6_m4a77861d7ee8b7ed.y - arg3_m4a77861d7ee8b7ed),
            (float)(arg6_m4a77861d7ee8b7ed.z - arg4_m4a77861d7ee8b7ed)
         )
         .setColor(arg7_m4a77861d7ee8b7ed);
   }

   private static void drawCircle(
      Matrix4f arg0_mb447e497c5ce6fb9,
      double arg1_mb447e497c5ce6fb9,
      double arg2_mb447e497c5ce6fb9,
      double arg3_mb447e497c5ce6fb9,
      VertexConsumer arg4_mb447e497c5ce6fb9,
      Vec3 arg5_mb447e497c5ce6fb9,
      float arg6_mb447e497c5ce6fb9,
      int arg7_mb447e497c5ce6fb9
   ) {
      for (int local11_1_mb447e497c5ce6fb9 = 0; local11_1_mb447e497c5ce6fb9 < 20; local11_1_mb447e497c5ce6fb9++) {
         drawCircleVertex(
            local11_1_mb447e497c5ce6fb9,
            arg0_mb447e497c5ce6fb9,
            arg1_mb447e497c5ce6fb9,
            arg2_mb447e497c5ce6fb9,
            arg3_mb447e497c5ce6fb9,
            arg4_mb447e497c5ce6fb9,
            arg5_mb447e497c5ce6fb9,
            arg6_mb447e497c5ce6fb9,
            arg7_mb447e497c5ce6fb9
         );
      }

      drawCircleVertex(
         0,
         arg0_mb447e497c5ce6fb9,
         arg1_mb447e497c5ce6fb9,
         arg2_mb447e497c5ce6fb9,
         arg3_mb447e497c5ce6fb9,
         arg4_mb447e497c5ce6fb9,
         arg5_mb447e497c5ce6fb9,
         arg6_mb447e497c5ce6fb9,
         arg7_mb447e497c5ce6fb9
      );
   }

   public void render(
      PoseStack arg0_mc751b6a90aaec8b0,
      MultiBufferSource arg1_mc751b6a90aaec8b0,
      double arg2_mc751b6a90aaec8b0,
      double arg3_mc751b6a90aaec8b0,
      double arg4_mc751b6a90aaec8b0
   ) {
      LocalPlayer local9_1_mc751b6a90aaec8b0 = this.minecraft.player;
      local9_1_mc751b6a90aaec8b0.level()
         .getEntities(EntityType.BREEZE, local9_1_mc751b6a90aaec8b0.getBoundingBox().inflate(100.0), arg0_mfc768136adb7f649 -> true)
         .forEach(
            arg6_m436f01faea934bff -> {
               Optional<BreezeDebugPayload.BreezeInfo> local11_1_m436f01faea934bff = Optional.ofNullable(this.perEntity.get(arg6_m436f01faea934bff.getId()));
               local11_1_m436f01faea934bff.map(BreezeDebugPayload.BreezeInfo::attackTarget)
                  .map(arg1_mb6ed38b8342787c6 -> local9_1_mc751b6a90aaec8b0.level().getEntity(arg1_mb6ed38b8342787c6))
                  .map(arg0_m27db81a912471207 -> arg0_m27db81a912471207.getPosition(this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true)))
                  .ifPresent(
                     arg6_m5ed3b5ad818bc41a -> {
                        drawLine(
                           arg0_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0,
                           arg2_mc751b6a90aaec8b0,
                           arg3_mc751b6a90aaec8b0,
                           arg4_mc751b6a90aaec8b0,
                           arg6_m436f01faea934bff.position(),
                           arg6_m5ed3b5ad818bc41a,
                           TARGET_LINE_COLOR
                        );
                        Vec3 local10_1_m5ed3b5ad818bc41a = arg6_m5ed3b5ad818bc41a.add(0.0, 0.01F, 0.0);
                        drawCircle(
                           arg0_mc751b6a90aaec8b0.last().pose(),
                           arg2_mc751b6a90aaec8b0,
                           arg3_mc751b6a90aaec8b0,
                           arg4_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0.getBuffer(RenderType.debugLineStrip(2.0)),
                           local10_1_m5ed3b5ad818bc41a,
                           4.0F,
                           INNER_CIRCLE_COLOR
                        );
                        drawCircle(
                           arg0_mc751b6a90aaec8b0.last().pose(),
                           arg2_mc751b6a90aaec8b0,
                           arg3_mc751b6a90aaec8b0,
                           arg4_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0.getBuffer(RenderType.debugLineStrip(2.0)),
                           local10_1_m5ed3b5ad818bc41a,
                           8.0F,
                           MIDDLE_CIRCLE_COLOR
                        );
                        drawCircle(
                           arg0_mc751b6a90aaec8b0.last().pose(),
                           arg2_mc751b6a90aaec8b0,
                           arg3_mc751b6a90aaec8b0,
                           arg4_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0.getBuffer(RenderType.debugLineStrip(2.0)),
                           local10_1_m5ed3b5ad818bc41a,
                           24.0F,
                           OUTER_CIRCLE_COLOR
                        );
                     }
                  );
               local11_1_m436f01faea934bff.map(BreezeDebugPayload.BreezeInfo::jumpTarget)
                  .ifPresent(
                     arg6_m206495db29db49f4 -> {
                        drawLine(
                           arg0_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0,
                           arg2_mc751b6a90aaec8b0,
                           arg3_mc751b6a90aaec8b0,
                           arg4_mc751b6a90aaec8b0,
                           arg6_m436f01faea934bff.position(),
                           arg6_m206495db29db49f4.getCenter(),
                           JUMP_TARGET_LINE_COLOR
                        );
                        DebugRenderer.renderFilledBox(
                           arg0_mc751b6a90aaec8b0,
                           arg1_mc751b6a90aaec8b0,
                           AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(arg6_m206495db29db49f4))
                              .move(-arg2_mc751b6a90aaec8b0, -arg3_mc751b6a90aaec8b0, -arg4_mc751b6a90aaec8b0),
                           1.0F,
                           0.0F,
                           0.0F,
                           1.0F
                        );
                     }
                  );
            }
         );
   }

   public BreezeDebugRenderer(Minecraft arg0_mf9093d437cc229c2) {
      this.minecraft = arg0_mf9093d437cc229c2;
   }
}
