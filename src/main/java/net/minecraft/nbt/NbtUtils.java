package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import org.slf4j.Logger;

public final class NbtUtils {
   private static final Comparator<ListTag> YXZ_LISTTAG_INT_COMPARATOR = Comparator.<ListTag>comparingInt(
         arg0_m6be88d20d6523764 -> arg0_m6be88d20d6523764.getInt(1)
      )
      .thenComparingInt(arg0_m0dfb55c677ef1697 -> arg0_m0dfb55c677ef1697.getInt(0))
      .thenComparingInt(arg0_m6023f213f3e02032 -> arg0_m6023f213f3e02032.getInt(2));
   private static final Comparator<ListTag> YXZ_LISTTAG_DOUBLE_COMPARATOR = Comparator.<ListTag>comparingDouble(
         arg0_ma5e79746638d066a -> arg0_ma5e79746638d066a.getDouble(1)
      )
      .thenComparingDouble(arg0_mdbe186b64e0e9e37 -> arg0_mdbe186b64e0e9e37.getDouble(0))
      .thenComparingDouble(arg0_mf6f7195e90ee6666 -> arg0_mf6f7195e90ee6666.getDouble(2));
   public static final String SNBT_DATA_TAG = "data";
   private static final char PROPERTIES_START = '{';
   private static final char PROPERTIES_END = '}';
   private static final String ELEMENT_SEPARATOR = ",";
   private static final char KEY_VALUE_SEPARATOR = ':';
   private static final Splitter COMMA_SPLITTER = Splitter.on(",");
   private static final Splitter COLON_SPLITTER = Splitter.on(':').limit(2);
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int INDENT = 2;
   private static final int NOT_FOUND = -1;

   @VisibleForTesting
   public static boolean compareNbt(@Nullable Tag arg0_medfad170a687921b, @Nullable Tag arg1_medfad170a687921b, boolean arg2_medfad170a687921b) {
      if (arg0_medfad170a687921b == arg1_medfad170a687921b) {
         return true;
      }

      if (arg0_medfad170a687921b == null) {
         return true;
      }

      if (arg1_medfad170a687921b == null) {
         return false;
      }

      if (!arg0_medfad170a687921b.getClass().equals(arg1_medfad170a687921b.getClass())) {
         return false;
      }

      if (arg0_medfad170a687921b instanceof CompoundTag local3_5_medfad170a687921b) {
         CompoundTag local4_6_medfad170a687921b = (CompoundTag)arg1_medfad170a687921b;
         if (local4_6_medfad170a687921b.size() < local3_5_medfad170a687921b.size()) {
            return false;
         }

         for (String local6_9_medfad170a687921b : local3_5_medfad170a687921b.getAllKeys()) {
            Tag local7_10_medfad170a687921b = local3_5_medfad170a687921b.get(local6_9_medfad170a687921b);
            if (!compareNbt(local7_10_medfad170a687921b, local4_6_medfad170a687921b.get(local6_9_medfad170a687921b), arg2_medfad170a687921b)) {
               return false;
            }
         }

         return true;
      } else if (arg0_medfad170a687921b instanceof ListTag local4_14_medfad170a687921b && arg2_medfad170a687921b) {
         ListTag local5_15_medfad170a687921b = (ListTag)arg1_medfad170a687921b;
         if (local4_14_medfad170a687921b.isEmpty()) {
            return local5_15_medfad170a687921b.isEmpty();
         }

         if (local5_15_medfad170a687921b.size() < local4_14_medfad170a687921b.size()) {
            return false;
         }

         for (Tag local7_19_medfad170a687921b : local4_14_medfad170a687921b) {
            boolean local8_20_medfad170a687921b = false;

            for (Tag local10_22_medfad170a687921b : local5_15_medfad170a687921b) {
               if (compareNbt(local7_19_medfad170a687921b, local10_22_medfad170a687921b, arg2_medfad170a687921b)) {
                  local8_20_medfad170a687921b = true;
                  break;
               }
            }

            if (!local8_20_medfad170a687921b) {
               return false;
            }
         }

         return true;
      } else {
         return arg0_medfad170a687921b.equals(arg1_medfad170a687921b);
      }
   }

   public static IntArrayTag createUUID(UUID arg0_m5bac66d3fdede1ba) {
      return new IntArrayTag(UUIDUtil.uuidToIntArray(arg0_m5bac66d3fdede1ba));
   }

