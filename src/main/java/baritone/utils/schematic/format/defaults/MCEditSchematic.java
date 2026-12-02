package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class MCEditSchematic extends StaticSchematic {
   public MCEditSchematic(CompoundTag arg0_m53c895bd630391ab) {
      String local2_1_m53c895bd630391ab = arg0_m53c895bd630391ab.getString("Materials");
      if (!local2_1_m53c895bd630391ab.equals("Alpha")) {
         throw new IllegalStateException("bad schematic " + local2_1_m53c895bd630391ab);
      }

      this.x = arg0_m53c895bd630391ab.getInt("Width");
      this.y = arg0_m53c895bd630391ab.getInt("Height");
      this.z = arg0_m53c895bd630391ab.getInt("Length");
      byte[] local3_3_m53c895bd630391ab = arg0_m53c895bd630391ab.getByteArray("Blocks");
      byte[] local4_4_m53c895bd630391ab = null;
      if (arg0_m53c895bd630391ab.contains("AddBlocks")) {
         byte[] local5_5_m53c895bd630391ab = arg0_m53c895bd630391ab.getByteArray("AddBlocks");
         local4_4_m53c895bd630391ab = new byte[local5_5_m53c895bd630391ab.length * 2];

         for (int local6_6_m53c895bd630391ab = 0; local6_6_m53c895bd630391ab < local5_5_m53c895bd630391ab.length; local6_6_m53c895bd630391ab++) {
            local4_4_m53c895bd630391ab[local6_6_m53c895bd630391ab * 2 + 0] = (byte)(local5_5_m53c895bd630391ab[local6_6_m53c895bd630391ab] >> 4 & 15);
            local4_4_m53c895bd630391ab[local6_6_m53c895bd630391ab * 2 + 1] = (byte)(local5_5_m53c895bd630391ab[local6_6_m53c895bd630391ab] >> 0 & 15);
         }
      }

      this.states = new BlockState[this.x][this.z][this.y];

      for (int local5_8_m53c895bd630391ab = 0; local5_8_m53c895bd630391ab < this.y; local5_8_m53c895bd630391ab++) {
         for (int local6_9_m53c895bd630391ab = 0; local6_9_m53c895bd630391ab < this.z; local6_9_m53c895bd630391ab++) {
            for (int local7_10_m53c895bd630391ab = 0; local7_10_m53c895bd630391ab < this.x; local7_10_m53c895bd630391ab++) {
               int local8_11_m53c895bd630391ab = (local5_8_m53c895bd630391ab * this.z + local6_9_m53c895bd630391ab) * this.x + local7_10_m53c895bd630391ab;
               int local9_12_m53c895bd630391ab = local3_3_m53c895bd630391ab[local8_11_m53c895bd630391ab] & 255;
               if (local4_4_m53c895bd630391ab != null) {
                  local9_12_m53c895bd630391ab |= local4_4_m53c895bd630391ab[local8_11_m53c895bd630391ab] << 8;
               }

               ResourceLocation local10_14_m53c895bd630391ab = ResourceLocation.tryParse(ItemIdFix.getItem(local9_12_m53c895bd630391ab));
               Block local11_17_m53c895bd630391ab = local10_14_m53c895bd630391ab == null
                  ? Blocks.AIR
                  : BuiltInRegistries.BLOCK.get(local10_14_m53c895bd630391ab).map(Holder.Reference::value).orElse(Blocks.AIR);
               this.states[local7_10_m53c895bd630391ab][local6_9_m53c895bd630391ab][local5_8_m53c895bd630391ab] = local11_17_m53c895bd630391ab.defaultBlockState();
            }
         }
      }
   }
}
