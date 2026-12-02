package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableSet;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootTable;
import org.slf4j.Logger;

public abstract class StructurePiece {
   private static final Logger LOGGER = LogUtils.getLogger();
   protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
   protected BoundingBox boundingBox;
   @Nullable
   private Direction orientation;
   private Mirror mirror;
   private Rotation rotation;
   protected int genDepth;
   private final StructurePieceType type;
   private static final Set<Block> SHAPE_CHECK_BLOCKS = ImmutableSet.<Block>builder()
      .add(Blocks.NETHER_BRICK_FENCE)
      .add(Blocks.TORCH)
      .add(Blocks.WALL_TORCH)
      .add(Blocks.OAK_FENCE)
      .add(Blocks.SPRUCE_FENCE)
      .add(Blocks.DARK_OAK_FENCE)
      .add(Blocks.PALE_OAK_FENCE)
      .add(Blocks.ACACIA_FENCE)
      .add(Blocks.BIRCH_FENCE)
      .add(Blocks.JUNGLE_FENCE)
      .add(Blocks.LADDER)
      .add(Blocks.IRON_BARS)
      .build();

   public boolean isCloseToChunk(ChunkPos arg0_m861401358c521b66, int arg1_m861401358c521b66) {
      int local3_1_m861401358c521b66 = arg0_m861401358c521b66.getMinBlockX();
      int local4_2_m861401358c521b66 = arg0_m861401358c521b66.getMinBlockZ();
      return this.boundingBox
         .intersects(
            local3_1_m861401358c521b66 - arg1_m861401358c521b66,
            local4_2_m861401358c521b66 - arg1_m861401358c521b66,
            local3_1_m861401358c521b66 + 15 + arg1_m861401358c521b66,
            local4_2_m861401358c521b66 + 15 + arg1_m861401358c521b66
         );
   }

   public StructurePieceType getType() {
      return this.type;
   }

   public abstract void postProcess(
      WorldGenLevel var1, StructureManager var2, ChunkGenerator var3, RandomSource var4, BoundingBox var5, ChunkPos var6, BlockPos var7
   );

   protected static BoundingBox makeBoundingBox(
      int arg0_m8414526dfcede785,
      int arg1_m8414526dfcede785,
      int arg2_m8414526dfcede785,
      Direction arg3_m8414526dfcede785,
      int arg4_m8414526dfcede785,
      int arg5_m8414526dfcede785,
      int arg6_m8414526dfcede785
   ) {
      return arg3_m8414526dfcede785.getAxis() == Direction.Axis.Z
         ? new BoundingBox(
            arg0_m8414526dfcede785,
            arg1_m8414526dfcede785,
            arg2_m8414526dfcede785,
            arg0_m8414526dfcede785 + arg4_m8414526dfcede785 - 1,
            arg1_m8414526dfcede785 + arg5_m8414526dfcede785 - 1,
            arg2_m8414526dfcede785 + arg6_m8414526dfcede785 - 1
         )
         : new BoundingBox(
            arg0_m8414526dfcede785,
            arg1_m8414526dfcede785,
            arg2_m8414526dfcede785,
            arg0_m8414526dfcede785 + arg6_m8414526dfcede785 - 1,
            arg1_m8414526dfcede785 + arg5_m8414526dfcede785 - 1,
            arg2_m8414526dfcede785 + arg4_m8414526dfcede785 - 1
         );
   }

   protected int getWorldY(int arg0_m854885d867b04820) {
      return this.getOrientation() == null ? arg0_m854885d867b04820 : arg0_m854885d867b04820 + this.boundingBox.minY();
   }

   public static BlockState reorient(BlockGetter arg0_m906221332d015c56, BlockPos arg1_m906221332d015c56, BlockState arg2_m906221332d015c56) {
      Direction local3_1_m906221332d015c56 = null;

      for (Direction local5_3_m906221332d015c56 : Direction.Plane.HORIZONTAL) {
         BlockPos local6_4_m906221332d015c56 = arg1_m906221332d015c56.relative(local5_3_m906221332d015c56);
         BlockState local7_5_m906221332d015c56 = arg0_m906221332d015c56.getBlockState(local6_4_m906221332d015c56);
         if (local7_5_m906221332d015c56.is(Blocks.CHEST)) {
            return arg2_m906221332d015c56;
         }

         if (local7_5_m906221332d015c56.isSolidRender()) {
            if (local3_1_m906221332d015c56 != null) {
               local3_1_m906221332d015c56 = null;
               break;
            }

            local3_1_m906221332d015c56 = local5_3_m906221332d015c56;
         }
      }

      if (local3_1_m906221332d015c56 != null) {
         return arg2_m906221332d015c56.setValue(HorizontalDirectionalBlock.FACING, local3_1_m906221332d015c56.getOpposite());
      }

      Direction local4_11_m906221332d015c56 = arg2_m906221332d015c56.getValue(HorizontalDirectionalBlock.FACING);
      BlockPos local5_12_m906221332d015c56 = arg1_m906221332d015c56.relative(local4_11_m906221332d015c56);
      if (arg0_m906221332d015c56.getBlockState(local5_12_m906221332d015c56).isSolidRender()) {
         local4_11_m906221332d015c56 = local4_11_m906221332d015c56.getOpposite();
         local5_12_m906221332d015c56 = arg1_m906221332d015c56.relative(local4_11_m906221332d015c56);
      }

      if (arg0_m906221332d015c56.getBlockState(local5_12_m906221332d015c56).isSolidRender()) {
         local4_11_m906221332d015c56 = local4_11_m906221332d015c56.getClockWise();
         local5_12_m906221332d015c56 = arg1_m906221332d015c56.relative(local4_11_m906221332d015c56);
      }

      if (arg0_m906221332d015c56.getBlockState(local5_12_m906221332d015c56).isSolidRender()) {
         local4_11_m906221332d015c56 = local4_11_m906221332d015c56.getOpposite();
         local5_12_m906221332d015c56 = arg1_m906221332d015c56.relative(local4_11_m906221332d015c56);
      }

      return arg2_m906221332d015c56.setValue(HorizontalDirectionalBlock.FACING, local4_11_m906221332d015c56);
   }