   public static Tag writeBlockPos(BlockPos arg0_m0c59b29987f866a0) {
      return new IntArrayTag(new int[]{arg0_m0c59b29987f866a0.getX(), arg0_m0c59b29987f866a0.getY(), arg0_m0c59b29987f866a0.getZ()});
   }

   public static String prettyPrint(Tag arg0_md3bbc00e2e296aa5, boolean arg1_md3bbc00e2e296aa5) {
      return prettyPrint(new StringBuilder(), arg0_md3bbc00e2e296aa5, 0, arg1_md3bbc00e2e296aa5).toString();
   }

   @VisibleForTesting
   static CompoundTag packStructureTemplate(CompoundTag arg0_m6b6eeacd927a5f3e) {
      boolean local1_1_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.contains("palettes", 9);
      ListTag local2_2_m6b6eeacd927a5f3e;
      if (local1_1_m6b6eeacd927a5f3e) {
         local2_2_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.getList("palettes", 9).getList(0);
      } else {
         local2_2_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.getList("palette", 10);
      }

      ListTag local3_5_m6b6eeacd927a5f3e = local2_2_m6b6eeacd927a5f3e.stream()
         .map(CompoundTag.class::cast)
         .map(NbtUtils::packBlockState)
         .map(StringTag::valueOf)
         .collect(Collectors.toCollection(ListTag::new));
      arg0_m6b6eeacd927a5f3e.put("palette", local3_5_m6b6eeacd927a5f3e);
      if (local1_1_m6b6eeacd927a5f3e) {
         ListTag local4_6_m6b6eeacd927a5f3e = new ListTag();
         ListTag local5_7_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.getList("palettes", 9);
         local5_7_m6b6eeacd927a5f3e.stream()
            .map(ListTag.class::cast)
            .forEach(
               arg2_m3a10657a1845483c -> {
                  CompoundTag local3_1_m3a10657a1845483c = new CompoundTag();

                  for (int local4_2_m3a10657a1845483c = 0; local4_2_m3a10657a1845483c < arg2_m3a10657a1845483c.size(); local4_2_m3a10657a1845483c++) {
                     local3_1_m3a10657a1845483c.putString(
                        local3_5_m6b6eeacd927a5f3e.getString(local4_2_m3a10657a1845483c),
                        packBlockState(arg2_m3a10657a1845483c.getCompound(local4_2_m3a10657a1845483c))
                     );
                  }

                  local4_6_m6b6eeacd927a5f3e.add(local3_1_m3a10657a1845483c);
               }
            );
         arg0_m6b6eeacd927a5f3e.put("palettes", local4_6_m6b6eeacd927a5f3e);
      }

      if (arg0_m6b6eeacd927a5f3e.contains("entities", 9)) {
         ListTag local4_9_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.getList("entities", 10);
         ListTag local5_10_m6b6eeacd927a5f3e = local4_9_m6b6eeacd927a5f3e.stream()
            .map(CompoundTag.class::cast)
            .sorted(Comparator.comparing(arg0_m55db2daefcfc5a93 -> arg0_m55db2daefcfc5a93.getList("pos", 6), YXZ_LISTTAG_DOUBLE_COMPARATOR))
            .collect(Collectors.toCollection(ListTag::new));
         arg0_m6b6eeacd927a5f3e.put("entities", local5_10_m6b6eeacd927a5f3e);
      }

      ListTag local4_12_m6b6eeacd927a5f3e = arg0_m6b6eeacd927a5f3e.getList("blocks", 10)
         .stream()
         .map(CompoundTag.class::cast)
         .sorted(Comparator.comparing(arg0_mfe28cf59d8b9694e -> arg0_mfe28cf59d8b9694e.getList("pos", 3), YXZ_LISTTAG_INT_COMPARATOR))
         .peek(
            arg1_md500cd4d504b11cf -> arg1_md500cd4d504b11cf.putString("state", local3_5_m6b6eeacd927a5f3e.getString(arg1_md500cd4d504b11cf.getInt("state")))
         )
         .collect(Collectors.toCollection(ListTag::new));
      arg0_m6b6eeacd927a5f3e.put("data", local4_12_m6b6eeacd927a5f3e);
      arg0_m6b6eeacd927a5f3e.remove("blocks");
      return arg0_m6b6eeacd927a5f3e;
   }

   public static int getDataVersion(CompoundTag arg0_m44df231a1c3aba19, int arg1_m44df231a1c3aba19) {
      return arg0_m44df231a1c3aba19.contains("DataVersion", 99) ? arg0_m44df231a1c3aba19.getInt("DataVersion") : arg1_m44df231a1c3aba19;
   }

