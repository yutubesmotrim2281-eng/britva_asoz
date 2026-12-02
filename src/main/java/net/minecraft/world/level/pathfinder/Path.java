package net.minecraft.world.level.pathfinder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.VisibleForDebug;

public class Path {
   private final List<Node> nodes;
   @Nullable
   private Path.DebugData debugData;
   private int nextNodeIndex;
   private final BlockPos target;
   private final float distToTarget;
   private final boolean reached;

   public int getNextNodeIndex() {
      return this.nextNodeIndex;
   }

   public BlockPos getNextNodePos() {
      return this.nodes.get(this.nextNodeIndex).asBlockPos();
   }

   public boolean sameAs(@Nullable Path arg0_m7935a4a40110adfe) {
      if (arg0_m7935a4a40110adfe == null) {
         return false;
      }

      if (arg0_m7935a4a40110adfe.nodes.size() != this.nodes.size()) {
         return false;
      }

      for (int local2_3_m7935a4a40110adfe = 0; local2_3_m7935a4a40110adfe < this.nodes.size(); local2_3_m7935a4a40110adfe++) {
         Node local3_4_m7935a4a40110adfe = this.nodes.get(local2_3_m7935a4a40110adfe);
         Node local4_5_m7935a4a40110adfe = arg0_m7935a4a40110adfe.nodes.get(local2_3_m7935a4a40110adfe);
         if (local3_4_m7935a4a40110adfe.x != local4_5_m7935a4a40110adfe.x
            || local3_4_m7935a4a40110adfe.y != local4_5_m7935a4a40110adfe.y
            || local3_4_m7935a4a40110adfe.z != local4_5_m7935a4a40110adfe.z) {
            return false;
         }
      }

      return true;
   }

   public BlockPos getTarget() {
      return this.target;
   }

   public int getNodeCount() {
      return this.nodes.size();
   }

   public boolean canReach() {
      return this.reached;
   }

   public Vec3 getEntityPosAtNode(Entity arg0_m5a2dcbead60b6fef, int arg1_m5a2dcbead60b6fef) {
      Node local3_1_m5a2dcbead60b6fef = this.nodes.get(arg1_m5a2dcbead60b6fef);
      double local4_2_m5a2dcbead60b6fef = local3_1_m5a2dcbead60b6fef.x + (int)(arg0_m5a2dcbead60b6fef.getBbWidth() + 1.0F) * 0.5;
      double local6_3_m5a2dcbead60b6fef = local3_1_m5a2dcbead60b6fef.y;
      double local8_4_m5a2dcbead60b6fef = local3_1_m5a2dcbead60b6fef.z + (int)(arg0_m5a2dcbead60b6fef.getBbWidth() + 1.0F) * 0.5;
      return new Vec3(local4_2_m5a2dcbead60b6fef, local6_3_m5a2dcbead60b6fef, local8_4_m5a2dcbead60b6fef);
   }

   @Nullable
   public Node getPreviousNode() {
      return this.nextNodeIndex > 0 ? this.nodes.get(this.nextNodeIndex - 1) : null;
   }

   public Path copy() {
      Path local1_1_m35fbe904dd692e3a = new Path(this.nodes, this.target, this.reached);
      local1_1_m35fbe904dd692e3a.debugData = this.debugData;
      local1_1_m35fbe904dd692e3a.nextNodeIndex = this.nextNodeIndex;
      return local1_1_m35fbe904dd692e3a;
   }

   static void writeNodeArray(FriendlyByteBuf arg0_md1696c35f33a2d1f, Node[] arg1_md1696c35f33a2d1f) {
      arg0_md1696c35f33a2d1f.writeVarInt(arg1_md1696c35f33a2d1f.length);

      for (Node local5_2_md1696c35f33a2d1f : arg1_md1696c35f33a2d1f) {
         local5_2_md1696c35f33a2d1f.writeToStream(arg0_md1696c35f33a2d1f);
      }
   }

   public void writeToStream(FriendlyByteBuf arg0_ma3c9f8deb6c31f82) {
      if (this.debugData != null && !this.debugData.targetNodes.isEmpty()) {
         arg0_ma3c9f8deb6c31f82.writeBoolean(this.reached);
         arg0_ma3c9f8deb6c31f82.writeInt(this.nextNodeIndex);
         arg0_ma3c9f8deb6c31f82.writeBlockPos(this.target);
         arg0_ma3c9f8deb6c31f82.writeCollection(
            this.nodes, (arg0_m6474998b3772cb4a, arg1_m6474998b3772cb4a) -> arg1_m6474998b3772cb4a.writeToStream(arg0_m6474998b3772cb4a)
         );
         this.debugData.write(arg0_ma3c9f8deb6c31f82);
      }
   }

   public boolean isDone() {
      return this.nextNodeIndex >= this.nodes.size();
   }

   public Path(List<Node> arg0_m185a9fe243494b49, BlockPos arg1_m185a9fe243494b49, boolean arg2_m185a9fe243494b49) {
      this.nodes = arg0_m185a9fe243494b49;
      this.target = arg1_m185a9fe243494b49;
      this.distToTarget = arg0_m185a9fe243494b49.isEmpty() ? Float.MAX_VALUE : this.nodes.get(this.nodes.size() - 1).distanceManhattan(this.target);
      this.reached = arg2_m185a9fe243494b49;
   }