   protected int getWorldZ(int arg0_m29e184cab1da1c19, int arg1_m29e184cab1da1c19) {
      Direction local3_1_m29e184cab1da1c19 = this.getOrientation();
      if (local3_1_m29e184cab1da1c19 == null) {
         return arg1_m29e184cab1da1c19;
      }

      switch (local3_1_m29e184cab1da1c19) {
         case NORTH:
            return this.boundingBox.maxZ() - arg1_m29e184cab1da1c19;
         case SOUTH:
            return this.boundingBox.minZ() + arg1_m29e184cab1da1c19;
         case WEST:
         case EAST:
            return this.boundingBox.minZ() + arg0_m29e184cab1da1c19;
         default:
            return arg1_m29e184cab1da1c19;
      }
   }

   protected void generateBox(
      WorldGenLevel arg0_md7083f1b5cf19c32,
      BoundingBox arg1_md7083f1b5cf19c32,
      int arg2_md7083f1b5cf19c32,
      int arg3_md7083f1b5cf19c32,
      int arg4_md7083f1b5cf19c32,
      int arg5_md7083f1b5cf19c32,
      int arg6_md7083f1b5cf19c32,
      int arg7_md7083f1b5cf19c32,
      boolean arg8_md7083f1b5cf19c32,
      RandomSource arg9_md7083f1b5cf19c32,
      StructurePiece.BlockSelector arg10_md7083f1b5cf19c32
   ) {
      for (int local12_1_md7083f1b5cf19c32 = arg3_md7083f1b5cf19c32; local12_1_md7083f1b5cf19c32 <= arg6_md7083f1b5cf19c32; local12_1_md7083f1b5cf19c32++) {
         for (int local13_2_md7083f1b5cf19c32 = arg2_md7083f1b5cf19c32; local13_2_md7083f1b5cf19c32 <= arg5_md7083f1b5cf19c32; local13_2_md7083f1b5cf19c32++) {
            for (int local14_3_md7083f1b5cf19c32 = arg4_md7083f1b5cf19c32; local14_3_md7083f1b5cf19c32 <= arg7_md7083f1b5cf19c32; local14_3_md7083f1b5cf19c32++) {
               if (!arg8_md7083f1b5cf19c32
                  || !this.getBlock(
                        arg0_md7083f1b5cf19c32, local13_2_md7083f1b5cf19c32, local12_1_md7083f1b5cf19c32, local14_3_md7083f1b5cf19c32, arg1_md7083f1b5cf19c32
                     )
                     .isAir()) {
                  arg10_md7083f1b5cf19c32.next(
                     arg9_md7083f1b5cf19c32,
                     local13_2_md7083f1b5cf19c32,
                     local12_1_md7083f1b5cf19c32,
                     local14_3_md7083f1b5cf19c32,
                     local12_1_md7083f1b5cf19c32 == arg3_md7083f1b5cf19c32
                        || local12_1_md7083f1b5cf19c32 == arg6_md7083f1b5cf19c32
                        || local13_2_md7083f1b5cf19c32 == arg2_md7083f1b5cf19c32
                        || local13_2_md7083f1b5cf19c32 == arg5_md7083f1b5cf19c32
                        || local14_3_md7083f1b5cf19c32 == arg4_md7083f1b5cf19c32
                        || local14_3_md7083f1b5cf19c32 == arg7_md7083f1b5cf19c32
                  );
                  this.placeBlock(
                     arg0_md7083f1b5cf19c32,
                     arg10_md7083f1b5cf19c32.getNext(),
                     local13_2_md7083f1b5cf19c32,
                     local12_1_md7083f1b5cf19c32,
                     local14_3_md7083f1b5cf19c32,
                     arg1_md7083f1b5cf19c32
                  );
               }
            }
         }
      }
   }

