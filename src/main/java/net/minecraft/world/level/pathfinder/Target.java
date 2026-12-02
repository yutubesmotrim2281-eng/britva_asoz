package net.minecraft.world.level.pathfinder;

import net.minecraft.network.FriendlyByteBuf;

public class Target extends Node {
   private float bestHeuristic = Float.MAX_VALUE;
   private Node bestNode;
   private boolean reached;

   public Node getBestNode() {
      return this.bestNode;
   }

   public void setReached() {
      this.reached = true;
   }

   public void updateBest(float arg0_m1d45192f124f93d4, Node arg1_m1d45192f124f93d4) {
      if (arg0_m1d45192f124f93d4 < this.bestHeuristic) {
         this.bestHeuristic = arg0_m1d45192f124f93d4;
         this.bestNode = arg1_m1d45192f124f93d4;
      }
   }

   public static Target createFromStream(FriendlyByteBuf arg0_mab2762e1a715afae) {
      Target local1_1_mab2762e1a715afae = new Target(arg0_mab2762e1a715afae.readInt(), arg0_mab2762e1a715afae.readInt(), arg0_mab2762e1a715afae.readInt());
      readContents(arg0_mab2762e1a715afae, local1_1_mab2762e1a715afae);
      return local1_1_mab2762e1a715afae;
   }

   public Target(int arg0_md8eee8fb97af2fd0, int arg1_md8eee8fb97af2fd0, int arg2_md8eee8fb97af2fd0) {
      super(arg0_md8eee8fb97af2fd0, arg1_md8eee8fb97af2fd0, arg2_md8eee8fb97af2fd0);
   }

   public boolean isReached() {
      return this.reached;
   }

   public Target(Node arg0_m8a6f1d655b9bea13) {
      super(arg0_m8a6f1d655b9bea13.x, arg0_m8a6f1d655b9bea13.y, arg0_m8a6f1d655b9bea13.z);
   }
}
