package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public final class BeaconApproachPosition {
   private static final Minecraft minecraft = Minecraft.getInstance();
   private static final int жц = 4;
   private static final int жа = 4;
   private static final double X_CENTER_OFFSET = 0.5;
   private static final double Z_CENTER_OFFSET = 0.5;

   public static Vec3 choose(Vec3 position) {
      if (minecraft.level == null) {
         return position;
      }

      int x = (int)Math.floor(position.x);
      int y = (int)Math.floor(position.y) + 4;
      int z = (int)Math.floor(position.z);
      int[][] offsets = new int[][]{{4, 0}, {-4, 0}, {0, 4}, {0, -4}};
      List<Vec3> candidates = new ArrayList<>();

      for (int[] offset : offsets) {
         BlockPos candidate = new BlockPos(
            x + offset[0], y, z + offset[1]
         );
         if (minecraft.level.getBlockState(candidate).getBlock() != Blocks.AIR) {
            candidates.add(
               new Vec3(candidate.getX() + X_CENTER_OFFSET, candidate.getY(), candidate.getZ() + Z_CENTER_OFFSET)
            );
         }
      }

      return candidates.isEmpty()
         ? position
         : candidates.get(new Random().nextInt(candidates.size()));
   }

   private BeaconApproachPosition() {
   }
}
