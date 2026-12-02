package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.ticks.SavedTick;
import org.slf4j.Logger;

public class UpgradeData {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final UpgradeData EMPTY = new UpgradeData(EmptyBlockGetter.INSTANCE);
   private static final String TAG_INDICES = "Indices";
   private static final Direction8[] DIRECTIONS = Direction8.values();
   private final EnumSet<Direction8> sides = EnumSet.noneOf(Direction8.class);
   private final List<SavedTick<Block>> neighborBlockTicks = Lists.newArrayList();
   private final List<SavedTick<Fluid>> neighborFluidTicks = Lists.newArrayList();
   private final int[][] index;
   static final Map<Block, UpgradeData.BlockFixer> MAP = new IdentityHashMap<>();
   static final Set<UpgradeData.BlockFixer> CHUNKY_FIXERS = Sets.newHashSet();

   private static void upgradeSides(LevelChunk arg0_m9c22d4c7e5e6be7c, Direction8 arg1_m9c22d4c7e5e6be7c) {
      Level local2_1_m9c22d4c7e5e6be7c = arg0_m9c22d4c7e5e6be7c.getLevel();
      if (arg0_m9c22d4c7e5e6be7c.getUpgradeData().sides.remove(arg1_m9c22d4c7e5e6be7c)) {
         Set<Direction> local3_2_m9c22d4c7e5e6be7c = arg1_m9c22d4c7e5e6be7c.getDirections();
         int local4_3_m9c22d4c7e5e6be7c = 0;
         int local5_4_m9c22d4c7e5e6be7c = 15;
         boolean local6_5_m9c22d4c7e5e6be7c = local3_2_m9c22d4c7e5e6be7c.contains(Direction.EAST);
         boolean local7_6_m9c22d4c7e5e6be7c = local3_2_m9c22d4c7e5e6be7c.contains(Direction.WEST);
         boolean local8_7_m9c22d4c7e5e6be7c = local3_2_m9c22d4c7e5e6be7c.contains(Direction.SOUTH);
         boolean local9_8_m9c22d4c7e5e6be7c = local3_2_m9c22d4c7e5e6be7c.contains(Direction.NORTH);
         boolean local10_11_m9c22d4c7e5e6be7c = local3_2_m9c22d4c7e5e6be7c.size() == 1;
         ChunkPos local11_12_m9c22d4c7e5e6be7c = arg0_m9c22d4c7e5e6be7c.getPos();
         int local12_17_m9c22d4c7e5e6be7c = local11_12_m9c22d4c7e5e6be7c.getMinBlockX()
            + (!local10_11_m9c22d4c7e5e6be7c || !local9_8_m9c22d4c7e5e6be7c && !local8_7_m9c22d4c7e5e6be7c ? (local7_6_m9c22d4c7e5e6be7c ? 0 : 15) : 1);
         int local13_22_m9c22d4c7e5e6be7c = local11_12_m9c22d4c7e5e6be7c.getMinBlockX()
            + (!local10_11_m9c22d4c7e5e6be7c || !local9_8_m9c22d4c7e5e6be7c && !local8_7_m9c22d4c7e5e6be7c ? (local7_6_m9c22d4c7e5e6be7c ? 0 : 15) : 14);
         int local14_27_m9c22d4c7e5e6be7c = local11_12_m9c22d4c7e5e6be7c.getMinBlockZ()
            + (!local10_11_m9c22d4c7e5e6be7c || !local6_5_m9c22d4c7e5e6be7c && !local7_6_m9c22d4c7e5e6be7c ? (local9_8_m9c22d4c7e5e6be7c ? 0 : 15) : 1);
         int local15_32_m9c22d4c7e5e6be7c = local11_12_m9c22d4c7e5e6be7c.getMinBlockZ()
            + (!local10_11_m9c22d4c7e5e6be7c || !local6_5_m9c22d4c7e5e6be7c && !local7_6_m9c22d4c7e5e6be7c ? (local9_8_m9c22d4c7e5e6be7c ? 0 : 15) : 14);
         Direction[] local16_33_m9c22d4c7e5e6be7c = Direction.values();
         BlockPos.MutableBlockPos local17_34_m9c22d4c7e5e6be7c = new BlockPos.MutableBlockPos();

         for (BlockPos local19_36_m9c22d4c7e5e6be7c : BlockPos.betweenClosed(
            local12_17_m9c22d4c7e5e6be7c,
            local2_1_m9c22d4c7e5e6be7c.getMinY(),
            local14_27_m9c22d4c7e5e6be7c,
            local13_22_m9c22d4c7e5e6be7c,
            local2_1_m9c22d4c7e5e6be7c.getMaxY(),
            local15_32_m9c22d4c7e5e6be7c
         )) {
            BlockState local20_37_m9c22d4c7e5e6be7c = local2_1_m9c22d4c7e5e6be7c.getBlockState(local19_36_m9c22d4c7e5e6be7c);
            BlockState local21_38_m9c22d4c7e5e6be7c = local20_37_m9c22d4c7e5e6be7c;

            for (Direction local25_40_m9c22d4c7e5e6be7c : local16_33_m9c22d4c7e5e6be7c) {
               local17_34_m9c22d4c7e5e6be7c.setWithOffset(local19_36_m9c22d4c7e5e6be7c, local25_40_m9c22d4c7e5e6be7c);
               local21_38_m9c22d4c7e5e6be7c = updateState(
                  local21_38_m9c22d4c7e5e6be7c,
                  local25_40_m9c22d4c7e5e6be7c,
                  local2_1_m9c22d4c7e5e6be7c,
                  local19_36_m9c22d4c7e5e6be7c,
                  local17_34_m9c22d4c7e5e6be7c
               );
            }

            Block.updateOrDestroy(local20_37_m9c22d4c7e5e6be7c, local21_38_m9c22d4c7e5e6be7c, local2_1_m9c22d4c7e5e6be7c, local19_36_m9c22d4c7e5e6be7c, 18);
         }
      }
   }