   @VisibleForTesting
   static CompoundTag unpackBlockState(String arg0_m1efcf436d8757775) {
      CompoundTag local1_1_m1efcf436d8757775 = new CompoundTag();
      int local2_2_m1efcf436d8757775 = arg0_m1efcf436d8757775.indexOf(123);
      String local3_3_m1efcf436d8757775;
      if (local2_2_m1efcf436d8757775 >= 0) {
         local3_3_m1efcf436d8757775 = arg0_m1efcf436d8757775.substring(0, local2_2_m1efcf436d8757775);
         CompoundTag local4_4_m1efcf436d8757775 = new CompoundTag();
         if (local2_2_m1efcf436d8757775 + 2 <= arg0_m1efcf436d8757775.length()) {
            String local5_5_m1efcf436d8757775 = arg0_m1efcf436d8757775.substring(
               local2_2_m1efcf436d8757775 + 1, arg0_m1efcf436d8757775.indexOf(125, local2_2_m1efcf436d8757775)
            );
            COMMA_SPLITTER.split(local5_5_m1efcf436d8757775).forEach(arg2_mbfee6fcea25ce3e2 -> {
               List<String> local3_1_mbfee6fcea25ce3e2 = COLON_SPLITTER.splitToList(arg2_mbfee6fcea25ce3e2);
               if (local3_1_mbfee6fcea25ce3e2.size() == 2) {
                  local4_4_m1efcf436d8757775.putString(local3_1_mbfee6fcea25ce3e2.get(0), local3_1_mbfee6fcea25ce3e2.get(1));
               } else {
                  LOGGER.error("Something went wrong parsing: '{}' -- incorrect gamedata!", arg0_m1efcf436d8757775);
               }
            });
            local1_1_m1efcf436d8757775.put("Properties", local4_4_m1efcf436d8757775);
         }
      } else {
         local3_3_m1efcf436d8757775 = arg0_m1efcf436d8757775;
      }

      local1_1_m1efcf436d8757775.putString("Name", local3_3_m1efcf436d8757775);
      return local1_1_m1efcf436d8757775;
   }

   public static UUID loadUUID(Tag arg0_m98a83d47570c0829) {
      if (arg0_m98a83d47570c0829.getType() != IntArrayTag.TYPE) {
         throw new IllegalArgumentException(
            "Expected UUID-Tag to be of type " + IntArrayTag.TYPE.getName() + ", but found " + arg0_m98a83d47570c0829.getType().getName() + "."
         );
      } else {
         int[] local1_2_m98a83d47570c0829 = ((IntArrayTag)arg0_m98a83d47570c0829).getAsIntArray();
         if (local1_2_m98a83d47570c0829.length != 4) {
            throw new IllegalArgumentException("Expected UUID-Array to be of length 4, but found " + local1_2_m98a83d47570c0829.length + ".");
         } else {
            return UUIDUtil.uuidFromIntArray(local1_2_m98a83d47570c0829);
         }
      }
   }

   private static <T extends Comparable<T>> String getName(Property<T> arg0_mc0cacbceb0cb2cae, Comparable<?> arg1_mc0cacbceb0cb2cae) {
      return arg0_mc0cacbceb0cb2cae.getName((T)arg1_mc0cacbceb0cb2cae);
   }

   public static Component toPrettyComponent(Tag arg0_m834e075eadd2aedc) {
      return new TextComponentTagVisitor("").visit(arg0_m834e075eadd2aedc);
   }

   public static String structureToSnbt(CompoundTag arg0_m03f1f8d533f24a07) {
      return new SnbtPrinterTagVisitor().visit(packStructureTemplate(arg0_m03f1f8d533f24a07));
   }

