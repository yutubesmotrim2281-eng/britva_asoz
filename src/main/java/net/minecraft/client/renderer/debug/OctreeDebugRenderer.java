package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Octree;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableInt;

@OnlyIn(Dist.CLIENT)
public class OctreeDebugRenderer {
   private final Minecraft minecraft;

   public OctreeDebugRenderer(Minecraft arg0_m859dcc139eeb3dc2) {
      this.minecraft = arg0_m859dcc139eeb3dc2;
   }

   public void render(
      PoseStack arg0_m4fd59c77082af003,
      Frustum arg1_m4fd59c77082af003,
      MultiBufferSource arg2_m4fd59c77082af003,
      double arg3_m4fd59c77082af003,
      double arg4_m4fd59c77082af003,
      double arg5_m4fd59c77082af003
   ) {
      Octree local10_1_m4fd59c77082af003 = this.minecraft.levelRenderer.getSectionOcclusionGraph().getOctree();
      MutableInt local11_2_m4fd59c77082af003 = new MutableInt(0);
      local10_1_m4fd59c77082af003.visitNodes(
         (arg6_m104095e72f5aff10, arg7_m104095e72f5aff10, arg8_m104095e72f5aff10, arg9_m104095e72f5aff10) -> this.renderNode(
            arg6_m104095e72f5aff10,
            arg0_m4fd59c77082af003,
            arg2_m4fd59c77082af003,
            arg3_m4fd59c77082af003,
            arg4_m4fd59c77082af003,
            arg5_m4fd59c77082af003,
            arg8_m104095e72f5aff10,
            arg7_m104095e72f5aff10,
            local11_2_m4fd59c77082af003,
            arg9_m104095e72f5aff10
         ),
         arg1_m4fd59c77082af003,
         32
      );
   }

   private static float getColorComponent(long arg0_mca06f701c673d878, float arg1_mca06f701c673d878) {
      float local3_1_mca06f701c673d878 = 0.1F;
      return Mth.frac(arg1_mca06f701c673d878 * (float)arg0_mca06f701c673d878) * 0.9F + 0.1F;
   }

   private void renderNode(
      Octree.Node arg0_me714428e1244ab0c,
      PoseStack arg1_me714428e1244ab0c,
      MultiBufferSource arg2_me714428e1244ab0c,
      double arg3_me714428e1244ab0c,
      double arg4_me714428e1244ab0c,
      double arg5_me714428e1244ab0c,
      int arg6_me714428e1244ab0c,
      boolean arg7_me714428e1244ab0c,
      MutableInt arg8_me714428e1244ab0c,
      boolean arg9_me714428e1244ab0c
   ) {
      AABB local14_1_me714428e1244ab0c = arg0_me714428e1244ab0c.getAABB();
      double local15_2_me714428e1244ab0c = local14_1_me714428e1244ab0c.getXsize();
      long local17_3_me714428e1244ab0c = Math.round(local15_2_me714428e1244ab0c / 16.0);
      if (local17_3_me714428e1244ab0c == 1L) {
         arg8_me714428e1244ab0c.add(1);
         double local19_4_me714428e1244ab0c = local14_1_me714428e1244ab0c.getCenter().x;
         double local21_5_me714428e1244ab0c = local14_1_me714428e1244ab0c.getCenter().y;
         double local23_6_me714428e1244ab0c = local14_1_me714428e1244ab0c.getCenter().z;
         int local25_9_me714428e1244ab0c = arg9_me714428e1244ab0c ? -16711936 : -1;
         DebugRenderer.renderFloatingText(
            arg1_me714428e1244ab0c,
            arg2_me714428e1244ab0c,
            String.valueOf(arg8_me714428e1244ab0c.getValue()),
            local19_4_me714428e1244ab0c,
            local21_5_me714428e1244ab0c,
            local23_6_me714428e1244ab0c,
            local25_9_me714428e1244ab0c,
            0.3F
         );
      }

      VertexConsumer local19_11_me714428e1244ab0c = arg2_me714428e1244ab0c.getBuffer(RenderType.lines());
      long local20_12_me714428e1244ab0c = local17_3_me714428e1244ab0c + 5L;
      ShapeRenderer.renderLineBox(
         arg1_me714428e1244ab0c,
         local19_11_me714428e1244ab0c,
         local14_1_me714428e1244ab0c.deflate(0.1 * arg6_me714428e1244ab0c).move(-arg3_me714428e1244ab0c, -arg4_me714428e1244ab0c, -arg5_me714428e1244ab0c),
         getColorComponent(local20_12_me714428e1244ab0c, 0.3F),
         getColorComponent(local20_12_me714428e1244ab0c, 0.8F),
         getColorComponent(local20_12_me714428e1244ab0c, 0.5F),
         arg7_me714428e1244ab0c ? 0.4F : 1.0F
      );
   }
}
