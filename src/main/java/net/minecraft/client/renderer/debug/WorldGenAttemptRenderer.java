package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldGenAttemptRenderer implements DebugRenderer.SimpleDebugRenderer {
   private final List<BlockPos> toRender = Lists.newArrayList();
   private final List<Float> scales = Lists.newArrayList();
   private final List<Float> alphas = Lists.newArrayList();
   private final List<Float> reds = Lists.newArrayList();
   private final List<Float> greens = Lists.newArrayList();
   private final List<Float> blues = Lists.newArrayList();

   @Override
   public void render(
      PoseStack arg0_mc629ec18ef10f845,
      MultiBufferSource arg1_mc629ec18ef10f845,
      double arg2_mc629ec18ef10f845,
      double arg3_mc629ec18ef10f845,
      double arg4_mc629ec18ef10f845
   ) {
      VertexConsumer local9_1_mc629ec18ef10f845 = arg1_mc629ec18ef10f845.getBuffer(RenderType.debugFilledBox());

      for (int local10_2_mc629ec18ef10f845 = 0; local10_2_mc629ec18ef10f845 < this.toRender.size(); local10_2_mc629ec18ef10f845++) {
         BlockPos local11_3_mc629ec18ef10f845 = this.toRender.get(local10_2_mc629ec18ef10f845);
         Float local12_4_mc629ec18ef10f845 = this.scales.get(local10_2_mc629ec18ef10f845);
         float local13_5_mc629ec18ef10f845 = local12_4_mc629ec18ef10f845 / 2.0F;
         ShapeRenderer.addChainedFilledBoxVertices(
            arg0_mc629ec18ef10f845,
            local9_1_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getX() + 0.5F - local13_5_mc629ec18ef10f845 - arg2_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getY() + 0.5F - local13_5_mc629ec18ef10f845 - arg3_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getZ() + 0.5F - local13_5_mc629ec18ef10f845 - arg4_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getX() + 0.5F + local13_5_mc629ec18ef10f845 - arg2_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getY() + 0.5F + local13_5_mc629ec18ef10f845 - arg3_mc629ec18ef10f845,
            local11_3_mc629ec18ef10f845.getZ() + 0.5F + local13_5_mc629ec18ef10f845 - arg4_mc629ec18ef10f845,
            this.reds.get(local10_2_mc629ec18ef10f845),
            this.greens.get(local10_2_mc629ec18ef10f845),
            this.blues.get(local10_2_mc629ec18ef10f845),
            this.alphas.get(local10_2_mc629ec18ef10f845)
         );
      }
   }

   public void addPos(
      BlockPos arg0_m7d68464624e1439d,
      float arg1_m7d68464624e1439d,
      float arg2_m7d68464624e1439d,
      float arg3_m7d68464624e1439d,
      float arg4_m7d68464624e1439d,
      float arg5_m7d68464624e1439d
   ) {
      this.toRender.add(arg0_m7d68464624e1439d);
      this.scales.add(arg1_m7d68464624e1439d);
      this.alphas.add(arg5_m7d68464624e1439d);
      this.reds.add(arg2_m7d68464624e1439d);
      this.greens.add(arg3_m7d68464624e1439d);
      this.blues.add(arg4_m7d68464624e1439d);
   }
}