   public static BlockState readBlockState(HolderGetter<Block> arg0_ma4417ff8d83325b2, CompoundTag arg1_ma4417ff8d83325b2) {
      if (!arg1_ma4417ff8d83325b2.contains("Name", 8)) {
         return Blocks.AIR.defaultBlockState();
      }

      ResourceLocation local2_2_ma4417ff8d83325b2 = ResourceLocation.parse(arg1_ma4417ff8d83325b2.getString("Name"));
      Optional<? extends Holder<Block>> local3_3_ma4417ff8d83325b2 = arg0_ma4417ff8d83325b2.get(
         ResourceKey.create(Registries.BLOCK, local2_2_ma4417ff8d83325b2)
      );
      if (local3_3_ma4417ff8d83325b2.isEmpty()) {
         return Blocks.AIR.defaultBlockState();
      }

      Block local4_5_ma4417ff8d83325b2 = local3_3_ma4417ff8d83325b2.get().value();
      BlockState local5_6_ma4417ff8d83325b2 = local4_5_ma4417ff8d83325b2.defaultBlockState();
      if (arg1_ma4417ff8d83325b2.contains("Properties", 10)) {
         CompoundTag local6_7_ma4417ff8d83325b2 = arg1_ma4417ff8d83325b2.getCompound("Properties");
         StateDefinition<Block, BlockState> local7_8_ma4417ff8d83325b2 = local4_5_ma4417ff8d83325b2.getStateDefinition();

         for (String local9_10_ma4417ff8d83325b2 : local6_7_ma4417ff8d83325b2.getAllKeys()) {
            Property<?> local10_11_ma4417ff8d83325b2 = local7_8_ma4417ff8d83325b2.getProperty(local9_10_ma4417ff8d83325b2);
            if (local10_11_ma4417ff8d83325b2 != null) {
               local5_6_ma4417ff8d83325b2 = setValueHelper(
                  local5_6_ma4417ff8d83325b2, local10_11_ma4417ff8d83325b2, local9_10_ma4417ff8d83325b2, local6_7_ma4417ff8d83325b2, arg1_ma4417ff8d83325b2
               );
            }
         }
      }

      return local5_6_ma4417ff8d83325b2;
   }

   private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(
      S arg0_m1e9697e5b2fe2618,
      Property<T> arg1_m1e9697e5b2fe2618,
      String arg2_m1e9697e5b2fe2618,
      CompoundTag arg3_m1e9697e5b2fe2618,
      CompoundTag arg4_m1e9697e5b2fe2618
   ) {
      Optional<T> local5_1_m1e9697e5b2fe2618 = arg1_m1e9697e5b2fe2618.getValue(arg3_m1e9697e5b2fe2618.getString(arg2_m1e9697e5b2fe2618));
      if (local5_1_m1e9697e5b2fe2618.isPresent()) {
         return arg0_m1e9697e5b2fe2618.setValue(arg1_m1e9697e5b2fe2618, local5_1_m1e9697e5b2fe2618.get());
      }

      LOGGER.warn(
         "Unable to read property: {} with value: {} for blockstate: {}",
         arg2_m1e9697e5b2fe2618,
         arg3_m1e9697e5b2fe2618.getString(arg2_m1e9697e5b2fe2618),
         arg4_m1e9697e5b2fe2618
      );
      return arg0_m1e9697e5b2fe2618;
   }

   public static CompoundTag addDataVersion(CompoundTag arg0_m04204a647f2bfd73, int arg1_m04204a647f2bfd73) {
      arg0_m04204a647f2bfd73.putInt("DataVersion", arg1_m04204a647f2bfd73);
      return arg0_m04204a647f2bfd73;
   }

   public static CompoundTag writeBlockState(BlockState arg0_mbcd9857b4fdd7d24) {
      CompoundTag local1_1_mbcd9857b4fdd7d24 = new CompoundTag();
      local1_1_mbcd9857b4fdd7d24.putString("Name", BuiltInRegistries.BLOCK.getKey(arg0_mbcd9857b4fdd7d24.getBlock()).toString());
      Map<Property<?>, Comparable<?>> local2_2_mbcd9857b4fdd7d24 = arg0_mbcd9857b4fdd7d24.getValues();
      if (!local2_2_mbcd9857b4fdd7d24.isEmpty()) {
         CompoundTag local3_3_mbcd9857b4fdd7d24 = new CompoundTag();

         for (Entry<Property<?>, Comparable<?>> local5_5_mbcd9857b4fdd7d24 : local2_2_mbcd9857b4fdd7d24.entrySet()) {
            Property<?> local6_6_mbcd9857b4fdd7d24 = local5_5_mbcd9857b4fdd7d24.getKey();
            local3_3_mbcd9857b4fdd7d24.putString(
               local6_6_mbcd9857b4fdd7d24.getName(), getName(local6_6_mbcd9857b4fdd7d24, local5_5_mbcd9857b4fdd7d24.getValue())
            );
         }

         local1_1_mbcd9857b4fdd7d24.put("Properties", local3_3_mbcd9857b4fdd7d24);
      }

      return local1_1_mbcd9857b4fdd7d24;
   }