   public BoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   protected void generateAirBox(
      WorldGenLevel arg0_m221c3e2be21d939b,
      BoundingBox arg1_m221c3e2be21d939b,
      int arg2_m221c3e2be21d939b,
      int arg3_m221c3e2be21d939b,
      int arg4_m221c3e2be21d939b,
      int arg5_m221c3e2be21d939b,
      int arg6_m221c3e2be21d939b,
      int arg7_m221c3e2be21d939b
   ) {
      for (int local9_1_m221c3e2be21d939b = arg3_m221c3e2be21d939b; local9_1_m221c3e2be21d939b <= arg6_m221c3e2be21d939b; local9_1_m221c3e2be21d939b++) {
         for (int local10_2_m221c3e2be21d939b = arg2_m221c3e2be21d939b; local10_2_m221c3e2be21d939b <= arg5_m221c3e2be21d939b; local10_2_m221c3e2be21d939b++) {
            for (int local11_3_m221c3e2be21d939b = arg4_m221c3e2be21d939b; local11_3_m221c3e2be21d939b <= arg7_m221c3e2be21d939b; local11_3_m221c3e2be21d939b++) {
               this.placeBlock(
                  arg0_m221c3e2be21d939b,
                  Blocks.AIR.defaultBlockState(),
                  local10_2_m221c3e2be21d939b,
                  local9_1_m221c3e2be21d939b,
                  local11_3_m221c3e2be21d939b,
                  arg1_m221c3e2be21d939b
               );
            }
         }
      }
   }

   public void setGenDepth(int arg0_m7efbe232a8fba389) {
      this.genDepth = arg0_m7efbe232a8fba389;
   }

   public void move(int arg0_m484e99b28b11f985, int arg1_m484e99b28b11f985, int arg2_m484e99b28b11f985) {
      this.boundingBox.move(arg0_m484e99b28b11f985, arg1_m484e99b28b11f985, arg2_m484e99b28b11f985);
   }

   protected void generateBox(
      WorldGenLevel arg0_m6d4c59f104fc0f94,
      BoundingBox arg1_m6d4c59f104fc0f94,
      BoundingBox arg2_m6d4c59f104fc0f94,
      boolean arg3_m6d4c59f104fc0f94,
      RandomSource arg4_m6d4c59f104fc0f94,
      StructurePiece.BlockSelector arg5_m6d4c59f104fc0f94
   ) {
      this.generateBox(
         arg0_m6d4c59f104fc0f94,
         arg1_m6d4c59f104fc0f94,
         arg2_m6d4c59f104fc0f94.minX(),
         arg2_m6d4c59f104fc0f94.minY(),
         arg2_m6d4c59f104fc0f94.minZ(),
         arg2_m6d4c59f104fc0f94.maxX(),
         arg2_m6d4c59f104fc0f94.maxY(),
         arg2_m6d4c59f104fc0f94.maxZ(),
         arg3_m6d4c59f104fc0f94,
         arg4_m6d4c59f104fc0f94,
         arg5_m6d4c59f104fc0f94
      );
   }

   public int getGenDepth() {
      return this.genDepth;
   }

   protected void generateMaybeBox(
      WorldGenLevel arg0_m51319a018575e016,
      BoundingBox arg1_m51319a018575e016,
      RandomSource arg2_m51319a018575e016,
      float arg3_m51319a018575e016,
      int arg4_m51319a018575e016,
      int arg5_m51319a018575e016,
      int arg6_m51319a018575e016,
      int arg7_m51319a018575e016,
      int arg8_m51319a018575e016,
      int arg9_m51319a018575e016,
      BlockState arg10_m51319a018575e016,
      BlockState arg11_m51319a018575e016,
      boolean arg12_m51319a018575e016,
      boolean arg13_m51319a018575e016
   ) {
      for (int local15_1_m51319a018575e016 = arg5_m51319a018575e016; local15_1_m51319a018575e016 <= arg8_m51319a018575e016; local15_1_m51319a018575e016++) {
         for (int local16_2_m51319a018575e016 = arg4_m51319a018575e016; local16_2_m51319a018575e016 <= arg7_m51319a018575e016; local16_2_m51319a018575e016++) {
            for (int local17_3_m51319a018575e016 = arg6_m51319a018575e016; local17_3_m51319a018575e016 <= arg9_m51319a018575e016; local17_3_m51319a018575e016++) {
               if (!(arg2_m51319a018575e016.nextFloat() > arg3_m51319a018575e016)
                  && (
                     !arg12_m51319a018575e016
                        || !this.getBlock(
                              arg0_m51319a018575e016,
                              local16_2_m51319a018575e016,
                              local15_1_m51319a018575e016,
                              local17_3_m51319a018575e016,
                              arg1_m51319a018575e016
                           )
                           .isAir()
                  )
                  && (
                     !arg13_m51319a018575e016
                        || this.isInterior(
                           arg0_m51319a018575e016,
                           local16_2_m51319a018575e016,
                           local15_1_m51319a018575e016,
                           local17_3_m51319a018575e016,
                           arg1_m51319a018575e016
                        )
                  )) {
                  if (local15_1_m51319a018575e016 != arg5_m51319a018575e016
                     && local15_1_m51319a018575e016 != arg8_m51319a018575e016
                     && local16_2_m51319a018575e016 != arg4_m51319a018575e016
                     && local16_2_m51319a018575e016 != arg7_m51319a018575e016
                     && local17_3_m51319a018575e016 != arg6_m51319a018575e016
                     && local17_3_m51319a018575e016 != arg9_m51319a018575e016) {
                     this.placeBlock(
                        arg0_m51319a018575e016,
                        arg11_m51319a018575e016,
                        local16_2_m51319a018575e016,
                        local15_1_m51319a018575e016,
                        local17_3_m51319a018575e016,
                        arg1_m51319a018575e016
                     );
                  } else {
                     this.placeBlock(
                        arg0_m51319a018575e016,
                        arg10_m51319a018575e016,
                        local16_2_m51319a018575e016,
                        local15_1_m51319a018575e016,
                        local17_3_m51319a018575e016,
                        arg1_m51319a018575e016
                     );
                  }
               }
            }
         }
      }
   }