   @Nullable
   public Path.DebugData debugData() {
      return this.debugData;
   }

   public void truncateNodes(int arg0_mf3f048fe76edf713) {
      if (this.nodes.size() > arg0_mf3f048fe76edf713) {
         this.nodes.subList(arg0_mf3f048fe76edf713, this.nodes.size()).clear();
      }
   }

   static Node[] readNodeArray(FriendlyByteBuf arg0_m92df38d9628cc78f) {
      Node[] local1_1_m92df38d9628cc78f = new Node[arg0_m92df38d9628cc78f.readVarInt()];

      for (int local2_2_m92df38d9628cc78f = 0; local2_2_m92df38d9628cc78f < local1_1_m92df38d9628cc78f.length; local2_2_m92df38d9628cc78f++) {
         local1_1_m92df38d9628cc78f[local2_2_m92df38d9628cc78f] = Node.createFromStream(arg0_m92df38d9628cc78f);
      }

      return local1_1_m92df38d9628cc78f;
   }

   public void replaceNode(int arg0_mb7e35d42fe6f5718, Node arg1_mb7e35d42fe6f5718) {
      this.nodes.set(arg0_mb7e35d42fe6f5718, arg1_mb7e35d42fe6f5718);
   }

   public void advance() {
      this.nextNodeIndex++;
   }

   public boolean notStarted() {
      return this.nextNodeIndex <= 0;
   }

   @net.minecraft.util.VisibleForDebug
   void setDebug(Node[] arg0_mc71e78de11d0200c, Node[] arg1_mc71e78de11d0200c, Set<Target> arg2_mc71e78de11d0200c) {
      this.debugData = new Path.DebugData(arg0_mc71e78de11d0200c, arg1_mc71e78de11d0200c, arg2_mc71e78de11d0200c);
   }

   public Node getNode(int arg0_mee7795751c4f64b8) {
      return this.nodes.get(arg0_mee7795751c4f64b8);
   }

   public Vec3 getNextEntityPos(Entity arg0_mb24ba21c9a5250e8) {
      return this.getEntityPosAtNode(arg0_mb24ba21c9a5250e8, this.nextNodeIndex);
   }

   public static Path createFromStream(FriendlyByteBuf arg0_m0b9fd40f9a2160c6) {
      boolean local1_1_m0b9fd40f9a2160c6 = arg0_m0b9fd40f9a2160c6.readBoolean();
      int local2_2_m0b9fd40f9a2160c6 = arg0_m0b9fd40f9a2160c6.readInt();
      BlockPos local3_3_m0b9fd40f9a2160c6 = arg0_m0b9fd40f9a2160c6.readBlockPos();
      List<Node> local4_4_m0b9fd40f9a2160c6 = arg0_m0b9fd40f9a2160c6.readList(Node::createFromStream);
      Path.DebugData local5_5_m0b9fd40f9a2160c6 = Path.DebugData.read(arg0_m0b9fd40f9a2160c6);
      Path local6_6_m0b9fd40f9a2160c6 = new Path(local4_4_m0b9fd40f9a2160c6, local3_3_m0b9fd40f9a2160c6, local1_1_m0b9fd40f9a2160c6);
      local6_6_m0b9fd40f9a2160c6.debugData = local5_5_m0b9fd40f9a2160c6;
      local6_6_m0b9fd40f9a2160c6.nextNodeIndex = local2_2_m0b9fd40f9a2160c6;
      return local6_6_m0b9fd40f9a2160c6;
   }

   @Override
   public String toString() {
      return "Path(length=" + this.nodes.size() + ")";
   }

   public Node getNextNode() {
      return this.nodes.get(this.nextNodeIndex);
   }

   public BlockPos getNodePos(int arg0_m8548eb55ddd8a23d) {
      return this.nodes.get(arg0_m8548eb55ddd8a23d).asBlockPos();
   }

   public void setNextNodeIndex(int arg0_m6dc0abb3510bf745) {
      this.nextNodeIndex = arg0_m6dc0abb3510bf745;
   }

   public float getDistToTarget() {
      return this.distToTarget;
   }

   @Nullable
   public Node getEndNode() {
      return !this.nodes.isEmpty() ? this.nodes.get(this.nodes.size() - 1) : null;
   }

   public record DebugData(Node[] openSet, Node[] closedSet, Set<Target> targetNodes) {
      public void write(FriendlyByteBuf var1) {
         var1.writeCollection(this.targetNodes, (var0, var1x) -> var1x.writeToStream(var0));
         Path.writeNodeArray(var1, this.openSet);
         Path.writeNodeArray(var1, this.closedSet);
      }

      public static Path.DebugData read(FriendlyByteBuf var0) {
         java.util.HashSet<net.minecraft.world.level.pathfinder.Target> var1 = var0.readCollection(HashSet::new, Target::createFromStream);
         Node[] var2 = Path.readNodeArray(var0);
         Node[] var3 = Path.readNodeArray(var0);
         return new Path.DebugData(var2, var3, var1);
      }
   }
}
