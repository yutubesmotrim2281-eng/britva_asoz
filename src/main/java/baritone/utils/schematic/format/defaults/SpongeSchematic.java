package baritone.utils.schematic.format.defaults;

import baritone.utils.schematic.StaticSchematic;
import baritone.utils.type.VarInt;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class SpongeSchematic extends StaticSchematic {
   public SpongeSchematic(CompoundTag arg0_mc34f3644fbca81e5) {
      this.x = arg0_mc34f3644fbca81e5.getInt("Width");
      this.y = arg0_mc34f3644fbca81e5.getInt("Height");
      this.z = arg0_mc34f3644fbca81e5.getInt("Length");
      this.states = new BlockState[this.x][this.z][this.y];
      Int2ObjectArrayMap<BlockState> local2_1_mc34f3644fbca81e5 = new Int2ObjectArrayMap<>();
      CompoundTag local3_2_mc34f3644fbca81e5 = arg0_mc34f3644fbca81e5.getCompound("Palette");

      for (String local5_4_mc34f3644fbca81e5 : local3_2_mc34f3644fbca81e5.getAllKeys()) {
         int local6_5_mc34f3644fbca81e5 = local3_2_mc34f3644fbca81e5.getInt(local5_4_mc34f3644fbca81e5);
         SpongeSchematic.SerializedBlockState local7_6_mc34f3644fbca81e5 = SpongeSchematic.SerializedBlockState.getFromString(local5_4_mc34f3644fbca81e5);
         if (local7_6_mc34f3644fbca81e5 == null) {
            throw new IllegalArgumentException("Unable to parse palette tag");
         }

         BlockState local8_8_mc34f3644fbca81e5 = local7_6_mc34f3644fbca81e5.deserialize();
         if (local8_8_mc34f3644fbca81e5 == null) {
            throw new IllegalArgumentException("Unable to deserialize palette tag");
         }

         local2_1_mc34f3644fbca81e5.put(local6_5_mc34f3644fbca81e5, local8_8_mc34f3644fbca81e5);
      }

      byte[] local4_12_mc34f3644fbca81e5 = arg0_mc34f3644fbca81e5.getByteArray("BlockData");
      int[] local5_13_mc34f3644fbca81e5 = new int[this.x * this.y * this.z];
      int local6_14_mc34f3644fbca81e5 = 0;

      for (int local7_15_mc34f3644fbca81e5 = 0; local7_15_mc34f3644fbca81e5 < local5_13_mc34f3644fbca81e5.length; local7_15_mc34f3644fbca81e5++) {
         if (local6_14_mc34f3644fbca81e5 >= local4_12_mc34f3644fbca81e5.length) {
            throw new IllegalArgumentException("No remaining bytes in BlockData for complete schematic");
         }

         VarInt local8_17_mc34f3644fbca81e5 = VarInt.read(local4_12_mc34f3644fbca81e5, local6_14_mc34f3644fbca81e5);
         local5_13_mc34f3644fbca81e5[local7_15_mc34f3644fbca81e5] = local8_17_mc34f3644fbca81e5.getValue();
         local6_14_mc34f3644fbca81e5 += local8_17_mc34f3644fbca81e5.getSize();
      }

      for (int local7_20_mc34f3644fbca81e5 = 0; local7_20_mc34f3644fbca81e5 < this.y; local7_20_mc34f3644fbca81e5++) {
         for (int local8_21_mc34f3644fbca81e5 = 0; local8_21_mc34f3644fbca81e5 < this.z; local8_21_mc34f3644fbca81e5++) {
            for (int local9_22_mc34f3644fbca81e5 = 0; local9_22_mc34f3644fbca81e5 < this.x; local9_22_mc34f3644fbca81e5++) {
               int local10_23_mc34f3644fbca81e5 = (local7_20_mc34f3644fbca81e5 * this.z + local8_21_mc34f3644fbca81e5) * this.x + local9_22_mc34f3644fbca81e5;
               BlockState local11_24_mc34f3644fbca81e5 = local2_1_mc34f3644fbca81e5.get(local5_13_mc34f3644fbca81e5[local10_23_mc34f3644fbca81e5]);
               if (local11_24_mc34f3644fbca81e5 == null) {
                  throw new IllegalArgumentException("Invalid Palette Index " + local10_23_mc34f3644fbca81e5);
               }

               this.states[local9_22_mc34f3644fbca81e5][local8_21_mc34f3644fbca81e5][local7_20_mc34f3644fbca81e5] = local11_24_mc34f3644fbca81e5;
            }
         }
      }
   }

   private static final class SerializedBlockState {
      private static final Pattern REGEX = Pattern.compile("(?<location>(\\w+:)?\\w+)(\\[(?<properties>(\\w+=\\w+,?)+)])?");
      private final ResourceLocation resourceLocation;
      private final Map<String, String> properties;
      private BlockState blockState;

      private BlockState deserialize() {
         if (this.blockState == null) {
            Block local1_1_m525eb375ee8babbb = BuiltInRegistries.BLOCK.get(this.resourceLocation).map(Holder.Reference::value).orElse(Blocks.AIR);
            this.blockState = local1_1_m525eb375ee8babbb.defaultBlockState();
            this.properties.keySet().stream().sorted(String::compareTo).forEachOrdered(arg1_m9cbbba4e3adad59e -> {
               Property<?> local3_1_m9cbbba4e3adad59e = local1_1_m525eb375ee8babbb.getStateDefinition().getProperty(arg1_m9cbbba4e3adad59e);
               if (local3_1_m9cbbba4e3adad59e != null) {
                  this.blockState = setPropertyValue(this.blockState, local3_1_m9cbbba4e3adad59e, this.properties.get(arg1_m9cbbba4e3adad59e));
               }
            });
         }

         return this.blockState;
      }

      private SerializedBlockState(ResourceLocation arg0_m5e42282a35f35d37, Map<String, String> arg1_m5e42282a35f35d37) {
         this.resourceLocation = arg0_m5e42282a35f35d37;
         this.properties = arg1_m5e42282a35f35d37;
      }

      private static SpongeSchematic.SerializedBlockState getFromString(String arg0_m71165a6453e3df69) {
         Matcher local1_1_m71165a6453e3df69 = REGEX.matcher(arg0_m71165a6453e3df69);
         if (!local1_1_m71165a6453e3df69.matches()) {
            return null;
         }

         try {
            String local2_3_m71165a6453e3df69 = local1_1_m71165a6453e3df69.group("location");
            String local3_4_m71165a6453e3df69 = local1_1_m71165a6453e3df69.group("properties");
            ResourceLocation local4_5_m71165a6453e3df69 = ResourceLocation.parse(local2_3_m71165a6453e3df69);
            Map<String, String> local5_6_m71165a6453e3df69 = new HashMap<>();
            if (local3_4_m71165a6453e3df69 != null) {
               for (String local9_8_m71165a6453e3df69 : local3_4_m71165a6453e3df69.split(",")) {
                  String[] local10_9_m71165a6453e3df69 = local9_8_m71165a6453e3df69.split("=");
                  local5_6_m71165a6453e3df69.put(local10_9_m71165a6453e3df69[0], local10_9_m71165a6453e3df69[1]);
               }
            }

            return new SpongeSchematic.SerializedBlockState(local4_5_m71165a6453e3df69, local5_6_m71165a6453e3df69);
         } catch (Exception local2_14_m71165a6453e3df69) {
            local2_14_m71165a6453e3df69.printStackTrace();
            return null;
         }
      }

      private static <T extends Comparable<T>> BlockState setPropertyValue(
         BlockState arg0_m1428cb239a233a4f, Property<T> arg1_m1428cb239a233a4f, String arg2_m1428cb239a233a4f
      ) {
         Optional<T> local3_1_m1428cb239a233a4f = arg1_m1428cb239a233a4f.getValue(arg2_m1428cb239a233a4f);
         if (local3_1_m1428cb239a233a4f.isPresent()) {
            return arg0_m1428cb239a233a4f.setValue(arg1_m1428cb239a233a4f, local3_1_m1428cb239a233a4f.get());
         } else {
            throw new IllegalArgumentException("Invalid value for property " + arg1_m1428cb239a233a4f);
         }
      }
   }
}