   public static CompoundTag addCurrentDataVersion(CompoundTag arg0_m278b671e2de149ff) {
      int local1_1_m278b671e2de149ff = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
      return addDataVersion(arg0_m278b671e2de149ff, local1_1_m278b671e2de149ff);
   }

   public static Optional<BlockPos> readBlockPos(CompoundTag arg0_maf543c26f37a0c74, String arg1_maf543c26f37a0c74) {
      int[] local2_1_maf543c26f37a0c74 = arg0_maf543c26f37a0c74.getIntArray(arg1_maf543c26f37a0c74);
      return local2_1_maf543c26f37a0c74.length == 3
         ? Optional.of(new BlockPos(local2_1_maf543c26f37a0c74[0], local2_1_maf543c26f37a0c74[1], local2_1_maf543c26f37a0c74[2]))
         : Optional.empty();
   }

   private static StringBuilder indent(int arg0_m7d3a8f08088576f0, StringBuilder arg1_m7d3a8f08088576f0) {
      int local2_1_m7d3a8f08088576f0 = arg1_m7d3a8f08088576f0.lastIndexOf("\n") + 1;
      int local3_2_m7d3a8f08088576f0 = arg1_m7d3a8f08088576f0.length() - local2_1_m7d3a8f08088576f0;

      for (int local4_3_m7d3a8f08088576f0 = 0;
         local4_3_m7d3a8f08088576f0 < 2 * arg0_m7d3a8f08088576f0 - local3_2_m7d3a8f08088576f0;
         local4_3_m7d3a8f08088576f0++
      ) {
         arg1_m7d3a8f08088576f0.append(' ');
      }

      return arg1_m7d3a8f08088576f0;
   }

   public static CompoundTag writeFluidState(FluidState arg0_m113c6be74b6e69f6) {
      CompoundTag local1_1_m113c6be74b6e69f6 = new CompoundTag();
      local1_1_m113c6be74b6e69f6.putString("Name", BuiltInRegistries.FLUID.getKey(arg0_m113c6be74b6e69f6.getType()).toString());
      Map<Property<?>, Comparable<?>> local2_2_m113c6be74b6e69f6 = arg0_m113c6be74b6e69f6.getValues();
      if (!local2_2_m113c6be74b6e69f6.isEmpty()) {
         CompoundTag local3_3_m113c6be74b6e69f6 = new CompoundTag();

         for (Entry<Property<?>, Comparable<?>> local5_5_m113c6be74b6e69f6 : local2_2_m113c6be74b6e69f6.entrySet()) {
            Property<?> local6_6_m113c6be74b6e69f6 = local5_5_m113c6be74b6e69f6.getKey();
            local3_3_m113c6be74b6e69f6.putString(
               local6_6_m113c6be74b6e69f6.getName(), getName(local6_6_m113c6be74b6e69f6, local5_5_m113c6be74b6e69f6.getValue())
            );
         }

         local1_1_m113c6be74b6e69f6.put("Properties", local3_3_m113c6be74b6e69f6);
      }

      return local1_1_m113c6be74b6e69f6;
   }

