package net.minecraft.client.renderer;

import javax.annotation.Nullable;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Octree {
   private final Octree.Branch root;
   final BlockPos cameraSectionCenter;

   public void visitNodes(Octree.OctreeVisitor arg0_m7d2ba45c1b8ef5be, Frustum arg1_m7d2ba45c1b8ef5be, int arg2_m7d2ba45c1b8ef5be) {
      this.root.visitNodes(arg0_m7d2ba45c1b8ef5be, false, arg1_m7d2ba45c1b8ef5be, 0, arg2_m7d2ba45c1b8ef5be, true);
   }

   boolean isClose(
      double arg0_m142444eb91e02d39,
      double arg1_m142444eb91e02d39,
      double arg2_m142444eb91e02d39,
      double arg3_m142444eb91e02d39,
      double arg4_m142444eb91e02d39,
      double arg5_m142444eb91e02d39,
      int arg6_m142444eb91e02d39
   ) {
      int local14_1_m142444eb91e02d39 = this.cameraSectionCenter.getX();
      int local15_2_m142444eb91e02d39 = this.cameraSectionCenter.getY();
      int local16_3_m142444eb91e02d39 = this.cameraSectionCenter.getZ();
      return local14_1_m142444eb91e02d39 > arg0_m142444eb91e02d39 - arg6_m142444eb91e02d39
         && local14_1_m142444eb91e02d39 < arg3_m142444eb91e02d39 + arg6_m142444eb91e02d39
         && local15_2_m142444eb91e02d39 > arg1_m142444eb91e02d39 - arg6_m142444eb91e02d39
         && local15_2_m142444eb91e02d39 < arg4_m142444eb91e02d39 + arg6_m142444eb91e02d39
         && local16_3_m142444eb91e02d39 > arg2_m142444eb91e02d39 - arg6_m142444eb91e02d39
         && local16_3_m142444eb91e02d39 < arg5_m142444eb91e02d39 + arg6_m142444eb91e02d39;
   }

   public boolean add(SectionRenderDispatcher.RenderSection arg0_m600c67314a7cab0a) {
      return this.root.add(arg0_m600c67314a7cab0a);
   }

   public Octree(SectionPos arg0_m7772615e0cae800f, int arg1_m7772615e0cae800f, int arg2_m7772615e0cae800f, int arg3_m7772615e0cae800f) {
      int local5_1_m7772615e0cae800f = arg1_m7772615e0cae800f * 2 + 1;
      int local6_2_m7772615e0cae800f = Mth.smallestEncompassingPowerOfTwo(local5_1_m7772615e0cae800f);
      int local7_3_m7772615e0cae800f = arg1_m7772615e0cae800f * 16;
      BlockPos local8_4_m7772615e0cae800f = arg0_m7772615e0cae800f.origin();
      this.cameraSectionCenter = arg0_m7772615e0cae800f.center();
      int local9_5_m7772615e0cae800f = local8_4_m7772615e0cae800f.getX() - local7_3_m7772615e0cae800f;
      int local10_6_m7772615e0cae800f = local9_5_m7772615e0cae800f + local6_2_m7772615e0cae800f * 16 - 1;
      int local11_9_m7772615e0cae800f = local6_2_m7772615e0cae800f >= arg2_m7772615e0cae800f
         ? arg3_m7772615e0cae800f
         : local8_4_m7772615e0cae800f.getY() - local7_3_m7772615e0cae800f;
      int local12_10_m7772615e0cae800f = local11_9_m7772615e0cae800f + local6_2_m7772615e0cae800f * 16 - 1;
      int local13_11_m7772615e0cae800f = local8_4_m7772615e0cae800f.getZ() - local7_3_m7772615e0cae800f;
      int local14_12_m7772615e0cae800f = local13_11_m7772615e0cae800f + local6_2_m7772615e0cae800f * 16 - 1;
      this.root = new Octree.Branch(
         new BoundingBox(
            local9_5_m7772615e0cae800f,
            local11_9_m7772615e0cae800f,
            local13_11_m7772615e0cae800f,
            local10_6_m7772615e0cae800f,
            local12_10_m7772615e0cae800f,
            local14_12_m7772615e0cae800f
         )
      );
   }

   @OnlyIn(Dist.CLIENT)
   enum AxisSorting {
      XYZ(4, 2, 1),
      XZY(4, 1, 2),
      YXZ(2, 4, 1),
      YZX(1, 4, 2),
      ZXY(2, 1, 4),
      ZYX(1, 2, 4);

      final int xShift;
      final int yShift;
      final int zShift;

      AxisSorting(int arg2_m3ae6ff00fdfeb51c, int arg3_m3ae6ff00fdfeb51c, int arg4_m3ae6ff00fdfeb51c) {
         this.xShift = arg2_m3ae6ff00fdfeb51c;
         this.yShift = arg3_m3ae6ff00fdfeb51c;
         this.zShift = arg4_m3ae6ff00fdfeb51c;
      }

      public static Octree.AxisSorting getAxisSorting(int arg0_mf9243060f6dd8d15, int arg1_mf9243060f6dd8d15, int arg2_mf9243060f6dd8d15) {
         if (arg0_mf9243060f6dd8d15 > arg1_mf9243060f6dd8d15 && arg0_mf9243060f6dd8d15 > arg2_mf9243060f6dd8d15) {
            return arg1_mf9243060f6dd8d15 > arg2_mf9243060f6dd8d15 ? XYZ : XZY;
         } else if (arg1_mf9243060f6dd8d15 > arg0_mf9243060f6dd8d15 && arg1_mf9243060f6dd8d15 > arg2_mf9243060f6dd8d15) {
            return arg0_mf9243060f6dd8d15 > arg2_mf9243060f6dd8d15 ? YXZ : YZX;
         } else {
            return arg0_mf9243060f6dd8d15 > arg1_mf9243060f6dd8d15 ? ZXY : ZYX;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class Branch implements Octree.Node {
      private final Octree.Node[] nodes = new Octree.Node[8];
      private final BoundingBox boundingBox;
      private final int bbCenterX;
      private final int bbCenterY;
      private final int bbCenterZ;
      private final Octree.AxisSorting sorting;
      private final boolean cameraXDiffNegative;
      private final boolean cameraYDiffNegative;
      private final boolean cameraZDiffNegative;

      private static int getNodeIndex(
         Octree.AxisSorting arg0_m4e64225f21d9ea0c, boolean arg1_m4e64225f21d9ea0c, boolean arg2_m4e64225f21d9ea0c, boolean arg3_m4e64225f21d9ea0c
      ) {
         int local4_1_m4e64225f21d9ea0c = 0;
         if (arg1_m4e64225f21d9ea0c) {
            local4_1_m4e64225f21d9ea0c += arg0_m4e64225f21d9ea0c.xShift;
         }

         if (arg2_m4e64225f21d9ea0c) {
            local4_1_m4e64225f21d9ea0c += arg0_m4e64225f21d9ea0c.yShift;
         }

         if (arg3_m4e64225f21d9ea0c) {
            local4_1_m4e64225f21d9ea0c += arg0_m4e64225f21d9ea0c.zShift;
         }

         return local4_1_m4e64225f21d9ea0c;
      }

      @Nullable
      @Override
      public SectionRenderDispatcher.RenderSection getSection() {
         return null;
      }

      public boolean add(SectionRenderDispatcher.RenderSection arg0_m7a0be27dfca2702c) {
         boolean local2_3_m7a0be27dfca2702c = arg0_m7a0be27dfca2702c.getOrigin().getX() - this.bbCenterX < 0;
         boolean local3_6_m7a0be27dfca2702c = arg0_m7a0be27dfca2702c.getOrigin().getY() - this.bbCenterY < 0;
         boolean local4_9_m7a0be27dfca2702c = arg0_m7a0be27dfca2702c.getOrigin().getZ() - this.bbCenterZ < 0;
         boolean local5_12_m7a0be27dfca2702c = local2_3_m7a0be27dfca2702c != this.cameraXDiffNegative;
         boolean local6_15_m7a0be27dfca2702c = local3_6_m7a0be27dfca2702c != this.cameraYDiffNegative;
         boolean local7_18_m7a0be27dfca2702c = local4_9_m7a0be27dfca2702c != this.cameraZDiffNegative;
         int local8_19_m7a0be27dfca2702c = getNodeIndex(this.sorting, local5_12_m7a0be27dfca2702c, local6_15_m7a0be27dfca2702c, local7_18_m7a0be27dfca2702c);
         if (this.areChildrenLeaves()) {
            boolean local9_22_m7a0be27dfca2702c = this.nodes[local8_19_m7a0be27dfca2702c] != null;
            this.nodes[local8_19_m7a0be27dfca2702c] = Octree.this.new Leaf(arg0_m7a0be27dfca2702c);
            return !local9_22_m7a0be27dfca2702c;
         } else if (this.nodes[local8_19_m7a0be27dfca2702c] != null) {
            Octree.Branch local9_26_m7a0be27dfca2702c = (Octree.Branch)this.nodes[local8_19_m7a0be27dfca2702c];
            return local9_26_m7a0be27dfca2702c.add(arg0_m7a0be27dfca2702c);
         } else {
            BoundingBox local9_28_m7a0be27dfca2702c = this.createChildBoundingBox(
               local2_3_m7a0be27dfca2702c, local3_6_m7a0be27dfca2702c, local4_9_m7a0be27dfca2702c
            );
            Octree.Branch local10_29_m7a0be27dfca2702c = Octree.this.new Branch(local9_28_m7a0be27dfca2702c);
            this.nodes[local8_19_m7a0be27dfca2702c] = local10_29_m7a0be27dfca2702c;
            return local10_29_m7a0be27dfca2702c.add(arg0_m7a0be27dfca2702c);
         }
      }

      private boolean areChildrenLeaves() {
         return this.boundingBox.getXSpan() == 32;
      }

      @Override
      public AABB getAABB() {
         return new AABB(
            this.boundingBox.minX(),
            this.boundingBox.minY(),
            this.boundingBox.minZ(),
            this.boundingBox.maxX() + 1,
            this.boundingBox.maxY() + 1,
            this.boundingBox.maxZ() + 1
         );
      }

      public Branch(BoundingBox arg1_m07a80479a32b3d8c) {
         this.boundingBox = arg1_m07a80479a32b3d8c;
         this.bbCenterX = this.boundingBox.minX() + this.boundingBox.getXSpan() / 2;
         this.bbCenterY = this.boundingBox.minY() + this.boundingBox.getYSpan() / 2;
         this.bbCenterZ = this.boundingBox.minZ() + this.boundingBox.getZSpan() / 2;
         int local3_1_m07a80479a32b3d8c = Octree.this.cameraSectionCenter.getX() - this.bbCenterX;
         int local4_2_m07a80479a32b3d8c = Octree.this.cameraSectionCenter.getY() - this.bbCenterY;
         int local5_3_m07a80479a32b3d8c = Octree.this.cameraSectionCenter.getZ() - this.bbCenterZ;
         this.sorting = Octree.AxisSorting.getAxisSorting(
            Math.abs(local3_1_m07a80479a32b3d8c), Math.abs(local4_2_m07a80479a32b3d8c), Math.abs(local5_3_m07a80479a32b3d8c)
         );
         this.cameraXDiffNegative = local3_1_m07a80479a32b3d8c < 0;
         this.cameraYDiffNegative = local4_2_m07a80479a32b3d8c < 0;
         this.cameraZDiffNegative = local5_3_m07a80479a32b3d8c < 0;
      }

      private BoundingBox createChildBoundingBox(boolean arg0_m9c3cf600c00f39b1, boolean arg1_m9c3cf600c00f39b1, boolean arg2_m9c3cf600c00f39b1) {
         int local4_1_m9c3cf600c00f39b1;
         int local5_2_m9c3cf600c00f39b1;
         if (arg0_m9c3cf600c00f39b1) {
            local4_1_m9c3cf600c00f39b1 = this.boundingBox.minX();
            local5_2_m9c3cf600c00f39b1 = this.bbCenterX - 1;
         } else {
            local4_1_m9c3cf600c00f39b1 = this.bbCenterX;
            local5_2_m9c3cf600c00f39b1 = this.boundingBox.maxX();
         }

         int local6_6_m9c3cf600c00f39b1;
         int local7_7_m9c3cf600c00f39b1;
         if (arg1_m9c3cf600c00f39b1) {
            local6_6_m9c3cf600c00f39b1 = this.boundingBox.minY();
            local7_7_m9c3cf600c00f39b1 = this.bbCenterY - 1;
         } else {
            local6_6_m9c3cf600c00f39b1 = this.bbCenterY;
            local7_7_m9c3cf600c00f39b1 = this.boundingBox.maxY();
         }

         int local8_11_m9c3cf600c00f39b1;
         int local9_12_m9c3cf600c00f39b1;
         if (arg2_m9c3cf600c00f39b1) {
            local8_11_m9c3cf600c00f39b1 = this.boundingBox.minZ();
            local9_12_m9c3cf600c00f39b1 = this.bbCenterZ - 1;
         } else {
            local8_11_m9c3cf600c00f39b1 = this.bbCenterZ;
            local9_12_m9c3cf600c00f39b1 = this.boundingBox.maxZ();
         }

         return new BoundingBox(
            local4_1_m9c3cf600c00f39b1,
            local6_6_m9c3cf600c00f39b1,
            local8_11_m9c3cf600c00f39b1,
            local5_2_m9c3cf600c00f39b1,
            local7_7_m9c3cf600c00f39b1,
            local9_12_m9c3cf600c00f39b1
         );
      }

      @Override
      public void visitNodes(
         Octree.OctreeVisitor arg0_m6bc61da8fbfa8563,
         boolean arg1_m6bc61da8fbfa8563,
         Frustum arg2_m6bc61da8fbfa8563,
         int arg3_m6bc61da8fbfa8563,
         int arg4_m6bc61da8fbfa8563,
         boolean arg5_m6bc61da8fbfa8563
      ) {
         boolean local7_1_m6bc61da8fbfa8563 = arg1_m6bc61da8fbfa8563;
         if (!arg1_m6bc61da8fbfa8563) {
            int local8_2_m6bc61da8fbfa8563 = arg2_m6bc61da8fbfa8563.cubeInFrustum(this.boundingBox);
            arg1_m6bc61da8fbfa8563 = local8_2_m6bc61da8fbfa8563 == -2;
            local7_1_m6bc61da8fbfa8563 = local8_2_m6bc61da8fbfa8563 == -2 || local8_2_m6bc61da8fbfa8563 == -1;
         }

         if (local7_1_m6bc61da8fbfa8563) {
            arg5_m6bc61da8fbfa8563 = arg5_m6bc61da8fbfa8563
               && Octree.this.isClose(
                  this.boundingBox.minX(),
                  this.boundingBox.minY(),
                  this.boundingBox.minZ(),
                  this.boundingBox.maxX(),
                  this.boundingBox.maxY(),
                  this.boundingBox.maxZ(),
                  arg4_m6bc61da8fbfa8563
               );
            arg0_m6bc61da8fbfa8563.visit(this, arg1_m6bc61da8fbfa8563, arg3_m6bc61da8fbfa8563, arg5_m6bc61da8fbfa8563);

            for (Octree.Node local11_12_m6bc61da8fbfa8563 : this.nodes) {
               if (local11_12_m6bc61da8fbfa8563 != null) {
                  local11_12_m6bc61da8fbfa8563.visitNodes(
                     arg0_m6bc61da8fbfa8563,
                     arg1_m6bc61da8fbfa8563,
                     arg2_m6bc61da8fbfa8563,
                     arg3_m6bc61da8fbfa8563 + 1,
                     arg4_m6bc61da8fbfa8563,
                     arg5_m6bc61da8fbfa8563
                  );
               }
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   final class Leaf implements Octree.Node {
      private final SectionRenderDispatcher.RenderSection section;

      @Override
      public SectionRenderDispatcher.RenderSection getSection() {
         return this.section;
      }

      @Override
      public void visitNodes(
         Octree.OctreeVisitor arg0_md93e5ef979945710,
         boolean arg1_md93e5ef979945710,
         Frustum arg2_md93e5ef979945710,
         int arg3_md93e5ef979945710,
         int arg4_md93e5ef979945710,
         boolean arg5_md93e5ef979945710
      ) {
         AABB local7_1_md93e5ef979945710 = this.section.getBoundingBox();
         if (arg1_md93e5ef979945710 || arg2_md93e5ef979945710.isVisible(this.getSection().getBoundingBox())) {
            arg5_md93e5ef979945710 = arg5_md93e5ef979945710
               && Octree.this.isClose(
                  local7_1_md93e5ef979945710.minX,
                  local7_1_md93e5ef979945710.minY,
                  local7_1_md93e5ef979945710.minZ,
                  local7_1_md93e5ef979945710.maxX,
                  local7_1_md93e5ef979945710.maxY,
                  local7_1_md93e5ef979945710.maxZ,
                  arg4_md93e5ef979945710
               );
            arg0_md93e5ef979945710.visit(this, arg1_md93e5ef979945710, arg3_md93e5ef979945710, arg5_md93e5ef979945710);
         }
      }

      @Override
      public AABB getAABB() {
         return this.section.getBoundingBox();
      }

      Leaf(SectionRenderDispatcher.RenderSection arg1_m48d6d5e1a6c3a222) {
         this.section = arg1_m48d6d5e1a6c3a222;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface Node {
      @Nullable
      SectionRenderDispatcher.RenderSection getSection();

      AABB getAABB();

      void visitNodes(Octree.OctreeVisitor var1, boolean var2, Frustum var3, int var4, int var5, boolean var6);
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   public interface OctreeVisitor {
      void visit(Octree.Node var1, boolean var2, int var3, boolean var4);
   }
}
