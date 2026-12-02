package baritone.api.selection;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.AABB;

public interface ISelection {
   Vec3i size();

   BetterBlockPos min();

   ISelection shift(Direction var1, int var2);

   BetterBlockPos max();

   ISelection expand(Direction var1, int var2);

   BetterBlockPos pos2();

   AABB aabb();

   ISelection contract(Direction var1, int var2);

   BetterBlockPos pos1();
}