   protected void generateBox(
      WorldGenLevel arg0_maa186133cccc75b5,
      BoundingBox arg1_maa186133cccc75b5,
      int arg2_maa186133cccc75b5,
      int arg3_maa186133cccc75b5,
      int arg4_maa186133cccc75b5,
      int arg5_maa186133cccc75b5,
      int arg6_maa186133cccc75b5,
      int arg7_maa186133cccc75b5,
      BlockState arg8_maa186133cccc75b5,
      BlockState arg9_maa186133cccc75b5,
      boolean arg10_maa186133cccc75b5
   ) {
      for (int local12_1_maa186133cccc75b5 = arg3_maa186133cccc75b5; local12_1_maa186133cccc75b5 <= arg6_maa186133cccc75b5; local12_1_maa186133cccc75b5++) {
         for (int local13_2_maa186133cccc75b5 = arg2_maa186133cccc75b5; local13_2_maa186133cccc75b5 <= arg5_maa186133cccc75b5; local13_2_maa186133cccc75b5++) {
            for (int local14_3_maa186133cccc75b5 = arg4_maa186133cccc75b5; local14_3_maa186133cccc75b5 <= arg7_maa186133cccc75b5; local14_3_maa186133cccc75b5++) {
               if (!arg10_maa186133cccc75b5
                  || !this.getBlock(
                        arg0_maa186133cccc75b5, local13_2_maa186133cccc75b5, local12_1_maa186133cccc75b5, local14_3_maa186133cccc75b5, arg1_maa186133cccc75b5
                     )
                     .isAir()) {
                  if (local12_1_maa186133cccc75b5 != arg3_maa186133cccc75b5
                     && local12_1_maa186133cccc75b5 != arg6_maa186133cccc75b5
                     && local13_2_maa186133cccc75b5 != arg2_maa186133cccc75b5
                     && local13_2_maa186133cccc75b5 != arg5_maa186133cccc75b5
                     && local14_3_maa186133cccc75b5 != arg4_maa186133cccc75b5
                     && local14_3_maa186133cccc75b5 != arg7_maa186133cccc75b5) {
                     this.placeBlock(
                        arg0_maa186133cccc75b5,
                        arg9_maa186133cccc75b5,
                        local13_2_maa186133cccc75b5,
                        local12_1_maa186133cccc75b5,
                        local14_3_maa186133cccc75b5,
                        arg1_maa186133cccc75b5
                     );
                  } else {
                     this.placeBlock(
                        arg0_maa186133cccc75b5,
                        arg8_maa186133cccc75b5,
                        local13_2_maa186133cccc75b5,
                        local12_1_maa186133cccc75b5,
                        local14_3_maa186133cccc75b5,
                        arg1_maa186133cccc75b5
                     );
                  }
               }
            }
         }
      }
   }

   public void addChildren(StructurePiece arg0_m7b8d9eba867f9044, StructurePieceAccessor arg1_m7b8d9eba867f9044, RandomSource arg2_m7b8d9eba867f9044) {
   }

   protected boolean isReplaceableByStructures(BlockState arg0_m715c3eeddf7568af) {
      return arg0_m715c3eeddf7568af.isAir()
         || arg0_m715c3eeddf7568af.liquid()
         || arg0_m715c3eeddf7568af.is(Blocks.GLOW_LICHEN)
         || arg0_m715c3eeddf7568af.is(Blocks.SEAGRASS)
         || arg0_m715c3eeddf7568af.is(Blocks.TALL_SEAGRASS);
   }

   public StructurePiece(StructurePieceType arg0_m586ae50ccc684767, CompoundTag arg1_m586ae50ccc684767) {
      this(
         arg0_m586ae50ccc684767,
         arg1_m586ae50ccc684767.getInt("GD"),
         BoundingBox.CODEC
            .parse(NbtOps.INSTANCE, arg1_m586ae50ccc684767.get("BB"))
            .getOrThrow(arg0_m7dcd80734e8149f2 -> new IllegalArgumentException("Invalid boundingbox: " + arg0_m7dcd80734e8149f2))
      );
      int local3_1_m586ae50ccc684767 = arg1_m586ae50ccc684767.getInt("O");
      this.setOrientation(local3_1_m586ae50ccc684767 == -1 ? null : Direction.from2DDataValue(local3_1_m586ae50ccc684767));
   }

