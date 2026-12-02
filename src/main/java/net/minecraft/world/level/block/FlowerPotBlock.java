package net.minecraft.world.level.block;

import com.google.common.collect.Maps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FlowerPotBlock extends Block {
   public static final MapCodec<FlowerPotBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb05ee072751bf8dd -> arg0_mb05ee072751bf8dd.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("potted").forGetter(arg0_m78dd0854cd3e1ae0 -> arg0_m78dd0854cd3e1ae0.potted), propertiesCodec()
         )
         .apply(arg0_mb05ee072751bf8dd, FlowerPotBlock::new)
   );
   private static final Map<Block, Block> POTTED_BY_CONTENT = Maps.newHashMap();
   public static final float AABB_SIZE = 3.0F;
   protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
   private final Block potted;

   public FlowerPotBlock(Block arg0_ma4a2c58a77636f18, BlockBehaviour.Properties arg1_ma4a2c58a77636f18) {
      super(arg1_ma4a2c58a77636f18);
      this.potted = arg0_ma4a2c58a77636f18;
      POTTED_BY_CONTENT.put(arg0_ma4a2c58a77636f18, this);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m5c41754c6e1db133, BlockPos arg1_m5c41754c6e1db133, BlockState arg2_m5c41754c6e1db133, boolean arg3_m5c41754c6e1db133
   ) {
      return this.isEmpty()
         ? super.getCloneItemStack(arg0_m5c41754c6e1db133, arg1_m5c41754c6e1db133, arg2_m5c41754c6e1db133, arg3_m5c41754c6e1db133)
         : new ItemStack(this.potted);
   }

   @Override
   public MapCodec<FlowerPotBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mad58ffff27ff98b0, BlockGetter arg1_mad58ffff27ff98b0, BlockPos arg2_mad58ffff27ff98b0, CollisionContext arg3_mad58ffff27ff98b0
   ) {
      return SHAPE;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m5b3de0d630a11e3c, PathComputationType arg1_m5b3de0d630a11e3c) {
      return false;
   }

   public Block getPotted() {
      return this.potted;
   }

   private boolean isEmpty() {
      return this.potted == Blocks.AIR;
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_ma3c39e9c3d5a2a03) {
      return arg0_ma3c39e9c3d5a2a03.is(Blocks.POTTED_OPEN_EYEBLOSSOM) || arg0_ma3c39e9c3d5a2a03.is(Blocks.POTTED_CLOSED_EYEBLOSSOM);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m42a4a2fb74a08da1,
      LevelReader arg1_m42a4a2fb74a08da1,
      ScheduledTickAccess arg2_m42a4a2fb74a08da1,
      BlockPos arg3_m42a4a2fb74a08da1,
      Direction arg4_m42a4a2fb74a08da1,
      BlockPos arg5_m42a4a2fb74a08da1,
      BlockState arg6_m42a4a2fb74a08da1,
      RandomSource arg7_m42a4a2fb74a08da1
   ) {
      return arg4_m42a4a2fb74a08da1 == Direction.DOWN && !arg0_m42a4a2fb74a08da1.canSurvive(arg1_m42a4a2fb74a08da1, arg3_m42a4a2fb74a08da1)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m42a4a2fb74a08da1,
            arg1_m42a4a2fb74a08da1,
            arg2_m42a4a2fb74a08da1,
            arg3_m42a4a2fb74a08da1,
            arg4_m42a4a2fb74a08da1,
            arg5_m42a4a2fb74a08da1,
            arg6_m42a4a2fb74a08da1,
            arg7_m42a4a2fb74a08da1
         );
   }

   public BlockState opposite(BlockState arg0_m8f698942d71feb89) {
      if (arg0_m8f698942d71feb89.is(Blocks.POTTED_OPEN_EYEBLOSSOM)) {
         return Blocks.POTTED_CLOSED_EYEBLOSSOM.defaultBlockState();
      } else {
         return arg0_m8f698942d71feb89.is(Blocks.POTTED_CLOSED_EYEBLOSSOM) ? Blocks.POTTED_OPEN_EYEBLOSSOM.defaultBlockState() : arg0_m8f698942d71feb89;
      }
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_mc52c1e1584f09d8a,
      BlockState arg1_mc52c1e1584f09d8a,
      Level arg2_mc52c1e1584f09d8a,
      BlockPos arg3_mc52c1e1584f09d8a,
      Player arg4_mc52c1e1584f09d8a,
      InteractionHand arg5_mc52c1e1584f09d8a,
      BlockHitResult arg6_mc52c1e1584f09d8a
   ) {
      BlockState local8_4_mc52c1e1584f09d8a = (arg0_mc52c1e1584f09d8a.getItem() instanceof BlockItem local9_1_mc52c1e1584f09d8a
            ? POTTED_BY_CONTENT.getOrDefault(local9_1_mc52c1e1584f09d8a.getBlock(), Blocks.AIR)
            : Blocks.AIR)
         .defaultBlockState();
      if (local8_4_mc52c1e1584f09d8a.isAir()) {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }

      if (!this.isEmpty()) {
         return InteractionResult.CONSUME;
      }

      arg2_mc52c1e1584f09d8a.setBlock(arg3_mc52c1e1584f09d8a, local8_4_mc52c1e1584f09d8a, 3);
      arg2_mc52c1e1584f09d8a.gameEvent(arg4_mc52c1e1584f09d8a, GameEvent.BLOCK_CHANGE, arg3_mc52c1e1584f09d8a);
      arg4_mc52c1e1584f09d8a.awardStat(Stats.POT_FLOWER);
      arg0_mc52c1e1584f09d8a.consume(1, arg4_mc52c1e1584f09d8a);
      return InteractionResult.SUCCESS;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_me4b337aea0d1f031,
      Level arg1_me4b337aea0d1f031,
      BlockPos arg2_me4b337aea0d1f031,
      Player arg3_me4b337aea0d1f031,
      BlockHitResult arg4_me4b337aea0d1f031
   ) {
      if (this.isEmpty()) {
         return InteractionResult.CONSUME;
      }

      ItemStack local6_2_me4b337aea0d1f031 = new ItemStack(this.potted);
      if (!arg3_me4b337aea0d1f031.addItem(local6_2_me4b337aea0d1f031)) {
         arg3_me4b337aea0d1f031.drop(local6_2_me4b337aea0d1f031, false);
      }

      arg1_me4b337aea0d1f031.setBlock(arg2_me4b337aea0d1f031, Blocks.FLOWER_POT.defaultBlockState(), 3);
      arg1_me4b337aea0d1f031.gameEvent(arg3_me4b337aea0d1f031, GameEvent.BLOCK_CHANGE, arg2_me4b337aea0d1f031);
      return InteractionResult.SUCCESS;
   }

   @Override
   protected void randomTick(
      BlockState arg0_maa832773915e2f17, ServerLevel arg1_maa832773915e2f17, BlockPos arg2_maa832773915e2f17, RandomSource arg3_maa832773915e2f17
   ) {
      if (this.isRandomlyTicking(arg0_maa832773915e2f17) && arg1_maa832773915e2f17.dimensionType().natural()) {
         boolean local5_3_maa832773915e2f17 = this.potted == Blocks.OPEN_EYEBLOSSOM;
         boolean local6_4_maa832773915e2f17 = CreakingHeartBlock.isNaturalNight(arg1_maa832773915e2f17);
         if (local5_3_maa832773915e2f17 != local6_4_maa832773915e2f17) {
            arg1_maa832773915e2f17.setBlock(arg2_maa832773915e2f17, this.opposite(arg0_maa832773915e2f17), 3);
            EyeblossomBlock.Type local7_5_maa832773915e2f17 = EyeblossomBlock.Type.fromBoolean(local5_3_maa832773915e2f17).transform();
            local7_5_maa832773915e2f17.spawnTransformParticle(arg1_maa832773915e2f17, arg2_maa832773915e2f17, arg3_maa832773915e2f17);
            arg1_maa832773915e2f17.playSound((Player)null, arg2_maa832773915e2f17, local7_5_maa832773915e2f17.longSwitchSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }

      super.randomTick(arg0_maa832773915e2f17, arg1_maa832773915e2f17, arg2_maa832773915e2f17, arg3_maa832773915e2f17);
   }
}
