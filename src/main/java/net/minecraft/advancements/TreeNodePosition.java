package net.minecraft.advancements;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;

public class TreeNodePosition {
   private final AdvancementNode node;
   @Nullable
   private final TreeNodePosition parent;
   @Nullable
   private final TreeNodePosition previousSibling;
   private final int childIndex;
   private final List<TreeNodePosition> children = Lists.newArrayList();
   private TreeNodePosition ancestor;
   @Nullable
   private TreeNodePosition thread;
   private int x;
   private float y;
   private float mod;
   private float change;
   private float shift;

   @Nullable
   private TreeNodePosition addChild(AdvancementNode arg0_m085e7c4d1c1fa9d1, @Nullable TreeNodePosition arg1_m085e7c4d1c1fa9d1) {
      if (arg0_m085e7c4d1c1fa9d1.advancement().display().isPresent()) {
         arg1_m085e7c4d1c1fa9d1 = new TreeNodePosition(arg0_m085e7c4d1c1fa9d1, this, arg1_m085e7c4d1c1fa9d1, this.children.size() + 1, this.x + 1);
         this.children.add(arg1_m085e7c4d1c1fa9d1);
      } else {
         for (AdvancementNode local4_3_m085e7c4d1c1fa9d1 : arg0_m085e7c4d1c1fa9d1.children()) {
            arg1_m085e7c4d1c1fa9d1 = this.addChild(local4_3_m085e7c4d1c1fa9d1, arg1_m085e7c4d1c1fa9d1);
         }
      }

      return arg1_m085e7c4d1c1fa9d1;
   }

   public static void run(AdvancementNode arg0_m64c40c15720386f0) {
      if (arg0_m64c40c15720386f0.advancement().display().isEmpty()) {
         throw new IllegalArgumentException("Can't position children of an invisible root!");
      }

      TreeNodePosition local1_2_m64c40c15720386f0 = new TreeNodePosition(arg0_m64c40c15720386f0, null, null, 1, 0);
      local1_2_m64c40c15720386f0.firstWalk();
      float local2_3_m64c40c15720386f0 = local1_2_m64c40c15720386f0.secondWalk(0.0F, 0, local1_2_m64c40c15720386f0.y);
      if (local2_3_m64c40c15720386f0 < 0.0F) {
         local1_2_m64c40c15720386f0.thirdWalk(-local2_3_m64c40c15720386f0);
      }

      local1_2_m64c40c15720386f0.finalizePosition();
   }

   public TreeNodePosition(
      AdvancementNode arg0_m5bce3e2a4957cede,
      @Nullable TreeNodePosition arg1_m5bce3e2a4957cede,
      @Nullable TreeNodePosition arg2_m5bce3e2a4957cede,
      int arg3_m5bce3e2a4957cede,
      int arg4_m5bce3e2a4957cede
   ) {
      if (arg0_m5bce3e2a4957cede.advancement().display().isEmpty()) {
         throw new IllegalArgumentException("Can't position an invisible advancement!");
      }

      this.node = arg0_m5bce3e2a4957cede;
      this.parent = arg1_m5bce3e2a4957cede;
      this.previousSibling = arg2_m5bce3e2a4957cede;
      this.childIndex = arg3_m5bce3e2a4957cede;
      this.ancestor = this;
      this.x = arg4_m5bce3e2a4957cede;
      this.y = -1.0F;
      TreeNodePosition local6_2_m5bce3e2a4957cede = null;

      for (AdvancementNode local8_4_m5bce3e2a4957cede : arg0_m5bce3e2a4957cede.children()) {
         local6_2_m5bce3e2a4957cede = this.addChild(local8_4_m5bce3e2a4957cede, local6_2_m5bce3e2a4957cede);
      }
   }

   @Nullable
   private TreeNodePosition previousOrThread() {
      if (this.thread != null) {
         return this.thread;
      } else {
         return !this.children.isEmpty() ? this.children.get(0) : null;
      }
   }

