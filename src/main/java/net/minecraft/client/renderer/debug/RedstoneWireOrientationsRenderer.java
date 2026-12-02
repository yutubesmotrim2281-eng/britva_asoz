package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.network.protocol.common.custom.RedstoneWireOrientationsDebugPayload;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class RedstoneWireOrientationsRenderer implements DebugRenderer.SimpleDebugRenderer {
   public static final int TIMEOUT = 200;
   private final Minecraft minecraft;
   private final List<RedstoneWireOrientationsDebugPayload> updatedWires = Lists.newArrayList();

   @Override
   public void render(
      PoseStack arg0_m5317df4bb83741e8,
      MultiBufferSource arg1_m5317df4bb83741e8,
      double arg2_m5317df4bb83741e8,
      double arg3_m5317df4bb83741e8,
      double arg4_m5317df4bb83741e8
   ) {
      VertexConsumer local9_1_m5317df4bb83741e8 = arg1_m5317df4bb83741e8.getBuffer(RenderType.lines());
      long local10_2_m5317df4bb83741e8 = this.minecraft.level.getGameTime();
      Iterator<RedstoneWireOrientationsDebugPayload> local12_3_m5317df4bb83741e8 = this.updatedWires.iterator();

      while (local12_3_m5317df4bb83741e8.hasNext()) {
         RedstoneWireOrientationsDebugPayload local13_4_m5317df4bb83741e8 = local12_3_m5317df4bb83741e8.next();
         long local14_5_m5317df4bb83741e8 = local10_2_m5317df4bb83741e8 - local13_4_m5317df4bb83741e8.time();
         if (local14_5_m5317df4bb83741e8 > 200L) {
            local12_3_m5317df4bb83741e8.remove();
         } else {
            for (RedstoneWireOrientationsDebugPayload.Wire local17_8_m5317df4bb83741e8 : local13_4_m5317df4bb83741e8.wires()) {
               Vector3f local18_9_m5317df4bb83741e8 = local17_8_m5317df4bb83741e8.pos()
                  .getBottomCenter()
                  .subtract(arg2_m5317df4bb83741e8, arg3_m5317df4bb83741e8 - 0.1, arg4_m5317df4bb83741e8)
                  .toVector3f();
               Orientation local19_10_m5317df4bb83741e8 = local17_8_m5317df4bb83741e8.orientation();
               ShapeRenderer.renderVector(
                  arg0_m5317df4bb83741e8,
                  local9_1_m5317df4bb83741e8,
                  local18_9_m5317df4bb83741e8,
                  local19_10_m5317df4bb83741e8.getFront().getUnitVec3().scale(0.5),
                  -16776961
               );
               ShapeRenderer.renderVector(
                  arg0_m5317df4bb83741e8,
                  local9_1_m5317df4bb83741e8,
                  local18_9_m5317df4bb83741e8,
                  local19_10_m5317df4bb83741e8.getUp().getUnitVec3().scale(0.4),
                  -65536
               );
               ShapeRenderer.renderVector(
                  arg0_m5317df4bb83741e8,
                  local9_1_m5317df4bb83741e8,
                  local18_9_m5317df4bb83741e8,
                  local19_10_m5317df4bb83741e8.getSide().getUnitVec3().scale(0.3),
                  -256
               );
            }
         }
      }
   }

   RedstoneWireOrientationsRenderer(Minecraft arg0_me13433082868d97b) {
      this.minecraft = arg0_me13433082868d97b;
   }

   public void addWireOrientations(RedstoneWireOrientationsDebugPayload arg0_m32713b61d2447fc6) {
      this.updatedWires.add(arg0_m32713b61d2447fc6);
   }
}
