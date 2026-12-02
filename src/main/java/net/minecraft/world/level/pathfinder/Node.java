package net.minecraft.world.level.pathfinder;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class Node {
   public final int x;
   public final int y;
   public final int z;
   private final int hash;
   public int heapIdx = -1;
   public float g;
   public float h;
   public float f;
   @Nullable
   public Node cameFrom;
   public boolean closed;
   public float walkedDistance;
   public float costMalus;
   public PathType type = PathType.BLOCKED;

   public Vec3 asVec3() {
      return new Vec3(this.x, this.y, this.z);
   }

   public float distanceToSqr(Node arg0_me86fce9b684a09e6) {
      float local2_1_me86fce9b684a09e6 = arg0_me86fce9b684a09e6.x - this.x;
      float local3_2_me86fce9b684a09e6 = arg0_me86fce9b684a09e6.y - this.y;
      float local4_3_me86fce9b684a09e6 = arg0_me86fce9b684a09e6.z - this.z;
      return local2_1_me86fce9b684a09e6 * local2_1_me86fce9b684a09e6
         + local3_2_me86fce9b684a09e6 * local3_2_me86fce9b684a09e6
         + local4_3_me86fce9b684a09e6 * local4_3_me86fce9b684a09e6;
   }

   public float distanceToXZ(Node arg0_m3aa66beb8ad0e57e) {
      float local2_1_m3aa66beb8ad0e57e = arg0_m3aa66beb8ad0e57e.x - this.x;
      float local3_2_m3aa66beb8ad0e57e = arg0_m3aa66beb8ad0e57e.z - this.z;
      return Mth.sqrt(local2_1_m3aa66beb8ad0e57e * local2_1_m3aa66beb8ad0e57e + local3_2_m3aa66beb8ad0e57e * local3_2_m3aa66beb8ad0e57e);
   }

   public float distanceTo(Node arg0_me5b38c97d90757e3) {
      float local2_1_me5b38c97d90757e3 = arg0_me5b38c97d90757e3.x - this.x;
      float local3_2_me5b38c97d90757e3 = arg0_me5b38c97d90757e3.y - this.y;
      float local4_3_me5b38c97d90757e3 = arg0_me5b38c97d90757e3.z - this.z;
      return Mth.sqrt(
         local2_1_me5b38c97d90757e3 * local2_1_me5b38c97d90757e3
            + local3_2_me5b38c97d90757e3 * local3_2_me5b38c97d90757e3
            + local4_3_me5b38c97d90757e3 * local4_3_me5b38c97d90757e3
      );
   }

   public float distanceToSqr(BlockPos arg0_m710407d77e34198b) {
      float local2_1_m710407d77e34198b = arg0_m710407d77e34198b.getX() - this.x;
      float local3_2_m710407d77e34198b = arg0_m710407d77e34198b.getY() - this.y;
      float local4_3_m710407d77e34198b = arg0_m710407d77e34198b.getZ() - this.z;
      return local2_1_m710407d77e34198b * local2_1_m710407d77e34198b
         + local3_2_m710407d77e34198b * local3_2_m710407d77e34198b
         + local4_3_m710407d77e34198b * local4_3_m710407d77e34198b;
   }

   @Override
   public String toString() {
      return "Node{x=" + this.x + ", y=" + this.y + ", z=" + this.z + "}";
   }

   @Override
   public boolean equals(Object arg0_m12303f43aa95187c) {
      return arg0_m12303f43aa95187c instanceof Node local2_1_m12303f43aa95187c
         ? this.hash == local2_1_m12303f43aa95187c.hash
            && this.x == local2_1_m12303f43aa95187c.x
            && this.y == local2_1_m12303f43aa95187c.y
            && this.z == local2_1_m12303f43aa95187c.z
         : false;
   }

   public static Node createFromStream(FriendlyByteBuf arg0_m8beb263830bcb147) {
      Node local1_1_m8beb263830bcb147 = new Node(arg0_m8beb263830bcb147.readInt(), arg0_m8beb263830bcb147.readInt(), arg0_m8beb263830bcb147.readInt());
      readContents(arg0_m8beb263830bcb147, local1_1_m8beb263830bcb147);
      return local1_1_m8beb263830bcb147;
   }

   public static int createHash(int arg0_m8e00802dde884c11, int arg1_m8e00802dde884c11, int arg2_m8e00802dde884c11) {
      return arg1_m8e00802dde884c11 & 0xFF
         | (arg0_m8e00802dde884c11 & 32767) << 8
         | (arg2_m8e00802dde884c11 & 32767) << 24
         | (arg0_m8e00802dde884c11 < 0 ? Integer.MIN_VALUE : 0)
         | (arg2_m8e00802dde884c11 < 0 ? 32768 : 0);
   }

   public float distanceManhattan(Node arg0_m2e48f790b54f4245) {
      float local2_1_m2e48f790b54f4245 = Math.abs(arg0_m2e48f790b54f4245.x - this.x);
      float local3_2_m2e48f790b54f4245 = Math.abs(arg0_m2e48f790b54f4245.y - this.y);
      float local4_3_m2e48f790b54f4245 = Math.abs(arg0_m2e48f790b54f4245.z - this.z);
      return local2_1_m2e48f790b54f4245 + local3_2_m2e48f790b54f4245 + local4_3_m2e48f790b54f4245;
   }

   public float distanceTo(BlockPos arg0_m316482f8eaf8e4a2) {
      float local2_1_m316482f8eaf8e4a2 = arg0_m316482f8eaf8e4a2.getX() - this.x;
      float local3_2_m316482f8eaf8e4a2 = arg0_m316482f8eaf8e4a2.getY() - this.y;
      float local4_3_m316482f8eaf8e4a2 = arg0_m316482f8eaf8e4a2.getZ() - this.z;
      return Mth.sqrt(
         local2_1_m316482f8eaf8e4a2 * local2_1_m316482f8eaf8e4a2
            + local3_2_m316482f8eaf8e4a2 * local3_2_m316482f8eaf8e4a2
            + local4_3_m316482f8eaf8e4a2 * local4_3_m316482f8eaf8e4a2
      );
   }

   protected static void readContents(FriendlyByteBuf arg0_m8359e8c274665e22, Node arg1_m8359e8c274665e22) {
      arg1_m8359e8c274665e22.walkedDistance = arg0_m8359e8c274665e22.readFloat();
      arg1_m8359e8c274665e22.costMalus = arg0_m8359e8c274665e22.readFloat();
      arg1_m8359e8c274665e22.closed = arg0_m8359e8c274665e22.readBoolean();
      arg1_m8359e8c274665e22.type = arg0_m8359e8c274665e22.readEnum(PathType.class);
      arg1_m8359e8c274665e22.f = arg0_m8359e8c274665e22.readFloat();
   }

   public BlockPos asBlockPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public int hashCode() {
      return this.hash;
   }

   public float distanceManhattan(BlockPos arg0_m567bc53a957a0e69) {
      float local2_1_m567bc53a957a0e69 = Math.abs(arg0_m567bc53a957a0e69.getX() - this.x);
      float local3_2_m567bc53a957a0e69 = Math.abs(arg0_m567bc53a957a0e69.getY() - this.y);
      float local4_3_m567bc53a957a0e69 = Math.abs(arg0_m567bc53a957a0e69.getZ() - this.z);
      return local2_1_m567bc53a957a0e69 + local3_2_m567bc53a957a0e69 + local4_3_m567bc53a957a0e69;
   }

   public Node(int arg0_m4a7545236207a3cc, int arg1_m4a7545236207a3cc, int arg2_m4a7545236207a3cc) {
      this.x = arg0_m4a7545236207a3cc;
      this.y = arg1_m4a7545236207a3cc;
      this.z = arg2_m4a7545236207a3cc;
      this.hash = createHash(arg0_m4a7545236207a3cc, arg1_m4a7545236207a3cc, arg2_m4a7545236207a3cc);
   }

   public void writeToStream(FriendlyByteBuf arg0_m49db72edfcc032bd) {
      arg0_m49db72edfcc032bd.writeInt(this.x);
      arg0_m49db72edfcc032bd.writeInt(this.y);
      arg0_m49db72edfcc032bd.writeInt(this.z);
      arg0_m49db72edfcc032bd.writeFloat(this.walkedDistance);
      arg0_m49db72edfcc032bd.writeFloat(this.costMalus);
      arg0_m49db72edfcc032bd.writeBoolean(this.closed);
      arg0_m49db72edfcc032bd.writeEnum(this.type);
      arg0_m49db72edfcc032bd.writeFloat(this.f);
   }

   public Node cloneAndMove(int arg0_maf14b4a1380b6136, int arg1_maf14b4a1380b6136, int arg2_maf14b4a1380b6136) {
      Node local4_1_maf14b4a1380b6136 = new Node(arg0_maf14b4a1380b6136, arg1_maf14b4a1380b6136, arg2_maf14b4a1380b6136);
      local4_1_maf14b4a1380b6136.heapIdx = this.heapIdx;
      local4_1_maf14b4a1380b6136.g = this.g;
      local4_1_maf14b4a1380b6136.h = this.h;
      local4_1_maf14b4a1380b6136.f = this.f;
      local4_1_maf14b4a1380b6136.cameFrom = this.cameFrom;
      local4_1_maf14b4a1380b6136.closed = this.closed;
      local4_1_maf14b4a1380b6136.walkedDistance = this.walkedDistance;
      local4_1_maf14b4a1380b6136.costMalus = this.costMalus;
      local4_1_maf14b4a1380b6136.type = this.type;
      return local4_1_maf14b4a1380b6136;
   }

   public boolean inOpenSet() {
      return this.heapIdx >= 0;
   }
}
