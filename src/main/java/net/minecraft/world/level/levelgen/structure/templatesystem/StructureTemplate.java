package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

public class StructureTemplate {
   public static final String PALETTE_TAG = "palette";
   public static final String PALETTE_LIST_TAG = "palettes";
   public static final String ENTITIES_TAG = "entities";
   public static final String BLOCKS_TAG = "blocks";
   public static final String BLOCK_TAG_POS = "pos";
   public static final String BLOCK_TAG_STATE = "state";
   public static final String BLOCK_TAG_NBT = "nbt";
   public static final String ENTITY_TAG_POS = "pos";
   public static final String ENTITY_TAG_BLOCKPOS = "blockPos";
   public static final String ENTITY_TAG_NBT = "nbt";
   public static final String SIZE_TAG = "size";
   private final List<StructureTemplate.Palette> palettes = Lists.newArrayList();
   private final List<StructureTemplate.StructureEntityInfo> entityInfoList = Lists.newArrayList();
   private Vec3i size = Vec3i.ZERO;
   private String author = "?";

   public BoundingBox getBoundingBox(StructurePlaceSettings arg0_m6ab8367cd8066d17, BlockPos arg1_m6ab8367cd8066d17) {
      return this.getBoundingBox(
         arg1_m6ab8367cd8066d17, arg0_m6ab8367cd8066d17.getRotation(), arg0_m6ab8367cd8066d17.getRotationPivot(), arg0_m6ab8367cd8066d17.getMirror()
      );
   }

   public static BlockPos getZeroPositionWithTransform(
      BlockPos arg0_m47e7c338f52c1bf2, Mirror arg1_m47e7c338f52c1bf2, Rotation arg2_m47e7c338f52c1bf2, int arg3_m47e7c338f52c1bf2, int arg4_m47e7c338f52c1bf2
   ) {
      arg3_m47e7c338f52c1bf2--;
      arg4_m47e7c338f52c1bf2--;
      int local5_3_m47e7c338f52c1bf2 = arg1_m47e7c338f52c1bf2 == Mirror.FRONT_BACK ? arg3_m47e7c338f52c1bf2 : 0;
      int local6_6_m47e7c338f52c1bf2 = arg1_m47e7c338f52c1bf2 == Mirror.LEFT_RIGHT ? arg4_m47e7c338f52c1bf2 : 0;
      BlockPos local7_7_m47e7c338f52c1bf2 = arg0_m47e7c338f52c1bf2;
      switch (arg2_m47e7c338f52c1bf2) {
         case COUNTERCLOCKWISE_90:
            local7_7_m47e7c338f52c1bf2 = arg0_m47e7c338f52c1bf2.offset(local6_6_m47e7c338f52c1bf2, 0, arg3_m47e7c338f52c1bf2 - local5_3_m47e7c338f52c1bf2);
            break;
         case CLOCKWISE_90:
            local7_7_m47e7c338f52c1bf2 = arg0_m47e7c338f52c1bf2.offset(arg4_m47e7c338f52c1bf2 - local6_6_m47e7c338f52c1bf2, 0, local5_3_m47e7c338f52c1bf2);
            break;
         case CLOCKWISE_180:
            local7_7_m47e7c338f52c1bf2 = arg0_m47e7c338f52c1bf2.offset(
               arg3_m47e7c338f52c1bf2 - local5_3_m47e7c338f52c1bf2, 0, arg4_m47e7c338f52c1bf2 - local6_6_m47e7c338f52c1bf2
            );
            break;
         case NONE:
            local7_7_m47e7c338f52c1bf2 = arg0_m47e7c338f52c1bf2.offset(local5_3_m47e7c338f52c1bf2, 0, local6_6_m47e7c338f52c1bf2);
      }

      return local7_7_m47e7c338f52c1bf2;
   }

   public static BlockPos transform(
      BlockPos arg0_m90964a589db26660, Mirror arg1_m90964a589db26660, Rotation arg2_m90964a589db26660, BlockPos arg3_m90964a589db26660
   ) {
      int local4_1_m90964a589db26660 = arg0_m90964a589db26660.getX();
      int local5_2_m90964a589db26660 = arg0_m90964a589db26660.getY();
      int local6_3_m90964a589db26660 = arg0_m90964a589db26660.getZ();
      boolean local7_4_m90964a589db26660 = true;
      switch (arg1_m90964a589db26660) {
         case LEFT_RIGHT:
            local6_3_m90964a589db26660 = -local6_3_m90964a589db26660;
            break;
         case FRONT_BACK:
            local4_1_m90964a589db26660 = -local4_1_m90964a589db26660;
            break;
         default:
            local7_4_m90964a589db26660 = false;
      }

      int local8_9_m90964a589db26660 = arg3_m90964a589db26660.getX();
      int local9_10_m90964a589db26660 = arg3_m90964a589db26660.getZ();
      switch (arg2_m90964a589db26660) {
         case COUNTERCLOCKWISE_90:
            return new BlockPos(
               local8_9_m90964a589db26660 - local9_10_m90964a589db26660 + local6_3_m90964a589db26660,
               local5_2_m90964a589db26660,
               local8_9_m90964a589db26660 + local9_10_m90964a589db26660 - local4_1_m90964a589db26660
            );
         case CLOCKWISE_90:
            return new BlockPos(
               local8_9_m90964a589db26660 + local9_10_m90964a589db26660 - local6_3_m90964a589db26660,
               local5_2_m90964a589db26660,
               local9_10_m90964a589db26660 - local8_9_m90964a589db26660 + local4_1_m90964a589db26660
            );
         case CLOCKWISE_180:
            return new BlockPos(
               local8_9_m90964a589db26660 + local8_9_m90964a589db26660 - local4_1_m90964a589db26660,
               local5_2_m90964a589db26660,
               local9_10_m90964a589db26660 + local9_10_m90964a589db26660 - local6_3_m90964a589db26660
            );
         default:
            return local7_4_m90964a589db26660
               ? new BlockPos(local4_1_m90964a589db26660, local5_2_m90964a589db26660, local6_3_m90964a589db26660)
               : arg0_m90964a589db26660;
      }
   }

   public String getAuthor() {
      return this.author;
   }

