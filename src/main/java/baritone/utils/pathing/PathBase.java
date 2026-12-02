package baritone.utils.pathing;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.pathing.path.CutoffPath;
import baritone.utils.BlockStateInterface;
import net.minecraft.core.BlockPos;

public abstract class PathBase implements IPath {
   public PathBase staticCutoff(Goal arg0_ma28832776bdfbd28) {
      int local2_1_ma28832776bdfbd28 = BaritoneAPI.getSettings().pathCutoffMinimumLength.value;
      if (this.length() < local2_1_ma28832776bdfbd28) {
         return this;
      } else if (arg0_ma28832776bdfbd28 != null && !arg0_ma28832776bdfbd28.isInGoal(this.getDest())) {
         double local3_5_ma28832776bdfbd28 = BaritoneAPI.getSettings().pathCutoffFactor.value;
         int local5_6_ma28832776bdfbd28 = (int)((this.length() - local2_1_ma28832776bdfbd28) * local3_5_ma28832776bdfbd28) + local2_1_ma28832776bdfbd28 - 1;
         return new CutoffPath(this, local5_6_ma28832776bdfbd28);
      } else {
         return this;
      }
   }

   public PathBase cutoffAtLoadedChunks(Object arg0_m9ff84d48d54557dd) {
      if (!Baritone.settings().cutoffAtLoadBoundary.value) {
         return this;
      }

      BlockStateInterface local2_2_m9ff84d48d54557dd = (BlockStateInterface)arg0_m9ff84d48d54557dd;

      for (int local3_3_m9ff84d48d54557dd = 0; local3_3_m9ff84d48d54557dd < this.positions().size(); local3_3_m9ff84d48d54557dd++) {
         BlockPos local4_4_m9ff84d48d54557dd = this.positions().get(local3_3_m9ff84d48d54557dd);
         if (!local2_2_m9ff84d48d54557dd.worldContainsLoadedChunk(local4_4_m9ff84d48d54557dd.getX(), local4_4_m9ff84d48d54557dd.getZ())) {
            return new CutoffPath(this, local3_3_m9ff84d48d54557dd);
         }
      }

      return this;
   }
}
