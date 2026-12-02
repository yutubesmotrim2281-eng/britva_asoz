package baritone.utils.schematic.format.defaults;

import baritone.api.schematic.CompositeSchematic;
import baritone.api.schematic.IStaticSchematic;
import baritone.utils.schematic.StaticSchematic;
import java.util.Collections;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.apache.commons.lang3.Validate;

public final class LitematicaSchematic extends CompositeSchematic implements IStaticSchematic {
   private static <T extends Comparable<T>> BlockState setPropertyValue(
      BlockState arg0_mdd0ec2dcc010accf, Property<T> arg1_mdd0ec2dcc010accf, String arg2_mdd0ec2dcc010accf
   ) {
      Optional<T> local3_1_mdd0ec2dcc010accf = arg1_mdd0ec2dcc010accf.getValue(arg2_mdd0ec2dcc010accf);
      if (local3_1_mdd0ec2dcc010accf.isPresent()) {
         return arg0_mdd0ec2dcc010accf.setValue(arg1_mdd0ec2dcc010accf, local3_1_mdd0ec2dcc010accf.get());
      } else {
         throw new IllegalArgumentException("Invalid value for property " + arg1_mdd0ec2dcc010accf);
      }
   }

   private static int getMinOfSubregion(CompoundTag arg0_mec0a10a6b4ca32f9, String arg1_mec0a10a6b4ca32f9) {
      int local2_1_mec0a10a6b4ca32f9 = arg0_mec0a10a6b4ca32f9.getCompound("Position").getInt(arg1_mec0a10a6b4ca32f9);
      int local3_2_mec0a10a6b4ca32f9 = arg0_mec0a10a6b4ca32f9.getCompound("Size").getInt(arg1_mec0a10a6b4ca32f9);
      return Math.min(local2_1_mec0a10a6b4ca32f9, local2_1_mec0a10a6b4ca32f9 + local3_2_mec0a10a6b4ca32f9 + 1);
   }

   private static int getMinOfSchematic(CompoundTag arg0_m083dd91fdb67c58c, String arg1_m083dd91fdb67c58c) {
      int local2_1_m083dd91fdb67c58c = Integer.MAX_VALUE;

      for (CompoundTag local6_3_m083dd91fdb67c58c : getRegions(arg0_m083dd91fdb67c58c)) {
         local2_1_m083dd91fdb67c58c = Math.min(local2_1_m083dd91fdb67c58c, getMinOfSubregion(local6_3_m083dd91fdb67c58c, arg1_m083dd91fdb67c58c));
      }

      return local2_1_m083dd91fdb67c58c;
   }

   private static BlockState[] getBlockList(ListTag arg0_m1bfaf343534e4e4c) {
      BlockState[] local1_1_m1bfaf343534e4e4c = new BlockState[arg0_m1bfaf343534e4e4c.size()];

      for (int local2_2_m1bfaf343534e4e4c = 0; local2_2_m1bfaf343534e4e4c < arg0_m1bfaf343534e4e4c.size(); local2_2_m1bfaf343534e4e4c++) {
         CompoundTag local3_3_m1bfaf343534e4e4c = (CompoundTag)arg0_m1bfaf343534e4e4c.get(local2_2_m1bfaf343534e4e4c);
         ResourceLocation local4_4_m1bfaf343534e4e4c = ResourceLocation.tryParse(local3_3_m1bfaf343534e4e4c.getString("Name"));
         Block local5_7_m1bfaf343534e4e4c = local4_4_m1bfaf343534e4e4c == null
            ? Blocks.AIR
            : BuiltInRegistries.BLOCK.get(local4_4_m1bfaf343534e4e4c).map(Holder.Reference::value).orElse(Blocks.AIR);
         CompoundTag local6_8_m1bfaf343534e4e4c = local3_3_m1bfaf343534e4e4c.getCompound("Properties");
         local1_1_m1bfaf343534e4e4c[local2_2_m1bfaf343534e4e4c] = getBlockState(local5_7_m1bfaf343534e4e4c, local6_8_m1bfaf343534e4e4c);
      }

      return local1_1_m1bfaf343534e4e4c;
   }

   private static long getVolume(CompoundTag arg0_mf10c29b8796a68cd) {
      CompoundTag local1_1_mf10c29b8796a68cd = arg0_mf10c29b8796a68cd.getCompound("Size");
      return Math.abs(local1_1_mf10c29b8796a68cd.getInt("x") * local1_1_mf10c29b8796a68cd.getInt("y") * local1_1_mf10c29b8796a68cd.getInt("z"));
   }

   private static int getBitsPerBlock(int arg0_m5c7ed002dd0223ec) {
      return (int)Math.max(2.0, Math.ceil(Math.log(arg0_m5c7ed002dd0223ec) / Math.log(2.0)));
   }

