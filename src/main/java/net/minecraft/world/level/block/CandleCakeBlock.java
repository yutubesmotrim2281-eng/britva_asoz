package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CandleCakeBlock extends AbstractCandleBlock {
   public static final MapCodec<CandleCakeBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0ba5a9d371289605 -> arg0_m0ba5a9d371289605.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("candle").forGetter(arg0_m58e466631c409dfb -> arg0_m58e466631c409dfb.candleBlock), propertiesCodec()
         )
         .apply(arg0_m0ba5a9d371289605, CandleCakeBlock::new)
   );
   public static final BooleanProperty LIT = AbstractCandleBlock.LIT;
   protected static final float AABB_OFFSET = 1.0F;
   protected static final VoxelShape CAKE_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 8.0, 15.0);
   protected static final VoxelShape CANDLE_SHAPE = Block.box(7.0, 8.0, 7.0, 9.0, 14.0, 9.0);
   protected static final VoxelShape SHAPE = Shapes.or(CAKE_SHAPE, CANDLE_SHAPE);
   private static final Map<CandleBlock, CandleCakeBlock> BY_CANDLE = Maps.newHashMap();
   private static final Iterable<Vec3> PARTICLE_OFFSETS = ImmutableList.of(new Vec3(0.5, 1.0, 0.5));
   private final CandleBlock candleBlock;

   @Override
   protected boolean canSurvive(BlockState arg0_m2751a6e08c52f944, LevelReader arg1_m2751a6e08c52f944, BlockPos arg2_m2751a6e08c52f944) {
      return arg1_m2751a6e08c52f944.getBlockState(arg2_m2751a6e08c52f944.below()).isSolid();
   }

   public static BlockState byCandle(CandleBlock arg0_m207b71a8d1aace2e) {
      return BY_CANDLE.get(arg0_m207b71a8d1aace2e).defaultBlockState();
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m1746587f047fd34e,
      Level arg1_m1746587f047fd34e,
      BlockPos arg2_m1746587f047fd34e,
      Player arg3_m1746587f047fd34e,
      BlockHitResult arg4_m1746587f047fd34e
   ) {
      InteractionResult local6_1_m1746587f047fd34e = CakeBlock.eat(
         arg1_m1746587f047fd34e, arg2_m1746587f047fd34e, Blocks.CAKE.defaultBlockState(), arg3_m1746587f047fd34e
      );
      if (local6_1_m1746587f047fd34e.consumesAction()) {
         dropResources(arg0_m1746587f047fd34e, arg1_m1746587f047fd34e, arg2_m1746587f047fd34e);
      }

      return local6_1_m1746587f047fd34e;
   }

   @Override
   protected Iterable<Vec3> getParticleOffsets(BlockState arg0_m24a4f2cd11b932ce) {
      return PARTICLE_OFFSETS;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m1388eb3fd56614fc, BlockGetter arg1_m1388eb3fd56614fc, BlockPos arg2_m1388eb3fd56614fc, CollisionContext arg3_m1388eb3fd56614fc
   ) {
      return SHAPE;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m33780c76d9138b6c, PathComputationType arg1_m33780c76d9138b6c) {
      return false;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m1214f1d874bcf8af) {
      return true;
   }

   protected CandleCakeBlock(Block arg0_m2a0c3b8886181e15, BlockBehaviour.Properties arg1_m2a0c3b8886181e15) {
      super(arg1_m2a0c3b8886181e15);
      this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
      if (arg0_m2a0c3b8886181e15 instanceof CandleBlock local3_1_m2a0c3b8886181e15) {
         BY_CANDLE.put(local3_1_m2a0c3b8886181e15, this);
         this.candleBlock = local3_1_m2a0c3b8886181e15;
      } else {
         throw new IllegalArgumentException("Expected block to be of " + CandleBlock.class + " was " + arg0_m2a0c3b8886181e15.getClass());
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m91596a85804f9d45,
      LevelReader arg1_m91596a85804f9d45,
      ScheduledTickAccess arg2_m91596a85804f9d45,
      BlockPos arg3_m91596a85804f9d45,
      Direction arg4_m91596a85804f9d45,
      BlockPos arg5_m91596a85804f9d45,
      BlockState arg6_m91596a85804f9d45,
      RandomSource arg7_m91596a85804f9d45
   ) {
      return arg4_m91596a85804f9d45 == Direction.DOWN && !arg0_m91596a85804f9d45.canSurvive(arg1_m91596a85804f9d45, arg3_m91596a85804f9d45)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m91596a85804f9d45,
            arg1_m91596a85804f9d45,
            arg2_m91596a85804f9d45,
            arg3_m91596a85804f9d45,
            arg4_m91596a85804f9d45,
            arg5_m91596a85804f9d45,
            arg6_m91596a85804f9d45,
            arg7_m91596a85804f9d45
         );
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m72d16dba7f5153bb, Level arg1_m72d16dba7f5153bb, BlockPos arg2_m72d16dba7f5153bb) {
      return CakeBlock.FULL_CAKE_SIGNAL;
   }

   private static boolean candleHit(BlockHitResult arg0_m221cc734311daf7f) {
      return arg0_m221cc734311daf7f.getLocation().y - arg0_m221cc734311daf7f.getBlockPos().getY() > 0.5;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mb2266102a649effa, BlockPos arg1_mb2266102a649effa, BlockState arg2_mb2266102a649effa, boolean arg3_mb2266102a649effa
   ) {
      return new ItemStack(Blocks.CAKE);
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m4c56904046de09c4,
      BlockState arg1_m4c56904046de09c4,
      Level arg2_m4c56904046de09c4,
      BlockPos arg3_m4c56904046de09c4,
      Player arg4_m4c56904046de09c4,
      InteractionHand arg5_m4c56904046de09c4,
      BlockHitResult arg6_m4c56904046de09c4
   ) {
      if (arg0_m4c56904046de09c4.is(Items.FLINT_AND_STEEL) || arg0_m4c56904046de09c4.is(Items.FIRE_CHARGE)) {
         return InteractionResult.PASS;
      } else if (candleHit(arg6_m4c56904046de09c4) && arg0_m4c56904046de09c4.isEmpty() && arg1_m4c56904046de09c4.getValue(LIT)) {
         extinguish(arg4_m4c56904046de09c4, arg1_m4c56904046de09c4, arg2_m4c56904046de09c4, arg3_m4c56904046de09c4);
         return InteractionResult.SUCCESS;
      } else {
         return super.useItemOn(
            arg0_m4c56904046de09c4,
            arg1_m4c56904046de09c4,
            arg2_m4c56904046de09c4,
            arg3_m4c56904046de09c4,
            arg4_m4c56904046de09c4,
            arg5_m4c56904046de09c4,
            arg6_m4c56904046de09c4
         );
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m2fafb1120d22aedd) {
      arg0_m2fafb1120d22aedd.add(LIT);
   }

   @Override
   public MapCodec<CandleCakeBlock> codec() {
      return CODEC;
   }

   public static boolean canLight(BlockState arg0_m5c9435663c447aac) {
      return arg0_m5c9435663c447aac.is(
         BlockTags.CANDLE_CAKES, arg1_m1ce92424762815f3 -> arg1_m1ce92424762815f3.hasProperty(LIT) && !arg0_m5c9435663c447aac.getValue(LIT)
      );
   }
}