   public static StringBuilder prettyPrint(
      StringBuilder arg0_m3962703cdc76aa74, Tag arg1_m3962703cdc76aa74, int arg2_m3962703cdc76aa74, boolean arg3_m3962703cdc76aa74
   ) {
      switch (arg1_m3962703cdc76aa74.getId()) {
         case 0:
            break;
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
            arg0_m3962703cdc76aa74.append(arg1_m3962703cdc76aa74);
            break;
         case 7:
            ByteArrayTag local4_4_m3962703cdc76aa74 = (ByteArrayTag)arg1_m3962703cdc76aa74;
            byte[] local5_5_m3962703cdc76aa74 = local4_4_m3962703cdc76aa74.getAsByteArray();
            int local6_6_m3962703cdc76aa74 = local5_5_m3962703cdc76aa74.length;
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append("byte[").append(local6_6_m3962703cdc76aa74).append("] {\n");
            if (arg3_m3962703cdc76aa74) {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);

               for (int local7_7_m3962703cdc76aa74 = 0; local7_7_m3962703cdc76aa74 < local5_5_m3962703cdc76aa74.length; local7_7_m3962703cdc76aa74++) {
                  if (local7_7_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(',');
                  }

                  if (local7_7_m3962703cdc76aa74 % 16 == 0 && local7_7_m3962703cdc76aa74 / 16 > 0) {
                     arg0_m3962703cdc76aa74.append('\n');
                     if (local7_7_m3962703cdc76aa74 < local5_5_m3962703cdc76aa74.length) {
                        indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);
                     }
                  } else if (local7_7_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(' ');
                  }

                  arg0_m3962703cdc76aa74.append(String.format(Locale.ROOT, "0x%02X", local5_5_m3962703cdc76aa74[local7_7_m3962703cdc76aa74] & 255));
               }
            } else {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74).append(" // Skipped, supply withBinaryBlobs true");
            }

            arg0_m3962703cdc76aa74.append('\n');
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append('}');
            break;
         case 9:
            ListTag local7_15_m3962703cdc76aa74 = (ListTag)arg1_m3962703cdc76aa74;
            int local8_16_m3962703cdc76aa74 = local7_15_m3962703cdc76aa74.size();
            int local9_17_m3962703cdc76aa74 = local7_15_m3962703cdc76aa74.getElementType();
            String local10_20_m3962703cdc76aa74 = local9_17_m3962703cdc76aa74 == 0
               ? "undefined"
               : TagTypes.getType(local9_17_m3962703cdc76aa74).getPrettyName();
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74)
               .append("list<")
               .append(local10_20_m3962703cdc76aa74)
               .append(">[")
               .append(local8_16_m3962703cdc76aa74)
               .append("] [");
            if (local8_16_m3962703cdc76aa74 != 0) {
               arg0_m3962703cdc76aa74.append('\n');
            }

            for (int local11_22_m3962703cdc76aa74 = 0; local11_22_m3962703cdc76aa74 < local8_16_m3962703cdc76aa74; local11_22_m3962703cdc76aa74++) {
               if (local11_22_m3962703cdc76aa74 != 0) {
                  arg0_m3962703cdc76aa74.append(",\n");
               }

               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);
               prettyPrint(
                  arg0_m3962703cdc76aa74, local7_15_m3962703cdc76aa74.get(local11_22_m3962703cdc76aa74), arg2_m3962703cdc76aa74 + 1, arg3_m3962703cdc76aa74
               );
            }

            if (local8_16_m3962703cdc76aa74 != 0) {
               arg0_m3962703cdc76aa74.append('\n');
            }

            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append(']');
            break;
         case 10:
            CompoundTag local11_27_m3962703cdc76aa74 = (CompoundTag)arg1_m3962703cdc76aa74;
            List<String> local12_28_m3962703cdc76aa74 = Lists.newArrayList(local11_27_m3962703cdc76aa74.getAllKeys());
            Collections.sort(local12_28_m3962703cdc76aa74);
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append('{');
            if (arg0_m3962703cdc76aa74.length() - arg0_m3962703cdc76aa74.lastIndexOf("\n") > 2 * (arg2_m3962703cdc76aa74 + 1)) {
               arg0_m3962703cdc76aa74.append('\n');
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);
            }

            int local13_30_m3962703cdc76aa74 = local12_28_m3962703cdc76aa74.stream().mapToInt(String::length).max().orElse(0);
            String local14_31_m3962703cdc76aa74 = Strings.repeat(" ", local13_30_m3962703cdc76aa74);

            for (int local15_32_m3962703cdc76aa74 = 0; local15_32_m3962703cdc76aa74 < local12_28_m3962703cdc76aa74.size(); local15_32_m3962703cdc76aa74++) {
               if (local15_32_m3962703cdc76aa74 != 0) {
                  arg0_m3962703cdc76aa74.append(",\n");
               }

               String local16_34_m3962703cdc76aa74 = local12_28_m3962703cdc76aa74.get(local15_32_m3962703cdc76aa74);
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74)
                  .append('"')
                  .append(local16_34_m3962703cdc76aa74)
                  .append('"')
                  .append(local14_31_m3962703cdc76aa74, 0, local14_31_m3962703cdc76aa74.length() - local16_34_m3962703cdc76aa74.length())
                  .append(": ");
               prettyPrint(
                  arg0_m3962703cdc76aa74, local11_27_m3962703cdc76aa74.get(local16_34_m3962703cdc76aa74), arg2_m3962703cdc76aa74 + 1, arg3_m3962703cdc76aa74
               );
            }

            if (!local12_28_m3962703cdc76aa74.isEmpty()) {
               arg0_m3962703cdc76aa74.append('\n');
            }

            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append('}');
            break;
         case 11:
            IntArrayTag local15_39_m3962703cdc76aa74 = (IntArrayTag)arg1_m3962703cdc76aa74;
            int[] local16_40_m3962703cdc76aa74 = local15_39_m3962703cdc76aa74.getAsIntArray();
            int local17_41_m3962703cdc76aa74 = 0;

            for (int local21_43_m3962703cdc76aa74 : local16_40_m3962703cdc76aa74) {
               local17_41_m3962703cdc76aa74 = Math.max(local17_41_m3962703cdc76aa74, String.format(Locale.ROOT, "%X", local21_43_m3962703cdc76aa74).length());
            }

            int local18_46_m3962703cdc76aa74 = local16_40_m3962703cdc76aa74.length;
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append("int[").append(local18_46_m3962703cdc76aa74).append("] {\n");
            if (arg3_m3962703cdc76aa74) {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);

               for (int local19_47_m3962703cdc76aa74 = 0; local19_47_m3962703cdc76aa74 < local16_40_m3962703cdc76aa74.length; local19_47_m3962703cdc76aa74++) {
                  if (local19_47_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(',');
                  }

                  if (local19_47_m3962703cdc76aa74 % 16 == 0 && local19_47_m3962703cdc76aa74 / 16 > 0) {
                     arg0_m3962703cdc76aa74.append('\n');
                     if (local19_47_m3962703cdc76aa74 < local16_40_m3962703cdc76aa74.length) {
                        indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);
                     }
                  } else if (local19_47_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(' ');
                  }

                  arg0_m3962703cdc76aa74.append(
                     String.format(Locale.ROOT, "0x%0" + local17_41_m3962703cdc76aa74 + "X", local16_40_m3962703cdc76aa74[local19_47_m3962703cdc76aa74])
                  );
               }
            } else {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74).append(" // Skipped, supply withBinaryBlobs true");
            }

            arg0_m3962703cdc76aa74.append('\n');
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append('}');
            break;
         case 12:
            LongArrayTag local19_55_m3962703cdc76aa74 = (LongArrayTag)arg1_m3962703cdc76aa74;
            long[] local20_56_m3962703cdc76aa74 = local19_55_m3962703cdc76aa74.getAsLongArray();
            long local21_57_m3962703cdc76aa74 = 0L;

            for (long local26_59_m3962703cdc76aa74 : local20_56_m3962703cdc76aa74) {
               local21_57_m3962703cdc76aa74 = Math.max(local21_57_m3962703cdc76aa74, String.format(Locale.ROOT, "%X", local26_59_m3962703cdc76aa74).length());
            }

            long local23_62_m3962703cdc76aa74 = local20_56_m3962703cdc76aa74.length;
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append("long[").append(local23_62_m3962703cdc76aa74).append("] {\n");
            if (arg3_m3962703cdc76aa74) {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);

               for (int local25_63_m3962703cdc76aa74 = 0; local25_63_m3962703cdc76aa74 < local20_56_m3962703cdc76aa74.length; local25_63_m3962703cdc76aa74++) {
                  if (local25_63_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(',');
                  }

                  if (local25_63_m3962703cdc76aa74 % 16 == 0 && local25_63_m3962703cdc76aa74 / 16 > 0) {
                     arg0_m3962703cdc76aa74.append('\n');
                     if (local25_63_m3962703cdc76aa74 < local20_56_m3962703cdc76aa74.length) {
                        indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74);
                     }
                  } else if (local25_63_m3962703cdc76aa74 != 0) {
                     arg0_m3962703cdc76aa74.append(' ');
                  }

                  arg0_m3962703cdc76aa74.append(
                     String.format(Locale.ROOT, "0x%0" + local21_57_m3962703cdc76aa74 + "X", local20_56_m3962703cdc76aa74[local25_63_m3962703cdc76aa74])
                  );
               }
            } else {
               indent(arg2_m3962703cdc76aa74 + 1, arg0_m3962703cdc76aa74).append(" // Skipped, supply withBinaryBlobs true");
            }

            arg0_m3962703cdc76aa74.append('\n');
            indent(arg2_m3962703cdc76aa74, arg0_m3962703cdc76aa74).append('}');
            break;
         default:
            arg0_m3962703cdc76aa74.append("<UNKNOWN :(>");
      }

      return arg0_m3962703cdc76aa74;
   }

   @VisibleForTesting
   static CompoundTag unpackStructureTemplate(CompoundTag arg0_m169ea80f738b0385) {
      ListTag local1_1_m169ea80f738b0385 = arg0_m169ea80f738b0385.getList("palette", 8);
      Map<String, Tag> local2_2_m169ea80f738b0385 = local1_1_m169ea80f738b0385.stream()
         .map(StringTag.class::cast)
         .map(StringTag::getAsString)
         .collect(ImmutableMap.toImmutableMap(Function.identity(), NbtUtils::unpackBlockState));
      if (arg0_m169ea80f738b0385.contains("palettes", 9)) {
         arg0_m169ea80f738b0385.put(
            "palettes",
            arg0_m169ea80f738b0385.getList("palettes", 10)
               .stream()
               .map(CompoundTag.class::cast)
               .map(
                  arg1_m676a831d42c685d8 -> local2_2_m169ea80f738b0385.keySet()
                     .stream()
                     .map(arg1_m676a831d42c685d8::getString)
                     .map(NbtUtils::unpackBlockState)
                     .collect(Collectors.toCollection(ListTag::new))
               )
               .collect(Collectors.toCollection(ListTag::new))
         );
         arg0_m169ea80f738b0385.remove("palette");
      } else {
         arg0_m169ea80f738b0385.put("palette", local2_2_m169ea80f738b0385.values().stream().collect(Collectors.toCollection(ListTag::new)));
      }

      if (arg0_m169ea80f738b0385.contains("data", 9)) {
         Object2IntMap<String> local3_5_m169ea80f738b0385 = new Object2IntOpenHashMap<>();
         local3_5_m169ea80f738b0385.defaultReturnValue(-1);

         for (int local4_6_m169ea80f738b0385 = 0; local4_6_m169ea80f738b0385 < local1_1_m169ea80f738b0385.size(); local4_6_m169ea80f738b0385++) {
            local3_5_m169ea80f738b0385.put(local1_1_m169ea80f738b0385.getString(local4_6_m169ea80f738b0385), local4_6_m169ea80f738b0385);
         }

         ListTag local4_8_m169ea80f738b0385 = arg0_m169ea80f738b0385.getList("data", 10);

         for (int local5_9_m169ea80f738b0385 = 0; local5_9_m169ea80f738b0385 < local4_8_m169ea80f738b0385.size(); local5_9_m169ea80f738b0385++) {
            CompoundTag local6_10_m169ea80f738b0385 = local4_8_m169ea80f738b0385.getCompound(local5_9_m169ea80f738b0385);
            String local7_11_m169ea80f738b0385 = local6_10_m169ea80f738b0385.getString("state");
            int local8_12_m169ea80f738b0385 = local3_5_m169ea80f738b0385.getInt(local7_11_m169ea80f738b0385);
            if (local8_12_m169ea80f738b0385 == -1) {
               throw new IllegalStateException("Entry " + local7_11_m169ea80f738b0385 + " missing from palette");
            }

            local6_10_m169ea80f738b0385.putInt("state", local8_12_m169ea80f738b0385);
         }

         arg0_m169ea80f738b0385.put("blocks", local4_8_m169ea80f738b0385);
         arg0_m169ea80f738b0385.remove("data");
      }

      return arg0_m169ea80f738b0385;
   }

   private NbtUtils() {
   }

   public static CompoundTag snbtToStructure(String arg0_m064c94d66aeddb88) throws CommandSyntaxException {
      return unpackStructureTemplate(TagParser.parseTag(arg0_m064c94d66aeddb88));
   }

   @VisibleForTesting
   static String packBlockState(CompoundTag arg0_m4794e21b524c05b8) {
      StringBuilder local1_1_m4794e21b524c05b8 = new StringBuilder(arg0_m4794e21b524c05b8.getString("Name"));
      if (arg0_m4794e21b524c05b8.contains("Properties", 10)) {
         CompoundTag local2_2_m4794e21b524c05b8 = arg0_m4794e21b524c05b8.getCompound("Properties");
         String local3_3_m4794e21b524c05b8 = local2_2_m4794e21b524c05b8.getAllKeys()
            .stream()
            .sorted()
            .map(arg1_meca351a5d42be0aa -> arg1_meca351a5d42be0aa + ":" + local2_2_m4794e21b524c05b8.get(arg1_meca351a5d42be0aa).getAsString())
            .collect(Collectors.joining(","));
         local1_1_m4794e21b524c05b8.append('{').append(local3_3_m4794e21b524c05b8).append('}');
      }

      return local1_1_m4794e21b524c05b8.toString();
   }

   public static String prettyPrint(Tag arg0_m102169f77e0cabfd) {
      return prettyPrint(arg0_m102169f77e0cabfd, false);
   }
}