   public CompoundTag save(CompoundTag arg0_ma934c0f5cef82efa) {
      if (this.palettes.isEmpty()) {
         arg0_ma934c0f5cef82efa.put("blocks", new ListTag());
         arg0_ma934c0f5cef82efa.put("palette", new ListTag());
      } else {
         List<StructureTemplate.SimplePalette> local2_2_ma934c0f5cef82efa = Lists.newArrayList();
         StructureTemplate.SimplePalette local3_3_ma934c0f5cef82efa = new StructureTemplate.SimplePalette();
         local2_2_ma934c0f5cef82efa.add(local3_3_ma934c0f5cef82efa);

         for (int local4_4_ma934c0f5cef82efa = 1; local4_4_ma934c0f5cef82efa < this.palettes.size(); local4_4_ma934c0f5cef82efa++) {
            local2_2_ma934c0f5cef82efa.add(new StructureTemplate.SimplePalette());
         }

         ListTag local4_6_ma934c0f5cef82efa = new ListTag();
         List<StructureTemplate.StructureBlockInfo> local5_7_ma934c0f5cef82efa = this.palettes.get(0).blocks();

         for (int local6_8_ma934c0f5cef82efa = 0; local6_8_ma934c0f5cef82efa < local5_7_ma934c0f5cef82efa.size(); local6_8_ma934c0f5cef82efa++) {
            StructureTemplate.StructureBlockInfo local7_9_ma934c0f5cef82efa = local5_7_ma934c0f5cef82efa.get(local6_8_ma934c0f5cef82efa);
            CompoundTag local8_10_ma934c0f5cef82efa = new CompoundTag();
            local8_10_ma934c0f5cef82efa.put(
               "pos", this.newIntegerList(local7_9_ma934c0f5cef82efa.pos.getX(), local7_9_ma934c0f5cef82efa.pos.getY(), local7_9_ma934c0f5cef82efa.pos.getZ())
            );
            int local9_11_ma934c0f5cef82efa = local3_3_ma934c0f5cef82efa.idFor(local7_9_ma934c0f5cef82efa.state);
            local8_10_ma934c0f5cef82efa.putInt("state", local9_11_ma934c0f5cef82efa);
            if (local7_9_ma934c0f5cef82efa.nbt != null) {
               local8_10_ma934c0f5cef82efa.put("nbt", local7_9_ma934c0f5cef82efa.nbt);
            }

            local4_6_ma934c0f5cef82efa.add(local8_10_ma934c0f5cef82efa);

            for (int local10_13_ma934c0f5cef82efa = 1; local10_13_ma934c0f5cef82efa < this.palettes.size(); local10_13_ma934c0f5cef82efa++) {
               StructureTemplate.SimplePalette local11_14_ma934c0f5cef82efa = local2_2_ma934c0f5cef82efa.get(local10_13_ma934c0f5cef82efa);
               local11_14_ma934c0f5cef82efa.addMapping(
                  this.palettes.get(local10_13_ma934c0f5cef82efa).blocks().get(local6_8_ma934c0f5cef82efa).state, local9_11_ma934c0f5cef82efa
               );
            }
         }

         arg0_ma934c0f5cef82efa.put("blocks", local4_6_ma934c0f5cef82efa);
         if (local2_2_ma934c0f5cef82efa.size() == 1) {
            ListTag local6_18_ma934c0f5cef82efa = new ListTag();

            for (BlockState local8_20_ma934c0f5cef82efa : local3_3_ma934c0f5cef82efa) {
               local6_18_ma934c0f5cef82efa.add(NbtUtils.writeBlockState(local8_20_ma934c0f5cef82efa));
            }

            arg0_ma934c0f5cef82efa.put("palette", local6_18_ma934c0f5cef82efa);
         } else {
            ListTag local6_25_ma934c0f5cef82efa = new ListTag();

            for (StructureTemplate.SimplePalette local8_27_ma934c0f5cef82efa : local2_2_ma934c0f5cef82efa) {
               ListTag local9_28_ma934c0f5cef82efa = new ListTag();

               for (BlockState local11_30_ma934c0f5cef82efa : local8_27_ma934c0f5cef82efa) {
                  local9_28_ma934c0f5cef82efa.add(NbtUtils.writeBlockState(local11_30_ma934c0f5cef82efa));
               }

               local6_25_ma934c0f5cef82efa.add(local9_28_ma934c0f5cef82efa);
            }

            arg0_ma934c0f5cef82efa.put("palettes", local6_25_ma934c0f5cef82efa);
         }
      }

      ListTag local2_36_ma934c0f5cef82efa = new ListTag();

      for (StructureTemplate.StructureEntityInfo local4_38_ma934c0f5cef82efa : this.entityInfoList) {
         CompoundTag local5_39_ma934c0f5cef82efa = new CompoundTag();
         local5_39_ma934c0f5cef82efa.put(
            "pos", this.newDoubleList(local4_38_ma934c0f5cef82efa.pos.x, local4_38_ma934c0f5cef82efa.pos.y, local4_38_ma934c0f5cef82efa.pos.z)
         );
         local5_39_ma934c0f5cef82efa.put(
            "blockPos",
            this.newIntegerList(
               local4_38_ma934c0f5cef82efa.blockPos.getX(), local4_38_ma934c0f5cef82efa.blockPos.getY(), local4_38_ma934c0f5cef82efa.blockPos.getZ()
            )
         );
         if (local4_38_ma934c0f5cef82efa.nbt != null) {
            local5_39_ma934c0f5cef82efa.put("nbt", local4_38_ma934c0f5cef82efa.nbt);
         }

         local2_36_ma934c0f5cef82efa.add(local5_39_ma934c0f5cef82efa);
      }

      arg0_ma934c0f5cef82efa.put("entities", local2_36_ma934c0f5cef82efa);
      arg0_ma934c0f5cef82efa.put("size", this.newIntegerList(this.size.getX(), this.size.getY(), this.size.getZ()));
      return NbtUtils.addCurrentDataVersion(arg0_ma934c0f5cef82efa);
   }

   public BoundingBox getBoundingBox(
      BlockPos arg0_m7cc312bd53504214, Rotation arg1_m7cc312bd53504214, BlockPos arg2_m7cc312bd53504214, Mirror arg3_m7cc312bd53504214
   ) {
      return getBoundingBox(arg0_m7cc312bd53504214, arg1_m7cc312bd53504214, arg2_m7cc312bd53504214, arg3_m7cc312bd53504214, this.size);
   }

   public static void updateShapeAtEdge(
      LevelAccessor arg0_m3f3e8e6a37e8a723,
      int arg1_m3f3e8e6a37e8a723,
      DiscreteVoxelShape arg2_m3f3e8e6a37e8a723,
      int arg3_m3f3e8e6a37e8a723,
      int arg4_m3f3e8e6a37e8a723,
      int arg5_m3f3e8e6a37e8a723
   ) {
      BlockPos.MutableBlockPos local6_1_m3f3e8e6a37e8a723 = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos local7_2_m3f3e8e6a37e8a723 = new BlockPos.MutableBlockPos();
      arg2_m3f3e8e6a37e8a723.forAllFaces(
         (arg7_me4653113a46ab21b, arg8_me4653113a46ab21b, arg9_me4653113a46ab21b, arg10_me4653113a46ab21b) -> {
            local6_1_m3f3e8e6a37e8a723.set(
               arg3_m3f3e8e6a37e8a723 + arg8_me4653113a46ab21b,
               arg4_m3f3e8e6a37e8a723 + arg9_me4653113a46ab21b,
               arg5_m3f3e8e6a37e8a723 + arg10_me4653113a46ab21b
            );
            local7_2_m3f3e8e6a37e8a723.setWithOffset(local6_1_m3f3e8e6a37e8a723, arg7_me4653113a46ab21b);
            BlockState local11_1_me4653113a46ab21b = arg0_m3f3e8e6a37e8a723.getBlockState(local6_1_m3f3e8e6a37e8a723);
            BlockState local12_2_me4653113a46ab21b = arg0_m3f3e8e6a37e8a723.getBlockState(local7_2_m3f3e8e6a37e8a723);
            BlockState local13_3_me4653113a46ab21b = local11_1_me4653113a46ab21b.updateShape(
               arg0_m3f3e8e6a37e8a723,
               arg0_m3f3e8e6a37e8a723,
               local6_1_m3f3e8e6a37e8a723,
               arg7_me4653113a46ab21b,
               local7_2_m3f3e8e6a37e8a723,
               local12_2_me4653113a46ab21b,
               arg0_m3f3e8e6a37e8a723.getRandom()
            );
            if (local11_1_me4653113a46ab21b != local13_3_me4653113a46ab21b) {
               arg0_m3f3e8e6a37e8a723.setBlock(local6_1_m3f3e8e6a37e8a723, local13_3_me4653113a46ab21b, arg1_m3f3e8e6a37e8a723 & -2);
            }

            BlockState local14_5_me4653113a46ab21b = local12_2_me4653113a46ab21b.updateShape(
               arg0_m3f3e8e6a37e8a723,
               arg0_m3f3e8e6a37e8a723,
               local7_2_m3f3e8e6a37e8a723,
               arg7_me4653113a46ab21b.getOpposite(),
               local6_1_m3f3e8e6a37e8a723,
               local13_3_me4653113a46ab21b,
               arg0_m3f3e8e6a37e8a723.getRandom()
            );
            if (local12_2_me4653113a46ab21b != local14_5_me4653113a46ab21b) {
               arg0_m3f3e8e6a37e8a723.setBlock(local7_2_m3f3e8e6a37e8a723, local14_5_me4653113a46ab21b, arg1_m3f3e8e6a37e8a723 & -2);
            }
         }
      );
   }

   private ListTag newIntegerList(int... arg0_me5d3520c3f7de827) {
      ListTag local2_1_me5d3520c3f7de827 = new ListTag();

      for (int local6_3_me5d3520c3f7de827 : arg0_me5d3520c3f7de827) {
         local2_1_me5d3520c3f7de827.add(IntTag.valueOf(local6_3_me5d3520c3f7de827));
      }

      return local2_1_me5d3520c3f7de827;
   }

