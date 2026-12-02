package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HoneyBlock extends HalfTransparentBlock {
   public static final MapCodec<HoneyBlock> CODEC = simpleCodec(HoneyBlock::new);
   private static final double SLIDE_STARTS_WHEN_VERTICAL_SPEED_IS_AT_LEAST = 0.13;
   private static final double MIN_FALL_SPEED_TO_BE_CONSIDERED_SLIDING = 0.08;
   private static final double THROTTLE_SLIDE_SPEED_TO = 0.05;
   private static final int SLIDE_ADVANCEMENT_CHECK_INTERVAL = 20;
   protected static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 15.0, 15.0);

   public static void showJumpParticles(Entity arg0_mf9980900a0e11444) {
      showParticles(arg0_mf9980900a0e11444, 10);
   }

   private static double getNewDeltaY(double arg0_m0e7118ff1942c287) {
      return (arg0_m0e7118ff1942c287 - 0.08) * 0.98F;
   }

   private void maybeDoSlideAchievement(Entity arg0_m4ce435a994e0ba18, BlockPos arg1_m4ce435a994e0ba18) {
      if (arg0_m4ce435a994e0ba18 instanceof ServerPlayer && arg0_m4ce435a994e0ba18.level().getGameTime() % 20L == 0L) {
         CriteriaTriggers.HONEY_BLOCK_SLIDE.trigger((ServerPlayer)arg0_m4ce435a994e0ba18, arg0_m4ce435a994e0ba18.level().getBlockState(arg1_m4ce435a994e0ba18));
      }
   }

   private boolean isSlidingDown(BlockPos arg0_m524fa82f0dce9727, Entity arg1_m524fa82f0dce9727) {
      if (arg1_m524fa82f0dce9727.onGround()) {
         return false;
      }

      if (arg1_m524fa82f0dce9727.getY() > arg0_m524fa82f0dce9727.getY() + 0.9375 - 1.0E-7) {
         return false;
      }

      if (getOldDeltaY(arg1_m524fa82f0dce9727.getDeltaMovement().y) >= -0.08) {
         return false;
      }

      double local3_4_m524fa82f0dce9727 = Math.abs(arg0_m524fa82f0dce9727.getX() + 0.5 - arg1_m524fa82f0dce9727.getX());
      double local5_5_m524fa82f0dce9727 = Math.abs(arg0_m524fa82f0dce9727.getZ() + 0.5 - arg1_m524fa82f0dce9727.getZ());
      double local7_6_m524fa82f0dce9727 = 0.4375 + arg1_m524fa82f0dce9727.getBbWidth() / 2.0F;
      return local3_4_m524fa82f0dce9727 + 1.0E-7 > local7_6_m524fa82f0dce9727 || local5_5_m524fa82f0dce9727 + 1.0E-7 > local7_6_m524fa82f0dce9727;
   }

   private static boolean doesEntityDoHoneyBlockSlideEffects(Entity arg0_m65a92a8758767f55) {
      return arg0_m65a92a8758767f55 instanceof LivingEntity
         || arg0_m65a92a8758767f55 instanceof AbstractMinecart
         || arg0_m65a92a8758767f55 instanceof PrimedTnt
         || arg0_m65a92a8758767f55 instanceof AbstractBoat;
   }

   public static void showSlideParticles(Entity arg0_mf87016a5e8ef6ba8) {
      showParticles(arg0_mf87016a5e8ef6ba8, 5);
   }

   private static double getOldDeltaY(double arg0_m6df84f13e8bf0947) {
      return arg0_m6df84f13e8bf0947 / 0.98F + 0.08;
   }

   private void maybeDoSlideEffects(Level arg0_mcdc3b1127878e989, Entity arg1_mcdc3b1127878e989) {
      if (doesEntityDoHoneyBlockSlideEffects(arg1_mcdc3b1127878e989)) {
         if (arg0_mcdc3b1127878e989.random.nextInt(5) == 0) {
            arg1_mcdc3b1127878e989.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 1.0F);
         }

         if (!arg0_mcdc3b1127878e989.isClientSide && arg0_mcdc3b1127878e989.random.nextInt(5) == 0) {
            arg0_mcdc3b1127878e989.broadcastEntityEvent(arg1_mcdc3b1127878e989, (byte)53);
         }
      }
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_mcdddb074a0bc998c, BlockGetter arg1_mcdddb074a0bc998c, BlockPos arg2_mcdddb074a0bc998c, CollisionContext arg3_mcdddb074a0bc998c
   ) {
      return SHAPE;
   }

   @Override
   public MapCodec<HoneyBlock> codec() {
      return CODEC;
   }

   public HoneyBlock(BlockBehaviour.Properties arg0_m37b6f1e28a288274) {
      super(arg0_m37b6f1e28a288274);
   }

   @Override
   protected void entityInside(BlockState arg0_m661f0ca175ea7249, Level arg1_m661f0ca175ea7249, BlockPos arg2_m661f0ca175ea7249, Entity arg3_m661f0ca175ea7249) {
      if (this.isSlidingDown(arg2_m661f0ca175ea7249, arg3_m661f0ca175ea7249)) {
         this.maybeDoSlideAchievement(arg3_m661f0ca175ea7249, arg2_m661f0ca175ea7249);
         this.doSlideMovement(arg3_m661f0ca175ea7249);
         this.maybeDoSlideEffects(arg1_m661f0ca175ea7249, arg3_m661f0ca175ea7249);
      }

      super.entityInside(arg0_m661f0ca175ea7249, arg1_m661f0ca175ea7249, arg2_m661f0ca175ea7249, arg3_m661f0ca175ea7249);
   }

   @Override
   public void fallOn(
      Level arg0_mcfc731457a0dcb32,
      BlockState arg1_mcfc731457a0dcb32,
      BlockPos arg2_mcfc731457a0dcb32,
      Entity arg3_mcfc731457a0dcb32,
      float arg4_mcfc731457a0dcb32
   ) {
      arg3_mcfc731457a0dcb32.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 1.0F);
      if (!arg0_mcfc731457a0dcb32.isClientSide) {
         arg0_mcfc731457a0dcb32.broadcastEntityEvent(arg3_mcfc731457a0dcb32, (byte)54);
      }

      if (arg3_mcfc731457a0dcb32.causeFallDamage(arg4_mcfc731457a0dcb32, 0.2F, arg0_mcfc731457a0dcb32.damageSources().fall())) {
         arg3_mcfc731457a0dcb32.playSound(this.soundType.getFallSound(), this.soundType.getVolume() * 0.5F, this.soundType.getPitch() * 0.75F);
      }
   }

   private static void showParticles(Entity arg0_me642928603c1888f, int arg1_me642928603c1888f) {
      if (arg0_me642928603c1888f.level().isClientSide) {
         BlockState local2_1_me642928603c1888f = Blocks.HONEY_BLOCK.defaultBlockState();

         for (int local3_2_me642928603c1888f = 0; local3_2_me642928603c1888f < arg1_me642928603c1888f; local3_2_me642928603c1888f++) {
            arg0_me642928603c1888f.level()
               .addParticle(
                  new BlockParticleOption(ParticleTypes.BLOCK, local2_1_me642928603c1888f),
                  arg0_me642928603c1888f.getX(),
                  arg0_me642928603c1888f.getY(),
                  arg0_me642928603c1888f.getZ(),
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   private void doSlideMovement(Entity arg0_mbf56a5bceed11874) {
      Vec3 local2_1_mbf56a5bceed11874 = arg0_mbf56a5bceed11874.getDeltaMovement();
      if (getOldDeltaY(arg0_mbf56a5bceed11874.getDeltaMovement().y) < -0.13) {
         double local3_2_mbf56a5bceed11874 = -0.05 / getOldDeltaY(arg0_mbf56a5bceed11874.getDeltaMovement().y);
         arg0_mbf56a5bceed11874.setDeltaMovement(
            new Vec3(local2_1_mbf56a5bceed11874.x * local3_2_mbf56a5bceed11874, getNewDeltaY(-0.05), local2_1_mbf56a5bceed11874.z * local3_2_mbf56a5bceed11874)
         );
      } else {
         arg0_mbf56a5bceed11874.setDeltaMovement(new Vec3(local2_1_mbf56a5bceed11874.x, getNewDeltaY(-0.05), local2_1_mbf56a5bceed11874.z));
      }

      arg0_mbf56a5bceed11874.resetFallDistance();
   }
}
