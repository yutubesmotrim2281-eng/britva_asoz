package baritone.api.schematic;

import net.minecraft.world.level.block.state.BlockState;

public interface IStaticSchematic extends ISchematic {
   BlockState getDirect(int var1, int var2, int var3);

   default BlockState[] getColumn(int arg0_m771364eda832e039, int arg1_m771364eda832e039) {
      BlockState[] local3_1_m771364eda832e039 = new BlockState[this.heightY()];

      for (int local4_2_m771364eda832e039 = 0; local4_2_m771364eda832e039 < this.heightY(); local4_2_m771364eda832e039++) {
         local3_1_m771364eda832e039[local4_2_m771364eda832e039] = this.getDirect(arg0_m771364eda832e039, local4_2_m771364eda832e039, arg1_m771364eda832e039);
      }

      return local3_1_m771364eda832e039;
   }
}