   private float secondWalk(float arg0_m8eb91f165f0a396c, int arg1_m8eb91f165f0a396c, float arg2_m8eb91f165f0a396c) {
      this.y += arg0_m8eb91f165f0a396c;
      this.x = arg1_m8eb91f165f0a396c;
      if (this.y < arg2_m8eb91f165f0a396c) {
         arg2_m8eb91f165f0a396c = this.y;
      }

      for (TreeNodePosition local5_3_m8eb91f165f0a396c : this.children) {
         arg2_m8eb91f165f0a396c = local5_3_m8eb91f165f0a396c.secondWalk(arg0_m8eb91f165f0a396c + this.mod, arg1_m8eb91f165f0a396c + 1, arg2_m8eb91f165f0a396c);
      }

      return arg2_m8eb91f165f0a396c;
   }

   private void executeShifts() {
      float local1_1_mcf0880c662e6e00e = 0.0F;
      float local2_2_mcf0880c662e6e00e = 0.0F;

      for (int local3_3_mcf0880c662e6e00e = this.children.size() - 1; local3_3_mcf0880c662e6e00e >= 0; local3_3_mcf0880c662e6e00e--) {
         TreeNodePosition local4_4_mcf0880c662e6e00e = this.children.get(local3_3_mcf0880c662e6e00e);
         local4_4_mcf0880c662e6e00e.y += local1_1_mcf0880c662e6e00e;
         local4_4_mcf0880c662e6e00e.mod += local1_1_mcf0880c662e6e00e;
         local2_2_mcf0880c662e6e00e += local4_4_mcf0880c662e6e00e.change;
         local1_1_mcf0880c662e6e00e += local4_4_mcf0880c662e6e00e.shift + local2_2_mcf0880c662e6e00e;
      }
   }

   private void moveSubtree(TreeNodePosition arg0_mbada40dbda6f90a7, float arg1_mbada40dbda6f90a7) {
      float local3_1_mbada40dbda6f90a7 = arg0_mbada40dbda6f90a7.childIndex - this.childIndex;
      if (local3_1_mbada40dbda6f90a7 != 0.0F) {
         arg0_mbada40dbda6f90a7.change -= arg1_mbada40dbda6f90a7 / local3_1_mbada40dbda6f90a7;
         this.change += arg1_mbada40dbda6f90a7 / local3_1_mbada40dbda6f90a7;
      }

      arg0_mbada40dbda6f90a7.shift += arg1_mbada40dbda6f90a7;
      arg0_mbada40dbda6f90a7.y += arg1_mbada40dbda6f90a7;
      arg0_mbada40dbda6f90a7.mod += arg1_mbada40dbda6f90a7;
   }

   private void finalizePosition() {
      this.node.advancement().display().ifPresent(arg0_m44b7e8e9ad4e821c -> arg0_m44b7e8e9ad4e821c.setLocation(this.x, this.y));
      if (!this.children.isEmpty()) {
         for (TreeNodePosition local2_2_m9a6604cc366894fd : this.children) {
            local2_2_m9a6604cc366894fd.finalizePosition();
         }
      }
   }

   private void thirdWalk(float arg0_maee1a5649472d500) {
      this.y += arg0_maee1a5649472d500;

      for (TreeNodePosition local3_2_maee1a5649472d500 : this.children) {
         local3_2_maee1a5649472d500.thirdWalk(arg0_maee1a5649472d500);
      }
   }

   private TreeNodePosition getAncestor(TreeNodePosition arg0_mbcc1fad61fa30c6d, TreeNodePosition arg1_mbcc1fad61fa30c6d) {
      return this.ancestor != null && arg0_mbcc1fad61fa30c6d.parent.children.contains(this.ancestor) ? this.ancestor : arg1_mbcc1fad61fa30c6d;
   }

