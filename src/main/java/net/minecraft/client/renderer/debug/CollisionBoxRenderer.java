package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collections;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CollisionBoxRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;
   private double lastUpdateTime = Double.MIN_VALUE;
   private List<VoxelShape> shapes = Collections.emptyList();

   public CollisionBoxRenderer(Minecraft arg0_m4cd1be7b2d994ab8) {
      this.minecraft = arg0_m4cd1be7b2d994ab8;
   }

   @Override
   public void render(
      PoseStack arg0_md09dc72d87c7b4ea,
      MultiBufferSource arg1_md09dc72d87c7b4ea,
      double arg2_md09dc72d87c7b4ea,
      double arg3_md09dc72d87c7b4ea,
      double arg4_md09dc72d87c7b4ea
   ) {
      double local9_1_md09dc72d87c7b4ea = Util.getNanos();
      if (local9_1_md09dc72d87c7b4ea - this.lastUpdateTime > 1.0E8) {
         this.lastUpdateTime = local9_1_md09dc72d87c7b4ea;
         Entity local11_2_md09dc72d87c7b4ea = this.minecraft.gameRenderer.getMainCamera().getEntity();
         this.shapes = ImmutableList.copyOf(
            local11_2_md09dc72d87c7b4ea.level().getCollisions(local11_2_md09dc72d87c7b4ea, local11_2_md09dc72d87c7b4ea.getBoundingBox().inflate(6.0))
         );
      }

      VertexConsumer local11_4_md09dc72d87c7b4ea = arg1_md09dc72d87c7b4ea.getBuffer(RenderType.lines());

      for (VoxelShape local13_6_md09dc72d87c7b4ea : this.shapes) {
         DebugRenderer.renderVoxelShape(
            arg0_md09dc72d87c7b4ea,
            local11_4_md09dc72d87c7b4ea,
            local13_6_md09dc72d87c7b4ea,
            -arg2_md09dc72d87c7b4ea,
            -arg3_md09dc72d87c7b4ea,
            -arg4_md09dc72d87c7b4ea,
            1.0F,
            1.0F,
            1.0F,
            1.0F,
            true
         );
      }
   }
}
