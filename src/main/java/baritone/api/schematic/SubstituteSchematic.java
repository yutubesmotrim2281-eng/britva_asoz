package baritone.api.schematic;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class SubstituteSchematic extends AbstractSchematic {
   private final ISchematic schematic;
   private final Map<Block, List<Block>> substitutions;
   private final Map<BlockState, Map<Block, BlockState>> blockStateCache = new HashMap<>();

   @Override
   public boolean inSchematic(int arg0_m06554886a7fdd16b, int arg1_m06554886a7fdd16b, int arg2_m06554886a7fdd16b, BlockState arg3_m06554886a7fdd16b) {
      return this.schematic.inSchematic(arg0_m06554886a7fdd16b, arg1_m06554886a7fdd16b, arg2_m06554886a7fdd16b, arg3_m06554886a7fdd16b);
   }

   public SubstituteSchematic(ISchematic arg0_me21ad9ba1764ab85, Map<Block, List<Block>> arg1_me21ad9ba1764ab85) {
      super(arg0_me21ad9ba1764ab85.widthX(), arg0_me21ad9ba1764ab85.heightY(), arg0_me21ad9ba1764ab85.lengthZ());
      this.schematic = arg0_me21ad9ba1764ab85;
      this.substitutions = arg1_me21ad9ba1764ab85;
   }

   @Override
   public BlockState desiredState(
      int arg0_m87abeb968d52c83d,
      int arg1_m87abeb968d52c83d,
      int arg2_m87abeb968d52c83d,
      BlockState arg3_m87abeb968d52c83d,
      List<BlockState> arg4_m87abeb968d52c83d
   ) {
      BlockState local6_1_m87abeb968d52c83d = this.schematic
         .desiredState(arg0_m87abeb968d52c83d, arg1_m87abeb968d52c83d, arg2_m87abeb968d52c83d, arg3_m87abeb968d52c83d, arg4_m87abeb968d52c83d);
      Block local7_2_m87abeb968d52c83d = local6_1_m87abeb968d52c83d.getBlock();
      if (!this.substitutions.containsKey(local7_2_m87abeb968d52c83d)) {
         return local6_1_m87abeb968d52c83d;
      }

      List<Block> local8_4_m87abeb968d52c83d = this.substitutions.get(local7_2_m87abeb968d52c83d);
      if (local8_4_m87abeb968d52c83d.contains(arg3_m87abeb968d52c83d.getBlock()) && !(arg3_m87abeb968d52c83d.getBlock() instanceof AirBlock)) {
         return this.withBlock(local6_1_m87abeb968d52c83d, arg3_m87abeb968d52c83d.getBlock());
      }

      for (Block local10_7_m87abeb968d52c83d : local8_4_m87abeb968d52c83d) {
         if (local10_7_m87abeb968d52c83d instanceof AirBlock) {
            return arg3_m87abeb968d52c83d.getBlock() instanceof AirBlock ? arg3_m87abeb968d52c83d : Blocks.AIR.defaultBlockState();
         }

         for (BlockState local12_12_m87abeb968d52c83d : arg4_m87abeb968d52c83d) {
            if (local10_7_m87abeb968d52c83d.equals(local12_12_m87abeb968d52c83d.getBlock())) {
               return this.withBlock(local6_1_m87abeb968d52c83d, local12_12_m87abeb968d52c83d.getBlock());
            }
         }
      }

      return local8_4_m87abeb968d52c83d.get(0).defaultBlockState();
   }

   private BlockState withBlock(BlockState arg0_m8842fb8c4470df61, Block arg1_m8842fb8c4470df61) {
      if (this.blockStateCache.containsKey(arg0_m8842fb8c4470df61) && this.blockStateCache.get(arg0_m8842fb8c4470df61).containsKey(arg1_m8842fb8c4470df61)) {
         return this.blockStateCache.get(arg0_m8842fb8c4470df61).get(arg1_m8842fb8c4470df61);
      }

      Collection<Property<?>> local3_2_m8842fb8c4470df61 = arg0_m8842fb8c4470df61.getProperties();
      BlockState local4_3_m8842fb8c4470df61 = arg1_m8842fb8c4470df61.defaultBlockState();

      for (Property<?> local6_5_m8842fb8c4470df61 : local3_2_m8842fb8c4470df61) {
         try {
            local4_3_m8842fb8c4470df61 = this.copySingleProp(arg0_m8842fb8c4470df61, local4_3_m8842fb8c4470df61, local6_5_m8842fb8c4470df61);
         } catch (IllegalArgumentException var8) {
         }
      }

      this.blockStateCache
         .computeIfAbsent(arg0_m8842fb8c4470df61, arg0_mb10b8ccc69d2327c -> new HashMap<>())
         .put(arg1_m8842fb8c4470df61, local4_3_m8842fb8c4470df61);
      return local4_3_m8842fb8c4470df61;
   }

   private <T extends Comparable<T>> BlockState copySingleProp(
      BlockState arg0_m6eac892590785e7c, BlockState arg1_m6eac892590785e7c, Property<T> arg2_m6eac892590785e7c
   ) {
      return arg1_m6eac892590785e7c.setValue(arg2_m6eac892590785e7c, arg0_m6eac892590785e7c.getValue(arg2_m6eac892590785e7c));
   }
}
