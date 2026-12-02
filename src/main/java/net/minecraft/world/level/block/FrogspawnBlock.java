package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FrogspawnBlock extends Block {
   public static final MapCodec<FrogspawnBlock> CODEC = simpleCodec(FrogspawnBlock::new);
   private static final int MIN_TADPOLES_SPAWN = 2;
   private static final int MAX_TADPOLES_SPAWN = 5;
   private static final int DEFAULT_MIN_HATCH_TICK_DELAY = 3600;
   private static final int DEFAULT_MAX_HATCH_TICK_DELAY = 12000;
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.5, 16.0);
   private static int minHatchTickDelay = 3600;
   private static int maxHatchTickDelay = 12000;

   private void destroyBlock(Level arg0_m133ae6e1c26af060, BlockPos arg1_m133ae6e1c26af060) {
      arg0_m133ae6e1c26af060.destroyBlock(arg1_m133ae6e1c26af060, false);
   }

   private void hatchFrogspawn(ServerLevel arg0_m37c419571aa9a1f1, BlockPos arg1_m37c419571aa9a1f1, RandomSource arg2_m37c419571aa9a1f1) {
      this.destroyBlock(arg0_m37c419571aa9a1f1, arg1_m37c419571aa9a1f1);
      arg0_m37c419571aa9a1f1.playSound((Player)null, arg1_m37c419571aa9a1f1, SoundEvents.FROGSPAWN_HATCH, SoundSource.BLOCKS, 1.0F, 1.0F);
      this.spawnTadpoles(arg0_m37c419571aa9a1f1, arg1_m37c419571aa9a1f1, arg2_m37c419571aa9a1f1);
   }

   private static boolean mayPlaceOn(BlockGetter arg0_md25207f712d45770, BlockPos arg1_md25207f712d45770) {
      FluidState local2_1_md25207f712d45770 = arg0_md25207f712d45770.getFluidState(arg1_md25207f712d45770);
      FluidState local3_2_md25207f712d45770 = arg0_md25207f712d45770.getFluidState(arg1_md25207f712d45770.above());
      return local2_1_md25207f712d45770.getType() == Fluids.WATER && local3_2_md25207f712d45770.getType() == Fluids.EMPTY;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mc52237fbfa8dfa1e, LevelReader arg1_mc52237fbfa8dfa1e, BlockPos arg2_mc52237fbfa8dfa1e) {
      return mayPlaceOn(arg1_mc52237fbfa8dfa1e, arg2_mc52237fbfa8dfa1e.below());
   }

   @VisibleForTesting
   public static void setHatchDelay(int arg0_m49a61ef410768d1b, int arg1_m49a61ef410768d1b) {
      minHatchTickDelay = arg0_m49a61ef410768d1b;
      maxHatchTickDelay = arg1_m49a61ef410768d1b;
   }

   private double getRandomTadpolePositionOffset(RandomSource arg0_mfadee2e2f3938ab4) {
      double local2_1_mfadee2e2f3938ab4 = 0.2F;
      return Mth.clamp(arg0_mfadee2e2f3938ab4.nextDouble(), 0.2F, 0.7999999970197678);
   }

   @Override
   protected void onPlace(
      BlockState arg0_m11eb2d12029ea33d,
      Level arg1_m11eb2d12029ea33d,
      BlockPos arg2_m11eb2d12029ea33d,
      BlockState arg3_m11eb2d12029ea33d,
      boolean arg4_m11eb2d12029ea33d
   ) {
      arg1_m11eb2d12029ea33d.scheduleTick(arg2_m11eb2d12029ea33d, this, getFrogspawnHatchDelay(arg1_m11eb2d12029ea33d.getRandom()));
   }

   private static int getFrogspawnHatchDelay(RandomSource arg0_m8cfb5a67f6ee70ad) {
      return arg0_m8cfb5a67f6ee70ad.nextInt(minHatchTickDelay, maxHatchTickDelay);
   }

   @Override
   public MapCodec<FrogspawnBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m58be1ffd3a2cad6e,
      LevelReader arg1_m58be1ffd3a2cad6e,
      ScheduledTickAccess arg2_m58be1ffd3a2cad6e,
      BlockPos arg3_m58be1ffd3a2cad6e,
      Direction arg4_m58be1ffd3a2cad6e,
      BlockPos arg5_m58be1ffd3a2cad6e,
      BlockState arg6_m58be1ffd3a2cad6e,
      RandomSource arg7_m58be1ffd3a2cad6e
   ) {
      return !this.canSurvive(arg0_m58be1ffd3a2cad6e, arg1_m58be1ffd3a2cad6e, arg3_m58be1ffd3a2cad6e)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m58be1ffd3a2cad6e,
            arg1_m58be1ffd3a2cad6e,
            arg2_m58be1ffd3a2cad6e,
            arg3_m58be1ffd3a2cad6e,
            arg4_m58be1ffd3a2cad6e,
            arg5_m58be1ffd3a2cad6e,
            arg6_m58be1ffd3a2cad6e,
            arg7_m58be1ffd3a2cad6e
         );
   }

   @Override
   protected void entityInside(BlockState arg0_mcf1a60f4a57c7429, Level arg1_mcf1a60f4a57c7429, BlockPos arg2_mcf1a60f4a57c7429, Entity arg3_mcf1a60f4a57c7429) {
      if (arg3_mcf1a60f4a57c7429.getType().equals(EntityType.FALLING_BLOCK)) {
         this.destroyBlock(arg1_mcf1a60f4a57c7429, arg2_mcf1a60f4a57c7429);
      }
   }

   private void spawnTadpoles(ServerLevel arg0_ma0160ef9d8a01748, BlockPos arg1_ma0160ef9d8a01748, RandomSource arg2_ma0160ef9d8a01748) {
      int local4_1_ma0160ef9d8a01748 = arg2_ma0160ef9d8a01748.nextInt(2, 6);

      for (int local5_2_ma0160ef9d8a01748 = 1; local5_2_ma0160ef9d8a01748 <= local4_1_ma0160ef9d8a01748; local5_2_ma0160ef9d8a01748++) {
         Tadpole local6_3_ma0160ef9d8a01748 = EntityType.TADPOLE.create(arg0_ma0160ef9d8a01748, EntitySpawnReason.BREEDING);
         if (local6_3_ma0160ef9d8a01748 != null) {
            double local7_4_ma0160ef9d8a01748 = arg1_ma0160ef9d8a01748.getX() + this.getRandomTadpolePositionOffset(arg2_ma0160ef9d8a01748);
            double local9_5_ma0160ef9d8a01748 = arg1_ma0160ef9d8a01748.getZ() + this.getRandomTadpolePositionOffset(arg2_ma0160ef9d8a01748);
            int local11_6_ma0160ef9d8a01748 = arg2_ma0160ef9d8a01748.nextInt(1, 361);
            local6_3_ma0160ef9d8a01748.moveTo(
               local7_4_ma0160ef9d8a01748, arg1_ma0160ef9d8a01748.getY() - 0.5, local9_5_ma0160ef9d8a01748, local11_6_ma0160ef9d8a01748, 0.0F
            );
            local6_3_ma0160ef9d8a01748.setPersistenceRequired();
            arg0_ma0160ef9d8a01748.addFreshEntity(local6_3_ma0160ef9d8a01748);
         }
      }
   }

   @VisibleForTesting
   public static void setDefaultHatchDelay() {
      minHatchTickDelay = 3600;
      maxHatchTickDelay = 12000;
   }

   @Override
   protected void tick(
      BlockState arg0_me88ed3791889eae8, ServerLevel arg1_me88ed3791889eae8, BlockPos arg2_me88ed3791889eae8, RandomSource arg3_me88ed3791889eae8
   ) {
      if (!this.canSurvive(arg0_me88ed3791889eae8, arg1_me88ed3791889eae8, arg2_me88ed3791889eae8)) {
         this.destroyBlock(arg1_me88ed3791889eae8, arg2_me88ed3791889eae8);
      } else {
         this.hatchFrogspawn(arg1_me88ed3791889eae8, arg2_me88ed3791889eae8, arg3_me88ed3791889eae8);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mc7428184bddcc010, BlockGetter arg1_mc7428184bddcc010, BlockPos arg2_mc7428184bddcc010, CollisionContext arg3_mc7428184bddcc010
   ) {
      return SHAPE;
   }

   public FrogspawnBlock(BlockBehaviour.Properties arg0_m4c0cc75ce91bf9f6) {
      super(arg0_m4c0cc75ce91bf9f6);
   }
}
