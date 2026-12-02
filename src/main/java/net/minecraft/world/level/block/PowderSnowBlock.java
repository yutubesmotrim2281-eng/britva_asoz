package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PowderSnowBlock extends Block implements BucketPickup {
   public static final MapCodec<PowderSnowBlock> CODEC = simpleCodec(PowderSnowBlock::new);
   private static final float HORIZONTAL_PARTICLE_MOMENTUM_FACTOR = 0.083333336F;
   private static final float IN_BLOCK_HORIZONTAL_SPEED_MULTIPLIER = 0.9F;
   private static final float IN_BLOCK_VERTICAL_SPEED_MULTIPLIER = 1.5F;
   private static final float NUM_BLOCKS_TO_FALL_INTO_BLOCK = 2.5F;
   private static final VoxelShape FALLING_COLLISION_SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.9F, 1.0);
   private static final double MINIMUM_FALL_DISTANCE_FOR_SOUND = 4.0;
   private static final double MINIMUM_FALL_DISTANCE_FOR_BIG_SOUND = 7.0;

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m4fe863c7e5187235, BlockGetter arg1_m4fe863c7e5187235, BlockPos arg2_m4fe863c7e5187235, CollisionContext arg3_m4fe863c7e5187235
   ) {
      if (arg3_m4fe863c7e5187235 instanceof EntityCollisionContext local5_1_m4fe863c7e5187235) {
         Entity local6_2_m4fe863c7e5187235 = local5_1_m4fe863c7e5187235.getEntity();
         if (local6_2_m4fe863c7e5187235 != null) {
            if (local6_2_m4fe863c7e5187235.fallDistance > 2.5F) {
               return FALLING_COLLISION_SHAPE;
            }

            boolean local7_4_m4fe863c7e5187235 = local6_2_m4fe863c7e5187235 instanceof FallingBlockEntity;
            if (local7_4_m4fe863c7e5187235
               || canEntityWalkOnPowderSnow(local6_2_m4fe863c7e5187235)
                  && arg3_m4fe863c7e5187235.isAbove(Shapes.block(), arg2_m4fe863c7e5187235, false)
                  && !arg3_m4fe863c7e5187235.isDescending()) {
               return super.getCollisionShape(arg0_m4fe863c7e5187235, arg1_m4fe863c7e5187235, arg2_m4fe863c7e5187235, arg3_m4fe863c7e5187235);
            }
         }
      }

      return Shapes.empty();
   }

   @Override
   public MapCodec<PowderSnowBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean skipRendering(BlockState arg0_m1bb5c1085cc29de5, BlockState arg1_m1bb5c1085cc29de5, Direction arg2_m1bb5c1085cc29de5) {
      return arg1_m1bb5c1085cc29de5.is(this) ? true : super.skipRendering(arg0_m1bb5c1085cc29de5, arg1_m1bb5c1085cc29de5, arg2_m1bb5c1085cc29de5);
   }

   @Override
   protected void entityInside(BlockState arg0_m7fa97d4aa0c7c639, Level arg1_m7fa97d4aa0c7c639, BlockPos arg2_m7fa97d4aa0c7c639, Entity arg3_m7fa97d4aa0c7c639) {
      if (!(arg3_m7fa97d4aa0c7c639 instanceof LivingEntity) || arg3_m7fa97d4aa0c7c639.getInBlockState().is(this)) {
         arg3_m7fa97d4aa0c7c639.makeStuckInBlock(arg0_m7fa97d4aa0c7c639, new Vec3(0.9F, 1.5, 0.9F));
         if (arg1_m7fa97d4aa0c7c639.isClientSide) {
            RandomSource local5_2_m7fa97d4aa0c7c639 = arg1_m7fa97d4aa0c7c639.getRandom();
            boolean local6_6_m7fa97d4aa0c7c639 = arg3_m7fa97d4aa0c7c639.xOld != arg3_m7fa97d4aa0c7c639.getX()
               || arg3_m7fa97d4aa0c7c639.zOld != arg3_m7fa97d4aa0c7c639.getZ();
            if (local6_6_m7fa97d4aa0c7c639 && local5_2_m7fa97d4aa0c7c639.nextBoolean()) {
               arg1_m7fa97d4aa0c7c639.addParticle(
                  ParticleTypes.SNOWFLAKE,
                  arg3_m7fa97d4aa0c7c639.getX(),
                  arg2_m7fa97d4aa0c7c639.getY() + 1,
                  arg3_m7fa97d4aa0c7c639.getZ(),
                  Mth.randomBetween(local5_2_m7fa97d4aa0c7c639, -1.0F, 1.0F) * 0.083333336F,
                  0.05F,
                  Mth.randomBetween(local5_2_m7fa97d4aa0c7c639, -1.0F, 1.0F) * 0.083333336F
               );
            }
         }
      }

      arg3_m7fa97d4aa0c7c639.setIsInPowderSnow(true);
      if (arg1_m7fa97d4aa0c7c639 instanceof ServerLevel local5_8_m7fa97d4aa0c7c639) {
         if (arg3_m7fa97d4aa0c7c639.isOnFire()
            && (local5_8_m7fa97d4aa0c7c639.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || arg3_m7fa97d4aa0c7c639 instanceof Player)
            && arg3_m7fa97d4aa0c7c639.mayInteract(local5_8_m7fa97d4aa0c7c639, arg2_m7fa97d4aa0c7c639)) {
            arg1_m7fa97d4aa0c7c639.destroyBlock(arg2_m7fa97d4aa0c7c639, false);
         }

         arg3_m7fa97d4aa0c7c639.setSharedFlagOnFire(false);
      }
   }

   @Override
   protected VoxelShape getVisualShape(
      BlockState arg0_m97f05c07446bdd4f, BlockGetter arg1_m97f05c07446bdd4f, BlockPos arg2_m97f05c07446bdd4f, CollisionContext arg3_m97f05c07446bdd4f
   ) {
      return Shapes.empty();
   }

   @Override
   public ItemStack pickupBlock(
      @Nullable Player arg0_md697981fdbeeab39, LevelAccessor arg1_md697981fdbeeab39, BlockPos arg2_md697981fdbeeab39, BlockState arg3_md697981fdbeeab39
   ) {
      arg1_md697981fdbeeab39.setBlock(arg2_md697981fdbeeab39, Blocks.AIR.defaultBlockState(), 11);
      if (!arg1_md697981fdbeeab39.isClientSide()) {
         arg1_md697981fdbeeab39.levelEvent(2001, arg2_md697981fdbeeab39, Block.getId(arg3_md697981fdbeeab39));
      }

      return new ItemStack(Items.POWDER_SNOW_BUCKET);
   }

   public PowderSnowBlock(BlockBehaviour.Properties arg0_mf34c37235967864a) {
      super(arg0_mf34c37235967864a);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_md54d5038b659db67, PathComputationType arg1_md54d5038b659db67) {
      return true;
   }

   public static boolean canEntityWalkOnPowderSnow(Entity arg0_m5f3611a3a5fcf3be) {
      if (arg0_m5f3611a3a5fcf3be.getType().is(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) {
         return true;
      } else {
         return arg0_m5f3611a3a5fcf3be instanceof LivingEntity
            ? ((LivingEntity)arg0_m5f3611a3a5fcf3be).getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS)
            : false;
      }
   }

   @Override
   public void fallOn(
      Level arg0_m4ce60a9df3720db0,
      BlockState arg1_m4ce60a9df3720db0,
      BlockPos arg2_m4ce60a9df3720db0,
      Entity arg3_m4ce60a9df3720db0,
      float arg4_m4ce60a9df3720db0
   ) {
      if (!(arg4_m4ce60a9df3720db0 < 4.0) && arg3_m4ce60a9df3720db0 instanceof LivingEntity local6_1_m4ce60a9df3720db0) {
         LivingEntity.Fallsounds local7_2_m4ce60a9df3720db0 = local6_1_m4ce60a9df3720db0.getFallSounds();
         SoundEvent local8_5_m4ce60a9df3720db0 = arg4_m4ce60a9df3720db0 < 7.0 ? local7_2_m4ce60a9df3720db0.small() : local7_2_m4ce60a9df3720db0.big();
         arg3_m4ce60a9df3720db0.playSound(local8_5_m4ce60a9df3720db0, 1.0F, 1.0F);
      }
   }

   @Override
   public Optional<SoundEvent> getPickupSound() {
      return Optional.of(SoundEvents.BUCKET_FILL_POWDER_SNOW);
   }
}
