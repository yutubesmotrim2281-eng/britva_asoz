package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LiquidBlock extends Block implements BucketPickup {
   private static final Codec<FlowingFluid> FLOWING_FLUID = BuiltInRegistries.FLUID
      .byNameCodec()
      .comapFlatMap(
         arg0_m4d455a4bb6c4dbb6 -> arg0_m4d455a4bb6c4dbb6 instanceof FlowingFluid local1_1_m4d455a4bb6c4dbb6
            ? DataResult.success(local1_1_m4d455a4bb6c4dbb6)
            : DataResult.error(() -> "Not a flowing fluid: " + arg0_m4d455a4bb6c4dbb6),
         arg0_m293e49ed3b425b33 -> (Fluid)arg0_m293e49ed3b425b33
      );
   public static final MapCodec<LiquidBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma4a53925ad33eab2 -> arg0_ma4a53925ad33eab2.group(
            FLOWING_FLUID.fieldOf("fluid").forGetter(arg0_mcc7dbb22f12fb766 -> arg0_mcc7dbb22f12fb766.fluid), propertiesCodec()
         )
         .apply(arg0_ma4a53925ad33eab2, LiquidBlock::new)
   );
   public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
   protected final FlowingFluid fluid;
   private final List<FluidState> stateCache;
   public static final VoxelShape STABLE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   public static final ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS = ImmutableList.of(
      Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST
   );

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_mef4b435512dd4822) {
      return arg0_mef4b435512dd4822.getFluidState().isRandomlyTicking();
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState arg0_m49f2b8e737f2c16c) {
      return false;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m19a214e4dbf02862,
      Level arg1_m19a214e4dbf02862,
      BlockPos arg2_m19a214e4dbf02862,
      Block arg3_m19a214e4dbf02862,
      @Nullable Orientation arg4_m19a214e4dbf02862,
      boolean arg5_m19a214e4dbf02862
   ) {
      if (this.shouldSpreadLiquid(arg1_m19a214e4dbf02862, arg2_m19a214e4dbf02862, arg0_m19a214e4dbf02862)) {
         arg1_m19a214e4dbf02862.scheduleTick(
            arg2_m19a214e4dbf02862, arg0_m19a214e4dbf02862.getFluidState().getType(), this.fluid.getTickDelay(arg1_m19a214e4dbf02862)
         );
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_ma1fb0910a02c8821, PathComputationType arg1_ma1fb0910a02c8821) {
      return !this.fluid.is(FluidTags.LAVA);
   }

   @Override
   protected void randomTick(
      BlockState arg0_m8963c9c1223ce60b, ServerLevel arg1_m8963c9c1223ce60b, BlockPos arg2_m8963c9c1223ce60b, RandomSource arg3_m8963c9c1223ce60b
   ) {
      arg0_m8963c9c1223ce60b.getFluidState().randomTick(arg1_m8963c9c1223ce60b, arg2_m8963c9c1223ce60b, arg3_m8963c9c1223ce60b);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m2843347b4c8cb3e7) {
      int local2_1_m2843347b4c8cb3e7 = arg0_m2843347b4c8cb3e7.getValue(LEVEL);
      return this.stateCache.get(Math.min(local2_1_m2843347b4c8cb3e7, 8));
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_md90cac7293251c0e,
      LevelReader arg1_md90cac7293251c0e,
      ScheduledTickAccess arg2_md90cac7293251c0e,
      BlockPos arg3_md90cac7293251c0e,
      Direction arg4_md90cac7293251c0e,
      BlockPos arg5_md90cac7293251c0e,
      BlockState arg6_md90cac7293251c0e,
      RandomSource arg7_md90cac7293251c0e
   ) {
      if (arg0_md90cac7293251c0e.getFluidState().isSource() || arg6_md90cac7293251c0e.getFluidState().isSource()) {
         arg2_md90cac7293251c0e.scheduleTick(
            arg3_md90cac7293251c0e, arg0_md90cac7293251c0e.getFluidState().getType(), this.fluid.getTickDelay(arg1_md90cac7293251c0e)
         );
      }

      return super.updateShape(
         arg0_md90cac7293251c0e,
         arg1_md90cac7293251c0e,
         arg2_md90cac7293251c0e,
         arg3_md90cac7293251c0e,
         arg4_md90cac7293251c0e,
         arg5_md90cac7293251c0e,
         arg6_md90cac7293251c0e,
         arg7_md90cac7293251c0e
      );
   }

   private boolean shouldSpreadLiquid(Level arg0_ma599befd98d3d754, BlockPos arg1_ma599befd98d3d754, BlockState arg2_ma599befd98d3d754) {
      if (this.fluid.is(FluidTags.LAVA)) {
         boolean local4_1_ma599befd98d3d754 = arg0_ma599befd98d3d754.getBlockState(arg1_ma599befd98d3d754.below()).is(Blocks.SOUL_SOIL);

         for (Direction local6_3_ma599befd98d3d754 : POSSIBLE_FLOW_DIRECTIONS) {
            BlockPos local7_4_ma599befd98d3d754 = arg1_ma599befd98d3d754.relative(local6_3_ma599befd98d3d754.getOpposite());
            if (arg0_ma599befd98d3d754.getFluidState(local7_4_ma599befd98d3d754).is(FluidTags.WATER)) {
               Block local8_7_ma599befd98d3d754 = arg0_ma599befd98d3d754.getFluidState(arg1_ma599befd98d3d754).isSource()
                  ? Blocks.OBSIDIAN
                  : Blocks.COBBLESTONE;
               arg0_ma599befd98d3d754.setBlockAndUpdate(arg1_ma599befd98d3d754, local8_7_ma599befd98d3d754.defaultBlockState());
               this.fizz(arg0_ma599befd98d3d754, arg1_ma599befd98d3d754);
               return false;
            }

            if (local4_1_ma599befd98d3d754 && arg0_ma599befd98d3d754.getBlockState(local7_4_ma599befd98d3d754).is(Blocks.BLUE_ICE)) {
               arg0_ma599befd98d3d754.setBlockAndUpdate(arg1_ma599befd98d3d754, Blocks.BASALT.defaultBlockState());
               this.fizz(arg0_ma599befd98d3d754, arg1_ma599befd98d3d754);
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public Optional<SoundEvent> getPickupSound() {
      return this.fluid.getPickupSound();
   }

   @Override
   protected boolean skipRendering(BlockState arg0_m83fa9916d3d18bcb, BlockState arg1_m83fa9916d3d18bcb, Direction arg2_m83fa9916d3d18bcb) {
      return arg1_m83fa9916d3d18bcb.getFluidState().getType().isSame(this.fluid);
   }

   @Override
   protected List<ItemStack> getDrops(BlockState arg0_m1e2b602133de6276, LootParams.Builder arg1_m1e2b602133de6276) {
      return Collections.emptyList();
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m9c026838a22e3341) {
      arg0_m9c026838a22e3341.add(LEVEL);
   }

   @Override
   protected void onPlace(
      BlockState arg0_mbcea967ab7307883,
      Level arg1_mbcea967ab7307883,
      BlockPos arg2_mbcea967ab7307883,
      BlockState arg3_mbcea967ab7307883,
      boolean arg4_mbcea967ab7307883
   ) {
      if (this.shouldSpreadLiquid(arg1_mbcea967ab7307883, arg2_mbcea967ab7307883, arg0_mbcea967ab7307883)) {
         arg1_mbcea967ab7307883.scheduleTick(
            arg2_mbcea967ab7307883, arg0_mbcea967ab7307883.getFluidState().getType(), this.fluid.getTickDelay(arg1_mbcea967ab7307883)
         );
      }
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_m1f7c193182920691) {
      return RenderShape.INVISIBLE;
   }

   @Override
   public MapCodec<LiquidBlock> codec() {
      return CODEC;
   }

   @Override
   public ItemStack pickupBlock(
      @Nullable Player arg0_mce0d2c86f24d04e2, LevelAccessor arg1_mce0d2c86f24d04e2, BlockPos arg2_mce0d2c86f24d04e2, BlockState arg3_mce0d2c86f24d04e2
   ) {
      if (arg3_mce0d2c86f24d04e2.getValue(LEVEL) == 0) {
         arg1_mce0d2c86f24d04e2.setBlock(arg2_mce0d2c86f24d04e2, Blocks.AIR.defaultBlockState(), 11);
         return new ItemStack(this.fluid.getBucket());
      } else {
         return ItemStack.EMPTY;
      }
   }

   protected LiquidBlock(FlowingFluid arg0_m11aa96b3d2af2e1c, BlockBehaviour.Properties arg1_m11aa96b3d2af2e1c) {
      super(arg1_m11aa96b3d2af2e1c);
      this.fluid = arg0_m11aa96b3d2af2e1c;
      this.stateCache = Lists.newArrayList();
      this.stateCache.add(arg0_m11aa96b3d2af2e1c.getSource(false));

      for (int local3_1_m11aa96b3d2af2e1c = 1; local3_1_m11aa96b3d2af2e1c < 8; local3_1_m11aa96b3d2af2e1c++) {
         this.stateCache.add(arg0_m11aa96b3d2af2e1c.getFlowing(8 - local3_1_m11aa96b3d2af2e1c, false));
      }

      this.stateCache.add(arg0_m11aa96b3d2af2e1c.getFlowing(8, true));
      this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0));
   }

   private void fizz(LevelAccessor arg0_m86ce5c9b4d5af84c, BlockPos arg1_m86ce5c9b4d5af84c) {
      arg0_m86ce5c9b4d5af84c.levelEvent(1501, arg1_m86ce5c9b4d5af84c, 0);
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_mc3da75b80f0355c5, BlockGetter arg1_mc3da75b80f0355c5, BlockPos arg2_mc3da75b80f0355c5, CollisionContext arg3_mc3da75b80f0355c5
   ) {
      return arg3_mc3da75b80f0355c5.isAbove(STABLE_SHAPE, arg2_mc3da75b80f0355c5, true)
            && arg0_mc3da75b80f0355c5.getValue(LEVEL) == 0
            && arg3_mc3da75b80f0355c5.canStandOnFluid(
               arg1_mc3da75b80f0355c5.getFluidState(arg2_mc3da75b80f0355c5.above()), arg0_mc3da75b80f0355c5.getFluidState()
            )
         ? STABLE_SHAPE
         : Shapes.empty();
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_me666e04510ed992c, BlockGetter arg1_me666e04510ed992c, BlockPos arg2_me666e04510ed992c, CollisionContext arg3_me666e04510ed992c
   ) {
      return Shapes.empty();
   }
}