   public UpgradeData copy() {
      return this == EMPTY ? EMPTY : new UpgradeData(this);
   }

   public UpgradeData(CompoundTag arg0_ma585fed324ae4a10, LevelHeightAccessor arg1_ma585fed324ae4a10) {
      this(arg1_ma585fed324ae4a10);
      if (arg0_ma585fed324ae4a10.contains("Indices", 10)) {
         CompoundTag local3_1_ma585fed324ae4a10 = arg0_ma585fed324ae4a10.getCompound("Indices");

         for (int local4_2_ma585fed324ae4a10 = 0; local4_2_ma585fed324ae4a10 < this.index.length; local4_2_ma585fed324ae4a10++) {
            String local5_3_ma585fed324ae4a10 = String.valueOf(local4_2_ma585fed324ae4a10);
            if (local3_1_ma585fed324ae4a10.contains(local5_3_ma585fed324ae4a10, 11)) {
               this.index[local4_2_ma585fed324ae4a10] = local3_1_ma585fed324ae4a10.getIntArray(local5_3_ma585fed324ae4a10);
            }
         }
      }

      int local3_6_ma585fed324ae4a10 = arg0_ma585fed324ae4a10.getInt("Sides");

      for (Direction8 local7_8_ma585fed324ae4a10 : Direction8.values()) {
         if ((local3_6_ma585fed324ae4a10 & 1 << local7_8_ma585fed324ae4a10.ordinal()) != 0) {
            this.sides.add(local7_8_ma585fed324ae4a10);
         }
      }

      loadTicks(
         arg0_ma585fed324ae4a10,
         "neighbor_block_ticks",
         arg0_mee20b29efaae2081 -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(arg0_mee20b29efaae2081)).or(() -> Optional.of(Blocks.AIR)),
         this.neighborBlockTicks
      );
      loadTicks(
         arg0_ma585fed324ae4a10,
         "neighbor_fluid_ticks",
         arg0_m279a7ba954abbb58 -> BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(arg0_m279a7ba954abbb58)).or(() -> Optional.of(Fluids.EMPTY)),
         this.neighborFluidTicks
      );
   }

   public void upgrade(LevelChunk arg0_mb234bcae70894b38) {
      this.upgradeInside(arg0_mb234bcae70894b38);

      for (Direction8 local5_2_mb234bcae70894b38 : DIRECTIONS) {
         upgradeSides(arg0_mb234bcae70894b38, local5_2_mb234bcae70894b38);
      }

      Level local2_5_mb234bcae70894b38 = arg0_mb234bcae70894b38.getLevel();
      this.neighborBlockTicks
         .forEach(
            arg1_m099dd16a72df6a12 -> {
               Block local2_3_m099dd16a72df6a12 = arg1_m099dd16a72df6a12.type() == Blocks.AIR
                  ? local2_5_mb234bcae70894b38.getBlockState(arg1_m099dd16a72df6a12.pos()).getBlock()
                  : arg1_m099dd16a72df6a12.type();
               local2_5_mb234bcae70894b38.scheduleTick(
                  arg1_m099dd16a72df6a12.pos(), local2_3_m099dd16a72df6a12, arg1_m099dd16a72df6a12.delay(), arg1_m099dd16a72df6a12.priority()
               );
            }
         );
      this.neighborFluidTicks
         .forEach(
            arg1_maa0e43ef72d00fc7 -> {
               Fluid local2_3_maa0e43ef72d00fc7 = arg1_maa0e43ef72d00fc7.type() == Fluids.EMPTY
                  ? local2_5_mb234bcae70894b38.getFluidState(arg1_maa0e43ef72d00fc7.pos()).getType()
                  : arg1_maa0e43ef72d00fc7.type();
               local2_5_mb234bcae70894b38.scheduleTick(
                  arg1_maa0e43ef72d00fc7.pos(), local2_3_maa0e43ef72d00fc7, arg1_maa0e43ef72d00fc7.delay(), arg1_maa0e43ef72d00fc7.priority()
               );
            }
         );
      CHUNKY_FIXERS.forEach(arg1_maae8ede6dbe3d50d -> arg1_maae8ede6dbe3d50d.processChunk(local2_5_mb234bcae70894b38));
   }

   private UpgradeData(UpgradeData arg0_m15e8c7d8b0f9b28c) {
      this.sides.addAll(arg0_m15e8c7d8b0f9b28c.sides);
      this.neighborBlockTicks.addAll(arg0_m15e8c7d8b0f9b28c.neighborBlockTicks);
      this.neighborFluidTicks.addAll(arg0_m15e8c7d8b0f9b28c.neighborFluidTicks);
      this.index = new int[arg0_m15e8c7d8b0f9b28c.index.length][];

      for (int local2_1_m15e8c7d8b0f9b28c = 0; local2_1_m15e8c7d8b0f9b28c < arg0_m15e8c7d8b0f9b28c.index.length; local2_1_m15e8c7d8b0f9b28c++) {
         int[] local3_2_m15e8c7d8b0f9b28c = arg0_m15e8c7d8b0f9b28c.index[local2_1_m15e8c7d8b0f9b28c];
         this.index[local2_1_m15e8c7d8b0f9b28c] = local3_2_m15e8c7d8b0f9b28c != null ? IntArrays.copy(local3_2_m15e8c7d8b0f9b28c) : null;
      }
   }

   private void upgradeInside(LevelChunk arg0_m69fbd851fd005117) {
      BlockPos.MutableBlockPos local2_1_m69fbd851fd005117 = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos local3_2_m69fbd851fd005117 = new BlockPos.MutableBlockPos();
      ChunkPos local4_3_m69fbd851fd005117 = arg0_m69fbd851fd005117.getPos();
      LevelAccessor local5_4_m69fbd851fd005117 = arg0_m69fbd851fd005117.getLevel();

      for (int local6_5_m69fbd851fd005117 = 0; local6_5_m69fbd851fd005117 < this.index.length; local6_5_m69fbd851fd005117++) {
         LevelChunkSection local7_6_m69fbd851fd005117 = arg0_m69fbd851fd005117.getSection(local6_5_m69fbd851fd005117);
         int[] local8_7_m69fbd851fd005117 = this.index[local6_5_m69fbd851fd005117];
         this.index[local6_5_m69fbd851fd005117] = null;
         if (local8_7_m69fbd851fd005117 != null && local8_7_m69fbd851fd005117.length > 0) {
            Direction[] local9_8_m69fbd851fd005117 = Direction.values();
            PalettedContainer<BlockState> local10_9_m69fbd851fd005117 = local7_6_m69fbd851fd005117.getStates();
            int local11_10_m69fbd851fd005117 = arg0_m69fbd851fd005117.getSectionYFromSectionIndex(local6_5_m69fbd851fd005117);
            int local12_11_m69fbd851fd005117 = SectionPos.sectionToBlockCoord(local11_10_m69fbd851fd005117);

            for (int local16_13_m69fbd851fd005117 : local8_7_m69fbd851fd005117) {
               int local17_14_m69fbd851fd005117 = local16_13_m69fbd851fd005117 & 15;
               int local18_15_m69fbd851fd005117 = local16_13_m69fbd851fd005117 >> 8 & 15;
               int local19_16_m69fbd851fd005117 = local16_13_m69fbd851fd005117 >> 4 & 15;
               local2_1_m69fbd851fd005117.set(
                  local4_3_m69fbd851fd005117.getMinBlockX() + local17_14_m69fbd851fd005117,
                  local12_11_m69fbd851fd005117 + local18_15_m69fbd851fd005117,
                  local4_3_m69fbd851fd005117.getMinBlockZ() + local19_16_m69fbd851fd005117
               );
               BlockState local20_17_m69fbd851fd005117 = local10_9_m69fbd851fd005117.get(local16_13_m69fbd851fd005117);
               BlockState local21_18_m69fbd851fd005117 = local20_17_m69fbd851fd005117;

               for (Direction local25_20_m69fbd851fd005117 : local9_8_m69fbd851fd005117) {
                  local3_2_m69fbd851fd005117.setWithOffset(local2_1_m69fbd851fd005117, local25_20_m69fbd851fd005117);
                  if (SectionPos.blockToSectionCoord(local2_1_m69fbd851fd005117.getX()) == local4_3_m69fbd851fd005117.x
                     && SectionPos.blockToSectionCoord(local2_1_m69fbd851fd005117.getZ()) == local4_3_m69fbd851fd005117.z) {
                     local21_18_m69fbd851fd005117 = updateState(
                        local21_18_m69fbd851fd005117,
                        local25_20_m69fbd851fd005117,
                        local5_4_m69fbd851fd005117,
                        local2_1_m69fbd851fd005117,
                        local3_2_m69fbd851fd005117
                     );
                  }
               }

               Block.updateOrDestroy(local20_17_m69fbd851fd005117, local21_18_m69fbd851fd005117, local5_4_m69fbd851fd005117, local2_1_m69fbd851fd005117, 18);
            }
         }
      }

      for (int local6_26_m69fbd851fd005117 = 0; local6_26_m69fbd851fd005117 < this.index.length; local6_26_m69fbd851fd005117++) {
         if (this.index[local6_26_m69fbd851fd005117] != null) {
            LOGGER.warn(
               "Discarding update data for section {} for chunk ({} {})",
               local5_4_m69fbd851fd005117.getSectionYFromSectionIndex(local6_26_m69fbd851fd005117),
               local4_3_m69fbd851fd005117.x,
               local4_3_m69fbd851fd005117.z
            );
         }

         this.index[local6_26_m69fbd851fd005117] = null;
      }
   }

   private static <T> void loadTicks(
      CompoundTag arg0_mae95c7bf924430ff,
      String arg1_mae95c7bf924430ff,
      Function<String, Optional<T>> arg2_mae95c7bf924430ff,
      List<SavedTick<T>> arg3_mae95c7bf924430ff
   ) {
      if (arg0_mae95c7bf924430ff.contains(arg1_mae95c7bf924430ff, 9)) {
         for (Tag local5_2_mae95c7bf924430ff : arg0_mae95c7bf924430ff.getList(arg1_mae95c7bf924430ff, 10)) {
            SavedTick.loadTick((CompoundTag)local5_2_mae95c7bf924430ff, arg2_mae95c7bf924430ff).ifPresent(arg3_mae95c7bf924430ff::add);
         }
      }
   }

   private static BlockState updateState(
      BlockState arg0_m5060c7ff00d1617b,
      Direction arg1_m5060c7ff00d1617b,
      LevelAccessor arg2_m5060c7ff00d1617b,
      BlockPos arg3_m5060c7ff00d1617b,
      BlockPos arg4_m5060c7ff00d1617b
   ) {
      return MAP.getOrDefault(arg0_m5060c7ff00d1617b.getBlock(), UpgradeData.BlockFixers.DEFAULT)
         .updateShape(
            arg0_m5060c7ff00d1617b,
            arg1_m5060c7ff00d1617b,
            arg2_m5060c7ff00d1617b.getBlockState(arg4_m5060c7ff00d1617b),
            arg2_m5060c7ff00d1617b,
            arg3_m5060c7ff00d1617b,
            arg4_m5060c7ff00d1617b
         );
   }

   public CompoundTag write() {
      CompoundTag local1_1_m7cddfdb72f8c817a = new CompoundTag();
      CompoundTag local2_2_m7cddfdb72f8c817a = new CompoundTag();

      for (int local3_3_m7cddfdb72f8c817a = 0; local3_3_m7cddfdb72f8c817a < this.index.length; local3_3_m7cddfdb72f8c817a++) {
         String local4_4_m7cddfdb72f8c817a = String.valueOf(local3_3_m7cddfdb72f8c817a);
         if (this.index[local3_3_m7cddfdb72f8c817a] != null && this.index[local3_3_m7cddfdb72f8c817a].length != 0) {
            local2_2_m7cddfdb72f8c817a.putIntArray(local4_4_m7cddfdb72f8c817a, this.index[local3_3_m7cddfdb72f8c817a]);
         }
      }

      if (!local2_2_m7cddfdb72f8c817a.isEmpty()) {
         local1_1_m7cddfdb72f8c817a.put("Indices", local2_2_m7cddfdb72f8c817a);
      }

      int local3_8_m7cddfdb72f8c817a = 0;

      for (Direction8 local5_10_m7cddfdb72f8c817a : this.sides) {
         local3_8_m7cddfdb72f8c817a |= 1 << local5_10_m7cddfdb72f8c817a.ordinal();
      }

      local1_1_m7cddfdb72f8c817a.putByte("Sides", (byte)local3_8_m7cddfdb72f8c817a);
      if (!this.neighborBlockTicks.isEmpty()) {
         ListTag local4_13_m7cddfdb72f8c817a = new ListTag();
         this.neighborBlockTicks
            .forEach(
               arg1_m11b0898298754625 -> local4_13_m7cddfdb72f8c817a.add(
                  arg1_m11b0898298754625.save(arg0_mb0e926b57529e28f -> BuiltInRegistries.BLOCK.getKey(arg0_mb0e926b57529e28f).toString())
               )
            );
         local1_1_m7cddfdb72f8c817a.put("neighbor_block_ticks", local4_13_m7cddfdb72f8c817a);
      }

      if (!this.neighborFluidTicks.isEmpty()) {
         ListTag local4_15_m7cddfdb72f8c817a = new ListTag();
         this.neighborFluidTicks
            .forEach(
               arg1_m761c712b9053e7d1 -> local4_15_m7cddfdb72f8c817a.add(
                  arg1_m761c712b9053e7d1.save(arg0_m0cc008fdb1f68354 -> BuiltInRegistries.FLUID.getKey(arg0_m0cc008fdb1f68354).toString())
               )
            );
         local1_1_m7cddfdb72f8c817a.put("neighbor_fluid_ticks", local4_15_m7cddfdb72f8c817a);
      }

      return local1_1_m7cddfdb72f8c817a;
   }

   public boolean isEmpty() {
      for (int[] local4_2_m26a56b8ac358cf9e : this.index) {
         if (local4_2_m26a56b8ac358cf9e != null) {
            return false;
         }
      }

      return this.sides.isEmpty();
   }

   private UpgradeData(LevelHeightAccessor arg0_mfdaa4b9ed356b949) {
      this.index = new int[arg0_mfdaa4b9ed356b949.getSectionsCount()][];
   }

   public interface BlockFixer {
      BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6);

      default void processChunk(LevelAccessor var1) {
      }
   }

   enum BlockFixers implements UpgradeData.BlockFixer {
      BLACKLIST(
         Blocks.OBSERVER,
         Blocks.NETHER_PORTAL,
         Blocks.WHITE_CONCRETE_POWDER,
         Blocks.ORANGE_CONCRETE_POWDER,
         Blocks.MAGENTA_CONCRETE_POWDER,
         Blocks.LIGHT_BLUE_CONCRETE_POWDER,
         Blocks.YELLOW_CONCRETE_POWDER,
         Blocks.LIME_CONCRETE_POWDER,
         Blocks.PINK_CONCRETE_POWDER,
         Blocks.GRAY_CONCRETE_POWDER,
         Blocks.LIGHT_GRAY_CONCRETE_POWDER,
         Blocks.CYAN_CONCRETE_POWDER,
         Blocks.PURPLE_CONCRETE_POWDER,
         Blocks.BLUE_CONCRETE_POWDER,
         Blocks.BROWN_CONCRETE_POWDER,
         Blocks.GREEN_CONCRETE_POWDER,
         Blocks.RED_CONCRETE_POWDER,
         Blocks.BLACK_CONCRETE_POWDER,
         Blocks.ANVIL,
         Blocks.CHIPPED_ANVIL,
         Blocks.DAMAGED_ANVIL,
         Blocks.DRAGON_EGG,
         Blocks.GRAVEL,
         Blocks.SAND,
         Blocks.RED_SAND,
         Blocks.OAK_SIGN,
         Blocks.SPRUCE_SIGN,
         Blocks.BIRCH_SIGN,
         Blocks.ACACIA_SIGN,
         Blocks.CHERRY_SIGN,
         Blocks.JUNGLE_SIGN,
         Blocks.DARK_OAK_SIGN,
         Blocks.PALE_OAK_SIGN,
         Blocks.OAK_WALL_SIGN,
         Blocks.SPRUCE_WALL_SIGN,
         Blocks.BIRCH_WALL_SIGN,
         Blocks.ACACIA_WALL_SIGN,
         Blocks.JUNGLE_WALL_SIGN,
         Blocks.DARK_OAK_WALL_SIGN,
         Blocks.PALE_OAK_WALL_SIGN,
         Blocks.OAK_HANGING_SIGN,
         Blocks.SPRUCE_HANGING_SIGN,
         Blocks.BIRCH_HANGING_SIGN,
         Blocks.ACACIA_HANGING_SIGN,
         Blocks.JUNGLE_HANGING_SIGN,
         Blocks.DARK_OAK_HANGING_SIGN,
         Blocks.PALE_OAK_HANGING_SIGN,
         Blocks.OAK_WALL_HANGING_SIGN,
         Blocks.SPRUCE_WALL_HANGING_SIGN,
         Blocks.BIRCH_WALL_HANGING_SIGN,
         Blocks.ACACIA_WALL_HANGING_SIGN,
         Blocks.JUNGLE_WALL_HANGING_SIGN,
         Blocks.DARK_OAK_WALL_HANGING_SIGN,
         Blocks.PALE_OAK_WALL_HANGING_SIGN
      ) {
         @Override
         public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
            return var1;
         }
      },
      DEFAULT {
         @Override
         public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
            return var1.updateShape(var4, var4, var5, var2, var6, var4.getBlockState(var6), var4.getRandom());
         }
      },
      CHEST(Blocks.CHEST, Blocks.TRAPPED_CHEST) {
         @Override
         public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
            if (var3.is(var1.getBlock())
               && var2.getAxis().isHorizontal()
               && var1.getValue(ChestBlock.TYPE) == ChestType.SINGLE
               && var3.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
               Direction var7 = var1.getValue(ChestBlock.FACING);
               if (var2.getAxis() != var7.getAxis() && var7 == var3.getValue(ChestBlock.FACING)) {
                  ChestType var8 = var2 == var7.getClockWise() ? ChestType.LEFT : ChestType.RIGHT;
                  var4.setBlock(var6, var3.setValue(ChestBlock.TYPE, var8.getOpposite()), 18);
                  if (var7 == Direction.NORTH || var7 == Direction.EAST) {
                     BlockEntity var9 = var4.getBlockEntity(var5);
                     BlockEntity var10 = var4.getBlockEntity(var6);
                     if (var9 instanceof ChestBlockEntity && var10 instanceof ChestBlockEntity) {
                        ChestBlockEntity.swapContents((ChestBlockEntity)var9, (ChestBlockEntity)var10);
                     }
                  }

                  return var1.setValue(ChestBlock.TYPE, var8);
               }
            }

            return var1;
         }
      },
      LEAVES(
         true,
         Blocks.ACACIA_LEAVES,
         Blocks.CHERRY_LEAVES,
         Blocks.BIRCH_LEAVES,
         Blocks.PALE_OAK_LEAVES,
         Blocks.DARK_OAK_LEAVES,
         Blocks.JUNGLE_LEAVES,
         Blocks.OAK_LEAVES,
         Blocks.SPRUCE_LEAVES
      ) {
         private final ThreadLocal<List<ObjectSet<BlockPos>>> queue = ThreadLocal.withInitial(() -> Lists.newArrayListWithCapacity(7));

         @Override
         public BlockState updateShape(
            BlockState arg0_m604854f9fb6df72a,
            Direction arg1_m604854f9fb6df72a,
            BlockState arg2_m604854f9fb6df72a,
            LevelAccessor arg3_m604854f9fb6df72a,
            BlockPos arg4_m604854f9fb6df72a,
            BlockPos arg5_m604854f9fb6df72a
         ) {
            BlockState local7_1_m604854f9fb6df72a = arg0_m604854f9fb6df72a.updateShape(
               arg3_m604854f9fb6df72a,
               arg3_m604854f9fb6df72a,
               arg4_m604854f9fb6df72a,
               arg1_m604854f9fb6df72a,
               arg5_m604854f9fb6df72a,
               arg3_m604854f9fb6df72a.getBlockState(arg5_m604854f9fb6df72a),
               arg3_m604854f9fb6df72a.getRandom()
            );
            if (arg0_m604854f9fb6df72a != local7_1_m604854f9fb6df72a) {
               int local8_2_m604854f9fb6df72a = local7_1_m604854f9fb6df72a.getValue(BlockStateProperties.DISTANCE);
               List<ObjectSet<BlockPos>> local9_3_m604854f9fb6df72a = this.queue.get();
               if (local9_3_m604854f9fb6df72a.isEmpty()) {
                  for (int local10_4_m604854f9fb6df72a = 0; local10_4_m604854f9fb6df72a < 7; local10_4_m604854f9fb6df72a++) {
                     local9_3_m604854f9fb6df72a.add(new ObjectOpenHashSet<>());
                  }
               }

               local9_3_m604854f9fb6df72a.get(local8_2_m604854f9fb6df72a).add(arg4_m604854f9fb6df72a.immutable());
            }

            return arg0_m604854f9fb6df72a;
         }

         @Override
         public void processChunk(LevelAccessor arg0_m49dd45dbbc38e76d) {
            BlockPos.MutableBlockPos local2_1_m49dd45dbbc38e76d = new BlockPos.MutableBlockPos();
            List<ObjectSet<BlockPos>> local3_2_m49dd45dbbc38e76d = this.queue.get();

            for (int local4_3_m49dd45dbbc38e76d = 2; local4_3_m49dd45dbbc38e76d < local3_2_m49dd45dbbc38e76d.size(); local4_3_m49dd45dbbc38e76d++) {
               int local5_4_m49dd45dbbc38e76d = local4_3_m49dd45dbbc38e76d - 1;
               ObjectSet<BlockPos> local6_5_m49dd45dbbc38e76d = local3_2_m49dd45dbbc38e76d.get(local5_4_m49dd45dbbc38e76d);
               ObjectSet<BlockPos> local7_6_m49dd45dbbc38e76d = local3_2_m49dd45dbbc38e76d.get(local4_3_m49dd45dbbc38e76d);

               for (BlockPos local9_8_m49dd45dbbc38e76d : local6_5_m49dd45dbbc38e76d) {
                  BlockState local10_9_m49dd45dbbc38e76d = arg0_m49dd45dbbc38e76d.getBlockState(local9_8_m49dd45dbbc38e76d);
                  if (local10_9_m49dd45dbbc38e76d.getValue(BlockStateProperties.DISTANCE) >= local5_4_m49dd45dbbc38e76d) {
                     arg0_m49dd45dbbc38e76d.setBlock(
                        local9_8_m49dd45dbbc38e76d, local10_9_m49dd45dbbc38e76d.setValue(BlockStateProperties.DISTANCE, local5_4_m49dd45dbbc38e76d), 18
                     );
                     if (local4_3_m49dd45dbbc38e76d != 7) {
                        for (Direction local14_11_m49dd45dbbc38e76d : DIRECTIONS) {
                           local2_1_m49dd45dbbc38e76d.setWithOffset(local9_8_m49dd45dbbc38e76d, local14_11_m49dd45dbbc38e76d);
                           BlockState local15_12_m49dd45dbbc38e76d = arg0_m49dd45dbbc38e76d.getBlockState(local2_1_m49dd45dbbc38e76d);
                           if (local15_12_m49dd45dbbc38e76d.hasProperty(BlockStateProperties.DISTANCE)
                              && local10_9_m49dd45dbbc38e76d.getValue(BlockStateProperties.DISTANCE) > local4_3_m49dd45dbbc38e76d) {
                              local7_6_m49dd45dbbc38e76d.add(local2_1_m49dd45dbbc38e76d.immutable());
                           }
                        }
                     }
                  }
               }
            }

            local3_2_m49dd45dbbc38e76d.clear();
         }
      },
      STEM_BLOCK(Blocks.MELON_STEM, Blocks.PUMPKIN_STEM) {
         @Override
         public BlockState updateShape(BlockState var1, Direction var2, BlockState var3, LevelAccessor var4, BlockPos var5, BlockPos var6) {
            if (var1.getValue(StemBlock.AGE) == 7) {
               Block var7 = var1.is(Blocks.PUMPKIN_STEM) ? Blocks.PUMPKIN : Blocks.MELON;
               if (var3.is(var7)) {
                  return (var1.is(Blocks.PUMPKIN_STEM) ? Blocks.ATTACHED_PUMPKIN_STEM : Blocks.ATTACHED_MELON_STEM)
                     .defaultBlockState()
                     .setValue(HorizontalDirectionalBlock.FACING, var2);
               }
            }

            return var1;
         }
      };

      public static final Direction[] DIRECTIONS = Direction.values();

      BlockFixers(Block... arg2_m5f701d9a88e9abf3) {
         this(false, arg2_m5f701d9a88e9abf3);
      }

      BlockFixers(boolean arg2_m1eacadaa3dd33fc2, Block... arg3_m1eacadaa3dd33fc2) {
         for (Block local8_2_m1eacadaa3dd33fc2 : arg3_m1eacadaa3dd33fc2) {
            UpgradeData.MAP.put(local8_2_m1eacadaa3dd33fc2, this);
         }

         if (arg2_m1eacadaa3dd33fc2) {
            UpgradeData.CHUNKY_FIXERS.add(this);
         }
      }
   }
}
