package net.minecraft.world;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public class ContainerHelper {
   public static final String TAG_ITEMS = "Items";

   public static int clearOrCountMatchingItems(
      ItemStack arg0_m28e01067ce41875e, Predicate<ItemStack> arg1_m28e01067ce41875e, int arg2_m28e01067ce41875e, boolean arg3_m28e01067ce41875e
   ) {
      if (arg0_m28e01067ce41875e.isEmpty() || !arg1_m28e01067ce41875e.test(arg0_m28e01067ce41875e)) {
         return 0;
      }

      if (arg3_m28e01067ce41875e) {
         return arg0_m28e01067ce41875e.getCount();
      }

      int local4_6_m28e01067ce41875e = arg2_m28e01067ce41875e < 0
         ? arg0_m28e01067ce41875e.getCount()
         : Math.min(arg2_m28e01067ce41875e, arg0_m28e01067ce41875e.getCount());
      arg0_m28e01067ce41875e.shrink(local4_6_m28e01067ce41875e);
      return local4_6_m28e01067ce41875e;
   }

   public static CompoundTag saveAllItems(
      CompoundTag arg0_m4afc5414a17014e6,
      NonNullList<ItemStack> arg1_m4afc5414a17014e6,
      boolean arg2_m4afc5414a17014e6,
      HolderLookup.Provider arg3_m4afc5414a17014e6
   ) {
      ListTag local4_1_m4afc5414a17014e6 = new ListTag();

      for (int local5_2_m4afc5414a17014e6 = 0; local5_2_m4afc5414a17014e6 < arg1_m4afc5414a17014e6.size(); local5_2_m4afc5414a17014e6++) {
         ItemStack local6_3_m4afc5414a17014e6 = arg1_m4afc5414a17014e6.get(local5_2_m4afc5414a17014e6);
         if (!local6_3_m4afc5414a17014e6.isEmpty()) {
            CompoundTag local7_4_m4afc5414a17014e6 = new CompoundTag();
            local7_4_m4afc5414a17014e6.putByte("Slot", (byte)local5_2_m4afc5414a17014e6);
            local4_1_m4afc5414a17014e6.add(local6_3_m4afc5414a17014e6.save(arg3_m4afc5414a17014e6, local7_4_m4afc5414a17014e6));
         }
      }

      if (!local4_1_m4afc5414a17014e6.isEmpty() || arg2_m4afc5414a17014e6) {
         arg0_m4afc5414a17014e6.put("Items", local4_1_m4afc5414a17014e6);
      }

      return arg0_m4afc5414a17014e6;
   }

   public static CompoundTag saveAllItems(
      CompoundTag arg0_maa1a12332d3daa97, NonNullList<ItemStack> arg1_maa1a12332d3daa97, HolderLookup.Provider arg2_maa1a12332d3daa97
   ) {
      return saveAllItems(arg0_maa1a12332d3daa97, arg1_maa1a12332d3daa97, true, arg2_maa1a12332d3daa97);
   }

   public static ItemStack takeItem(List<ItemStack> arg0_meba4faa01bd378f1, int arg1_meba4faa01bd378f1) {
      return arg1_meba4faa01bd378f1 >= 0 && arg1_meba4faa01bd378f1 < arg0_meba4faa01bd378f1.size()
         ? arg0_meba4faa01bd378f1.set(arg1_meba4faa01bd378f1, ItemStack.EMPTY)
         : ItemStack.EMPTY;
   }

   public static ItemStack removeItem(List<ItemStack> arg0_m80246120e92f64a5, int arg1_m80246120e92f64a5, int arg2_m80246120e92f64a5) {
      return arg1_m80246120e92f64a5 >= 0
            && arg1_m80246120e92f64a5 < arg0_m80246120e92f64a5.size()
            && !arg0_m80246120e92f64a5.get(arg1_m80246120e92f64a5).isEmpty()
            && arg2_m80246120e92f64a5 > 0
         ? arg0_m80246120e92f64a5.get(arg1_m80246120e92f64a5).split(arg2_m80246120e92f64a5)
         : ItemStack.EMPTY;
   }

   public static int clearOrCountMatchingItems(
      Container arg0_mf554fbeb9ac6a34a, Predicate<ItemStack> arg1_mf554fbeb9ac6a34a, int arg2_mf554fbeb9ac6a34a, boolean arg3_mf554fbeb9ac6a34a
   ) {
      int local4_1_mf554fbeb9ac6a34a = 0;

      for (int local5_2_mf554fbeb9ac6a34a = 0; local5_2_mf554fbeb9ac6a34a < arg0_mf554fbeb9ac6a34a.getContainerSize(); local5_2_mf554fbeb9ac6a34a++) {
         ItemStack local6_3_mf554fbeb9ac6a34a = arg0_mf554fbeb9ac6a34a.getItem(local5_2_mf554fbeb9ac6a34a);
         int local7_4_mf554fbeb9ac6a34a = clearOrCountMatchingItems(
            local6_3_mf554fbeb9ac6a34a, arg1_mf554fbeb9ac6a34a, arg2_mf554fbeb9ac6a34a - local4_1_mf554fbeb9ac6a34a, arg3_mf554fbeb9ac6a34a
         );
         if (local7_4_mf554fbeb9ac6a34a > 0 && !arg3_mf554fbeb9ac6a34a && local6_3_mf554fbeb9ac6a34a.isEmpty()) {
            arg0_mf554fbeb9ac6a34a.setItem(local5_2_mf554fbeb9ac6a34a, ItemStack.EMPTY);
         }

         local4_1_mf554fbeb9ac6a34a += local7_4_mf554fbeb9ac6a34a;
      }

      return local4_1_mf554fbeb9ac6a34a;
   }

   public static void loadAllItems(
      CompoundTag arg0_m7e88a7efc1071938, NonNullList<ItemStack> arg1_m7e88a7efc1071938, HolderLookup.Provider arg2_m7e88a7efc1071938
   ) {
      ListTag local3_1_m7e88a7efc1071938 = arg0_m7e88a7efc1071938.getList("Items", 10);

      for (int local4_2_m7e88a7efc1071938 = 0; local4_2_m7e88a7efc1071938 < local3_1_m7e88a7efc1071938.size(); local4_2_m7e88a7efc1071938++) {
         CompoundTag local5_3_m7e88a7efc1071938 = local3_1_m7e88a7efc1071938.getCompound(local4_2_m7e88a7efc1071938);
         int local6_4_m7e88a7efc1071938 = local5_3_m7e88a7efc1071938.getByte("Slot") & 255;
         if (local6_4_m7e88a7efc1071938 >= 0 && local6_4_m7e88a7efc1071938 < arg1_m7e88a7efc1071938.size()) {
            arg1_m7e88a7efc1071938.set(local6_4_m7e88a7efc1071938, ItemStack.parse(arg2_m7e88a7efc1071938, local5_3_m7e88a7efc1071938).orElse(ItemStack.EMPTY));
         }
      }
   }
}