   public static List<StructureTemplate.StructureBlockInfo> processBlockInfos(
      ServerLevelAccessor arg0_mbdc0963a179499fc,
      BlockPos arg1_mbdc0963a179499fc,
      BlockPos arg2_mbdc0963a179499fc,
      StructurePlaceSettings arg3_mbdc0963a179499fc,
      List<StructureTemplate.StructureBlockInfo> arg4_mbdc0963a179499fc
   ) {
      List<StructureTemplate.StructureBlockInfo> local5_1_mbdc0963a179499fc = new ArrayList<>();
      List<StructureTemplate.StructureBlockInfo> local6_2_mbdc0963a179499fc = new ArrayList<>();

      for (StructureTemplate.StructureBlockInfo local8_4_mbdc0963a179499fc : arg4_mbdc0963a179499fc) {
         BlockPos local9_5_mbdc0963a179499fc = calculateRelativePosition(arg3_mbdc0963a179499fc, local8_4_mbdc0963a179499fc.pos).offset(arg1_mbdc0963a179499fc);
         StructureTemplate.StructureBlockInfo local10_8_mbdc0963a179499fc = new StructureTemplate.StructureBlockInfo(
            local9_5_mbdc0963a179499fc, local8_4_mbdc0963a179499fc.state, local8_4_mbdc0963a179499fc.nbt != null ? local8_4_mbdc0963a179499fc.nbt.copy() : null
         );
         Iterator<StructureProcessor> local11_9_mbdc0963a179499fc = arg3_mbdc0963a179499fc.getProcessors().iterator();

         while (local10_8_mbdc0963a179499fc != null && local11_9_mbdc0963a179499fc.hasNext()) {
            local10_8_mbdc0963a179499fc = local11_9_mbdc0963a179499fc.next()
               .processBlock(
                  arg0_mbdc0963a179499fc,
                  arg1_mbdc0963a179499fc,
                  arg2_mbdc0963a179499fc,
                  local8_4_mbdc0963a179499fc,
                  local10_8_mbdc0963a179499fc,
                  arg3_mbdc0963a179499fc
               );
         }

         if (local10_8_mbdc0963a179499fc != null) {
            local6_2_mbdc0963a179499fc.add(local10_8_mbdc0963a179499fc);
            local5_1_mbdc0963a179499fc.add(local8_4_mbdc0963a179499fc);
         }
      }

      for (StructureProcessor local8_14_mbdc0963a179499fc : arg3_mbdc0963a179499fc.getProcessors()) {
         local6_2_mbdc0963a179499fc = local8_14_mbdc0963a179499fc.finalizeProcessing(
            arg0_mbdc0963a179499fc,
            arg1_mbdc0963a179499fc,
            arg2_mbdc0963a179499fc,
            local5_1_mbdc0963a179499fc,
            local6_2_mbdc0963a179499fc,
            arg3_mbdc0963a179499fc
         );
      }

      return local6_2_mbdc0963a179499fc;
   }

   public void load(HolderGetter<Block> arg0_m2f9f718ab6ffd9c1, CompoundTag arg1_m2f9f718ab6ffd9c1) {
      this.palettes.clear();
      this.entityInfoList.clear();
      ListTag local3_1_m2f9f718ab6ffd9c1 = arg1_m2f9f718ab6ffd9c1.getList("size", 3);
      this.size = new Vec3i(local3_1_m2f9f718ab6ffd9c1.getInt(0), local3_1_m2f9f718ab6ffd9c1.getInt(1), local3_1_m2f9f718ab6ffd9c1.getInt(2));
      ListTag local4_2_m2f9f718ab6ffd9c1 = arg1_m2f9f718ab6ffd9c1.getList("blocks", 10);
      if (arg1_m2f9f718ab6ffd9c1.contains("palettes", 9)) {
         ListTag local5_3_m2f9f718ab6ffd9c1 = arg1_m2f9f718ab6ffd9c1.getList("palettes", 9);

         for (int local6_4_m2f9f718ab6ffd9c1 = 0; local6_4_m2f9f718ab6ffd9c1 < local5_3_m2f9f718ab6ffd9c1.size(); local6_4_m2f9f718ab6ffd9c1++) {
            this.loadPalette(arg0_m2f9f718ab6ffd9c1, local5_3_m2f9f718ab6ffd9c1.getList(local6_4_m2f9f718ab6ffd9c1), local4_2_m2f9f718ab6ffd9c1);
         }
      } else {
         this.loadPalette(arg0_m2f9f718ab6ffd9c1, arg1_m2f9f718ab6ffd9c1.getList("palette", 10), local4_2_m2f9f718ab6ffd9c1);
      }

      ListTag local5_8_m2f9f718ab6ffd9c1 = arg1_m2f9f718ab6ffd9c1.getList("entities", 10);

      for (int local6_9_m2f9f718ab6ffd9c1 = 0; local6_9_m2f9f718ab6ffd9c1 < local5_8_m2f9f718ab6ffd9c1.size(); local6_9_m2f9f718ab6ffd9c1++) {
         CompoundTag local7_10_m2f9f718ab6ffd9c1 = local5_8_m2f9f718ab6ffd9c1.getCompound(local6_9_m2f9f718ab6ffd9c1);
         ListTag local8_11_m2f9f718ab6ffd9c1 = local7_10_m2f9f718ab6ffd9c1.getList("pos", 6);
         Vec3 local9_12_m2f9f718ab6ffd9c1 = new Vec3(
            local8_11_m2f9f718ab6ffd9c1.getDouble(0), local8_11_m2f9f718ab6ffd9c1.getDouble(1), local8_11_m2f9f718ab6ffd9c1.getDouble(2)
         );
         ListTag local10_13_m2f9f718ab6ffd9c1 = local7_10_m2f9f718ab6ffd9c1.getList("blockPos", 3);
         BlockPos local11_14_m2f9f718ab6ffd9c1 = new BlockPos(
            local10_13_m2f9f718ab6ffd9c1.getInt(0), local10_13_m2f9f718ab6ffd9c1.getInt(1), local10_13_m2f9f718ab6ffd9c1.getInt(2)
         );
         if (local7_10_m2f9f718ab6ffd9c1.contains("nbt")) {
            CompoundTag local12_15_m2f9f718ab6ffd9c1 = local7_10_m2f9f718ab6ffd9c1.getCompound("nbt");
            this.entityInfoList
               .add(new StructureTemplate.StructureEntityInfo(local9_12_m2f9f718ab6ffd9c1, local11_14_m2f9f718ab6ffd9c1, local12_15_m2f9f718ab6ffd9c1));
         }
      }
   }

   public static BlockPos calculateRelativePosition(StructurePlaceSettings arg0_m38aee05decf808d3, BlockPos arg1_m38aee05decf808d3) {
      return transform(
         arg1_m38aee05decf808d3, arg0_m38aee05decf808d3.getMirror(), arg0_m38aee05decf808d3.getRotation(), arg0_m38aee05decf808d3.getRotationPivot()
      );
   }

   @VisibleForTesting
   protected static BoundingBox getBoundingBox(
      BlockPos arg0_m4c0da36dbb513ab1,
      Rotation arg1_m4c0da36dbb513ab1,
      BlockPos arg2_m4c0da36dbb513ab1,
      Mirror arg3_m4c0da36dbb513ab1,
      Vec3i arg4_m4c0da36dbb513ab1
   ) {
      Vec3i local5_1_m4c0da36dbb513ab1 = arg4_m4c0da36dbb513ab1.offset(-1, -1, -1);
      BlockPos local6_2_m4c0da36dbb513ab1 = transform(BlockPos.ZERO, arg3_m4c0da36dbb513ab1, arg1_m4c0da36dbb513ab1, arg2_m4c0da36dbb513ab1);
      BlockPos local7_3_m4c0da36dbb513ab1 = transform(
         BlockPos.ZERO.offset(local5_1_m4c0da36dbb513ab1), arg3_m4c0da36dbb513ab1, arg1_m4c0da36dbb513ab1, arg2_m4c0da36dbb513ab1
      );
      return BoundingBox.fromCorners(local6_2_m4c0da36dbb513ab1, local7_3_m4c0da36dbb513ab1).move(arg0_m4c0da36dbb513ab1);
   }

   public ObjectArrayList<StructureTemplate.StructureBlockInfo> filterBlocks(
      BlockPos arg0_m9c225b87ccbd7207, StructurePlaceSettings arg1_m9c225b87ccbd7207, Block arg2_m9c225b87ccbd7207, boolean arg3_m9c225b87ccbd7207
   ) {
      ObjectArrayList<StructureTemplate.StructureBlockInfo> local5_1_m9c225b87ccbd7207 = new ObjectArrayList<>();
      BoundingBox local6_2_m9c225b87ccbd7207 = arg1_m9c225b87ccbd7207.getBoundingBox();
      if (this.palettes.isEmpty()) {
         return local5_1_m9c225b87ccbd7207;
      }

      for (StructureTemplate.StructureBlockInfo local8_5_m9c225b87ccbd7207 : arg1_m9c225b87ccbd7207.getRandomPalette(this.palettes, arg0_m9c225b87ccbd7207)
         .blocks(arg2_m9c225b87ccbd7207)) {
         BlockPos local9_8_m9c225b87ccbd7207 = arg3_m9c225b87ccbd7207
            ? calculateRelativePosition(arg1_m9c225b87ccbd7207, local8_5_m9c225b87ccbd7207.pos).offset(arg0_m9c225b87ccbd7207)
            : local8_5_m9c225b87ccbd7207.pos;
         if (local6_2_m9c225b87ccbd7207 == null || local6_2_m9c225b87ccbd7207.isInside(local9_8_m9c225b87ccbd7207)) {
            local5_1_m9c225b87ccbd7207.add(
               new StructureTemplate.StructureBlockInfo(
                  local9_8_m9c225b87ccbd7207, local8_5_m9c225b87ccbd7207.state.rotate(arg1_m9c225b87ccbd7207.getRotation()), local8_5_m9c225b87ccbd7207.nbt
               )
            );
         }
      }

      return local5_1_m9c225b87ccbd7207;
   }

