package net.minecraft.world.level.material;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class FlowingFluid extends Fluid {
   public static final BooleanProperty FALLING = BlockStateProperties.FALLING;
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL_FLOWING;
   private static final int CACHE_SIZE = 200;
   private static final ThreadLocal<Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>> OCCLUSION_CACHE = ThreadLocal.withInitial(
      () -> {
         Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey> local0_0_mc0961f7cc7c286fe = new Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey>(
            200
         ) {
            @Override
            protected void rehash(int arg0_me14ab1f8a0981148) {
            }
         };
         local0_0_mc0961f7cc7c286fe.defaultReturnValue((byte)127);
         return local0_0_mc0961f7cc7c286fe;
      }
   );
   private final Map<FluidState, VoxelShape> shapes = Maps.newIdentityHashMap();

   protected void spread(
      ServerLevel arg0_m6f7d44adf51537d5, BlockPos arg1_m6f7d44adf51537d5, BlockState arg2_m6f7d44adf51537d5, FluidState arg3_m6f7d44adf51537d5
   ) {
      if (!arg3_m6f7d44adf51537d5.isEmpty()) {
         BlockPos local5_1_m6f7d44adf51537d5 = arg1_m6f7d44adf51537d5.below();
         BlockState local6_2_m6f7d44adf51537d5 = arg0_m6f7d44adf51537d5.getBlockState(local5_1_m6f7d44adf51537d5);
         FluidState local7_3_m6f7d44adf51537d5 = local6_2_m6f7d44adf51537d5.getFluidState();
         if (this.canMaybePassThrough(
            arg0_m6f7d44adf51537d5,
            arg1_m6f7d44adf51537d5,
            arg2_m6f7d44adf51537d5,
            Direction.DOWN,
            local5_1_m6f7d44adf51537d5,
            local6_2_m6f7d44adf51537d5,
            local7_3_m6f7d44adf51537d5
         )) {
            FluidState local8_4_m6f7d44adf51537d5 = this.getNewLiquid(arg0_m6f7d44adf51537d5, local5_1_m6f7d44adf51537d5, local6_2_m6f7d44adf51537d5);
            Fluid local9_5_m6f7d44adf51537d5 = local8_4_m6f7d44adf51537d5.getType();
            if (local7_3_m6f7d44adf51537d5.canBeReplacedWith(arg0_m6f7d44adf51537d5, local5_1_m6f7d44adf51537d5, local9_5_m6f7d44adf51537d5, Direction.DOWN)
               && canHoldSpecificFluid(arg0_m6f7d44adf51537d5, local5_1_m6f7d44adf51537d5, local6_2_m6f7d44adf51537d5, local9_5_m6f7d44adf51537d5)) {
               this.spreadTo(arg0_m6f7d44adf51537d5, local5_1_m6f7d44adf51537d5, local6_2_m6f7d44adf51537d5, Direction.DOWN, local8_4_m6f7d44adf51537d5);
               if (this.sourceNeighborCount(arg0_m6f7d44adf51537d5, arg1_m6f7d44adf51537d5) >= 3) {
                  this.spreadToSides(arg0_m6f7d44adf51537d5, arg1_m6f7d44adf51537d5, arg3_m6f7d44adf51537d5, arg2_m6f7d44adf51537d5);
               }

               return;
            }
         }

         if (arg3_m6f7d44adf51537d5.isSource()
            || !this.isWaterHole(arg0_m6f7d44adf51537d5, arg1_m6f7d44adf51537d5, arg2_m6f7d44adf51537d5, local5_1_m6f7d44adf51537d5, local6_2_m6f7d44adf51537d5)
            )
          {
            this.spreadToSides(arg0_m6f7d44adf51537d5, arg1_m6f7d44adf51537d5, arg3_m6f7d44adf51537d5, arg2_m6f7d44adf51537d5);
         }
      }
   }

   protected int getSpreadDelay(
      Level arg0_m70f80fe763c6118f, BlockPos arg1_m70f80fe763c6118f, FluidState arg2_m70f80fe763c6118f, FluidState arg3_m70f80fe763c6118f
   ) {
      return this.getTickDelay(arg0_m70f80fe763c6118f);
   }

   public abstract Fluid getFlowing();

   private static boolean canPassThroughWall(
      Direction arg0_me59a48e23dcad7b1,
      BlockGetter arg1_me59a48e23dcad7b1,
      BlockPos arg2_me59a48e23dcad7b1,
      BlockState arg3_me59a48e23dcad7b1,
      BlockPos arg4_me59a48e23dcad7b1,
      BlockState arg5_me59a48e23dcad7b1
   ) {
      VoxelShape local6_1_me59a48e23dcad7b1 = arg5_me59a48e23dcad7b1.getCollisionShape(arg1_me59a48e23dcad7b1, arg4_me59a48e23dcad7b1);
      if (local6_1_me59a48e23dcad7b1 == Shapes.block()) {
         return false;
      }

      VoxelShape local7_3_me59a48e23dcad7b1 = arg3_me59a48e23dcad7b1.getCollisionShape(arg1_me59a48e23dcad7b1, arg2_me59a48e23dcad7b1);
      if (local7_3_me59a48e23dcad7b1 == Shapes.block()) {
         return false;
      }

      if (local7_3_me59a48e23dcad7b1 == Shapes.empty() && local6_1_me59a48e23dcad7b1 == Shapes.empty()) {
         return true;
      }

      Object2ByteLinkedOpenHashMap<FlowingFluid.BlockStatePairKey> local8_6_me59a48e23dcad7b1;
      if (!arg3_me59a48e23dcad7b1.getBlock().hasDynamicShape() && !arg5_me59a48e23dcad7b1.getBlock().hasDynamicShape()) {
         local8_6_me59a48e23dcad7b1 = OCCLUSION_CACHE.get();
      } else {
         local8_6_me59a48e23dcad7b1 = null;
      }

      FlowingFluid.BlockStatePairKey local9_9_me59a48e23dcad7b1;
      if (local8_6_me59a48e23dcad7b1 != null) {
         local9_9_me59a48e23dcad7b1 = new FlowingFluid.BlockStatePairKey(arg3_me59a48e23dcad7b1, arg5_me59a48e23dcad7b1, arg0_me59a48e23dcad7b1);
         byte local10_10_me59a48e23dcad7b1 = local8_6_me59a48e23dcad7b1.getAndMoveToFirst(local9_9_me59a48e23dcad7b1);
         if (local10_10_me59a48e23dcad7b1 != 127) {
            return local10_10_me59a48e23dcad7b1 != 0;
         }
      } else {
         local9_9_me59a48e23dcad7b1 = null;
      }

      boolean local10_18_me59a48e23dcad7b1 = !Shapes.mergedFaceOccludes(local7_3_me59a48e23dcad7b1, local6_1_me59a48e23dcad7b1, arg0_me59a48e23dcad7b1);
      if (local8_6_me59a48e23dcad7b1 != null) {
         if (local8_6_me59a48e23dcad7b1.size() == 200) {
            local8_6_me59a48e23dcad7b1.removeLastByte();
         }

         local8_6_me59a48e23dcad7b1.putAndMoveToFirst(local9_9_me59a48e23dcad7b1, (byte)(local10_18_me59a48e23dcad7b1 ? 1 : 0));
      }

      return local10_18_me59a48e23dcad7b1;
   }

   protected abstract int getDropOff(LevelReader var1);

   protected static int getLegacyLevel(FluidState arg0_m6063c9e7479fbc99) {
      return arg0_m6063c9e7479fbc99.isSource() ? 0 : 8 - Math.min(arg0_m6063c9e7479fbc99.getAmount(), 8) + (arg0_m6063c9e7479fbc99.getValue(FALLING) ? 8 : 0);
   }

   @Override
   public abstract int getAmount(FluidState var1);

   @Override
   public void tick(ServerLevel arg0_m272c7a41265e3c09, BlockPos arg1_m272c7a41265e3c09, BlockState arg2_m272c7a41265e3c09, FluidState arg3_m272c7a41265e3c09) {
      if (!arg3_m272c7a41265e3c09.isSource()) {
         FluidState local5_1_m272c7a41265e3c09 = this.getNewLiquid(
            arg0_m272c7a41265e3c09, arg1_m272c7a41265e3c09, arg0_m272c7a41265e3c09.getBlockState(arg1_m272c7a41265e3c09)
         );
         int local6_2_m272c7a41265e3c09 = this.getSpreadDelay(
            arg0_m272c7a41265e3c09, arg1_m272c7a41265e3c09, arg3_m272c7a41265e3c09, local5_1_m272c7a41265e3c09
         );
         if (local5_1_m272c7a41265e3c09.isEmpty()) {
            arg3_m272c7a41265e3c09 = local5_1_m272c7a41265e3c09;
            arg2_m272c7a41265e3c09 = Blocks.AIR.defaultBlockState();
            arg0_m272c7a41265e3c09.setBlock(arg1_m272c7a41265e3c09, arg2_m272c7a41265e3c09, 3);
         } else if (!local5_1_m272c7a41265e3c09.equals(arg3_m272c7a41265e3c09)) {
            arg3_m272c7a41265e3c09 = local5_1_m272c7a41265e3c09;
            arg2_m272c7a41265e3c09 = local5_1_m272c7a41265e3c09.createLegacyBlock();
            arg0_m272c7a41265e3c09.setBlock(arg1_m272c7a41265e3c09, arg2_m272c7a41265e3c09, 3);
            arg0_m272c7a41265e3c09.scheduleTick(arg1_m272c7a41265e3c09, local5_1_m272c7a41265e3c09.getType(), local6_2_m272c7a41265e3c09);
         }
      }

      this.spread(arg0_m272c7a41265e3c09, arg1_m272c7a41265e3c09, arg2_m272c7a41265e3c09, arg3_m272c7a41265e3c09);
   }

   protected boolean isSolidFace(BlockGetter arg0_m386841a0d1286dad, BlockPos arg1_m386841a0d1286dad, Direction arg2_m386841a0d1286dad) {
      BlockState local4_1_m386841a0d1286dad = arg0_m386841a0d1286dad.getBlockState(arg1_m386841a0d1286dad);
      FluidState local5_2_m386841a0d1286dad = arg0_m386841a0d1286dad.getFluidState(arg1_m386841a0d1286dad);
      if (local5_2_m386841a0d1286dad.getType().isSame(this)) {
         return false;
      } else if (arg2_m386841a0d1286dad == Direction.UP) {
         return true;
      } else {
         return local4_1_m386841a0d1286dad.getBlock() instanceof IceBlock
            ? false
            : local4_1_m386841a0d1286dad.isFaceSturdy(arg0_m386841a0d1286dad, arg1_m386841a0d1286dad, arg2_m386841a0d1286dad);
      }
   }

   protected abstract boolean canConvertToSource(ServerLevel var1);

   @Override
   protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> arg0_mcab163a01bdc9f09) {
      arg0_mcab163a01bdc9f09.add(FALLING);
   }

   public abstract Fluid getSource();

   private int sourceNeighborCount(LevelReader arg0_mc6392db6ceed7ca7, BlockPos arg1_mc6392db6ceed7ca7) {
      int local3_1_mc6392db6ceed7ca7 = 0;

      for (Direction local5_3_mc6392db6ceed7ca7 : Direction.Plane.HORIZONTAL) {
         BlockPos local6_4_mc6392db6ceed7ca7 = arg1_mc6392db6ceed7ca7.relative(local5_3_mc6392db6ceed7ca7);
         FluidState local7_5_mc6392db6ceed7ca7 = arg0_mc6392db6ceed7ca7.getFluidState(local6_4_mc6392db6ceed7ca7);
         if (this.isSourceBlockOfThisType(local7_5_mc6392db6ceed7ca7)) {
            local3_1_mc6392db6ceed7ca7++;
         }
      }

      return local3_1_mc6392db6ceed7ca7;
   }

   protected int getSlopeDistance(
      LevelReader arg0_mc1e83b71c8ed199e,
      BlockPos arg1_mc1e83b71c8ed199e,
      int arg2_mc1e83b71c8ed199e,
      Direction arg3_mc1e83b71c8ed199e,
      BlockState arg4_mc1e83b71c8ed199e,
      FlowingFluid.SpreadContext arg5_mc1e83b71c8ed199e
   ) {
      int local7_1_mc1e83b71c8ed199e = 1000;

      for (Direction local9_3_mc1e83b71c8ed199e : Direction.Plane.HORIZONTAL) {
         if (local9_3_mc1e83b71c8ed199e != arg3_mc1e83b71c8ed199e) {
            BlockPos local10_4_mc1e83b71c8ed199e = arg1_mc1e83b71c8ed199e.relative(local9_3_mc1e83b71c8ed199e);
            BlockState local11_5_mc1e83b71c8ed199e = arg5_mc1e83b71c8ed199e.getBlockState(local10_4_mc1e83b71c8ed199e);
            FluidState local12_6_mc1e83b71c8ed199e = local11_5_mc1e83b71c8ed199e.getFluidState();
            if (this.canPassThrough(
               arg0_mc1e83b71c8ed199e,
               this.getFlowing(),
               arg1_mc1e83b71c8ed199e,
               arg4_mc1e83b71c8ed199e,
               local9_3_mc1e83b71c8ed199e,
               local10_4_mc1e83b71c8ed199e,
               local11_5_mc1e83b71c8ed199e,
               local12_6_mc1e83b71c8ed199e
            )) {
               if (arg5_mc1e83b71c8ed199e.isHole(local10_4_mc1e83b71c8ed199e)) {
                  return arg2_mc1e83b71c8ed199e;
               }

               if (arg2_mc1e83b71c8ed199e < this.getSlopeFindDistance(arg0_mc1e83b71c8ed199e)) {
                  int local13_8_mc1e83b71c8ed199e = this.getSlopeDistance(
                     arg0_mc1e83b71c8ed199e,
                     local10_4_mc1e83b71c8ed199e,
                     arg2_mc1e83b71c8ed199e + 1,
                     local9_3_mc1e83b71c8ed199e.getOpposite(),
                     local11_5_mc1e83b71c8ed199e,
                     arg5_mc1e83b71c8ed199e
                  );
                  if (local13_8_mc1e83b71c8ed199e < local7_1_mc1e83b71c8ed199e) {
                     local7_1_mc1e83b71c8ed199e = local13_8_mc1e83b71c8ed199e;
                  }
               }
            }
         }
      }

      return local7_1_mc1e83b71c8ed199e;
   }

   boolean isWaterHole(
      BlockGetter arg0_m354b366c3a4cabd0,
      BlockPos arg1_m354b366c3a4cabd0,
      BlockState arg2_m354b366c3a4cabd0,
      BlockPos arg3_m354b366c3a4cabd0,
      BlockState arg4_m354b366c3a4cabd0
   ) {
      if (!canPassThroughWall(
         Direction.DOWN, arg0_m354b366c3a4cabd0, arg1_m354b366c3a4cabd0, arg2_m354b366c3a4cabd0, arg3_m354b366c3a4cabd0, arg4_m354b366c3a4cabd0
      )) {
         return false;
      } else {
         return arg4_m354b366c3a4cabd0.getFluidState().getType().isSame(this)
            ? true
            : canHoldFluid(arg0_m354b366c3a4cabd0, arg3_m354b366c3a4cabd0, arg4_m354b366c3a4cabd0, this.getFlowing());
      }
   }

   private boolean affectsFlow(FluidState arg0_meec37f32acd160ad) {
      return arg0_meec37f32acd160ad.isEmpty() || arg0_meec37f32acd160ad.getType().isSame(this);
   }

   @Override
   public VoxelShape getShape(FluidState arg0_me1b4acf11bc68798, BlockGetter arg1_me1b4acf11bc68798, BlockPos arg2_me1b4acf11bc68798) {
      return arg0_me1b4acf11bc68798.getAmount() == 9 && hasSameAbove(arg0_me1b4acf11bc68798, arg1_me1b4acf11bc68798, arg2_me1b4acf11bc68798)
         ? Shapes.block()
         : this.shapes
            .computeIfAbsent(
               arg0_me1b4acf11bc68798,
               arg2_m1f121ffcee900828 -> Shapes.box(0.0, 0.0, 0.0, 1.0, arg2_m1f121ffcee900828.getHeight(arg1_me1b4acf11bc68798, arg2_me1b4acf11bc68798), 1.0)
            );
   }

   protected void spreadTo(
      LevelAccessor arg0_m3c1ad0da93bd8701,
      BlockPos arg1_m3c1ad0da93bd8701,
      BlockState arg2_m3c1ad0da93bd8701,
      Direction arg3_m3c1ad0da93bd8701,
      FluidState arg4_m3c1ad0da93bd8701
   ) {
      if (arg2_m3c1ad0da93bd8701.getBlock() instanceof LiquidBlockContainer local6_1_m3c1ad0da93bd8701) {
         local6_1_m3c1ad0da93bd8701.placeLiquid(arg0_m3c1ad0da93bd8701, arg1_m3c1ad0da93bd8701, arg2_m3c1ad0da93bd8701, arg4_m3c1ad0da93bd8701);
      } else {
         if (!arg2_m3c1ad0da93bd8701.isAir()) {
            this.beforeDestroyingBlock(arg0_m3c1ad0da93bd8701, arg1_m3c1ad0da93bd8701, arg2_m3c1ad0da93bd8701);
         }

         arg0_m3c1ad0da93bd8701.setBlock(arg1_m3c1ad0da93bd8701, arg4_m3c1ad0da93bd8701.createLegacyBlock(), 3);
      }
   }

   private static boolean hasSameAbove(FluidState arg0_m16a3ce571d19b85c, BlockGetter arg1_m16a3ce571d19b85c, BlockPos arg2_m16a3ce571d19b85c) {
      return arg0_m16a3ce571d19b85c.getType().isSame(arg1_m16a3ce571d19b85c.getFluidState(arg2_m16a3ce571d19b85c.above()).getType());
   }

   private void spreadToSides(
      ServerLevel arg0_mc6f14ee6922a3c73, BlockPos arg1_mc6f14ee6922a3c73, FluidState arg2_mc6f14ee6922a3c73, BlockState arg3_mc6f14ee6922a3c73
   ) {
      int local5_1_mc6f14ee6922a3c73 = arg2_mc6f14ee6922a3c73.getAmount() - this.getDropOff(arg0_mc6f14ee6922a3c73);
      if (arg2_mc6f14ee6922a3c73.getValue(FALLING)) {
         local5_1_mc6f14ee6922a3c73 = 7;
      }

      if (local5_1_mc6f14ee6922a3c73 > 0) {
         Map<Direction, FluidState> local6_3_mc6f14ee6922a3c73 = this.getSpread(arg0_mc6f14ee6922a3c73, arg1_mc6f14ee6922a3c73, arg3_mc6f14ee6922a3c73);

         for (Entry<Direction, FluidState> local8_5_mc6f14ee6922a3c73 : local6_3_mc6f14ee6922a3c73.entrySet()) {
            Direction local9_6_mc6f14ee6922a3c73 = local8_5_mc6f14ee6922a3c73.getKey();
            FluidState local10_7_mc6f14ee6922a3c73 = local8_5_mc6f14ee6922a3c73.getValue();
            BlockPos local11_8_mc6f14ee6922a3c73 = arg1_mc6f14ee6922a3c73.relative(local9_6_mc6f14ee6922a3c73);
            this.spreadTo(
               arg0_mc6f14ee6922a3c73,
               local11_8_mc6f14ee6922a3c73,
               arg0_mc6f14ee6922a3c73.getBlockState(local11_8_mc6f14ee6922a3c73),
               local9_6_mc6f14ee6922a3c73,
               local10_7_mc6f14ee6922a3c73
            );
         }
      }
   }

   public FluidState getSource(boolean arg0_m5f1c87ee05a19327) {
      return this.getSource().defaultFluidState().setValue(FALLING, arg0_m5f1c87ee05a19327);
   }

   private static boolean canHoldAnyFluid(BlockState arg0_ma5f45c41dd7f6c41) {
      Block local1_1_ma5f45c41dd7f6c41 = arg0_ma5f45c41dd7f6c41.getBlock();
      if (local1_1_ma5f45c41dd7f6c41 instanceof LiquidBlockContainer) {
         return true;
      } else {
         return arg0_ma5f45c41dd7f6c41.blocksMotion()
            ? false
            : !(local1_1_ma5f45c41dd7f6c41 instanceof DoorBlock)
               && !arg0_ma5f45c41dd7f6c41.is(BlockTags.SIGNS)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.LADDER)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.SUGAR_CANE)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.BUBBLE_COLUMN)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.NETHER_PORTAL)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.END_PORTAL)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.END_GATEWAY)
               && !arg0_ma5f45c41dd7f6c41.is(Blocks.STRUCTURE_VOID);
      }
   }

   private boolean canPassThrough(
      BlockGetter arg0_mca32fee91fccff32,
      Fluid arg1_mca32fee91fccff32,
      BlockPos arg2_mca32fee91fccff32,
      BlockState arg3_mca32fee91fccff32,
      Direction arg4_mca32fee91fccff32,
      BlockPos arg5_mca32fee91fccff32,
      BlockState arg6_mca32fee91fccff32,
      FluidState arg7_mca32fee91fccff32
   ) {
      return this.canMaybePassThrough(
            arg0_mca32fee91fccff32,
            arg2_mca32fee91fccff32,
            arg3_mca32fee91fccff32,
            arg4_mca32fee91fccff32,
            arg5_mca32fee91fccff32,
            arg6_mca32fee91fccff32,
            arg7_mca32fee91fccff32
         )
         && canHoldSpecificFluid(arg0_mca32fee91fccff32, arg5_mca32fee91fccff32, arg6_mca32fee91fccff32, arg1_mca32fee91fccff32);
   }

   protected Map<Direction, FluidState> getSpread(ServerLevel arg0_mf2ff606b03f74eed, BlockPos arg1_mf2ff606b03f74eed, BlockState arg2_mf2ff606b03f74eed) {
      int local4_1_mf2ff606b03f74eed = 1000;
      Map<Direction, FluidState> local5_2_mf2ff606b03f74eed = Maps.newEnumMap(Direction.class);
      FlowingFluid.SpreadContext local6_3_mf2ff606b03f74eed = null;

      for (Direction local8_5_mf2ff606b03f74eed : Direction.Plane.HORIZONTAL) {
         BlockPos local9_6_mf2ff606b03f74eed = arg1_mf2ff606b03f74eed.relative(local8_5_mf2ff606b03f74eed);
         BlockState local10_7_mf2ff606b03f74eed = arg0_mf2ff606b03f74eed.getBlockState(local9_6_mf2ff606b03f74eed);
         FluidState local11_8_mf2ff606b03f74eed = local10_7_mf2ff606b03f74eed.getFluidState();
         if (this.canMaybePassThrough(
            arg0_mf2ff606b03f74eed,
            arg1_mf2ff606b03f74eed,
            arg2_mf2ff606b03f74eed,
            local8_5_mf2ff606b03f74eed,
            local9_6_mf2ff606b03f74eed,
            local10_7_mf2ff606b03f74eed,
            local11_8_mf2ff606b03f74eed
         )) {
            FluidState local12_9_mf2ff606b03f74eed = this.getNewLiquid(arg0_mf2ff606b03f74eed, local9_6_mf2ff606b03f74eed, local10_7_mf2ff606b03f74eed);
            if (canHoldSpecificFluid(arg0_mf2ff606b03f74eed, local9_6_mf2ff606b03f74eed, local10_7_mf2ff606b03f74eed, local12_9_mf2ff606b03f74eed.getType())) {
               if (local6_3_mf2ff606b03f74eed == null) {
                  local6_3_mf2ff606b03f74eed = new FlowingFluid.SpreadContext(arg0_mf2ff606b03f74eed, arg1_mf2ff606b03f74eed);
               }

               int local13_11_mf2ff606b03f74eed;
               if (local6_3_mf2ff606b03f74eed.isHole(local9_6_mf2ff606b03f74eed)) {
                  local13_11_mf2ff606b03f74eed = 0;
               } else {
                  local13_11_mf2ff606b03f74eed = this.getSlopeDistance(
                     arg0_mf2ff606b03f74eed,
                     local9_6_mf2ff606b03f74eed,
                     1,
                     local8_5_mf2ff606b03f74eed.getOpposite(),
                     local10_7_mf2ff606b03f74eed,
                     local6_3_mf2ff606b03f74eed
                  );
               }

               if (local13_11_mf2ff606b03f74eed < local4_1_mf2ff606b03f74eed) {
                  local5_2_mf2ff606b03f74eed.clear();
               }

               if (local13_11_mf2ff606b03f74eed <= local4_1_mf2ff606b03f74eed) {
                  if (local11_8_mf2ff606b03f74eed.canBeReplacedWith(
                     arg0_mf2ff606b03f74eed, local9_6_mf2ff606b03f74eed, local12_9_mf2ff606b03f74eed.getType(), local8_5_mf2ff606b03f74eed
                  )) {
                     local5_2_mf2ff606b03f74eed.put(local8_5_mf2ff606b03f74eed, local12_9_mf2ff606b03f74eed);
                  }

                  local4_1_mf2ff606b03f74eed = local13_11_mf2ff606b03f74eed;
               }
            }
         }
      }

      return local5_2_mf2ff606b03f74eed;
   }

   @Override
   public float getHeight(FluidState arg0_m5613809fa72e1eb1, BlockGetter arg1_m5613809fa72e1eb1, BlockPos arg2_m5613809fa72e1eb1) {
      return hasSameAbove(arg0_m5613809fa72e1eb1, arg1_m5613809fa72e1eb1, arg2_m5613809fa72e1eb1) ? 1.0F : arg0_m5613809fa72e1eb1.getOwnHeight();
   }

   protected abstract void beforeDestroyingBlock(LevelAccessor var1, BlockPos var2, BlockState var3);

   private static boolean canHoldSpecificFluid(
      BlockGetter arg0_me03aa3729fa9d886, BlockPos arg1_me03aa3729fa9d886, BlockState arg2_me03aa3729fa9d886, Fluid arg3_me03aa3729fa9d886
   ) {
      return arg2_me03aa3729fa9d886.getBlock() instanceof LiquidBlockContainer local4_1_me03aa3729fa9d886
         ? local4_1_me03aa3729fa9d886.canPlaceLiquid(null, arg0_me03aa3729fa9d886, arg1_me03aa3729fa9d886, arg2_me03aa3729fa9d886, arg3_me03aa3729fa9d886)
         : true;
   }

   private boolean isSourceBlockOfThisType(FluidState arg0_mfc3ec7839cbed81c) {
      return arg0_mfc3ec7839cbed81c.getType().isSame(this) && arg0_mfc3ec7839cbed81c.isSource();
   }

   protected FluidState getNewLiquid(ServerLevel arg0_mf33ba159ac64348c, BlockPos arg1_mf33ba159ac64348c, BlockState arg2_mf33ba159ac64348c) {
      int local4_1_mf33ba159ac64348c = 0;
      int local5_2_mf33ba159ac64348c = 0;
      BlockPos.MutableBlockPos local6_3_mf33ba159ac64348c = new BlockPos.MutableBlockPos();

      for (Direction local8_5_mf33ba159ac64348c : Direction.Plane.HORIZONTAL) {
         BlockPos local9_6_mf33ba159ac64348c = local6_3_mf33ba159ac64348c.setWithOffset(arg1_mf33ba159ac64348c, local8_5_mf33ba159ac64348c);
         BlockState local10_7_mf33ba159ac64348c = arg0_mf33ba159ac64348c.getBlockState(local9_6_mf33ba159ac64348c);
         FluidState local11_8_mf33ba159ac64348c = local10_7_mf33ba159ac64348c.getFluidState();
         if (local11_8_mf33ba159ac64348c.getType().isSame(this)
            && canPassThroughWall(
               local8_5_mf33ba159ac64348c,
               arg0_mf33ba159ac64348c,
               arg1_mf33ba159ac64348c,
               arg2_mf33ba159ac64348c,
               local9_6_mf33ba159ac64348c,
               local10_7_mf33ba159ac64348c
            )) {
            if (local11_8_mf33ba159ac64348c.isSource()) {
               local5_2_mf33ba159ac64348c++;
            }

            local4_1_mf33ba159ac64348c = Math.max(local4_1_mf33ba159ac64348c, local11_8_mf33ba159ac64348c.getAmount());
         }
      }

      if (local5_2_mf33ba159ac64348c >= 2 && this.canConvertToSource(arg0_mf33ba159ac64348c)) {
         BlockState local7_12_mf33ba159ac64348c = arg0_mf33ba159ac64348c.getBlockState(
            local6_3_mf33ba159ac64348c.setWithOffset(arg1_mf33ba159ac64348c, Direction.DOWN)
         );
         FluidState local8_13_mf33ba159ac64348c = local7_12_mf33ba159ac64348c.getFluidState();
         if (local7_12_mf33ba159ac64348c.isSolid() || this.isSourceBlockOfThisType(local8_13_mf33ba159ac64348c)) {
            return this.getSource(false);
         }
      }

      BlockPos local7_16_mf33ba159ac64348c = local6_3_mf33ba159ac64348c.setWithOffset(arg1_mf33ba159ac64348c, Direction.UP);
      BlockState local8_17_mf33ba159ac64348c = arg0_mf33ba159ac64348c.getBlockState(local7_16_mf33ba159ac64348c);
      FluidState local9_18_mf33ba159ac64348c = local8_17_mf33ba159ac64348c.getFluidState();
      if (!local9_18_mf33ba159ac64348c.isEmpty()
         && local9_18_mf33ba159ac64348c.getType().isSame(this)
         && canPassThroughWall(
            Direction.UP, arg0_mf33ba159ac64348c, arg1_mf33ba159ac64348c, arg2_mf33ba159ac64348c, local7_16_mf33ba159ac64348c, local8_17_mf33ba159ac64348c
         )) {
         return this.getFlowing(8, true);
      }

      int local10_20_mf33ba159ac64348c = local4_1_mf33ba159ac64348c - this.getDropOff(arg0_mf33ba159ac64348c);
      return local10_20_mf33ba159ac64348c <= 0 ? Fluids.EMPTY.defaultFluidState() : this.getFlowing(local10_20_mf33ba159ac64348c, false);
   }

   public FluidState getFlowing(int arg0_m437a63466fa1568d, boolean arg1_m437a63466fa1568d) {
      return this.getFlowing().defaultFluidState().setValue(LEVEL, arg0_m437a63466fa1568d).setValue(FALLING, arg1_m437a63466fa1568d);
   }

   private static boolean canHoldFluid(
      BlockGetter arg0_m14c3458526951c89, BlockPos arg1_m14c3458526951c89, BlockState arg2_m14c3458526951c89, Fluid arg3_m14c3458526951c89
   ) {
      return canHoldAnyFluid(arg2_m14c3458526951c89)
         && canHoldSpecificFluid(arg0_m14c3458526951c89, arg1_m14c3458526951c89, arg2_m14c3458526951c89, arg3_m14c3458526951c89);
   }

   @Override
   public float getOwnHeight(FluidState arg0_maada190718e67f2b) {
      return arg0_maada190718e67f2b.getAmount() / 9.0F;
   }

   private boolean canMaybePassThrough(
      BlockGetter arg0_mb2e6f4bc57881f12,
      BlockPos arg1_mb2e6f4bc57881f12,
      BlockState arg2_mb2e6f4bc57881f12,
      Direction arg3_mb2e6f4bc57881f12,
      BlockPos arg4_mb2e6f4bc57881f12,
      BlockState arg5_mb2e6f4bc57881f12,
      FluidState arg6_mb2e6f4bc57881f12
   ) {
      return !this.isSourceBlockOfThisType(arg6_mb2e6f4bc57881f12)
         && canHoldAnyFluid(arg5_mb2e6f4bc57881f12)
         && canPassThroughWall(
            arg3_mb2e6f4bc57881f12, arg0_mb2e6f4bc57881f12, arg1_mb2e6f4bc57881f12, arg2_mb2e6f4bc57881f12, arg4_mb2e6f4bc57881f12, arg5_mb2e6f4bc57881f12
         );
   }

   @Override
   public Vec3 getFlow(BlockGetter arg0_m756dd7a647a9173a, BlockPos arg1_m756dd7a647a9173a, FluidState arg2_m756dd7a647a9173a) {
      double local4_1_m756dd7a647a9173a = 0.0;
      double local6_2_m756dd7a647a9173a = 0.0;
      BlockPos.MutableBlockPos local8_3_m756dd7a647a9173a = new BlockPos.MutableBlockPos();

      for (Direction local10_5_m756dd7a647a9173a : Direction.Plane.HORIZONTAL) {
         local8_3_m756dd7a647a9173a.setWithOffset(arg1_m756dd7a647a9173a, local10_5_m756dd7a647a9173a);
         FluidState local11_6_m756dd7a647a9173a = arg0_m756dd7a647a9173a.getFluidState(local8_3_m756dd7a647a9173a);
         if (this.affectsFlow(local11_6_m756dd7a647a9173a)) {
            float local12_7_m756dd7a647a9173a = local11_6_m756dd7a647a9173a.getOwnHeight();
            float local13_8_m756dd7a647a9173a = 0.0F;
            if (local12_7_m756dd7a647a9173a == 0.0F) {
               if (!arg0_m756dd7a647a9173a.getBlockState(local8_3_m756dd7a647a9173a).blocksMotion()) {
                  BlockPos local14_9_m756dd7a647a9173a = local8_3_m756dd7a647a9173a.below();
                  FluidState local15_10_m756dd7a647a9173a = arg0_m756dd7a647a9173a.getFluidState(local14_9_m756dd7a647a9173a);
                  if (this.affectsFlow(local15_10_m756dd7a647a9173a)) {
                     local12_7_m756dd7a647a9173a = local15_10_m756dd7a647a9173a.getOwnHeight();
                     if (local12_7_m756dd7a647a9173a > 0.0F) {
                        local13_8_m756dd7a647a9173a = arg2_m756dd7a647a9173a.getOwnHeight() - (local12_7_m756dd7a647a9173a - 0.8888889F);
                     }
                  }
               }
            } else if (local12_7_m756dd7a647a9173a > 0.0F) {
               local13_8_m756dd7a647a9173a = arg2_m756dd7a647a9173a.getOwnHeight() - local12_7_m756dd7a647a9173a;
            }

            if (local13_8_m756dd7a647a9173a != 0.0F) {
               local4_1_m756dd7a647a9173a += local10_5_m756dd7a647a9173a.getStepX() * local13_8_m756dd7a647a9173a;
               local6_2_m756dd7a647a9173a += local10_5_m756dd7a647a9173a.getStepZ() * local13_8_m756dd7a647a9173a;
            }
         }
      }

      Vec3 local9_16_m756dd7a647a9173a = new Vec3(local4_1_m756dd7a647a9173a, 0.0, local6_2_m756dd7a647a9173a);
      if (arg2_m756dd7a647a9173a.getValue(FALLING)) {
         for (Direction local11_18_m756dd7a647a9173a : Direction.Plane.HORIZONTAL) {
            local8_3_m756dd7a647a9173a.setWithOffset(arg1_m756dd7a647a9173a, local11_18_m756dd7a647a9173a);
            if (this.isSolidFace(arg0_m756dd7a647a9173a, local8_3_m756dd7a647a9173a, local11_18_m756dd7a647a9173a)
               || this.isSolidFace(arg0_m756dd7a647a9173a, local8_3_m756dd7a647a9173a.above(), local11_18_m756dd7a647a9173a)) {
               local9_16_m756dd7a647a9173a = local9_16_m756dd7a647a9173a.normalize().add(0.0, -6.0, 0.0);
               break;
            }
         }
      }

      return local9_16_m756dd7a647a9173a.normalize();
   }

   protected abstract int getSlopeFindDistance(LevelReader var1);

   record BlockStatePairKey(BlockState first, BlockState second, Direction direction) {
      @Override
      public int hashCode() {
         int local1_1_mfeb309a73ec8e3e8 = System.identityHashCode(this.first);
         local1_1_mfeb309a73ec8e3e8 = 31 * local1_1_mfeb309a73ec8e3e8 + System.identityHashCode(this.second);
         return 31 * local1_1_mfeb309a73ec8e3e8 + this.direction.hashCode();
      }

      @Override
      public boolean equals(Object arg0_ma0268f8fa90b8796) {
         return arg0_ma0268f8fa90b8796 instanceof FlowingFluid.BlockStatePairKey local2_1_ma0268f8fa90b8796
            && this.first == local2_1_ma0268f8fa90b8796.first
            && this.second == local2_1_ma0268f8fa90b8796.second
            && this.direction == local2_1_ma0268f8fa90b8796.direction;
      }
   }

   protected class SpreadContext {
      private final BlockGetter level;
      private final BlockPos origin;
      private final Short2ObjectMap<BlockState> stateCache = new Short2ObjectOpenHashMap<>();
      private final Short2BooleanMap holeCache = new Short2BooleanOpenHashMap();

      private short getCacheKey(BlockPos arg0_m737bb89f290f35ae) {
         int local2_1_m737bb89f290f35ae = arg0_m737bb89f290f35ae.getX() - this.origin.getX();
         int local3_2_m737bb89f290f35ae = arg0_m737bb89f290f35ae.getZ() - this.origin.getZ();
         return (short)((local2_1_m737bb89f290f35ae + 128 & 0xFF) << 8 | local3_2_m737bb89f290f35ae + 128 & 0xFF);
      }

      public boolean isHole(BlockPos arg0_m53ec307110bedc6d) {
         return this.holeCache
            .computeIfAbsent(
               this.getCacheKey(arg0_m53ec307110bedc6d),
               arg1_m19ba425bed9e692d -> {
                  BlockState local3_1_m19ba425bed9e692d = this.getBlockState(arg0_m53ec307110bedc6d, arg1_m19ba425bed9e692d);
                  BlockPos local4_2_m19ba425bed9e692d = arg0_m53ec307110bedc6d.below();
                  BlockState local5_3_m19ba425bed9e692d = this.level.getBlockState(local4_2_m19ba425bed9e692d);
                  return FlowingFluid.this.isWaterHole(
                     this.level, arg0_m53ec307110bedc6d, local3_1_m19ba425bed9e692d, local4_2_m19ba425bed9e692d, local5_3_m19ba425bed9e692d
                  );
               }
            );
      }

      public BlockState getBlockState(BlockPos arg0_m1524055be43ced77) {
         return this.getBlockState(arg0_m1524055be43ced77, this.getCacheKey(arg0_m1524055be43ced77));
      }

      private BlockState getBlockState(BlockPos arg0_m860384147e8e6497, short arg1_m860384147e8e6497) {
         return this.stateCache.computeIfAbsent(arg1_m860384147e8e6497, arg1_m0b07605f1951118a -> this.level.getBlockState(arg0_m860384147e8e6497));
      }

      SpreadContext(BlockGetter arg1_m9844185969cc9809, BlockPos arg2_m9844185969cc9809) {
         this.level = arg1_m9844185969cc9809;
         this.origin = arg2_m9844185969cc9809;
      }
   }
}