   private void fillInSchematic(CompoundTag arg0_m31d69804168a7b67) {
      Vec3i local2_1_m31d69804168a7b67 = new Vec3i(
         getMinOfSchematic(arg0_m31d69804168a7b67, "x"), getMinOfSchematic(arg0_m31d69804168a7b67, "y"), getMinOfSchematic(arg0_m31d69804168a7b67, "z")
      );

      for (CompoundTag local6_3_m31d69804168a7b67 : getRegions(arg0_m31d69804168a7b67)) {
         ListTag local7_4_m31d69804168a7b67 = local6_3_m31d69804168a7b67.getList("BlockStatePalette", 10);
         BlockState[] local8_5_m31d69804168a7b67 = getBlockList(local7_4_m31d69804168a7b67);
         int local9_6_m31d69804168a7b67 = getBitsPerBlock(local7_4_m31d69804168a7b67.size());
         long local10_7_m31d69804168a7b67 = getVolume(local6_3_m31d69804168a7b67);
         long[] local12_8_m31d69804168a7b67 = local6_3_m31d69804168a7b67.getLongArray("BlockStates");
         LitematicaSchematic.LitematicaBitArray local13_9_m31d69804168a7b67 = new LitematicaSchematic.LitematicaBitArray(
            local9_6_m31d69804168a7b67, local10_7_m31d69804168a7b67, local12_8_m31d69804168a7b67
         );
         this.writeSubregionIntoSchematic(local6_3_m31d69804168a7b67, local2_1_m31d69804168a7b67, local8_5_m31d69804168a7b67, local13_9_m31d69804168a7b67);
      }
   }

   private static BlockState getBlockState(Block arg0_mad993978b430d58d, CompoundTag arg1_mad993978b430d58d) {
      BlockState local2_1_mad993978b430d58d = arg0_mad993978b430d58d.defaultBlockState();

      for (Object local4_3_mad993978b430d58d : arg1_mad993978b430d58d.getAllKeys()) {
         Property<?> local5_4_mad993978b430d58d = arg0_mad993978b430d58d.getStateDefinition().getProperty((String)local4_3_mad993978b430d58d);
         String local6_5_mad993978b430d58d = arg1_mad993978b430d58d.getString((String)local4_3_mad993978b430d58d);
         if (local5_4_mad993978b430d58d != null) {
            local2_1_mad993978b430d58d = setPropertyValue(local2_1_mad993978b430d58d, local5_4_mad993978b430d58d, local6_5_mad993978b430d58d);
         }
      }

      return local2_1_mad993978b430d58d;
   }

   public LitematicaSchematic(CompoundTag arg0_m14b061ce19310a41) {
      super(0, 0, 0);
      this.fillInSchematic(arg0_m14b061ce19310a41);
   }

   @Override
   public BlockState getDirect(int arg0_m5e8802358902ad51, int arg1_m5e8802358902ad51, int arg2_m5e8802358902ad51) {
      return this.desiredState(arg0_m5e8802358902ad51, arg1_m5e8802358902ad51, arg2_m5e8802358902ad51, null, Collections.emptyList());
   }

   private static CompoundTag[] getRegions(CompoundTag arg0_m1b23ee04981b5171) {
      return arg0_m1b23ee04981b5171.getCompound("Regions")
         .getAllKeys()
         .stream()
         .map(arg0_m1b23ee04981b5171.getCompound("Regions")::getCompound)
         .toArray(CompoundTag[]::new);
   }

   private void writeSubregionIntoSchematic(
      CompoundTag arg0_me15da0957adf9e15,
      Vec3i arg1_me15da0957adf9e15,
      BlockState[] arg2_me15da0957adf9e15,
      LitematicaSchematic.LitematicaBitArray arg3_me15da0957adf9e15
   ) {
      int local5_1_me15da0957adf9e15 = getMinOfSubregion(arg0_me15da0957adf9e15, "x") - arg1_me15da0957adf9e15.getX();
      int local6_2_me15da0957adf9e15 = getMinOfSubregion(arg0_me15da0957adf9e15, "y") - arg1_me15da0957adf9e15.getY();
      int local7_3_me15da0957adf9e15 = getMinOfSubregion(arg0_me15da0957adf9e15, "z") - arg1_me15da0957adf9e15.getZ();
      CompoundTag local8_4_me15da0957adf9e15 = arg0_me15da0957adf9e15.getCompound("Size");
      int local9_5_me15da0957adf9e15 = Math.abs(local8_4_me15da0957adf9e15.getInt("x"));
      int local10_6_me15da0957adf9e15 = Math.abs(local8_4_me15da0957adf9e15.getInt("y"));
      int local11_7_me15da0957adf9e15 = Math.abs(local8_4_me15da0957adf9e15.getInt("z"));
      BlockState[][][] local12_8_me15da0957adf9e15 = new BlockState[local9_5_me15da0957adf9e15][local11_7_me15da0957adf9e15][local10_6_me15da0957adf9e15];
      int local13_9_me15da0957adf9e15 = 0;

      for (int local14_10_me15da0957adf9e15 = 0; local14_10_me15da0957adf9e15 < local10_6_me15da0957adf9e15; local14_10_me15da0957adf9e15++) {
         for (int local15_11_me15da0957adf9e15 = 0; local15_11_me15da0957adf9e15 < local11_7_me15da0957adf9e15; local15_11_me15da0957adf9e15++) {
            for (int local16_12_me15da0957adf9e15 = 0; local16_12_me15da0957adf9e15 < local9_5_me15da0957adf9e15; local16_12_me15da0957adf9e15++) {
               local12_8_me15da0957adf9e15[local16_12_me15da0957adf9e15][local15_11_me15da0957adf9e15][local14_10_me15da0957adf9e15] = arg2_me15da0957adf9e15[arg3_me15da0957adf9e15.getAt(
                  local13_9_me15da0957adf9e15
               )];
               local13_9_me15da0957adf9e15++;
            }
         }
      }

      this.put(new StaticSchematic(local12_8_me15da0957adf9e15), local5_1_me15da0957adf9e15, local6_2_me15da0957adf9e15, local7_3_me15da0957adf9e15);
   }