   public List<StructureTemplate.StructureBlockInfo> filterBlocks(
      BlockPos arg0_m8c451fdae8942d4b, StructurePlaceSettings arg1_m8c451fdae8942d4b, Block arg2_m8c451fdae8942d4b
   ) {
      return this.filterBlocks(arg0_m8c451fdae8942d4b, arg1_m8c451fdae8942d4b, arg2_m8c451fdae8942d4b, true);
   }

   public List<StructureTemplate.JigsawBlockInfo> getJigsaws(BlockPos arg0_md41d33a10da8d9b8, Rotation arg1_md41d33a10da8d9b8) {
      if (this.palettes.isEmpty()) {
         return new ArrayList<>();
      }

      StructurePlaceSettings local3_2_md41d33a10da8d9b8 = new StructurePlaceSettings().setRotation(arg1_md41d33a10da8d9b8);
      List<StructureTemplate.JigsawBlockInfo> local4_3_md41d33a10da8d9b8 = local3_2_md41d33a10da8d9b8.getRandomPalette(this.palettes, arg0_md41d33a10da8d9b8)
         .jigsaws();
      List<StructureTemplate.JigsawBlockInfo> local5_4_md41d33a10da8d9b8 = new ArrayList<>(local4_3_md41d33a10da8d9b8.size());

      for (StructureTemplate.JigsawBlockInfo local7_6_md41d33a10da8d9b8 : local4_3_md41d33a10da8d9b8) {
         StructureTemplate.StructureBlockInfo local8_7_md41d33a10da8d9b8 = local7_6_md41d33a10da8d9b8.info;
         local5_4_md41d33a10da8d9b8.add(
            local7_6_md41d33a10da8d9b8.withInfo(
               new StructureTemplate.StructureBlockInfo(
                  calculateRelativePosition(local3_2_md41d33a10da8d9b8, local8_7_md41d33a10da8d9b8.pos()).offset(arg0_md41d33a10da8d9b8),
                  local8_7_md41d33a10da8d9b8.state.rotate(local3_2_md41d33a10da8d9b8.getRotation()),
                  local8_7_md41d33a10da8d9b8.nbt
               )
            )
         );
      }

      return local5_4_md41d33a10da8d9b8;
   }

   private ListTag newDoubleList(double... arg0_m5120b568883cef79) {
      ListTag local2_1_m5120b568883cef79 = new ListTag();

      for (double local6_3_m5120b568883cef79 : arg0_m5120b568883cef79) {
         local2_1_m5120b568883cef79.add(DoubleTag.valueOf(local6_3_m5120b568883cef79));
      }

      return local2_1_m5120b568883cef79;
   }

   private static List<StructureTemplate.StructureBlockInfo> buildInfoList(
      List<StructureTemplate.StructureBlockInfo> arg0_m902e655b36bf0e94,
      List<StructureTemplate.StructureBlockInfo> arg1_m902e655b36bf0e94,
      List<StructureTemplate.StructureBlockInfo> arg2_m902e655b36bf0e94
   ) {
      Comparator<StructureTemplate.StructureBlockInfo> local3_1_m902e655b36bf0e94 = Comparator.<StructureTemplate.StructureBlockInfo>comparingInt(
            arg0_m81ee49fb0ac4fb61 -> arg0_m81ee49fb0ac4fb61.pos.getY()
         )
         .thenComparingInt(arg0_m0d4cd0a1b6e70e76 -> arg0_m0d4cd0a1b6e70e76.pos.getX())
         .thenComparingInt(arg0_m22c744ab96d52b33 -> arg0_m22c744ab96d52b33.pos.getZ());
      arg0_m902e655b36bf0e94.sort(local3_1_m902e655b36bf0e94);
      arg2_m902e655b36bf0e94.sort(local3_1_m902e655b36bf0e94);
      arg1_m902e655b36bf0e94.sort(local3_1_m902e655b36bf0e94);
      List<StructureTemplate.StructureBlockInfo> local4_2_m902e655b36bf0e94 = Lists.newArrayList();
      local4_2_m902e655b36bf0e94.addAll(arg0_m902e655b36bf0e94);
      local4_2_m902e655b36bf0e94.addAll(arg2_m902e655b36bf0e94);
      local4_2_m902e655b36bf0e94.addAll(arg1_m902e655b36bf0e94);
      return local4_2_m902e655b36bf0e94;
   }

   public Vec3i getSize(Rotation arg0_m771639faff020c07) {
      switch (arg0_m771639faff020c07) {
         case COUNTERCLOCKWISE_90:
         case CLOCKWISE_90:
            return new Vec3i(this.size.getZ(), this.size.getY(), this.size.getX());
         default:
            return this.size;
      }
   }

   public Vec3i getSize() {
      return this.size;
   }

   private static Optional<Entity> createEntityIgnoreException(ServerLevelAccessor arg0_mc69342d995b3183e, CompoundTag arg1_mc69342d995b3183e) {
      try {
         return EntityType.create(arg1_mc69342d995b3183e, arg0_mc69342d995b3183e.getLevel(), EntitySpawnReason.STRUCTURE);
      } catch (Exception local2_3_mc69342d995b3183e) {
         return Optional.empty();
      }
   }

   public void fillFromWorld(
      Level arg0_m658354e9907952f8,
      BlockPos arg1_m658354e9907952f8,
      Vec3i arg2_m658354e9907952f8,
      boolean arg3_m658354e9907952f8,
      @Nullable Block arg4_m658354e9907952f8
   ) {
      if (arg2_m658354e9907952f8.getX() >= 1 && arg2_m658354e9907952f8.getY() >= 1 && arg2_m658354e9907952f8.getZ() >= 1) {
         BlockPos local6_1_m658354e9907952f8 = arg1_m658354e9907952f8.offset(arg2_m658354e9907952f8).offset(-1, -1, -1);
         List<StructureTemplate.StructureBlockInfo> local7_2_m658354e9907952f8 = Lists.newArrayList();
         List<StructureTemplate.StructureBlockInfo> local8_3_m658354e9907952f8 = Lists.newArrayList();
         List<StructureTemplate.StructureBlockInfo> local9_4_m658354e9907952f8 = Lists.newArrayList();
         BlockPos local10_5_m658354e9907952f8 = new BlockPos(
            Math.min(arg1_m658354e9907952f8.getX(), local6_1_m658354e9907952f8.getX()),
            Math.min(arg1_m658354e9907952f8.getY(), local6_1_m658354e9907952f8.getY()),
            Math.min(arg1_m658354e9907952f8.getZ(), local6_1_m658354e9907952f8.getZ())
         );
         BlockPos local11_6_m658354e9907952f8 = new BlockPos(
            Math.max(arg1_m658354e9907952f8.getX(), local6_1_m658354e9907952f8.getX()),
            Math.max(arg1_m658354e9907952f8.getY(), local6_1_m658354e9907952f8.getY()),
            Math.max(arg1_m658354e9907952f8.getZ(), local6_1_m658354e9907952f8.getZ())
         );
         this.size = arg2_m658354e9907952f8;

         for (BlockPos local13_8_m658354e9907952f8 : BlockPos.betweenClosed(local10_5_m658354e9907952f8, local11_6_m658354e9907952f8)) {
            BlockPos local14_9_m658354e9907952f8 = local13_8_m658354e9907952f8.subtract(local10_5_m658354e9907952f8);
            BlockState local15_10_m658354e9907952f8 = arg0_m658354e9907952f8.getBlockState(local13_8_m658354e9907952f8);
            if (arg4_m658354e9907952f8 == null || !local15_10_m658354e9907952f8.is(arg4_m658354e9907952f8)) {
               BlockEntity local16_12_m658354e9907952f8 = arg0_m658354e9907952f8.getBlockEntity(local13_8_m658354e9907952f8);
               StructureTemplate.StructureBlockInfo local17_13_m658354e9907952f8;
               if (local16_12_m658354e9907952f8 != null) {
                  local17_13_m658354e9907952f8 = new StructureTemplate.StructureBlockInfo(
                     local14_9_m658354e9907952f8,
                     local15_10_m658354e9907952f8,
                     local16_12_m658354e9907952f8.saveWithId(arg0_m658354e9907952f8.registryAccess())
                  );
               } else {
                  local17_13_m658354e9907952f8 = new StructureTemplate.StructureBlockInfo(local14_9_m658354e9907952f8, local15_10_m658354e9907952f8, null);
               }

               addToLists(local17_13_m658354e9907952f8, local7_2_m658354e9907952f8, local8_3_m658354e9907952f8, local9_4_m658354e9907952f8);
            }
         }

         List<StructureTemplate.StructureBlockInfo> local12_18_m658354e9907952f8 = buildInfoList(
            local7_2_m658354e9907952f8, local8_3_m658354e9907952f8, local9_4_m658354e9907952f8
         );
         this.palettes.clear();
         this.palettes.add(new StructureTemplate.Palette(local12_18_m658354e9907952f8));
         if (arg3_m658354e9907952f8) {
            this.fillEntityList(arg0_m658354e9907952f8, local10_5_m658354e9907952f8, local11_6_m658354e9907952f8);
         } else {
            this.entityInfoList.clear();
         }
      }
   }

