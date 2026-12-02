package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.datafix.PackedBitStorage;

public class LeavesFix extends DataFix {
   private static final int NORTH_WEST_MASK = 128;
   private static final int WEST_MASK = 64;
   private static final int SOUTH_WEST_MASK = 32;
   private static final int SOUTH_MASK = 16;
   private static final int SOUTH_EAST_MASK = 8;
   private static final int EAST_MASK = 4;
   private static final int NORTH_EAST_MASK = 2;
   private static final int NORTH_MASK = 1;
   private static final int[][] DIRECTIONS = new int[][]{{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};
   private static final int DECAY_DISTANCE = 7;
   private static final int SIZE_BITS = 12;
   private static final int SIZE = 4096;
   static final Object2IntMap<String> LEAVES = DataFixUtils.make(new Object2IntOpenHashMap<>(), arg0_mfc35b7fe99373f61 -> {
      arg0_mfc35b7fe99373f61.put("minecraft:acacia_leaves", 0);
      arg0_mfc35b7fe99373f61.put("minecraft:birch_leaves", 1);
      arg0_mfc35b7fe99373f61.put("minecraft:dark_oak_leaves", 2);
      arg0_mfc35b7fe99373f61.put("minecraft:jungle_leaves", 3);
      arg0_mfc35b7fe99373f61.put("minecraft:oak_leaves", 4);
      arg0_mfc35b7fe99373f61.put("minecraft:spruce_leaves", 5);
   });
   static final Set<String> LOGS = ImmutableSet.of(
      "minecraft:acacia_bark",
      "minecraft:birch_bark",
      "minecraft:dark_oak_bark",
      "minecraft:jungle_bark",
      "minecraft:oak_bark",
      "minecraft:spruce_bark",
      "minecraft:acacia_log",
      "minecraft:birch_log",
      "minecraft:dark_oak_log",
      "minecraft:jungle_log",
      "minecraft:oak_log",
      "minecraft:spruce_log",
      "minecraft:stripped_acacia_log",
      "minecraft:stripped_birch_log",
      "minecraft:stripped_dark_oak_log",
      "minecraft:stripped_jungle_log",
      "minecraft:stripped_oak_log",
      "minecraft:stripped_spruce_log"
   );

   private int getY(int arg0_m41e80a059e2aceeb) {
      return arg0_m41e80a059e2aceeb >> 8 & 0xFF;
   }

   public static int getIndex(int arg0_m102922be236d72f1, int arg1_m102922be236d72f1, int arg2_m102922be236d72f1) {
      return arg1_m102922be236d72f1 << 8 | arg2_m102922be236d72f1 << 4 | arg0_m102922be236d72f1;
   }

   public static int getSideMask(boolean arg0_ma3e8eb1afb8362fd, boolean arg1_ma3e8eb1afb8362fd, boolean arg2_ma3e8eb1afb8362fd, boolean arg3_ma3e8eb1afb8362fd) {
      int local4_1_ma3e8eb1afb8362fd = 0;
      if (arg2_ma3e8eb1afb8362fd) {
         if (arg1_ma3e8eb1afb8362fd) {
            local4_1_ma3e8eb1afb8362fd |= 2;
         } else if (arg0_ma3e8eb1afb8362fd) {
            local4_1_ma3e8eb1afb8362fd |= 128;
         } else {
            local4_1_ma3e8eb1afb8362fd |= 1;
         }
      } else if (arg3_ma3e8eb1afb8362fd) {
         if (arg0_ma3e8eb1afb8362fd) {
            local4_1_ma3e8eb1afb8362fd |= 32;
         } else if (arg1_ma3e8eb1afb8362fd) {
            local4_1_ma3e8eb1afb8362fd |= 8;
         } else {
            local4_1_ma3e8eb1afb8362fd |= 16;
         }
      } else if (arg1_ma3e8eb1afb8362fd) {
         local4_1_ma3e8eb1afb8362fd |= 4;
      } else if (arg0_ma3e8eb1afb8362fd) {
         local4_1_ma3e8eb1afb8362fd |= 64;
      }

      return local4_1_ma3e8eb1afb8362fd;
   }

   private int getZ(int arg0_m8468bb5e50dac5ad) {
      return arg0_m8468bb5e50dac5ad >> 4 & 15;
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m7741ba496397f0c8 = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_m7741ba496397f0c8 = local1_1_m7741ba496397f0c8.findField("Level");
      OpticFinder<?> local3_3_m7741ba496397f0c8 = local2_2_m7741ba496397f0c8.type().findField("Sections");
      Type<?> local4_4_m7741ba496397f0c8 = local3_3_m7741ba496397f0c8.type();
      if (!(local4_4_m7741ba496397f0c8 instanceof ListType)) {
         throw new IllegalStateException("Expecting sections to be a list.");
      }

      Type<?> local5_6_m7741ba496397f0c8 = ((ListType)local4_4_m7741ba496397f0c8).getElement();
      OpticFinder<?> local6_7_m7741ba496397f0c8 = DSL.typeFinder(local5_6_m7741ba496397f0c8);
      return this.fixTypeEverywhereTyped(
         "Leaves fix",
         local1_1_m7741ba496397f0c8,
         arg3_m7c7e6542d384c63a -> arg3_m7c7e6542d384c63a.updateTyped(
            local2_2_m7741ba496397f0c8,
            arg2_mb862a141f20e4001 -> {
               int[] local4_1_mb862a141f20e4001 = new int[]{0};
               Typed<?> local5_2_mb862a141f20e4001 = arg2_mb862a141f20e4001.updateTyped(
                  local3_3_m7741ba496397f0c8,
                  arg2_m7eae25bb4671ae29 -> {
                     Int2ObjectMap<LeavesFix.LeavesSection> local4_1_m7eae25bb4671ae29 = new Int2ObjectOpenHashMap<>(
                        arg2_m7eae25bb4671ae29.getAllTyped(local6_7_m7741ba496397f0c8)
                           .stream()
                           .map(arg0_mf494e43caa2beda2 -> new LeavesFix.LeavesSection((Typed<?>)arg0_mf494e43caa2beda2, this.getInputSchema()))
                           .collect(Collectors.toMap(LeavesFix.Section::getIndex, arg0_m37e3e402f6c51e0d -> (LeavesFix.LeavesSection)arg0_m37e3e402f6c51e0d))
                     );
                     if (local4_1_m7eae25bb4671ae29.values().stream().allMatch(LeavesFix.Section::isSkippable)) {
                        return arg2_m7eae25bb4671ae29;
                     }

                     List<IntSet> local5_3_m7eae25bb4671ae29 = Lists.newArrayList();

                     for (int local6_4_m7eae25bb4671ae29 = 0; local6_4_m7eae25bb4671ae29 < 7; local6_4_m7eae25bb4671ae29++) {
                        local5_3_m7eae25bb4671ae29.add(new IntOpenHashSet());
                     }

                     for (LeavesFix.LeavesSection local7_7_m7eae25bb4671ae29 : local4_1_m7eae25bb4671ae29.values()) {
                        if (!local7_7_m7eae25bb4671ae29.isSkippable()) {
                           for (int local8_8_m7eae25bb4671ae29 = 0; local8_8_m7eae25bb4671ae29 < 4096; local8_8_m7eae25bb4671ae29++) {
                              int local9_9_m7eae25bb4671ae29 = local7_7_m7eae25bb4671ae29.getBlock(local8_8_m7eae25bb4671ae29);
                              if (local7_7_m7eae25bb4671ae29.isLog(local9_9_m7eae25bb4671ae29)) {
                                 local5_3_m7eae25bb4671ae29.get(0).add(local7_7_m7eae25bb4671ae29.getIndex() << 12 | local8_8_m7eae25bb4671ae29);
                              } else if (local7_7_m7eae25bb4671ae29.isLeaf(local9_9_m7eae25bb4671ae29)) {
                                 int local10_11_m7eae25bb4671ae29 = this.getX(local8_8_m7eae25bb4671ae29);
                                 int local11_12_m7eae25bb4671ae29 = this.getZ(local8_8_m7eae25bb4671ae29);
                                 local4_1_mb862a141f20e4001[0] |= getSideMask(
                                    local10_11_m7eae25bb4671ae29 == 0,
                                    local10_11_m7eae25bb4671ae29 == 15,
                                    local11_12_m7eae25bb4671ae29 == 0,
                                    local11_12_m7eae25bb4671ae29 == 15
                                 );
                              }
                           }
                        }
                     }

                     for (int local6_24_m7eae25bb4671ae29 = 1; local6_24_m7eae25bb4671ae29 < 7; local6_24_m7eae25bb4671ae29++) {
                        IntSet local7_25_m7eae25bb4671ae29 = local5_3_m7eae25bb4671ae29.get(local6_24_m7eae25bb4671ae29 - 1);
                        IntSet local8_26_m7eae25bb4671ae29 = local5_3_m7eae25bb4671ae29.get(local6_24_m7eae25bb4671ae29);
                        IntIterator local9_27_m7eae25bb4671ae29 = local7_25_m7eae25bb4671ae29.iterator();

                        while (local9_27_m7eae25bb4671ae29.hasNext()) {
                           int local10_28_m7eae25bb4671ae29 = local9_27_m7eae25bb4671ae29.nextInt();
                           int local11_29_m7eae25bb4671ae29 = this.getX(local10_28_m7eae25bb4671ae29);
                           int local12_30_m7eae25bb4671ae29 = this.getY(local10_28_m7eae25bb4671ae29);
                           int local13_31_m7eae25bb4671ae29 = this.getZ(local10_28_m7eae25bb4671ae29);

                           for (int[] local17_33_m7eae25bb4671ae29 : DIRECTIONS) {
                              int local18_34_m7eae25bb4671ae29 = local11_29_m7eae25bb4671ae29 + local17_33_m7eae25bb4671ae29[0];
                              int local19_35_m7eae25bb4671ae29 = local12_30_m7eae25bb4671ae29 + local17_33_m7eae25bb4671ae29[1];
                              int local20_36_m7eae25bb4671ae29 = local13_31_m7eae25bb4671ae29 + local17_33_m7eae25bb4671ae29[2];
                              if (local18_34_m7eae25bb4671ae29 >= 0
                                 && local18_34_m7eae25bb4671ae29 <= 15
                                 && local20_36_m7eae25bb4671ae29 >= 0
                                 && local20_36_m7eae25bb4671ae29 <= 15
                                 && local19_35_m7eae25bb4671ae29 >= 0
                                 && local19_35_m7eae25bb4671ae29 <= 255) {
                                 LeavesFix.LeavesSection local21_37_m7eae25bb4671ae29 = local4_1_m7eae25bb4671ae29.get(local19_35_m7eae25bb4671ae29 >> 4);
                                 if (local21_37_m7eae25bb4671ae29 != null && !local21_37_m7eae25bb4671ae29.isSkippable()) {
                                    int local22_38_m7eae25bb4671ae29 = getIndex(
                                       local18_34_m7eae25bb4671ae29, local19_35_m7eae25bb4671ae29 & 15, local20_36_m7eae25bb4671ae29
                                    );
                                    int local23_39_m7eae25bb4671ae29 = local21_37_m7eae25bb4671ae29.getBlock(local22_38_m7eae25bb4671ae29);
                                    if (local21_37_m7eae25bb4671ae29.isLeaf(local23_39_m7eae25bb4671ae29)) {
                                       int local24_40_m7eae25bb4671ae29 = local21_37_m7eae25bb4671ae29.getDistance(local23_39_m7eae25bb4671ae29);
                                       if (local24_40_m7eae25bb4671ae29 > local6_24_m7eae25bb4671ae29) {
                                          local21_37_m7eae25bb4671ae29.setDistance(
                                             local22_38_m7eae25bb4671ae29, local23_39_m7eae25bb4671ae29, local6_24_m7eae25bb4671ae29
                                          );
                                          local8_26_m7eae25bb4671ae29.add(
                                             getIndex(local18_34_m7eae25bb4671ae29, local19_35_m7eae25bb4671ae29, local20_36_m7eae25bb4671ae29)
                                          );
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }

                     return arg2_m7eae25bb4671ae29.updateTyped(
                        local6_7_m7741ba496397f0c8,
                        arg1_medbc52ed376108c7 -> local4_1_m7eae25bb4671ae29.get(arg1_medbc52ed376108c7.get(DSL.remainderFinder()).get("Y").asInt(0))
                           .write(arg1_medbc52ed376108c7)
                     );
                  }
               );
               if (local4_1_mb862a141f20e4001[0] != 0) {
                  local5_2_mb862a141f20e4001 = local5_2_mb862a141f20e4001.update(
                     DSL.remainderFinder(),
                     arg1_mf65491fcf2a86580 -> {
                        Dynamic<?> local2_1_mf65491fcf2a86580 = DataFixUtils.orElse(
                           arg1_mf65491fcf2a86580.get("UpgradeData").result(), arg1_mf65491fcf2a86580.emptyMap()
                        );
                        return arg1_mf65491fcf2a86580.set(
                           "UpgradeData",
                           local2_1_mf65491fcf2a86580.set(
                              "Sides",
                              arg1_mf65491fcf2a86580.createByte((byte)(local2_1_mf65491fcf2a86580.get("Sides").asByte((byte)0) | local4_1_mb862a141f20e4001[0]))
                           )
                        );
                     }
                  );
               }

               return local5_2_mb862a141f20e4001;
            }
         )
      );
   }

   public LeavesFix(Schema arg0_m80be8bc1d11a297c, boolean arg1_m80be8bc1d11a297c) {
      super(arg0_m80be8bc1d11a297c, arg1_m80be8bc1d11a297c);
   }

   private int getX(int arg0_m5a4bc0a2c9498762) {
      return arg0_m5a4bc0a2c9498762 & 15;
   }

   public static final class LeavesSection extends LeavesFix.Section {
      private static final String PERSISTENT = "persistent";
      private static final String DECAYABLE = "decayable";
      private static final String DISTANCE = "distance";
      @Nullable
      private IntSet leaveIds;
      @Nullable
      private IntSet logIds;
      @Nullable
      private Int2IntMap stateToIdMap;

      @Override
      protected boolean skippable() {
         this.leaveIds = new IntOpenHashSet();
         this.logIds = new IntOpenHashSet();
         this.stateToIdMap = new Int2IntOpenHashMap();

         for (int local1_1_m1bcd23368f38dfad = 0; local1_1_m1bcd23368f38dfad < this.palette.size(); local1_1_m1bcd23368f38dfad++) {
            Dynamic<?> local2_2_m1bcd23368f38dfad = this.palette.get(local1_1_m1bcd23368f38dfad);
            String local3_3_m1bcd23368f38dfad = local2_2_m1bcd23368f38dfad.get("Name").asString("");
            if (LeavesFix.LEAVES.containsKey(local3_3_m1bcd23368f38dfad)) {
               boolean local4_4_m1bcd23368f38dfad = Objects.equals(local2_2_m1bcd23368f38dfad.get("Properties").get("decayable").asString(""), "false");
               this.leaveIds.add(local1_1_m1bcd23368f38dfad);
               this.stateToIdMap.put(this.getStateId(local3_3_m1bcd23368f38dfad, local4_4_m1bcd23368f38dfad, 7), local1_1_m1bcd23368f38dfad);
               this.palette
                  .set(local1_1_m1bcd23368f38dfad, this.makeLeafTag(local2_2_m1bcd23368f38dfad, local3_3_m1bcd23368f38dfad, local4_4_m1bcd23368f38dfad, 7));
            }

            if (LeavesFix.LOGS.contains(local3_3_m1bcd23368f38dfad)) {
               this.logIds.add(local1_1_m1bcd23368f38dfad);
            }
         }

         return this.leaveIds.isEmpty() && this.logIds.isEmpty();
      }

      public boolean isLog(int arg0_m452f0e41dffbc5aa) {
         return this.logIds.contains(arg0_m452f0e41dffbc5aa);
      }

      public boolean isLeaf(int arg0_m44cf2d335b9a70cd) {
         return this.leaveIds.contains(arg0_m44cf2d335b9a70cd);
      }

      int getDistance(int arg0_mddb88b9484d28065) {
         return this.isLog(arg0_mddb88b9484d28065)
            ? 0
            : Integer.parseInt(this.palette.get(arg0_mddb88b9484d28065).get("Properties").get("distance").asString(""));
      }

      public LeavesSection(Typed<?> arg0_m7eaa97bfce72139b, Schema arg1_m7eaa97bfce72139b) {
         super(arg0_m7eaa97bfce72139b, arg1_m7eaa97bfce72139b);
      }

      void setDistance(int arg0_m8d674c03876ea63d, int arg1_m8d674c03876ea63d, int arg2_m8d674c03876ea63d) {
         Dynamic<?> local4_1_m8d674c03876ea63d = this.palette.get(arg1_m8d674c03876ea63d);
         String local5_2_m8d674c03876ea63d = local4_1_m8d674c03876ea63d.get("Name").asString("");
         boolean local6_3_m8d674c03876ea63d = Objects.equals(local4_1_m8d674c03876ea63d.get("Properties").get("persistent").asString(""), "true");
         int local7_4_m8d674c03876ea63d = this.getStateId(local5_2_m8d674c03876ea63d, local6_3_m8d674c03876ea63d, arg2_m8d674c03876ea63d);
         if (!this.stateToIdMap.containsKey(local7_4_m8d674c03876ea63d)) {
            int local8_5_m8d674c03876ea63d = this.palette.size();
            this.leaveIds.add(local8_5_m8d674c03876ea63d);
            this.stateToIdMap.put(local7_4_m8d674c03876ea63d, local8_5_m8d674c03876ea63d);
            this.palette.add(this.makeLeafTag(local4_1_m8d674c03876ea63d, local5_2_m8d674c03876ea63d, local6_3_m8d674c03876ea63d, arg2_m8d674c03876ea63d));
         }

         int local8_7_m8d674c03876ea63d = this.stateToIdMap.get(local7_4_m8d674c03876ea63d);
         if (1 << this.storage.getBits() <= local8_7_m8d674c03876ea63d) {
            PackedBitStorage local9_8_m8d674c03876ea63d = new PackedBitStorage(this.storage.getBits() + 1, 4096);

            for (int local10_9_m8d674c03876ea63d = 0; local10_9_m8d674c03876ea63d < 4096; local10_9_m8d674c03876ea63d++) {
               local9_8_m8d674c03876ea63d.set(local10_9_m8d674c03876ea63d, this.storage.get(local10_9_m8d674c03876ea63d));
            }

            this.storage = local9_8_m8d674c03876ea63d;
         }

         this.storage.set(arg0_m8d674c03876ea63d, local8_7_m8d674c03876ea63d);
      }

      private Dynamic<?> makeLeafTag(
         Dynamic<?> arg0_m82993e5bbd43b824, String arg1_m82993e5bbd43b824, boolean arg2_m82993e5bbd43b824, int arg3_m82993e5bbd43b824
      ) {
         Dynamic<?> local5_1_m82993e5bbd43b824 = arg0_m82993e5bbd43b824.emptyMap();
         local5_1_m82993e5bbd43b824 = local5_1_m82993e5bbd43b824.set(
            "persistent", local5_1_m82993e5bbd43b824.createString(arg2_m82993e5bbd43b824 ? "true" : "false")
         );
         local5_1_m82993e5bbd43b824 = local5_1_m82993e5bbd43b824.set(
            "distance", local5_1_m82993e5bbd43b824.createString(Integer.toString(arg3_m82993e5bbd43b824))
         );
         Dynamic<?> local6_4_m82993e5bbd43b824 = arg0_m82993e5bbd43b824.emptyMap();
         local6_4_m82993e5bbd43b824 = local6_4_m82993e5bbd43b824.set("Properties", local5_1_m82993e5bbd43b824);
         return local6_4_m82993e5bbd43b824.set("Name", local6_4_m82993e5bbd43b824.createString(arg1_m82993e5bbd43b824));
      }
   }

   public abstract static class Section {
      protected static final String BLOCK_STATES_TAG = "BlockStates";
      protected static final String NAME_TAG = "Name";
      protected static final String PROPERTIES_TAG = "Properties";
      private final Type<Pair<String, Dynamic<?>>> blockStateType = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
      protected final OpticFinder<List<Pair<String, Dynamic<?>>>> paletteFinder = DSL.fieldFinder("Palette", DSL.list(this.blockStateType));
      protected final List<Dynamic<?>> palette;
      protected final int index;
      @Nullable
      protected PackedBitStorage storage;

      public Typed<?> write(Typed<?> arg0_maa83be024dd9814d) {
         return this.isSkippable()
            ? arg0_maa83be024dd9814d
            : arg0_maa83be024dd9814d.update(
                  DSL.remainderFinder(),
                  arg0_mf83fbee019f29089 -> arg0_mf83fbee019f29089.set(
                     "BlockStates", arg0_mf83fbee019f29089.createLongList(Arrays.stream(this.storage.getRaw()))
                  )
               )
               .set(
                  this.paletteFinder,
                  this.palette
                     .stream()
                     .map(arg0_mc48d9a8d52be7824 -> Pair.<String, Dynamic<?>>of(References.BLOCK_STATE.typeName(), arg0_mc48d9a8d52be7824))
                     .collect(Collectors.toList())
               );
      }

      protected abstract boolean skippable();

      public int getBlock(int arg0_m3f4736a56ce749a8) {
         return this.storage.get(arg0_m3f4736a56ce749a8);
      }

      int getIndex() {
         return this.index;
      }

      public boolean isSkippable() {
         return this.storage == null;
      }

      protected int getStateId(String arg0_m464255f28b89af05, boolean arg1_m464255f28b89af05, int arg2_m464255f28b89af05) {
         return LeavesFix.LEAVES.get(arg0_m464255f28b89af05) << 5 | (arg1_m464255f28b89af05 ? 16 : 0) | arg2_m464255f28b89af05;
      }

      public Section(Typed<?> arg0_m404cd2e1a7b89e62, Schema arg1_m404cd2e1a7b89e62) {
         if (!Objects.equals(arg1_m404cd2e1a7b89e62.getType(References.BLOCK_STATE), this.blockStateType)) {
            throw new IllegalStateException("Block state type is not what was expected.");
         }

         Optional<List<Pair<String, Dynamic<?>>>> local3_2_m404cd2e1a7b89e62 = arg0_m404cd2e1a7b89e62.getOptional(this.paletteFinder);
         this.palette = local3_2_m404cd2e1a7b89e62.<List>map(
               arg0_m5e760971183cd8db -> arg0_m5e760971183cd8db.stream().map(Pair::getSecond).collect(Collectors.toList())
            )
            .orElse(ImmutableList.of());
         Dynamic<?> local4_3_m404cd2e1a7b89e62 = arg0_m404cd2e1a7b89e62.get(DSL.remainderFinder());
         this.index = local4_3_m404cd2e1a7b89e62.get("Y").asInt(0);
         this.readStorage(local4_3_m404cd2e1a7b89e62);
      }

      protected void readStorage(Dynamic<?> arg0_m23603430dbfa1a09) {
         if (this.skippable()) {
            this.storage = null;
         } else {
            long[] local2_2_m23603430dbfa1a09 = arg0_m23603430dbfa1a09.get("BlockStates").asLongStream().toArray();
            int local3_3_m23603430dbfa1a09 = Math.max(4, DataFixUtils.ceillog2(this.palette.size()));
            this.storage = new PackedBitStorage(local3_3_m23603430dbfa1a09, 4096, local2_2_m23603430dbfa1a09);
         }
      }
   }
}
