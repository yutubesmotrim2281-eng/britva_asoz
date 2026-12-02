package net.minecraft.world.inventory;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;

public class SlotRanges {
   private static final List<SlotRange> SLOTS = Util.make(
      new ArrayList<>(),
      arg0_mff6a78fd2660c640 -> {
         addSingleSlot(arg0_mff6a78fd2660c640, "contents", 0);
         addSlotRange(arg0_mff6a78fd2660c640, "container.", 0, 54);
         addSlotRange(arg0_mff6a78fd2660c640, "hotbar.", 0, 9);
         addSlotRange(arg0_mff6a78fd2660c640, "inventory.", 9, 27);
         addSlotRange(arg0_mff6a78fd2660c640, "enderchest.", 200, 27);
         addSlotRange(arg0_mff6a78fd2660c640, "villager.", 300, 8);
         addSlotRange(arg0_mff6a78fd2660c640, "horse.", 500, 15);
         int local1_1_mff6a78fd2660c640 = EquipmentSlot.MAINHAND.getIndex(98);
         int local2_2_mff6a78fd2660c640 = EquipmentSlot.OFFHAND.getIndex(98);
         addSingleSlot(arg0_mff6a78fd2660c640, "weapon", local1_1_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "weapon.mainhand", local1_1_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "weapon.offhand", local2_2_mff6a78fd2660c640);
         addSlots(arg0_mff6a78fd2660c640, "weapon.*", local1_1_mff6a78fd2660c640, local2_2_mff6a78fd2660c640);
         local1_1_mff6a78fd2660c640 = EquipmentSlot.HEAD.getIndex(100);
         local2_2_mff6a78fd2660c640 = EquipmentSlot.CHEST.getIndex(100);
         int local3_3_mff6a78fd2660c640 = EquipmentSlot.LEGS.getIndex(100);
         int local4_4_mff6a78fd2660c640 = EquipmentSlot.FEET.getIndex(100);
         int local5_5_mff6a78fd2660c640 = EquipmentSlot.BODY.getIndex(105);
         addSingleSlot(arg0_mff6a78fd2660c640, "armor.head", local1_1_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "armor.chest", local2_2_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "armor.legs", local3_3_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "armor.feet", local4_4_mff6a78fd2660c640);
         addSingleSlot(arg0_mff6a78fd2660c640, "armor.body", local5_5_mff6a78fd2660c640);
         addSlots(
            arg0_mff6a78fd2660c640,
            "armor.*",
            local1_1_mff6a78fd2660c640,
            local2_2_mff6a78fd2660c640,
            local3_3_mff6a78fd2660c640,
            local4_4_mff6a78fd2660c640,
            local5_5_mff6a78fd2660c640
         );
         addSingleSlot(arg0_mff6a78fd2660c640, "horse.saddle", 400);
         addSingleSlot(arg0_mff6a78fd2660c640, "horse.chest", 499);
         addSingleSlot(arg0_mff6a78fd2660c640, "player.cursor", 499);
         addSlotRange(arg0_mff6a78fd2660c640, "player.crafting.", 500, 4);
      }
   );
   public static final Codec<SlotRange> CODEC = StringRepresentable.fromValues(() -> SLOTS.toArray(new SlotRange[0]));
   private static final Function<String, SlotRange> NAME_LOOKUP = StringRepresentable.createNameLookup(
      SLOTS.toArray(new SlotRange[0]), arg0_m53042c3b8ffaad32 -> arg0_m53042c3b8ffaad32
   );

   private static void addSlots(List<SlotRange> arg0_me3c68e5aa972074f, String arg1_me3c68e5aa972074f, int... arg2_me3c68e5aa972074f) {
      arg0_me3c68e5aa972074f.add(create(arg1_me3c68e5aa972074f, arg2_me3c68e5aa972074f));
   }

   @Nullable
   public static SlotRange nameToIds(String arg0_m7d18fa3e8c96ab38) {
      return NAME_LOOKUP.apply(arg0_m7d18fa3e8c96ab38);
   }

   private static SlotRange create(String arg0_m1d849615b2234d50, int arg1_m1d849615b2234d50) {
      return SlotRange.of(arg0_m1d849615b2234d50, IntLists.singleton(arg1_m1d849615b2234d50));
   }

   private static void addSingleSlot(List<SlotRange> arg0_mf0859d253a480b61, String arg1_mf0859d253a480b61, int arg2_mf0859d253a480b61) {
      arg0_mf0859d253a480b61.add(create(arg1_mf0859d253a480b61, arg2_mf0859d253a480b61));
   }

   private static SlotRange create(String arg0_m560b1595dfbd0f1d, int... arg1_m560b1595dfbd0f1d) {
      return SlotRange.of(arg0_m560b1595dfbd0f1d, IntList.of(arg1_m560b1595dfbd0f1d));
   }

   public static Stream<String> singleSlotNames() {
      return SLOTS.stream().filter(arg0_m92853b218af35a73 -> arg0_m92853b218af35a73.size() == 1).map(StringRepresentable::getSerializedName);
   }

   private static SlotRange create(String arg0_m9645f2c1c4db374c, IntList arg1_m9645f2c1c4db374c) {
      return SlotRange.of(arg0_m9645f2c1c4db374c, IntLists.unmodifiable(arg1_m9645f2c1c4db374c));
   }

   private static void addSlotRange(
      List<SlotRange> arg0_m633aee6562313332, String arg1_m633aee6562313332, int arg2_m633aee6562313332, int arg3_m633aee6562313332
   ) {
      IntList local4_1_m633aee6562313332 = new IntArrayList(arg3_m633aee6562313332);

      for (int local5_2_m633aee6562313332 = 0; local5_2_m633aee6562313332 < arg3_m633aee6562313332; local5_2_m633aee6562313332++) {
         int local6_3_m633aee6562313332 = arg2_m633aee6562313332 + local5_2_m633aee6562313332;
         arg0_m633aee6562313332.add(create(arg1_m633aee6562313332 + local5_2_m633aee6562313332, local6_3_m633aee6562313332));
         local4_1_m633aee6562313332.add(local6_3_m633aee6562313332);
      }

      arg0_m633aee6562313332.add(create(arg1_m633aee6562313332 + "*", local4_1_m633aee6562313332));
   }

   public static Stream<String> allNames() {
      return SLOTS.stream().map(StringRepresentable::getSerializedName);
   }
}
