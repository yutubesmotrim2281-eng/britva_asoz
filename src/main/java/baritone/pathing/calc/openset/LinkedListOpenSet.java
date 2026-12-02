package baritone.pathing.calc.openset;

import baritone.pathing.calc.PathNode;

class LinkedListOpenSet implements IOpenSet {
   private LinkedListOpenSet.Node first = null;

   @Override
   public void insert(PathNode arg0_m3dbde6473cb20278) {
      LinkedListOpenSet.Node local2_1_m3dbde6473cb20278 = new LinkedListOpenSet.Node();
      local2_1_m3dbde6473cb20278.val = arg0_m3dbde6473cb20278;
      local2_1_m3dbde6473cb20278.nextOpen = this.first;
      this.first = local2_1_m3dbde6473cb20278;
   }

   @Override
   public void update(PathNode arg0_m1fa02ddc87fef178) {
   }

   @Override
   public PathNode removeLowest() {
      if (this.first == null) {
         return null;
      }

      LinkedListOpenSet.Node local1_2_mfbfc61d91b86d014 = this.first.nextOpen;
      if (local1_2_mfbfc61d91b86d014 == null) {
         LinkedListOpenSet.Node local2_3_mfbfc61d91b86d014 = this.first;
         this.first = null;
         return local2_3_mfbfc61d91b86d014.val;
      }

      LinkedListOpenSet.Node local2_5_mfbfc61d91b86d014 = this.first;
      double local3_6_mfbfc61d91b86d014 = this.first.val.combinedCost;
      LinkedListOpenSet.Node local5_7_mfbfc61d91b86d014 = this.first;
      LinkedListOpenSet.Node local6_8_mfbfc61d91b86d014 = null;

      while (local1_2_mfbfc61d91b86d014 != null) {
         double local7_9_mfbfc61d91b86d014 = local1_2_mfbfc61d91b86d014.val.combinedCost;
         if (local7_9_mfbfc61d91b86d014 < local3_6_mfbfc61d91b86d014) {
            local3_6_mfbfc61d91b86d014 = local7_9_mfbfc61d91b86d014;
            local5_7_mfbfc61d91b86d014 = local1_2_mfbfc61d91b86d014;
            local6_8_mfbfc61d91b86d014 = local2_5_mfbfc61d91b86d014;
         }

         local2_5_mfbfc61d91b86d014 = local1_2_mfbfc61d91b86d014;
         local1_2_mfbfc61d91b86d014 = local1_2_mfbfc61d91b86d014.nextOpen;
      }

      if (local6_8_mfbfc61d91b86d014 == null) {
         this.first = this.first.nextOpen;
         local5_7_mfbfc61d91b86d014.nextOpen = null;
         return local5_7_mfbfc61d91b86d014.val;
      } else {
         local6_8_mfbfc61d91b86d014.nextOpen = local5_7_mfbfc61d91b86d014.nextOpen;
         local5_7_mfbfc61d91b86d014.nextOpen = null;
         return local5_7_mfbfc61d91b86d014.val;
      }
   }

   @Override
   public boolean isEmpty() {
      return this.first == null;
   }

   public static class Node {
      private LinkedListOpenSet.Node nextOpen;
      private PathNode val;
   }
}
