package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WaterDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final Minecraft minecraft;

   public WaterDebugRenderer(Minecraft arg0_m2d15403166d9e861) {
      this.minecraft = arg0_m2d15403166d9e861;
   }

   @Override
   public void render(
      PoseStack arg0_m5a54d70a8b26790d,
      MultiBufferSource arg1_m5a54d70a8b26790d,
      double arg2_m5a54d70a8b26790d,
      double arg3_m5a54d70a8b26790d,
      double arg4_m5a54d70a8b26790d
   ) {
      BlockPos local9_1_m5a54d70a8b26790d = this.minecraft.player.blockPosition();
      LevelReader local10_2_m5a54d70a8b26790d = this.minecraft.player.level();

      for (BlockPos local12_4_m5a54d70a8b26790d : BlockPos.betweenClosed(
         local9_1_m5a54d70a8b26790d.offset(-10, -10, -10), local9_1_m5a54d70a8b26790d.offset(10, 10, 10)
      )) {
         FluidState local13_5_m5a54d70a8b26790d = local10_2_m5a54d70a8b26790d.getFluidState(local12_4_m5a54d70a8b26790d);
         if (local13_5_m5a54d70a8b26790d.is(FluidTags.WATER)) {
            double local14_6_m5a54d70a8b26790d = local12_4_m5a54d70a8b26790d.getY()
               + local13_5_m5a54d70a8b26790d.getHeight(local10_2_m5a54d70a8b26790d, local12_4_m5a54d70a8b26790d);
            DebugRenderer.renderFilledBox(
               arg0_m5a54d70a8b26790d,
               arg1_m5a54d70a8b26790d,
               new AABB(
                     local12_4_m5a54d70a8b26790d.getX() + 0.01F,
                     local12_4_m5a54d70a8b26790d.getY() + 0.01F,
                     local12_4_m5a54d70a8b26790d.getZ() + 0.01F,
                     local12_4_m5a54d70a8b26790d.getX() + 0.99F,
                     local14_6_m5a54d70a8b26790d,
                     local12_4_m5a54d70a8b26790d.getZ() + 0.99F
                  )
                  .move(-arg2_m5a54d70a8b26790d, -arg3_m5a54d70a8b26790d, -arg4_m5a54d70a8b26790d),
               0.0F,
               1.0F,
               0.0F,
               0.15F
            );
         }
      }

      for (BlockPos local12_10_m5a54d70a8b26790d : BlockPos.betweenClosed(
         local9_1_m5a54d70a8b26790d.offset(-10, -10, -10), local9_1_m5a54d70a8b26790d.offset(10, 10, 10)
      )) {
         FluidState local13_11_m5a54d70a8b26790d = local10_2_m5a54d70a8b26790d.getFluidState(local12_10_m5a54d70a8b26790d);
         if (local13_11_m5a54d70a8b26790d.is(FluidTags.WATER)) {
            DebugRenderer.renderFloatingText(
               arg0_m5a54d70a8b26790d,
               arg1_m5a54d70a8b26790d,
               String.valueOf(local13_11_m5a54d70a8b26790d.getAmount()),
               local12_10_m5a54d70a8b26790d.getX() + 0.5,
               local12_10_m5a54d70a8b26790d.getY() + local13_11_m5a54d70a8b26790d.getHeight(local10_2_m5a54d70a8b26790d, local12_10_m5a54d70a8b26790d),
               local12_10_m5a54d70a8b26790d.getZ() + 0.5,
               -16777216
            );
         }
      }
   }
}
