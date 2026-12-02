package net.minecraft.world.level.pathfinder;

import java.util.Arrays;

public class BinaryHeap {
   private Node[] heap = new Node[128];
   private int size;

   public void clear() {
      this.size = 0;
   }

   public Node peek() {
      return this.heap[0];
   }

   public void changeCost(Node arg0_m7b80206f301521b2, float arg1_m7b80206f301521b2) {
      float local3_1_m7b80206f301521b2 = arg0_m7b80206f301521b2.f;
      arg0_m7b80206f301521b2.f = arg1_m7b80206f301521b2;
      if (arg1_m7b80206f301521b2 < local3_1_m7b80206f301521b2) {
         this.upHeap(arg0_m7b80206f301521b2.heapIdx);
      } else {
         this.downHeap(arg0_m7b80206f301521b2.heapIdx);
      }
   }

   public Node[] getHeap() {
      return Arrays.copyOf(this.heap, this.size);
   }

   private void upHeap(int arg0_m54e5bbaaeeb16be0) {
      Node local2_1_m54e5bbaaeeb16be0 = this.heap[arg0_m54e5bbaaeeb16be0];
      float local3_2_m54e5bbaaeeb16be0 = local2_1_m54e5bbaaeeb16be0.f;

      while (arg0_m54e5bbaaeeb16be0 > 0) {
         int local4_3_m54e5bbaaeeb16be0 = arg0_m54e5bbaaeeb16be0 - 1 >> 1;
         Node local5_4_m54e5bbaaeeb16be0 = this.heap[local4_3_m54e5bbaaeeb16be0];
         if (!(local3_2_m54e5bbaaeeb16be0 < local5_4_m54e5bbaaeeb16be0.f)) {
            break;
         }

         this.heap[arg0_m54e5bbaaeeb16be0] = local5_4_m54e5bbaaeeb16be0;
         local5_4_m54e5bbaaeeb16be0.heapIdx = arg0_m54e5bbaaeeb16be0;
         arg0_m54e5bbaaeeb16be0 = local4_3_m54e5bbaaeeb16be0;
      }

      this.heap[arg0_m54e5bbaaeeb16be0] = local2_1_m54e5bbaaeeb16be0;
      local2_1_m54e5bbaaeeb16be0.heapIdx = arg0_m54e5bbaaeeb16be0;
   }

   private void downHeap(int arg0_m0731a645c6672098) {
      Node local2_1_m0731a645c6672098 = this.heap[arg0_m0731a645c6672098];
      float local3_2_m0731a645c6672098 = local2_1_m0731a645c6672098.f;

      while (true) {
         int local4_3_m0731a645c6672098 = 1 + (arg0_m0731a645c6672098 << 1);
         int local5_4_m0731a645c6672098 = local4_3_m0731a645c6672098 + 1;
         if (local4_3_m0731a645c6672098 >= this.size) {
            break;
         }

         Node local6_6_m0731a645c6672098 = this.heap[local4_3_m0731a645c6672098];
         float local7_7_m0731a645c6672098 = local6_6_m0731a645c6672098.f;
         Node local8_8_m0731a645c6672098;
         float local9_9_m0731a645c6672098;
         if (local5_4_m0731a645c6672098 >= this.size) {
            local8_8_m0731a645c6672098 = null;
            local9_9_m0731a645c6672098 = Float.POSITIVE_INFINITY;
         } else {
            local8_8_m0731a645c6672098 = this.heap[local5_4_m0731a645c6672098];
            local9_9_m0731a645c6672098 = local8_8_m0731a645c6672098.f;
         }

         if (local7_7_m0731a645c6672098 < local9_9_m0731a645c6672098) {
            if (!(local7_7_m0731a645c6672098 < local3_2_m0731a645c6672098)) {
               break;
            }

            this.heap[arg0_m0731a645c6672098] = local6_6_m0731a645c6672098;
            local6_6_m0731a645c6672098.heapIdx = arg0_m0731a645c6672098;
            arg0_m0731a645c6672098 = local4_3_m0731a645c6672098;
         } else {
            if (!(local9_9_m0731a645c6672098 < local3_2_m0731a645c6672098)) {
               break;
            }

            this.heap[arg0_m0731a645c6672098] = local8_8_m0731a645c6672098;
            local8_8_m0731a645c6672098.heapIdx = arg0_m0731a645c6672098;
            arg0_m0731a645c6672098 = local5_4_m0731a645c6672098;
         }
      }

      this.heap[arg0_m0731a645c6672098] = local2_1_m0731a645c6672098;
      local2_1_m0731a645c6672098.heapIdx = arg0_m0731a645c6672098;
   }

   public Node pop() {
      Node local1_1_mfcc0382cfa89852a = this.heap[0];
      this.heap[0] = this.heap[--this.size];
      this.heap[this.size] = null;
      if (this.size > 0) {
         this.downHeap(0);
      }

      local1_1_mfcc0382cfa89852a.heapIdx = -1;
      return local1_1_mfcc0382cfa89852a;
   }

   public boolean isEmpty() {
      return this.size == 0;
   }

   public int size() {
      return this.size;
   }

   public Node insert(Node arg0_mb3a67541a7c1d286) {
      if (arg0_mb3a67541a7c1d286.heapIdx >= 0) {
         throw new IllegalStateException("OW KNOWS!");
      }

      if (this.size == this.heap.length) {
         Node[] local2_2_mb3a67541a7c1d286 = new Node[this.size << 1];
         System.arraycopy(this.heap, 0, local2_2_mb3a67541a7c1d286, 0, this.size);
         this.heap = local2_2_mb3a67541a7c1d286;
      }

      this.heap[this.size] = arg0_mb3a67541a7c1d286;
      arg0_mb3a67541a7c1d286.heapIdx = this.size;
      this.upHeap(this.size++);
      return arg0_mb3a67541a7c1d286;
   }

   public void remove(Node arg0_m4e246a84fa614320) {
      this.heap[arg0_m4e246a84fa614320.heapIdx] = this.heap[--this.size];
      this.heap[this.size] = null;
      if (this.size > arg0_m4e246a84fa614320.heapIdx) {
         if (this.heap[arg0_m4e246a84fa614320.heapIdx].f < arg0_m4e246a84fa614320.f) {
            this.upHeap(arg0_m4e246a84fa614320.heapIdx);
         } else {
            this.downHeap(arg0_m4e246a84fa614320.heapIdx);
         }
      }

      arg0_m4e246a84fa614320.heapIdx = -1;
   }
}