   private static class LitematicaBitArray {
      private final long[] longArray;
      private final int bitsPerEntry;
      private final long maxEntryValue;
      private final long arraySize;

      public long size() {
         return this.arraySize;
      }

      public int getAt(long arg0_m7e8b48b78a56c4fb) {
         Validate.inclusiveBetween(0L, this.arraySize - 1L, arg0_m7e8b48b78a56c4fb);
         long local3_1_m7e8b48b78a56c4fb = arg0_m7e8b48b78a56c4fb * this.bitsPerEntry;
         int local5_2_m7e8b48b78a56c4fb = (int)(local3_1_m7e8b48b78a56c4fb >> 6);
         int local6_3_m7e8b48b78a56c4fb = (int)((arg0_m7e8b48b78a56c4fb + 1L) * this.bitsPerEntry - 1L >> 6);
         int local7_4_m7e8b48b78a56c4fb = (int)(local3_1_m7e8b48b78a56c4fb & 63L);
         if (local5_2_m7e8b48b78a56c4fb == local6_3_m7e8b48b78a56c4fb) {
            return (int)(this.longArray[local5_2_m7e8b48b78a56c4fb] >>> local7_4_m7e8b48b78a56c4fb & this.maxEntryValue);
         }

         int local8_6_m7e8b48b78a56c4fb = 64 - local7_4_m7e8b48b78a56c4fb;
         return (int)(
            (
                  this.longArray[local5_2_m7e8b48b78a56c4fb] >>> local7_4_m7e8b48b78a56c4fb
                     | this.longArray[local6_3_m7e8b48b78a56c4fb] << local8_6_m7e8b48b78a56c4fb
               )
               & this.maxEntryValue
         );
      }

      public static long roundUp(long arg0_me0c859f4b4c76e16, long arg1_me0c859f4b4c76e16) {
         int local4_1_me0c859f4b4c76e16 = 1;
         if (arg1_me0c859f4b4c76e16 == 0L) {
            return 0L;
         }

         if (arg0_me0c859f4b4c76e16 == 0L) {
            return arg1_me0c859f4b4c76e16;
         }

         if (arg0_me0c859f4b4c76e16 < 0L) {
            local4_1_me0c859f4b4c76e16 = -1;
         }

         long local5_5_me0c859f4b4c76e16 = arg0_me0c859f4b4c76e16 % (arg1_me0c859f4b4c76e16 * local4_1_me0c859f4b4c76e16);
         return local5_5_me0c859f4b4c76e16 == 0L
            ? arg0_me0c859f4b4c76e16
            : arg0_me0c859f4b4c76e16 + arg1_me0c859f4b4c76e16 * local4_1_me0c859f4b4c76e16 - local5_5_me0c859f4b4c76e16;
      }

      public LitematicaBitArray(int arg0_m86e55fb34170f284, long arg1_m86e55fb34170f284, @Nullable long[] arg2_m86e55fb34170f284) {
         Validate.inclusiveBetween(1L, 32L, arg0_m86e55fb34170f284);
         this.arraySize = arg1_m86e55fb34170f284;
         this.bitsPerEntry = arg0_m86e55fb34170f284;
         this.maxEntryValue = (1L << arg0_m86e55fb34170f284) - 1L;
         if (arg2_m86e55fb34170f284 != null) {
            this.longArray = arg2_m86e55fb34170f284;
         } else {
            this.longArray = new long[(int)(roundUp(arg1_m86e55fb34170f284 * arg0_m86e55fb34170f284, 64L) / 64L)];
         }
      }
   }
}
