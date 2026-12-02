package baritone.selection;

import baritone.api.selection.ISelection;
import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;

public class Selection implements ISelection {
   private final BetterBlockPos pos1;
   private final BetterBlockPos pos2;
   private final BetterBlockPos min;
   private final BetterBlockPos max;
   private final Vec3i size;
   private final AABB aabb;

   @Override
   public BetterBlockPos pos2() {
      return this.pos2;
   }

   @Override
   public BetterBlockPos max() {
      return this.max;
   }

   @Override
   public int hashCode() {
      return this.pos1.hashCode() ^ this.pos2.hashCode();
   }

   private boolean isPos2(Direction arg0_mee2e59c82fbc3a7b) {
      boolean local2_3_mee2e59c82fbc3a7b = arg0_mee2e59c82fbc3a7b.getAxisDirection().getStep() < 0;
      switch (arg0_mee2e59c82fbc3a7b.getAxis()) {
         case X:
            return this.pos2.x > this.pos1.x ^ local2_3_mee2e59c82fbc3a7b;
         case Y:
            return this.pos2.y > this.pos1.y ^ local2_3_mee2e59c82fbc3a7b;
         case Z:
            return this.pos2.z > this.pos1.z ^ local2_3_mee2e59c82fbc3a7b;
         default:
            throw new IllegalStateException("Bad Direction.Axis");
      }
   }

   @Override
   public BetterBlockPos pos1() {
      return this.pos1;
   }

   @Override
   public BetterBlockPos min() {
      return this.min;
   }

   @Override
   public AABB aabb() {
      return this.aabb;
   }

   @Override
   public Vec3i size() {
      return this.size;
   }

   @Override
   public ISelection shift(Direction arg0_m2fb44fc4ba7470ec, int arg1_m2fb44fc4ba7470ec) {
      return new Selection(
         this.pos1.relative(arg0_m2fb44fc4ba7470ec, arg1_m2fb44fc4ba7470ec), this.pos2.relative(arg0_m2fb44fc4ba7470ec, arg1_m2fb44fc4ba7470ec)
      );
   }

   @Override
   public String toString() {
      return String.format("Selection{pos1=%s,pos2=%s}", this.pos1, this.pos2);
   }

   @Override
   public ISelection expand(Direction arg0_mac6eca625835e543, int arg1_mac6eca625835e543) {
      return this.isPos2(arg0_mac6eca625835e543)
         ? new Selection(this.pos1, this.pos2.relative(arg0_mac6eca625835e543, arg1_mac6eca625835e543))
         : new Selection(this.pos1.relative(arg0_mac6eca625835e543, arg1_mac6eca625835e543), this.pos2);
   }

   @Override
   public ISelection contract(Direction arg0_mb4245bb321697752, int arg1_mb4245bb321697752) {
      return this.isPos2(arg0_mb4245bb321697752)
         ? new Selection(this.pos1.relative(arg0_mb4245bb321697752, arg1_mb4245bb321697752), this.pos2)
         : new Selection(this.pos1, this.pos2.relative(arg0_mb4245bb321697752, arg1_mb4245bb321697752));
   }

   public Selection(BetterBlockPos arg0_mbd455b444e69197b, BetterBlockPos arg1_mbd455b444e69197b) {
      this.pos1 = arg0_mbd455b444e69197b;
      this.pos2 = arg1_mbd455b444e69197b;
      this.min = new BetterBlockPos(
         Math.min(arg0_mbd455b444e69197b.x, arg1_mbd455b444e69197b.x),
         Math.min(arg0_mbd455b444e69197b.y, arg1_mbd455b444e69197b.y),
         Math.min(arg0_mbd455b444e69197b.z, arg1_mbd455b444e69197b.z)
      );
      this.max = new BetterBlockPos(
         Math.max(arg0_mbd455b444e69197b.x, arg1_mbd455b444e69197b.x),
         Math.max(arg0_mbd455b444e69197b.y, arg1_mbd455b444e69197b.y),
         Math.max(arg0_mbd455b444e69197b.z, arg1_mbd455b444e69197b.z)
      );
      this.size = new Vec3i(this.max.x - this.min.x + 1, this.max.y - this.min.y + 1, this.max.z - this.min.z + 1);
      this.aabb = new AABB(this.min.x, this.min.y, this.min.z, this.max.x + 1, this.max.y + 1, this.max.z + 1);
   }
}