   public static void updateShapeAtEdge(
      LevelAccessor arg0_mb26091c4afce4812, int arg1_mb26091c4afce4812, DiscreteVoxelShape arg2_mb26091c4afce4812, BlockPos arg3_mb26091c4afce4812
   ) {
      updateShapeAtEdge(
         arg0_mb26091c4afce4812,
         arg1_mb26091c4afce4812,
         arg2_mb26091c4afce4812,
         arg3_mb26091c4afce4812.getX(),
         arg3_mb26091c4afce4812.getY(),
         arg3_mb26091c4afce4812.getZ()
      );
   }

   private void fillEntityList(Level arg0_m7a9d345cbf005272, BlockPos arg1_m7a9d345cbf005272, BlockPos arg2_m7a9d345cbf005272) {
      List<Entity> local4_1_m7a9d345cbf005272 = arg0_m7a9d345cbf005272.getEntitiesOfClass(
         Entity.class,
         AABB.encapsulatingFullBlocks(arg1_m7a9d345cbf005272, arg2_m7a9d345cbf005272),
         arg0_m117420c2b12eb99e -> !(arg0_m117420c2b12eb99e instanceof Player)
      );
      this.entityInfoList.clear();

      for (Entity local6_3_m7a9d345cbf005272 : local4_1_m7a9d345cbf005272) {
         Vec3 local7_4_m7a9d345cbf005272 = new Vec3(
            local6_3_m7a9d345cbf005272.getX() - arg1_m7a9d345cbf005272.getX(),
            local6_3_m7a9d345cbf005272.getY() - arg1_m7a9d345cbf005272.getY(),
            local6_3_m7a9d345cbf005272.getZ() - arg1_m7a9d345cbf005272.getZ()
         );
         CompoundTag local8_5_m7a9d345cbf005272 = new CompoundTag();
         local6_3_m7a9d345cbf005272.save(local8_5_m7a9d345cbf005272);
         BlockPos local9_6_m7a9d345cbf005272;
         if (local6_3_m7a9d345cbf005272 instanceof Painting) {
            local9_6_m7a9d345cbf005272 = ((Painting)local6_3_m7a9d345cbf005272).getPos().subtract(arg1_m7a9d345cbf005272);
         } else {
            local9_6_m7a9d345cbf005272 = BlockPos.containing(local7_4_m7a9d345cbf005272);
         }

         this.entityInfoList
            .add(new StructureTemplate.StructureEntityInfo(local7_4_m7a9d345cbf005272, local9_6_m7a9d345cbf005272, local8_5_m7a9d345cbf005272.copy()));
      }
   }

   public BlockPos getZeroPositionWithTransform(BlockPos arg0_mba574a289665341c, Mirror arg1_mba574a289665341c, Rotation arg2_mba574a289665341c) {
      return getZeroPositionWithTransform(arg0_mba574a289665341c, arg1_mba574a289665341c, arg2_mba574a289665341c, this.getSize().getX(), this.getSize().getZ());
   }