   private TreeNodePosition apportion(TreeNodePosition arg0_m8bd1e7654bab949c) {
      if (this.previousSibling == null) {
         return arg0_m8bd1e7654bab949c;
      }

      TreeNodePosition local2_2_m8bd1e7654bab949c = this;
      TreeNodePosition local3_3_m8bd1e7654bab949c = this;
      TreeNodePosition local4_4_m8bd1e7654bab949c = this.previousSibling;
      TreeNodePosition local5_5_m8bd1e7654bab949c = this.parent.children.get(0);
      float local6_6_m8bd1e7654bab949c = this.mod;
      float local7_7_m8bd1e7654bab949c = this.mod;
      float local8_8_m8bd1e7654bab949c = local4_4_m8bd1e7654bab949c.mod;
      float local9_9_m8bd1e7654bab949c = local5_5_m8bd1e7654bab949c.mod;

      while (local4_4_m8bd1e7654bab949c.nextOrThread() != null && local2_2_m8bd1e7654bab949c.previousOrThread() != null) {
         local4_4_m8bd1e7654bab949c = local4_4_m8bd1e7654bab949c.nextOrThread();
         local2_2_m8bd1e7654bab949c = local2_2_m8bd1e7654bab949c.previousOrThread();
         local5_5_m8bd1e7654bab949c = local5_5_m8bd1e7654bab949c.previousOrThread();
         local3_3_m8bd1e7654bab949c = local3_3_m8bd1e7654bab949c.nextOrThread();
         local3_3_m8bd1e7654bab949c.ancestor = this;
         float local10_10_m8bd1e7654bab949c = local4_4_m8bd1e7654bab949c.y
            + local8_8_m8bd1e7654bab949c
            - (local2_2_m8bd1e7654bab949c.y + local6_6_m8bd1e7654bab949c)
            + 1.0F;
         if (local10_10_m8bd1e7654bab949c > 0.0F) {
            local4_4_m8bd1e7654bab949c.getAncestor(this, arg0_m8bd1e7654bab949c).moveSubtree(this, local10_10_m8bd1e7654bab949c);
            local6_6_m8bd1e7654bab949c += local10_10_m8bd1e7654bab949c;
            local7_7_m8bd1e7654bab949c += local10_10_m8bd1e7654bab949c;
         }

         local8_8_m8bd1e7654bab949c += local4_4_m8bd1e7654bab949c.mod;
         local6_6_m8bd1e7654bab949c += local2_2_m8bd1e7654bab949c.mod;
         local9_9_m8bd1e7654bab949c += local5_5_m8bd1e7654bab949c.mod;
         local7_7_m8bd1e7654bab949c += local3_3_m8bd1e7654bab949c.mod;
      }

      if (local4_4_m8bd1e7654bab949c.nextOrThread() != null && local3_3_m8bd1e7654bab949c.nextOrThread() == null) {
         local3_3_m8bd1e7654bab949c.thread = local4_4_m8bd1e7654bab949c.nextOrThread();
         local3_3_m8bd1e7654bab949c.mod += local8_8_m8bd1e7654bab949c - local7_7_m8bd1e7654bab949c;
      } else {
         if (local2_2_m8bd1e7654bab949c.previousOrThread() != null && local5_5_m8bd1e7654bab949c.previousOrThread() == null) {
            local5_5_m8bd1e7654bab949c.thread = local2_2_m8bd1e7654bab949c.previousOrThread();
            local5_5_m8bd1e7654bab949c.mod += local6_6_m8bd1e7654bab949c - local9_9_m8bd1e7654bab949c;
         }

         arg0_m8bd1e7654bab949c = this;
      }

      return arg0_m8bd1e7654bab949c;
   }

   private void firstWalk() {
      if (this.children.isEmpty()) {
         if (this.previousSibling != null) {
            this.y = this.previousSibling.y + 1.0F;
         } else {
            this.y = 0.0F;
         }
      } else {
         TreeNodePosition local1_3_m0507c38af45121f9 = null;

         for (TreeNodePosition local3_5_m0507c38af45121f9 : this.children) {
            local3_5_m0507c38af45121f9.firstWalk();
            local1_3_m0507c38af45121f9 = local3_5_m0507c38af45121f9.apportion(
               local1_3_m0507c38af45121f9 == null ? local3_5_m0507c38af45121f9 : local1_3_m0507c38af45121f9
            );
         }

         this.executeShifts();
         float local2_10_m0507c38af45121f9 = (this.children.get(0).y + this.children.get(this.children.size() - 1).y) / 2.0F;
         if (this.previousSibling != null) {
            this.y = this.previousSibling.y + 1.0F;
            this.mod = this.y - local2_10_m0507c38af45121f9;
         } else {
            this.y = local2_10_m0507c38af45121f9;
         }
      }
   }

   @Nullable
   private TreeNodePosition nextOrThread() {
      if (this.thread != null) {
         return this.thread;
      } else {
         return !this.children.isEmpty() ? this.children.get(this.children.size() - 1) : null;
      }
   }
}