   protected boolean createDispenser(
      WorldGenLevel arg0_mf92130fd39e9e053,
      BoundingBox arg1_mf92130fd39e9e053,
      RandomSource arg2_mf92130fd39e9e053,
      int arg3_mf92130fd39e9e053,
      int arg4_mf92130fd39e9e053,
      int arg5_mf92130fd39e9e053,
      Direction arg6_mf92130fd39e9e053,
      ResourceKey<LootTable> arg7_mf92130fd39e9e053
   ) {
      BlockPos local9_1_mf92130fd39e9e053 = this.getWorldPos(arg3_mf92130fd39e9e053, arg4_mf92130fd39e9e053, arg5_mf92130fd39e9e053);
      if (arg1_mf92130fd39e9e053.isInside(local9_1_mf92130fd39e9e053) && !arg0_mf92130fd39e9e053.getBlockState(local9_1_mf92130fd39e9e053).is(Blocks.DISPENSER)
         )
       {
         this.placeBlock(
            arg0_mf92130fd39e9e053,
            Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, arg6_mf92130fd39e9e053),
            arg3_mf92130fd39e9e053,
            arg4_mf92130fd39e9e053,
            arg5_mf92130fd39e9e053,
            arg1_mf92130fd39e9e053
         );
         BlockEntity local10_2_mf92130fd39e9e053 = arg0_mf92130fd39e9e053.getBlockEntity(local9_1_mf92130fd39e9e053);
         if (local10_2_mf92130fd39e9e053 instanceof DispenserBlockEntity) {
            ((DispenserBlockEntity)local10_2_mf92130fd39e9e053).setLootTable(arg7_mf92130fd39e9e053, arg2_mf92130fd39e9e053.nextLong());
         }

         return true;
      } else {
         return false;
      }
   }

   protected void maybeGenerateBlock(
      WorldGenLevel arg0_m6220ea081327d928,
      BoundingBox arg1_m6220ea081327d928,
      RandomSource arg2_m6220ea081327d928,
      float arg3_m6220ea081327d928,
      int arg4_m6220ea081327d928,
      int arg5_m6220ea081327d928,
      int arg6_m6220ea081327d928,
      BlockState arg7_m6220ea081327d928
   ) {
      if (arg2_m6220ea081327d928.nextFloat() < arg3_m6220ea081327d928) {
         this.placeBlock(
            arg0_m6220ea081327d928, arg7_m6220ea081327d928, arg4_m6220ea081327d928, arg5_m6220ea081327d928, arg6_m6220ea081327d928, arg1_m6220ea081327d928
         );
      }
   }

   public final CompoundTag createTag(StructurePieceSerializationContext arg0_ma902c4c811e7a475) {
      CompoundTag local2_1_ma902c4c811e7a475 = new CompoundTag();
      local2_1_ma902c4c811e7a475.putString("id", BuiltInRegistries.STRUCTURE_PIECE.getKey(this.getType()).toString());
      BoundingBox.CODEC
         .encodeStart(NbtOps.INSTANCE, this.boundingBox)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_mc28e1ff544cdd31f -> local2_1_ma902c4c811e7a475.put("BB", arg1_mc28e1ff544cdd31f));
      Direction local3_2_ma902c4c811e7a475 = this.getOrientation();
      local2_1_ma902c4c811e7a475.putInt("O", local3_2_ma902c4c811e7a475 == null ? -1 : local3_2_ma902c4c811e7a475.get2DDataValue());
      local2_1_ma902c4c811e7a475.putInt("GD", this.genDepth);
      this.addAdditionalSaveData(arg0_ma902c4c811e7a475, local2_1_ma902c4c811e7a475);
      return local2_1_ma902c4c811e7a475;
   }

   public Rotation getRotation() {
      return this.rotation;
   }

   public void setOrientation(@Nullable Direction arg0_m7665c450c1320b6a) {
      this.orientation = arg0_m7665c450c1320b6a;
      if (arg0_m7665c450c1320b6a == null) {
         this.rotation = Rotation.NONE;
         this.mirror = Mirror.NONE;
      } else {
         switch (arg0_m7665c450c1320b6a) {
            case SOUTH:
               this.mirror = Mirror.LEFT_RIGHT;
               this.rotation = Rotation.NONE;
               break;
            case WEST:
               this.mirror = Mirror.LEFT_RIGHT;
               this.rotation = Rotation.CLOCKWISE_90;
               break;
            case EAST:
               this.mirror = Mirror.NONE;
               this.rotation = Rotation.CLOCKWISE_90;
               break;
            default:
               this.mirror = Mirror.NONE;
               this.rotation = Rotation.NONE;
         }
      }
   }

   protected StructurePiece(StructurePieceType arg0_m1097e5fb0a4c6544, int arg1_m1097e5fb0a4c6544, BoundingBox arg2_m1097e5fb0a4c6544) {
      this.type = arg0_m1097e5fb0a4c6544;
      this.genDepth = arg1_m1097e5fb0a4c6544;
      this.boundingBox = arg2_m1097e5fb0a4c6544;
   }

   protected BlockState getBlock(
      BlockGetter arg0_me5230c8e53925827,
      int arg1_me5230c8e53925827,
      int arg2_me5230c8e53925827,
      int arg3_me5230c8e53925827,
      BoundingBox arg4_me5230c8e53925827
   ) {
      BlockPos local6_1_me5230c8e53925827 = this.getWorldPos(arg1_me5230c8e53925827, arg2_me5230c8e53925827, arg3_me5230c8e53925827);
      return !arg4_me5230c8e53925827.isInside(local6_1_me5230c8e53925827)
         ? Blocks.AIR.defaultBlockState()
         : arg0_me5230c8e53925827.getBlockState(local6_1_me5230c8e53925827);
   }

   protected void generateBox(
      WorldGenLevel arg0_m5fa67d5216b4aceb,
      BoundingBox arg1_m5fa67d5216b4aceb,
      BoundingBox arg2_m5fa67d5216b4aceb,
      BlockState arg3_m5fa67d5216b4aceb,
      BlockState arg4_m5fa67d5216b4aceb,
      boolean arg5_m5fa67d5216b4aceb
   ) {
      this.generateBox(
         arg0_m5fa67d5216b4aceb,
         arg1_m5fa67d5216b4aceb,
         arg2_m5fa67d5216b4aceb.minX(),
         arg2_m5fa67d5216b4aceb.minY(),
         arg2_m5fa67d5216b4aceb.minZ(),
         arg2_m5fa67d5216b4aceb.maxX(),
         arg2_m5fa67d5216b4aceb.maxY(),
         arg2_m5fa67d5216b4aceb.maxZ(),
         arg3_m5fa67d5216b4aceb,
         arg4_m5fa67d5216b4aceb,
         arg5_m5fa67d5216b4aceb
      );
   }

   protected boolean createChest(
      ServerLevelAccessor arg0_mc39f64a15da6f28d,
      BoundingBox arg1_mc39f64a15da6f28d,
      RandomSource arg2_mc39f64a15da6f28d,
      BlockPos arg3_mc39f64a15da6f28d,
      ResourceKey<LootTable> arg4_mc39f64a15da6f28d,
      @Nullable BlockState arg5_mc39f64a15da6f28d
   ) {
      if (arg1_mc39f64a15da6f28d.isInside(arg3_mc39f64a15da6f28d) && !arg0_mc39f64a15da6f28d.getBlockState(arg3_mc39f64a15da6f28d).is(Blocks.CHEST)) {
         if (arg5_mc39f64a15da6f28d == null) {
            arg5_mc39f64a15da6f28d = reorient(arg0_mc39f64a15da6f28d, arg3_mc39f64a15da6f28d, Blocks.CHEST.defaultBlockState());
         }

         arg0_mc39f64a15da6f28d.setBlock(arg3_mc39f64a15da6f28d, arg5_mc39f64a15da6f28d, 2);
         BlockEntity local7_2_mc39f64a15da6f28d = arg0_mc39f64a15da6f28d.getBlockEntity(arg3_mc39f64a15da6f28d);
         if (local7_2_mc39f64a15da6f28d instanceof ChestBlockEntity) {
            ((ChestBlockEntity)local7_2_mc39f64a15da6f28d).setLootTable(arg4_mc39f64a15da6f28d, arg2_mc39f64a15da6f28d.nextLong());
         }

         return true;
      } else {
         return false;
      }
   }

   protected abstract void addAdditionalSaveData(StructurePieceSerializationContext var1, CompoundTag var2);

   protected void generateUpperHalfSphere(
      WorldGenLevel arg0_m00bf1b2f2b04f3d3,
      BoundingBox arg1_m00bf1b2f2b04f3d3,
      int arg2_m00bf1b2f2b04f3d3,
      int arg3_m00bf1b2f2b04f3d3,
      int arg4_m00bf1b2f2b04f3d3,
      int arg5_m00bf1b2f2b04f3d3,
      int arg6_m00bf1b2f2b04f3d3,
      int arg7_m00bf1b2f2b04f3d3,
      BlockState arg8_m00bf1b2f2b04f3d3,
      boolean arg9_m00bf1b2f2b04f3d3
   ) {
      float local11_1_m00bf1b2f2b04f3d3 = arg5_m00bf1b2f2b04f3d3 - arg2_m00bf1b2f2b04f3d3 + 1;
      float local12_2_m00bf1b2f2b04f3d3 = arg6_m00bf1b2f2b04f3d3 - arg3_m00bf1b2f2b04f3d3 + 1;
      float local13_3_m00bf1b2f2b04f3d3 = arg7_m00bf1b2f2b04f3d3 - arg4_m00bf1b2f2b04f3d3 + 1;
      float local14_4_m00bf1b2f2b04f3d3 = arg2_m00bf1b2f2b04f3d3 + local11_1_m00bf1b2f2b04f3d3 / 2.0F;
      float local15_5_m00bf1b2f2b04f3d3 = arg4_m00bf1b2f2b04f3d3 + local13_3_m00bf1b2f2b04f3d3 / 2.0F;

      for (int local16_6_m00bf1b2f2b04f3d3 = arg3_m00bf1b2f2b04f3d3; local16_6_m00bf1b2f2b04f3d3 <= arg6_m00bf1b2f2b04f3d3; local16_6_m00bf1b2f2b04f3d3++) {
         float local17_7_m00bf1b2f2b04f3d3 = (local16_6_m00bf1b2f2b04f3d3 - arg3_m00bf1b2f2b04f3d3) / local12_2_m00bf1b2f2b04f3d3;

         for (int local18_8_m00bf1b2f2b04f3d3 = arg2_m00bf1b2f2b04f3d3; local18_8_m00bf1b2f2b04f3d3 <= arg5_m00bf1b2f2b04f3d3; local18_8_m00bf1b2f2b04f3d3++) {
            float local19_9_m00bf1b2f2b04f3d3 = (local18_8_m00bf1b2f2b04f3d3 - local14_4_m00bf1b2f2b04f3d3) / (local11_1_m00bf1b2f2b04f3d3 * 0.5F);

            for (int local20_10_m00bf1b2f2b04f3d3 = arg4_m00bf1b2f2b04f3d3;
               local20_10_m00bf1b2f2b04f3d3 <= arg7_m00bf1b2f2b04f3d3;
               local20_10_m00bf1b2f2b04f3d3++
            ) {
               float local21_11_m00bf1b2f2b04f3d3 = (local20_10_m00bf1b2f2b04f3d3 - local15_5_m00bf1b2f2b04f3d3) / (local13_3_m00bf1b2f2b04f3d3 * 0.5F);
               if (!arg9_m00bf1b2f2b04f3d3
                  || !this.getBlock(
                        arg0_m00bf1b2f2b04f3d3, local18_8_m00bf1b2f2b04f3d3, local16_6_m00bf1b2f2b04f3d3, local20_10_m00bf1b2f2b04f3d3, arg1_m00bf1b2f2b04f3d3
                     )
                     .isAir()) {
                  float local22_13_m00bf1b2f2b04f3d3 = local19_9_m00bf1b2f2b04f3d3 * local19_9_m00bf1b2f2b04f3d3
                     + local17_7_m00bf1b2f2b04f3d3 * local17_7_m00bf1b2f2b04f3d3
                     + local21_11_m00bf1b2f2b04f3d3 * local21_11_m00bf1b2f2b04f3d3;
                  if (local22_13_m00bf1b2f2b04f3d3 <= 1.05F) {
                     this.placeBlock(
                        arg0_m00bf1b2f2b04f3d3,
                        arg8_m00bf1b2f2b04f3d3,
                        local18_8_m00bf1b2f2b04f3d3,
                        local16_6_m00bf1b2f2b04f3d3,
                        local20_10_m00bf1b2f2b04f3d3,
                        arg1_m00bf1b2f2b04f3d3
                     );
                  }
               }
            }
         }
      }
   }

   @Nullable
   public Direction getOrientation() {
      return this.orientation;
   }

   public BlockPos getLocatorPosition() {
      return new BlockPos(this.boundingBox.getCenter());
   }

   protected int getWorldX(int arg0_m90df7a55bae9069d, int arg1_m90df7a55bae9069d) {
      Direction local3_1_m90df7a55bae9069d = this.getOrientation();
      if (local3_1_m90df7a55bae9069d == null) {
         return arg0_m90df7a55bae9069d;
      }

      switch (local3_1_m90df7a55bae9069d) {
         case NORTH:
         case SOUTH:
            return this.boundingBox.minX() + arg0_m90df7a55bae9069d;
         case WEST:
            return this.boundingBox.maxX() - arg1_m90df7a55bae9069d;
         case EAST:
            return this.boundingBox.minX() + arg1_m90df7a55bae9069d;
         default:
            return arg0_m90df7a55bae9069d;
      }
   }

   protected BlockPos.MutableBlockPos getWorldPos(int arg0_m0675d87cb2fa9b3f, int arg1_m0675d87cb2fa9b3f, int arg2_m0675d87cb2fa9b3f) {
      return new BlockPos.MutableBlockPos(
         this.getWorldX(arg0_m0675d87cb2fa9b3f, arg2_m0675d87cb2fa9b3f),
         this.getWorldY(arg1_m0675d87cb2fa9b3f),
         this.getWorldZ(arg0_m0675d87cb2fa9b3f, arg2_m0675d87cb2fa9b3f)
      );
   }

   public Mirror getMirror() {
      return this.mirror;
   }

   protected boolean isInterior(
      LevelReader arg0_md45f7b158a2df4a3,
      int arg1_md45f7b158a2df4a3,
      int arg2_md45f7b158a2df4a3,
      int arg3_md45f7b158a2df4a3,
      BoundingBox arg4_md45f7b158a2df4a3
   ) {
      BlockPos local6_1_md45f7b158a2df4a3 = this.getWorldPos(arg1_md45f7b158a2df4a3, arg2_md45f7b158a2df4a3 + 1, arg3_md45f7b158a2df4a3);
      return !arg4_md45f7b158a2df4a3.isInside(local6_1_md45f7b158a2df4a3)
         ? false
         : local6_1_md45f7b158a2df4a3.getY()
            < arg0_md45f7b158a2df4a3.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, local6_1_md45f7b158a2df4a3.getX(), local6_1_md45f7b158a2df4a3.getZ());
   }

   protected void placeBlock(
      WorldGenLevel arg0_mec90cd4693ed1d60,
      BlockState arg1_mec90cd4693ed1d60,
      int arg2_mec90cd4693ed1d60,
      int arg3_mec90cd4693ed1d60,
      int arg4_mec90cd4693ed1d60,
      BoundingBox arg5_mec90cd4693ed1d60
   ) {
      BlockPos local7_1_mec90cd4693ed1d60 = this.getWorldPos(arg2_mec90cd4693ed1d60, arg3_mec90cd4693ed1d60, arg4_mec90cd4693ed1d60);
      if (arg5_mec90cd4693ed1d60.isInside(local7_1_mec90cd4693ed1d60)
         && this.canBeReplaced(arg0_mec90cd4693ed1d60, arg2_mec90cd4693ed1d60, arg3_mec90cd4693ed1d60, arg4_mec90cd4693ed1d60, arg5_mec90cd4693ed1d60)) {
         if (this.mirror != Mirror.NONE) {
            arg1_mec90cd4693ed1d60 = arg1_mec90cd4693ed1d60.mirror(this.mirror);
         }

         if (this.rotation != Rotation.NONE) {
            arg1_mec90cd4693ed1d60 = arg1_mec90cd4693ed1d60.rotate(this.rotation);
         }

         arg0_mec90cd4693ed1d60.setBlock(local7_1_mec90cd4693ed1d60, arg1_mec90cd4693ed1d60, 2);
         FluidState local8_4_mec90cd4693ed1d60 = arg0_mec90cd4693ed1d60.getFluidState(local7_1_mec90cd4693ed1d60);
         if (!local8_4_mec90cd4693ed1d60.isEmpty()) {
            arg0_mec90cd4693ed1d60.scheduleTick(local7_1_mec90cd4693ed1d60, local8_4_mec90cd4693ed1d60.getType(), 0);
         }

         if (SHAPE_CHECK_BLOCKS.contains(arg1_mec90cd4693ed1d60.getBlock())) {
            arg0_mec90cd4693ed1d60.getChunk(local7_1_mec90cd4693ed1d60).markPosForPostprocessing(local7_1_mec90cd4693ed1d60);
         }
      }
   }

   public static BoundingBox createBoundingBox(Stream<StructurePiece> arg0_m9343cead234f6599) {
      return BoundingBox.encapsulatingBoxes(arg0_m9343cead234f6599.map(StructurePiece::getBoundingBox)::iterator)
         .orElseThrow(() -> new IllegalStateException("Unable to calculate boundingbox without pieces"));
   }

   protected boolean canBeReplaced(
      LevelReader arg0_m0cd2a03b8af2edc6,
      int arg1_m0cd2a03b8af2edc6,
      int arg2_m0cd2a03b8af2edc6,
      int arg3_m0cd2a03b8af2edc6,
      BoundingBox arg4_m0cd2a03b8af2edc6
   ) {
      return true;
   }

   protected void fillColumnDown(
      WorldGenLevel arg0_m515d597b8d621c83,
      BlockState arg1_m515d597b8d621c83,
      int arg2_m515d597b8d621c83,
      int arg3_m515d597b8d621c83,
      int arg4_m515d597b8d621c83,
      BoundingBox arg5_m515d597b8d621c83
   ) {
      BlockPos.MutableBlockPos local7_1_m515d597b8d621c83 = this.getWorldPos(arg2_m515d597b8d621c83, arg3_m515d597b8d621c83, arg4_m515d597b8d621c83);
      if (arg5_m515d597b8d621c83.isInside(local7_1_m515d597b8d621c83)) {
         while (
            this.isReplaceableByStructures(arg0_m515d597b8d621c83.getBlockState(local7_1_m515d597b8d621c83))
               && local7_1_m515d597b8d621c83.getY() > arg0_m515d597b8d621c83.getMinY() + 1
         ) {
            arg0_m515d597b8d621c83.setBlock(local7_1_m515d597b8d621c83, arg1_m515d597b8d621c83, 2);
            local7_1_m515d597b8d621c83.move(Direction.DOWN);
         }
      }
   }

   @Nullable
   public static StructurePiece findCollisionPiece(List<StructurePiece> arg0_m9bcac0ffc4064904, BoundingBox arg1_m9bcac0ffc4064904) {
      for (StructurePiece local3_2_m9bcac0ffc4064904 : arg0_m9bcac0ffc4064904) {
         if (local3_2_m9bcac0ffc4064904.getBoundingBox().intersects(arg1_m9bcac0ffc4064904)) {
            return local3_2_m9bcac0ffc4064904;
         }
      }

      return null;
   }

   protected static Direction getRandomHorizontalDirection(RandomSource arg0_m9c02045ad31e2183) {
      return Direction.Plane.HORIZONTAL.getRandomDirection(arg0_m9c02045ad31e2183);
   }

   protected boolean createChest(
      WorldGenLevel arg0_m9526cdb525c2271a,
      BoundingBox arg1_m9526cdb525c2271a,
      RandomSource arg2_m9526cdb525c2271a,
      int arg3_m9526cdb525c2271a,
      int arg4_m9526cdb525c2271a,
      int arg5_m9526cdb525c2271a,
      ResourceKey<LootTable> arg6_m9526cdb525c2271a
   ) {
      return this.createChest(
         arg0_m9526cdb525c2271a,
         arg1_m9526cdb525c2271a,
         arg2_m9526cdb525c2271a,
         this.getWorldPos(arg3_m9526cdb525c2271a, arg4_m9526cdb525c2271a, arg5_m9526cdb525c2271a),
         arg6_m9526cdb525c2271a,
         null
      );
   }

   public abstract static class BlockSelector {
      protected BlockState next = Blocks.AIR.defaultBlockState();

      public abstract void next(RandomSource var1, int var2, int var3, int var4, boolean var5);

      public BlockState getNext() {
         return this.next;
      }
   }
}
