package baritone.process.elytra;

import baritone.api.utils.BetterBlockPos;
import java.util.AbstractList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public final class NetherPath extends AbstractList<BetterBlockPos> {
   private static final NetherPath EMPTY_PATH = new NetherPath(Collections.emptyList());
   private final List<BetterBlockPos> backing;

   public static NetherPath emptyPath() {
      return EMPTY_PATH;
   }

   public BetterBlockPos getLast() {
      return this.isEmpty() ? null : this.backing.get(this.backing.size() - 1);
   }

   @Override
   public int size() {
      return this.backing.size();
   }

   NetherPath(List<BetterBlockPos> arg0_mc7f4841177ad4221) {
      this.backing = arg0_mc7f4841177ad4221;
   }

   public Vec3 getVec(int arg0_m9445597e5bcc70e5) {
      BetterBlockPos local2_1_m9445597e5bcc70e5 = this.get(arg0_m9445597e5bcc70e5);
      return new Vec3(local2_1_m9445597e5bcc70e5.x, local2_1_m9445597e5bcc70e5.y, local2_1_m9445597e5bcc70e5.z);
   }

   public BetterBlockPos get(int arg0_m6536fe4523aac6a9) {
      return this.backing.get(arg0_m6536fe4523aac6a9);
   }
}
