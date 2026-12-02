package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.StructuresDebugPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private final Map<ResourceKey<Level>, Map<String, BoundingBox>> postMainBoxes = Maps.newIdentityHashMap();
   private final Map<ResourceKey<Level>, Map<String, StructuresDebugPayload.PieceInfo>> postPieces = Maps.newIdentityHashMap();
   private static final int MAX_RENDER_DIST = 500;

   @Override
   public void render(
      PoseStack arg0_m30f78d0ab7482368,
      MultiBufferSource arg1_m30f78d0ab7482368,
      double arg2_m30f78d0ab7482368,
      double arg3_m30f78d0ab7482368,
      double arg4_m30f78d0ab7482368
   ) {
      Camera local9_1_m30f78d0ab7482368 = this.minecraft.gameRenderer.getMainCamera();
      ResourceKey<Level> local10_2_m30f78d0ab7482368 = this.minecraft.level.dimension();
      BlockPos local11_3_m30f78d0ab7482368 = BlockPos.containing(local9_1_m30f78d0ab7482368.getPosition().x, 0.0, local9_1_m30f78d0ab7482368.getPosition().z);
      VertexConsumer local12_4_m30f78d0ab7482368 = arg1_m30f78d0ab7482368.getBuffer(RenderType.lines());
      if (this.postMainBoxes.containsKey(local10_2_m30f78d0ab7482368)) {
         for (BoundingBox local14_6_m30f78d0ab7482368 : this.postMainBoxes.get(local10_2_m30f78d0ab7482368).values()) {
            if (local11_3_m30f78d0ab7482368.closerThan(local14_6_m30f78d0ab7482368.getCenter(), 500.0)) {
               ShapeRenderer.renderLineBox(
                  arg0_m30f78d0ab7482368,
                  local12_4_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.minX() - arg2_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.minY() - arg3_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.minZ() - arg4_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.maxX() + 1 - arg2_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.maxY() + 1 - arg3_m30f78d0ab7482368,
                  local14_6_m30f78d0ab7482368.maxZ() + 1 - arg4_m30f78d0ab7482368,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F
               );
            }
         }
      }

      Map<String, StructuresDebugPayload.PieceInfo> local13_9_m30f78d0ab7482368 = this.postPieces.get(local10_2_m30f78d0ab7482368);
      if (local13_9_m30f78d0ab7482368 != null) {
         for (StructuresDebugPayload.PieceInfo local15_11_m30f78d0ab7482368 : local13_9_m30f78d0ab7482368.values()) {
            BoundingBox local16_12_m30f78d0ab7482368 = local15_11_m30f78d0ab7482368.boundingBox();
            if (local11_3_m30f78d0ab7482368.closerThan(local16_12_m30f78d0ab7482368.getCenter(), 500.0)) {
               if (local15_11_m30f78d0ab7482368.isStart()) {
                  ShapeRenderer.renderLineBox(
                     arg0_m30f78d0ab7482368,
                     local12_4_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minX() - arg2_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minY() - arg3_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minZ() - arg4_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxX() + 1 - arg2_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxY() + 1 - arg3_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxZ() + 1 - arg4_m30f78d0ab7482368,
                     0.0F,
                     1.0F,
                     0.0F,
                     1.0F,
                     0.0F,
                     1.0F,
                     0.0F
                  );
               } else {
                  ShapeRenderer.renderLineBox(
                     arg0_m30f78d0ab7482368,
                     local12_4_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minX() - arg2_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minY() - arg3_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.minZ() - arg4_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxX() + 1 - arg2_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxY() + 1 - arg3_m30f78d0ab7482368,
                     local16_12_m30f78d0ab7482368.maxZ() + 1 - arg4_m30f78d0ab7482368,
                     0.0F,
                     0.0F,
                     1.0F,
                     1.0F,
                     0.0F,
                     0.0F,
                     1.0F
                  );
               }
            }
         }
      }
   }

   public StructureRenderer(Minecraft arg0_mf92e5ad66ab73b99) {
      this.minecraft = arg0_mf92e5ad66ab73b99;
   }

   public void addBoundingBox(
      BoundingBox arg0_m1948d3470dcaecb3, List<StructuresDebugPayload.PieceInfo> arg1_m1948d3470dcaecb3, ResourceKey<Level> arg2_m1948d3470dcaecb3
   ) {
      this.postMainBoxes
         .computeIfAbsent(arg2_m1948d3470dcaecb3, arg0_mc9e4aec4e428d365 -> new HashMap<>())
         .put(arg0_m1948d3470dcaecb3.toString(), arg0_m1948d3470dcaecb3);
      Map<String, StructuresDebugPayload.PieceInfo> local4_1_m1948d3470dcaecb3 = this.postPieces
         .computeIfAbsent(arg2_m1948d3470dcaecb3, arg0_mb3e828341426768b -> new HashMap<>());

      for (StructuresDebugPayload.PieceInfo local6_3_m1948d3470dcaecb3 : arg1_m1948d3470dcaecb3) {
         local4_1_m1948d3470dcaecb3.put(local6_3_m1948d3470dcaecb3.boundingBox().toString(), local6_3_m1948d3470dcaecb3);
      }
   }

   @Override
   public void clear() {
      this.postMainBoxes.clear();
      this.postPieces.clear();
   }
}