   public boolean placeInWorld(
      ServerLevelAccessor arg0_mb05af8e5da02e367,
      BlockPos arg1_mb05af8e5da02e367,
      BlockPos arg2_mb05af8e5da02e367,
      StructurePlaceSettings arg3_mb05af8e5da02e367,
      RandomSource arg4_mb05af8e5da02e367,
      int arg5_mb05af8e5da02e367
   ) {
      if (this.palettes.isEmpty()) {
         return false;
      }

      List<StructureTemplate.StructureBlockInfo> local7_2_mb05af8e5da02e367 = arg3_mb05af8e5da02e367.getRandomPalette(this.palettes, arg1_mb05af8e5da02e367)
         .blocks();
      if ((!local7_2_mb05af8e5da02e367.isEmpty() || !arg3_mb05af8e5da02e367.isIgnoreEntities() && !this.entityInfoList.isEmpty())
         && this.size.getX() >= 1
         && this.size.getY() >= 1
         && this.size.getZ() >= 1) {
         BoundingBox local8_4_mb05af8e5da02e367 = arg3_mb05af8e5da02e367.getBoundingBox();
         List<BlockPos> local9_7_mb05af8e5da02e367 = Lists.newArrayListWithCapacity(
            arg3_mb05af8e5da02e367.shouldApplyWaterlogging() ? local7_2_mb05af8e5da02e367.size() : 0
         );
         List<BlockPos> local10_10_mb05af8e5da02e367 = Lists.newArrayListWithCapacity(
            arg3_mb05af8e5da02e367.shouldApplyWaterlogging() ? local7_2_mb05af8e5da02e367.size() : 0
         );
         List<Pair<BlockPos, CompoundTag>> local11_11_mb05af8e5da02e367 = Lists.newArrayListWithCapacity(local7_2_mb05af8e5da02e367.size());
         int local12_12_mb05af8e5da02e367 = Integer.MAX_VALUE;
         int local13_13_mb05af8e5da02e367 = Integer.MAX_VALUE;
         int local14_14_mb05af8e5da02e367 = Integer.MAX_VALUE;
         int local15_15_mb05af8e5da02e367 = Integer.MIN_VALUE;
         int local16_16_mb05af8e5da02e367 = Integer.MIN_VALUE;
         int local17_17_mb05af8e5da02e367 = Integer.MIN_VALUE;

         for (StructureTemplate.StructureBlockInfo local19_19_mb05af8e5da02e367 : processBlockInfos(
            arg0_mb05af8e5da02e367, arg1_mb05af8e5da02e367, arg2_mb05af8e5da02e367, arg3_mb05af8e5da02e367, local7_2_mb05af8e5da02e367
         )) {
            BlockPos local20_20_mb05af8e5da02e367 = local19_19_mb05af8e5da02e367.pos;
            if (local8_4_mb05af8e5da02e367 == null || local8_4_mb05af8e5da02e367.isInside(local20_20_mb05af8e5da02e367)) {
               FluidState local21_24_mb05af8e5da02e367 = arg3_mb05af8e5da02e367.shouldApplyWaterlogging()
                  ? arg0_mb05af8e5da02e367.getFluidState(local20_20_mb05af8e5da02e367)
                  : null;
               BlockState local22_25_mb05af8e5da02e367 = local19_19_mb05af8e5da02e367.state
                  .mirror(arg3_mb05af8e5da02e367.getMirror())
                  .rotate(arg3_mb05af8e5da02e367.getRotation());
               if (local19_19_mb05af8e5da02e367.nbt != null) {
                  BlockEntity local23_26_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getBlockEntity(local20_20_mb05af8e5da02e367);
                  Clearable.tryClear(local23_26_mb05af8e5da02e367);
                  arg0_mb05af8e5da02e367.setBlock(local20_20_mb05af8e5da02e367, Blocks.BARRIER.defaultBlockState(), 20);
               }

               if (arg0_mb05af8e5da02e367.setBlock(local20_20_mb05af8e5da02e367, local22_25_mb05af8e5da02e367, arg5_mb05af8e5da02e367)) {
                  local12_12_mb05af8e5da02e367 = Math.min(local12_12_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getX());
                  local13_13_mb05af8e5da02e367 = Math.min(local13_13_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getY());
                  local14_14_mb05af8e5da02e367 = Math.min(local14_14_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getZ());
                  local15_15_mb05af8e5da02e367 = Math.max(local15_15_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getX());
                  local16_16_mb05af8e5da02e367 = Math.max(local16_16_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getY());
                  local17_17_mb05af8e5da02e367 = Math.max(local17_17_mb05af8e5da02e367, local20_20_mb05af8e5da02e367.getZ());
                  local11_11_mb05af8e5da02e367.add(Pair.of(local20_20_mb05af8e5da02e367, local19_19_mb05af8e5da02e367.nbt));
                  if (local19_19_mb05af8e5da02e367.nbt != null) {
                     BlockEntity local23_28_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getBlockEntity(local20_20_mb05af8e5da02e367);
                     if (local23_28_mb05af8e5da02e367 != null) {
                        if (local23_28_mb05af8e5da02e367 instanceof RandomizableContainer) {
                           local19_19_mb05af8e5da02e367.nbt.putLong("LootTableSeed", arg4_mb05af8e5da02e367.nextLong());
                        }

                        local23_28_mb05af8e5da02e367.loadWithComponents(local19_19_mb05af8e5da02e367.nbt, arg0_mb05af8e5da02e367.registryAccess());
                     }
                  }

                  if (local21_24_mb05af8e5da02e367 != null) {
                     if (local22_25_mb05af8e5da02e367.getFluidState().isSource()) {
                        local10_10_mb05af8e5da02e367.add(local20_20_mb05af8e5da02e367);
                     } else if (local22_25_mb05af8e5da02e367.getBlock() instanceof LiquidBlockContainer) {
                        ((LiquidBlockContainer)local22_25_mb05af8e5da02e367.getBlock())
                           .placeLiquid(arg0_mb05af8e5da02e367, local20_20_mb05af8e5da02e367, local22_25_mb05af8e5da02e367, local21_24_mb05af8e5da02e367);
                        if (!local21_24_mb05af8e5da02e367.isSource()) {
                           local9_7_mb05af8e5da02e367.add(local20_20_mb05af8e5da02e367);
                        }
                     }
                  }
               }
            }
         }

         boolean local18_34_mb05af8e5da02e367 = true;
         Direction[] local19_35_mb05af8e5da02e367 = new Direction[]{Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

         while (local18_34_mb05af8e5da02e367 && !local9_7_mb05af8e5da02e367.isEmpty()) {
            local18_34_mb05af8e5da02e367 = false;
            Iterator<BlockPos> local20_36_mb05af8e5da02e367 = local9_7_mb05af8e5da02e367.iterator();

            while (local20_36_mb05af8e5da02e367.hasNext()) {
               BlockPos local21_37_mb05af8e5da02e367 = local20_36_mb05af8e5da02e367.next();
               FluidState local22_38_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getFluidState(local21_37_mb05af8e5da02e367);

               for (int local23_39_mb05af8e5da02e367 = 0;
                  local23_39_mb05af8e5da02e367 < local19_35_mb05af8e5da02e367.length && !local22_38_mb05af8e5da02e367.isSource();
                  local23_39_mb05af8e5da02e367++
               ) {
                  BlockPos local24_40_mb05af8e5da02e367 = local21_37_mb05af8e5da02e367.relative(local19_35_mb05af8e5da02e367[local23_39_mb05af8e5da02e367]);
                  FluidState local25_41_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getFluidState(local24_40_mb05af8e5da02e367);
                  if (local25_41_mb05af8e5da02e367.isSource() && !local10_10_mb05af8e5da02e367.contains(local24_40_mb05af8e5da02e367)) {
                     local22_38_mb05af8e5da02e367 = local25_41_mb05af8e5da02e367;
                  }
               }

               if (local22_38_mb05af8e5da02e367.isSource()) {
                  BlockState local23_44_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getBlockState(local21_37_mb05af8e5da02e367);
                  Block local24_45_mb05af8e5da02e367 = local23_44_mb05af8e5da02e367.getBlock();
                  if (local24_45_mb05af8e5da02e367 instanceof LiquidBlockContainer) {
                     ((LiquidBlockContainer)local24_45_mb05af8e5da02e367)
                        .placeLiquid(arg0_mb05af8e5da02e367, local21_37_mb05af8e5da02e367, local23_44_mb05af8e5da02e367, local22_38_mb05af8e5da02e367);
                     local18_34_mb05af8e5da02e367 = true;
                     local20_36_mb05af8e5da02e367.remove();
                  }
               }
            }
         }

         if (local12_12_mb05af8e5da02e367 <= local15_15_mb05af8e5da02e367) {
            if (!arg3_mb05af8e5da02e367.getKnownShape()) {
               DiscreteVoxelShape local20_49_mb05af8e5da02e367 = new BitSetDiscreteVoxelShape(
                  local15_15_mb05af8e5da02e367 - local12_12_mb05af8e5da02e367 + 1,
                  local16_16_mb05af8e5da02e367 - local13_13_mb05af8e5da02e367 + 1,
                  local17_17_mb05af8e5da02e367 - local14_14_mb05af8e5da02e367 + 1
               );
               int local21_50_mb05af8e5da02e367 = local12_12_mb05af8e5da02e367;
               int local22_51_mb05af8e5da02e367 = local13_13_mb05af8e5da02e367;
               int local23_52_mb05af8e5da02e367 = local14_14_mb05af8e5da02e367;

               for (Pair<BlockPos, CompoundTag> local25_54_mb05af8e5da02e367 : local11_11_mb05af8e5da02e367) {
                  BlockPos local26_55_mb05af8e5da02e367 = local25_54_mb05af8e5da02e367.getFirst();
                  local20_49_mb05af8e5da02e367.fill(
                     local26_55_mb05af8e5da02e367.getX() - local21_50_mb05af8e5da02e367,
                     local26_55_mb05af8e5da02e367.getY() - local22_51_mb05af8e5da02e367,
                     local26_55_mb05af8e5da02e367.getZ() - local23_52_mb05af8e5da02e367
                  );
               }

               updateShapeAtEdge(
                  arg0_mb05af8e5da02e367,
                  arg5_mb05af8e5da02e367,
                  local20_49_mb05af8e5da02e367,
                  local21_50_mb05af8e5da02e367,
                  local22_51_mb05af8e5da02e367,
                  local23_52_mb05af8e5da02e367
               );
            }

            for (Pair<BlockPos, CompoundTag> local21_60_mb05af8e5da02e367 : local11_11_mb05af8e5da02e367) {
               BlockPos local22_61_mb05af8e5da02e367 = local21_60_mb05af8e5da02e367.getFirst();
               if (!arg3_mb05af8e5da02e367.getKnownShape()) {
                  BlockState local23_62_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getBlockState(local22_61_mb05af8e5da02e367);
                  BlockState local24_63_mb05af8e5da02e367 = Block.updateFromNeighbourShapes(
                     local23_62_mb05af8e5da02e367, arg0_mb05af8e5da02e367, local22_61_mb05af8e5da02e367
                  );
                  if (local23_62_mb05af8e5da02e367 != local24_63_mb05af8e5da02e367) {
                     arg0_mb05af8e5da02e367.setBlock(local22_61_mb05af8e5da02e367, local24_63_mb05af8e5da02e367, arg5_mb05af8e5da02e367 & -2 | 16);
                  }

                  arg0_mb05af8e5da02e367.blockUpdated(local22_61_mb05af8e5da02e367, local24_63_mb05af8e5da02e367.getBlock());
               }

               if (local21_60_mb05af8e5da02e367.getSecond() != null) {
                  BlockEntity local23_66_mb05af8e5da02e367 = arg0_mb05af8e5da02e367.getBlockEntity(local22_61_mb05af8e5da02e367);
                  if (local23_66_mb05af8e5da02e367 != null) {
                     local23_66_mb05af8e5da02e367.setChanged();
                  }
               }
            }
         }

         if (!arg3_mb05af8e5da02e367.isIgnoreEntities()) {
            this.placeEntities(
               arg0_mb05af8e5da02e367,
               arg1_mb05af8e5da02e367,
               arg3_mb05af8e5da02e367.getMirror(),
               arg3_mb05af8e5da02e367.getRotation(),
               arg3_mb05af8e5da02e367.getRotationPivot(),
               local8_4_mb05af8e5da02e367,
               arg3_mb05af8e5da02e367.shouldFinalizeEntities()
            );
         }

         return true;
      } else {
         return false;
      }
   }

   public void setAuthor(String arg0_m87d01e891dad89a6) {
      this.author = arg0_m87d01e891dad89a6;
   }

   private void placeEntities(
      ServerLevelAccessor arg0_m654181f2e9849c78,
      BlockPos arg1_m654181f2e9849c78,
      Mirror arg2_m654181f2e9849c78,
      Rotation arg3_m654181f2e9849c78,
      BlockPos arg4_m654181f2e9849c78,
      @Nullable BoundingBox arg5_m654181f2e9849c78,
      boolean arg6_m654181f2e9849c78
   ) {
      for (StructureTemplate.StructureEntityInfo local9_2_m654181f2e9849c78 : this.entityInfoList) {
         BlockPos local10_3_m654181f2e9849c78 = transform(
               local9_2_m654181f2e9849c78.blockPos, arg2_m654181f2e9849c78, arg3_m654181f2e9849c78, arg4_m654181f2e9849c78
            )
            .offset(arg1_m654181f2e9849c78);
         if (arg5_m654181f2e9849c78 == null || arg5_m654181f2e9849c78.isInside(local10_3_m654181f2e9849c78)) {
            CompoundTag local11_5_m654181f2e9849c78 = local9_2_m654181f2e9849c78.nbt.copy();
            Vec3 local12_6_m654181f2e9849c78 = transform(local9_2_m654181f2e9849c78.pos, arg2_m654181f2e9849c78, arg3_m654181f2e9849c78, arg4_m654181f2e9849c78);
            Vec3 local13_7_m654181f2e9849c78 = local12_6_m654181f2e9849c78.add(
               arg1_m654181f2e9849c78.getX(), arg1_m654181f2e9849c78.getY(), arg1_m654181f2e9849c78.getZ()
            );
            ListTag local14_8_m654181f2e9849c78 = new ListTag();
            local14_8_m654181f2e9849c78.add(DoubleTag.valueOf(local13_7_m654181f2e9849c78.x));
            local14_8_m654181f2e9849c78.add(DoubleTag.valueOf(local13_7_m654181f2e9849c78.y));
            local14_8_m654181f2e9849c78.add(DoubleTag.valueOf(local13_7_m654181f2e9849c78.z));
            local11_5_m654181f2e9849c78.put("Pos", local14_8_m654181f2e9849c78);
            local11_5_m654181f2e9849c78.remove("UUID");
            createEntityIgnoreException(arg0_m654181f2e9849c78, local11_5_m654181f2e9849c78)
               .ifPresent(
                  arg5_m65662b8df340a498 -> {
                     float local6_1_m65662b8df340a498 = arg5_m65662b8df340a498.rotate(arg3_m654181f2e9849c78);
                     local6_1_m65662b8df340a498 += arg5_m65662b8df340a498.mirror(arg2_m654181f2e9849c78) - arg5_m65662b8df340a498.getYRot();
                     arg5_m65662b8df340a498.moveTo(
                        local13_7_m654181f2e9849c78.x,
                        local13_7_m654181f2e9849c78.y,
                        local13_7_m654181f2e9849c78.z,
                        local6_1_m65662b8df340a498,
                        arg5_m65662b8df340a498.getXRot()
                     );
                     if (arg6_m654181f2e9849c78 && arg5_m65662b8df340a498 instanceof Mob) {
                        ((Mob)arg5_m65662b8df340a498)
                           .finalizeSpawn(
                              arg0_m654181f2e9849c78,
                              arg0_m654181f2e9849c78.getCurrentDifficultyAt(BlockPos.containing(local13_7_m654181f2e9849c78)),
                              EntitySpawnReason.STRUCTURE,
                              null
                           );
                     }

                     arg0_m654181f2e9849c78.addFreshEntityWithPassengers(arg5_m65662b8df340a498);
                  }
               );
         }
      }
   }

   public static JigsawBlockEntity.JointType getJointType(CompoundTag arg0_m91ef969663593dfa, BlockState arg1_m91ef969663593dfa) {
      return JigsawBlockEntity.JointType.CODEC
         .byName(
            arg0_m91ef969663593dfa.getString("joint"),
            () -> JigsawBlock.getFrontFacing(arg1_m91ef969663593dfa).getAxis().isHorizontal()
               ? JigsawBlockEntity.JointType.ALIGNED
               : JigsawBlockEntity.JointType.ROLLABLE
         );
   }

   private void loadPalette(HolderGetter<Block> arg0_m61c73750cd9236fa, ListTag arg1_m61c73750cd9236fa, ListTag arg2_m61c73750cd9236fa) {
      StructureTemplate.SimplePalette local4_1_m61c73750cd9236fa = new StructureTemplate.SimplePalette();

      for (int local5_2_m61c73750cd9236fa = 0; local5_2_m61c73750cd9236fa < arg1_m61c73750cd9236fa.size(); local5_2_m61c73750cd9236fa++) {
         local4_1_m61c73750cd9236fa.addMapping(
            NbtUtils.readBlockState(arg0_m61c73750cd9236fa, arg1_m61c73750cd9236fa.getCompound(local5_2_m61c73750cd9236fa)), local5_2_m61c73750cd9236fa
         );
      }

      List<StructureTemplate.StructureBlockInfo> local5_4_m61c73750cd9236fa = Lists.newArrayList();
      List<StructureTemplate.StructureBlockInfo> local6_5_m61c73750cd9236fa = Lists.newArrayList();
      List<StructureTemplate.StructureBlockInfo> local7_6_m61c73750cd9236fa = Lists.newArrayList();

      for (int local8_7_m61c73750cd9236fa = 0; local8_7_m61c73750cd9236fa < arg2_m61c73750cd9236fa.size(); local8_7_m61c73750cd9236fa++) {
         CompoundTag local9_8_m61c73750cd9236fa = arg2_m61c73750cd9236fa.getCompound(local8_7_m61c73750cd9236fa);
         ListTag local10_9_m61c73750cd9236fa = local9_8_m61c73750cd9236fa.getList("pos", 3);
         BlockPos local11_10_m61c73750cd9236fa = new BlockPos(
            local10_9_m61c73750cd9236fa.getInt(0), local10_9_m61c73750cd9236fa.getInt(1), local10_9_m61c73750cd9236fa.getInt(2)
         );
         BlockState local12_11_m61c73750cd9236fa = local4_1_m61c73750cd9236fa.stateFor(local9_8_m61c73750cd9236fa.getInt("state"));
         CompoundTag local13_12_m61c73750cd9236fa;
         if (local9_8_m61c73750cd9236fa.contains("nbt")) {
            local13_12_m61c73750cd9236fa = local9_8_m61c73750cd9236fa.getCompound("nbt");
         } else {
            local13_12_m61c73750cd9236fa = null;
         }

         StructureTemplate.StructureBlockInfo local14_15_m61c73750cd9236fa = new StructureTemplate.StructureBlockInfo(
            local11_10_m61c73750cd9236fa, local12_11_m61c73750cd9236fa, local13_12_m61c73750cd9236fa
         );
         addToLists(local14_15_m61c73750cd9236fa, local5_4_m61c73750cd9236fa, local6_5_m61c73750cd9236fa, local7_6_m61c73750cd9236fa);
      }

      List<StructureTemplate.StructureBlockInfo> local8_18_m61c73750cd9236fa = buildInfoList(
         local5_4_m61c73750cd9236fa, local6_5_m61c73750cd9236fa, local7_6_m61c73750cd9236fa
      );
      this.palettes.add(new StructureTemplate.Palette(local8_18_m61c73750cd9236fa));
   }

   public static Vec3 transform(Vec3 arg0_mf1622261c8257b85, Mirror arg1_mf1622261c8257b85, Rotation arg2_mf1622261c8257b85, BlockPos arg3_mf1622261c8257b85) {
      double local4_1_mf1622261c8257b85 = arg0_mf1622261c8257b85.x;
      double local6_2_mf1622261c8257b85 = arg0_mf1622261c8257b85.y;
      double local8_3_mf1622261c8257b85 = arg0_mf1622261c8257b85.z;
      boolean local10_4_mf1622261c8257b85 = true;
      switch (arg1_mf1622261c8257b85) {
         case LEFT_RIGHT:
            local8_3_mf1622261c8257b85 = 1.0 - local8_3_mf1622261c8257b85;
            break;
         case FRONT_BACK:
            local4_1_mf1622261c8257b85 = 1.0 - local4_1_mf1622261c8257b85;
            break;
         default:
            local10_4_mf1622261c8257b85 = false;
      }

      int local11_9_mf1622261c8257b85 = arg3_mf1622261c8257b85.getX();
      int local12_10_mf1622261c8257b85 = arg3_mf1622261c8257b85.getZ();
      switch (arg2_mf1622261c8257b85) {
         case COUNTERCLOCKWISE_90:
            return new Vec3(
               local11_9_mf1622261c8257b85 - local12_10_mf1622261c8257b85 + local8_3_mf1622261c8257b85,
               local6_2_mf1622261c8257b85,
               local11_9_mf1622261c8257b85 + local12_10_mf1622261c8257b85 + 1 - local4_1_mf1622261c8257b85
            );
         case CLOCKWISE_90:
            return new Vec3(
               local11_9_mf1622261c8257b85 + local12_10_mf1622261c8257b85 + 1 - local8_3_mf1622261c8257b85,
               local6_2_mf1622261c8257b85,
               local12_10_mf1622261c8257b85 - local11_9_mf1622261c8257b85 + local4_1_mf1622261c8257b85
            );
         case CLOCKWISE_180:
            return new Vec3(
               local11_9_mf1622261c8257b85 + local11_9_mf1622261c8257b85 + 1 - local4_1_mf1622261c8257b85,
               local6_2_mf1622261c8257b85,
               local12_10_mf1622261c8257b85 + local12_10_mf1622261c8257b85 + 1 - local8_3_mf1622261c8257b85
            );
         default:
            return local10_4_mf1622261c8257b85
               ? new Vec3(local4_1_mf1622261c8257b85, local6_2_mf1622261c8257b85, local8_3_mf1622261c8257b85)
               : arg0_mf1622261c8257b85;
      }
   }

   public BlockPos calculateConnectedPosition(
      StructurePlaceSettings arg0_mdc921f79ac6b9dd1,
      BlockPos arg1_mdc921f79ac6b9dd1,
      StructurePlaceSettings arg2_mdc921f79ac6b9dd1,
      BlockPos arg3_mdc921f79ac6b9dd1
   ) {
      BlockPos local5_1_mdc921f79ac6b9dd1 = calculateRelativePosition(arg0_mdc921f79ac6b9dd1, arg1_mdc921f79ac6b9dd1);
      BlockPos local6_2_mdc921f79ac6b9dd1 = calculateRelativePosition(arg2_mdc921f79ac6b9dd1, arg3_mdc921f79ac6b9dd1);
      return local5_1_mdc921f79ac6b9dd1.subtract(local6_2_mdc921f79ac6b9dd1);
   }

   private static void addToLists(
      StructureTemplate.StructureBlockInfo arg0_mc9f48c73fafc46f5,
      List<StructureTemplate.StructureBlockInfo> arg1_mc9f48c73fafc46f5,
      List<StructureTemplate.StructureBlockInfo> arg2_mc9f48c73fafc46f5,
      List<StructureTemplate.StructureBlockInfo> arg3_mc9f48c73fafc46f5
   ) {
      if (arg0_mc9f48c73fafc46f5.nbt != null) {
         arg2_mc9f48c73fafc46f5.add(arg0_mc9f48c73fafc46f5);
      } else if (!arg0_mc9f48c73fafc46f5.state.getBlock().hasDynamicShape()
         && arg0_mc9f48c73fafc46f5.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
         arg1_mc9f48c73fafc46f5.add(arg0_mc9f48c73fafc46f5);
      } else {
         arg3_mc9f48c73fafc46f5.add(arg0_mc9f48c73fafc46f5);
      }
   }

   public record JigsawBlockInfo(
      StructureTemplate.StructureBlockInfo info,
      JigsawBlockEntity.JointType jointType,
      ResourceLocation name,
      ResourceLocation pool,
      ResourceLocation target,
      int placementPriority,
      int selectionPriority
   ) {
      public StructureTemplate.JigsawBlockInfo withInfo(StructureTemplate.StructureBlockInfo arg0_m6e330f9a9ae275dc) {
         return new StructureTemplate.JigsawBlockInfo(
            arg0_m6e330f9a9ae275dc, this.jointType, this.name, this.pool, this.target, this.placementPriority, this.selectionPriority
         );
      }

      @Override
      public String toString() {
         return String.format(
            Locale.ROOT,
            "<JigsawBlockInfo | %s | %s | name: %s | pool: %s | target: %s | placement: %d | selection: %d | %s>",
            this.info.pos,
            this.info.state,
            this.name,
            this.pool,
            this.target,
            this.placementPriority,
            this.selectionPriority,
            this.info.nbt
         );
      }

      public static StructureTemplate.JigsawBlockInfo of(StructureTemplate.StructureBlockInfo arg0_m6fcd0e47a530107e) {
         CompoundTag local1_1_m6fcd0e47a530107e = Objects.requireNonNull(arg0_m6fcd0e47a530107e.nbt(), () -> arg0_m6fcd0e47a530107e + " nbt was null");
         return new StructureTemplate.JigsawBlockInfo(
            arg0_m6fcd0e47a530107e,
            StructureTemplate.getJointType(local1_1_m6fcd0e47a530107e, arg0_m6fcd0e47a530107e.state()),
            ResourceLocation.parse(local1_1_m6fcd0e47a530107e.getString("name")),
            ResourceLocation.parse(local1_1_m6fcd0e47a530107e.getString("pool")),
            ResourceLocation.parse(local1_1_m6fcd0e47a530107e.getString("target")),
            local1_1_m6fcd0e47a530107e.getInt("placement_priority"),
            local1_1_m6fcd0e47a530107e.getInt("selection_priority")
         );
      }
   }

   public static final class Palette {
      private final List<StructureTemplate.StructureBlockInfo> blocks;
      private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newHashMap();
      @Nullable
      private List<StructureTemplate.JigsawBlockInfo> cachedJigsaws;

      Palette(List<StructureTemplate.StructureBlockInfo> var1) {
         this.blocks = var1;
      }

      public List<StructureTemplate.JigsawBlockInfo> jigsaws() {
         if (this.cachedJigsaws == null) {
            this.cachedJigsaws = this.blocks(Blocks.JIGSAW).stream().map(StructureTemplate.JigsawBlockInfo::of).toList();
         }

         return this.cachedJigsaws;
      }

      public List<StructureTemplate.StructureBlockInfo> blocks() {
         return this.blocks;
      }

      public List<StructureTemplate.StructureBlockInfo> blocks(Block var1) {
         return this.cache.computeIfAbsent(var1, var1x -> this.blocks.stream().filter(var1xx -> var1xx.state.is(var1x)).collect(Collectors.toList()));
      }
   }

   static class SimplePalette implements Iterable<BlockState> {
      public static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
      private final IdMapper<BlockState> ids = new IdMapper<>(16);
      private int lastId;

      public int idFor(BlockState arg0_m010bb74b77dfe258) {
         int local2_1_m010bb74b77dfe258 = this.ids.getId(arg0_m010bb74b77dfe258);
         if (local2_1_m010bb74b77dfe258 == -1) {
            local2_1_m010bb74b77dfe258 = this.lastId++;
            this.ids.addMapping(arg0_m010bb74b77dfe258, local2_1_m010bb74b77dfe258);
         }

         return local2_1_m010bb74b77dfe258;
      }

      @Nullable
      public BlockState stateFor(int arg0_m175cb01458ed3536) {
         BlockState local2_1_m175cb01458ed3536 = this.ids.byId(arg0_m175cb01458ed3536);
         return local2_1_m175cb01458ed3536 == null ? DEFAULT_BLOCK_STATE : local2_1_m175cb01458ed3536;
      }

      public void addMapping(BlockState arg0_m7028fc43a29e2ae8, int arg1_m7028fc43a29e2ae8) {
         this.ids.addMapping(arg0_m7028fc43a29e2ae8, arg1_m7028fc43a29e2ae8);
      }

      @Override
      public Iterator<BlockState> iterator() {
         return this.ids.iterator();
      }
   }

   public record StructureBlockInfo(BlockPos pos, BlockState state, @Nullable CompoundTag nbt) {
      @Override
      public String toString() {
         return String.format(Locale.ROOT, "<StructureBlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt);
      }
   }

   public static class StructureEntityInfo {
      public final Vec3 pos;
      public final BlockPos blockPos;
      public final CompoundTag nbt;

      public StructureEntityInfo(Vec3 var1, BlockPos var2, CompoundTag var3) {
         this.pos = var1;
         this.blockPos = var2;
         this.nbt = var3;
      }
   }
}
