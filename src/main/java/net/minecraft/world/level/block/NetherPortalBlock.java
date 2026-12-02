package net.minecraft.world.level.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

public class NetherPortalBlock extends Block implements Portal {
   public static final MapCodec<NetherPortalBlock> CODEC = simpleCodec(NetherPortalBlock::new);
   public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
   private static final Logger LOGGER = LogUtils.getLogger();
   protected static final int AABB_OFFSET = 2;
   protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
   protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

   @Nullable
   private TeleportTransition getExitPortal(
      ServerLevel arg0_m19e3ac988deccb49,
      Entity arg1_m19e3ac988deccb49,
      BlockPos arg2_m19e3ac988deccb49,
      BlockPos arg3_m19e3ac988deccb49,
      boolean arg4_m19e3ac988deccb49,
      WorldBorder arg5_m19e3ac988deccb49
   ) {
      Optional<BlockPos> local7_1_m19e3ac988deccb49 = arg0_m19e3ac988deccb49.getPortalForcer()
         .findClosestPortalPosition(arg3_m19e3ac988deccb49, arg4_m19e3ac988deccb49, arg5_m19e3ac988deccb49);
      BlockUtil.FoundRectangle local8_4_m19e3ac988deccb49;
      TeleportTransition.PostTeleportTransition local9_5_m19e3ac988deccb49;
      if (local7_1_m19e3ac988deccb49.isPresent()) {
         BlockPos local10_2_m19e3ac988deccb49 = local7_1_m19e3ac988deccb49.get();
         BlockState local11_3_m19e3ac988deccb49 = arg0_m19e3ac988deccb49.getBlockState(local10_2_m19e3ac988deccb49);
         local8_4_m19e3ac988deccb49 = BlockUtil.getLargestRectangleAround(
            local10_2_m19e3ac988deccb49,
            local11_3_m19e3ac988deccb49.getValue(BlockStateProperties.HORIZONTAL_AXIS),
            21,
            Direction.Axis.Y,
            21,
            arg2_m8e7f3862c023bf40 -> arg0_m19e3ac988deccb49.getBlockState(arg2_m8e7f3862c023bf40) == local11_3_m19e3ac988deccb49
         );
         local9_5_m19e3ac988deccb49 = TeleportTransition.PLAY_PORTAL_SOUND
            .then(arg1_m0a812d5ef0a2dbd6 -> arg1_m0a812d5ef0a2dbd6.placePortalTicket(local10_2_m19e3ac988deccb49));
      } else {
         Direction.Axis local10_7_m19e3ac988deccb49 = arg1_m19e3ac988deccb49.level()
            .getBlockState(arg2_m19e3ac988deccb49)
            .getOptionalValue(AXIS)
            .orElse(Direction.Axis.X);
         Optional<BlockUtil.FoundRectangle> local11_8_m19e3ac988deccb49 = arg0_m19e3ac988deccb49.getPortalForcer()
            .createPortal(arg3_m19e3ac988deccb49, local10_7_m19e3ac988deccb49);
         if (local11_8_m19e3ac988deccb49.isEmpty()) {
            LOGGER.error("Unable to create a portal, likely target out of worldborder");
            return null;
         }

         local8_4_m19e3ac988deccb49 = local11_8_m19e3ac988deccb49.get();
         local9_5_m19e3ac988deccb49 = TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET);
      }

      return getDimensionTransitionFromExit(
         arg1_m19e3ac988deccb49, arg2_m19e3ac988deccb49, local8_4_m19e3ac988deccb49, arg0_m19e3ac988deccb49, local9_5_m19e3ac988deccb49
      );
   }

   @Override
   public MapCodec<NetherPortalBlock> codec() {
      return CODEC;
   }

   public NetherPortalBlock(BlockBehaviour.Properties arg0_m2394e8c36947edbb) {
      super(arg0_m2394e8c36947edbb);
      this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
   }

   @Override
   public Portal.Transition getLocalTransition() {
      return Portal.Transition.CONFUSION;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m92e1210b646d0043, BlockGetter arg1_m92e1210b646d0043, BlockPos arg2_m92e1210b646d0043, CollisionContext arg3_m92e1210b646d0043
   ) {
      switch ((Direction.Axis)arg0_m92e1210b646d0043.getValue(AXIS)) {
         case Z:
            return Z_AXIS_AABB;
         case X:
         default:
            return X_AXIS_AABB;
      }
   }

   @Override
   protected BlockState rotate(BlockState arg0_m9da721d4d17cc7b3, Rotation arg1_m9da721d4d17cc7b3) {
      switch (arg1_m9da721d4d17cc7b3) {
         case COUNTERCLOCKWISE_90:
         case CLOCKWISE_90:
            switch ((Direction.Axis)arg0_m9da721d4d17cc7b3.getValue(AXIS)) {
               case Z:
                  return arg0_m9da721d4d17cc7b3.setValue(AXIS, Direction.Axis.X);
               case X:
                  return arg0_m9da721d4d17cc7b3.setValue(AXIS, Direction.Axis.Z);
               default:
                  return arg0_m9da721d4d17cc7b3;
            }
         default:
            return arg0_m9da721d4d17cc7b3;
      }
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_me976097acc18b7b3, BlockPos arg1_me976097acc18b7b3, BlockState arg2_me976097acc18b7b3, boolean arg3_me976097acc18b7b3
   ) {
      return ItemStack.EMPTY;
   }

   private static TeleportTransition createDimensionTransition(
      ServerLevel arg0_m4ddc05a161803bd8,
      BlockUtil.FoundRectangle arg1_m4ddc05a161803bd8,
      Direction.Axis arg2_m4ddc05a161803bd8,
      Vec3 arg3_m4ddc05a161803bd8,
      Entity arg4_m4ddc05a161803bd8,
      TeleportTransition.PostTeleportTransition arg5_m4ddc05a161803bd8
   ) {
      BlockPos local6_1_m4ddc05a161803bd8 = arg1_m4ddc05a161803bd8.minCorner;
      BlockState local7_2_m4ddc05a161803bd8 = arg0_m4ddc05a161803bd8.getBlockState(local6_1_m4ddc05a161803bd8);
      Direction.Axis local8_3_m4ddc05a161803bd8 = local7_2_m4ddc05a161803bd8.getOptionalValue(BlockStateProperties.HORIZONTAL_AXIS).orElse(Direction.Axis.X);
      double local9_4_m4ddc05a161803bd8 = arg1_m4ddc05a161803bd8.axis1Size;
      double local11_5_m4ddc05a161803bd8 = arg1_m4ddc05a161803bd8.axis2Size;
      EntityDimensions local13_6_m4ddc05a161803bd8 = arg4_m4ddc05a161803bd8.getDimensions(arg4_m4ddc05a161803bd8.getPose());
      int local14_9_m4ddc05a161803bd8 = arg2_m4ddc05a161803bd8 == local8_3_m4ddc05a161803bd8 ? 0 : 90;
      double local15_10_m4ddc05a161803bd8 = local13_6_m4ddc05a161803bd8.width() / 2.0
         + (local9_4_m4ddc05a161803bd8 - local13_6_m4ddc05a161803bd8.width()) * arg3_m4ddc05a161803bd8.x();
      double local17_11_m4ddc05a161803bd8 = (local11_5_m4ddc05a161803bd8 - local13_6_m4ddc05a161803bd8.height()) * arg3_m4ddc05a161803bd8.y();
      double local19_12_m4ddc05a161803bd8 = 0.5 + arg3_m4ddc05a161803bd8.z();
      boolean local21_15_m4ddc05a161803bd8 = local8_3_m4ddc05a161803bd8 == Direction.Axis.X;
      Vec3 local22_20_m4ddc05a161803bd8 = new Vec3(
         local6_1_m4ddc05a161803bd8.getX() + (local21_15_m4ddc05a161803bd8 ? local15_10_m4ddc05a161803bd8 : local19_12_m4ddc05a161803bd8),
         local6_1_m4ddc05a161803bd8.getY() + local17_11_m4ddc05a161803bd8,
         local6_1_m4ddc05a161803bd8.getZ() + (local21_15_m4ddc05a161803bd8 ? local19_12_m4ddc05a161803bd8 : local15_10_m4ddc05a161803bd8)
      );
      Vec3 local23_21_m4ddc05a161803bd8 = PortalShape.findCollisionFreePosition(
         local22_20_m4ddc05a161803bd8, arg0_m4ddc05a161803bd8, arg4_m4ddc05a161803bd8, local13_6_m4ddc05a161803bd8
      );
      return new TeleportTransition(
         arg0_m4ddc05a161803bd8,
         local23_21_m4ddc05a161803bd8,
         Vec3.ZERO,
         local14_9_m4ddc05a161803bd8,
         0.0F,
         Relative.union(Relative.DELTA, Relative.ROTATION),
         arg5_m4ddc05a161803bd8
      );
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m38dad64fc3953f41,
      LevelReader arg1_m38dad64fc3953f41,
      ScheduledTickAccess arg2_m38dad64fc3953f41,
      BlockPos arg3_m38dad64fc3953f41,
      Direction arg4_m38dad64fc3953f41,
      BlockPos arg5_m38dad64fc3953f41,
      BlockState arg6_m38dad64fc3953f41,
      RandomSource arg7_m38dad64fc3953f41
   ) {
      Direction.Axis local9_1_m38dad64fc3953f41 = arg4_m38dad64fc3953f41.getAxis();
      Direction.Axis local10_2_m38dad64fc3953f41 = arg0_m38dad64fc3953f41.getValue(AXIS);
      boolean local11_5_m38dad64fc3953f41 = local10_2_m38dad64fc3953f41 != local9_1_m38dad64fc3953f41 && local9_1_m38dad64fc3953f41.isHorizontal();
      return !local11_5_m38dad64fc3953f41
            && !arg6_m38dad64fc3953f41.is(this)
            && !PortalShape.findAnyShape(arg1_m38dad64fc3953f41, arg3_m38dad64fc3953f41, local10_2_m38dad64fc3953f41).isComplete()
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m38dad64fc3953f41,
            arg1_m38dad64fc3953f41,
            arg2_m38dad64fc3953f41,
            arg3_m38dad64fc3953f41,
            arg4_m38dad64fc3953f41,
            arg5_m38dad64fc3953f41,
            arg6_m38dad64fc3953f41,
            arg7_m38dad64fc3953f41
         );
   }

   @Override
   public int getPortalTransitionTime(ServerLevel arg0_m2459e74e572b46c8, Entity arg1_m2459e74e572b46c8) {
      return arg1_m2459e74e572b46c8 instanceof Player local3_1_m2459e74e572b46c8
         ? Math.max(
            0,
            arg0_m2459e74e572b46c8.getGameRules()
               .getInt(
                  local3_1_m2459e74e572b46c8.getAbilities().invulnerable
                     ? GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY
                     : GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY
               )
         )
         : 0;
   }

   @Override
   protected void entityInside(BlockState arg0_m4bf5fa1f739e66cf, Level arg1_m4bf5fa1f739e66cf, BlockPos arg2_m4bf5fa1f739e66cf, Entity arg3_m4bf5fa1f739e66cf) {
      if (arg3_m4bf5fa1f739e66cf.canUsePortal(false)) {
         arg3_m4bf5fa1f739e66cf.setAsInsidePortal(this, arg2_m4bf5fa1f739e66cf);
      }
   }

   @Nullable
   @Override
   public TeleportTransition getPortalDestination(ServerLevel arg0_m09b7038845429ad0, Entity arg1_m09b7038845429ad0, BlockPos arg2_m09b7038845429ad0) {
      ResourceKey<Level> local4_3_m09b7038845429ad0 = arg0_m09b7038845429ad0.dimension() == Level.NETHER ? Level.OVERWORLD : Level.NETHER;
      ServerLevel local5_4_m09b7038845429ad0 = arg0_m09b7038845429ad0.getServer().getLevel(local4_3_m09b7038845429ad0);
      if (local5_4_m09b7038845429ad0 == null) {
         return null;
      }

      boolean local6_8_m09b7038845429ad0 = local5_4_m09b7038845429ad0.dimension() == Level.NETHER;
      WorldBorder local7_9_m09b7038845429ad0 = local5_4_m09b7038845429ad0.getWorldBorder();
      double local8_10_m09b7038845429ad0 = DimensionType.getTeleportationScale(
         arg0_m09b7038845429ad0.dimensionType(), local5_4_m09b7038845429ad0.dimensionType()
      );
      BlockPos local10_11_m09b7038845429ad0 = local7_9_m09b7038845429ad0.clampToBounds(
         arg1_m09b7038845429ad0.getX() * local8_10_m09b7038845429ad0,
         arg1_m09b7038845429ad0.getY(),
         arg1_m09b7038845429ad0.getZ() * local8_10_m09b7038845429ad0
      );
      return this.getExitPortal(
         local5_4_m09b7038845429ad0,
         arg1_m09b7038845429ad0,
         arg2_m09b7038845429ad0,
         local10_11_m09b7038845429ad0,
         local6_8_m09b7038845429ad0,
         local7_9_m09b7038845429ad0
      );
   }

   @Override
   protected void randomTick(
      BlockState arg0_m19e45bd59e02e69c, ServerLevel arg1_m19e45bd59e02e69c, BlockPos arg2_m19e45bd59e02e69c, RandomSource arg3_m19e45bd59e02e69c
   ) {
      if (arg1_m19e45bd59e02e69c.dimensionType().natural()
         && arg1_m19e45bd59e02e69c.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
         && arg3_m19e45bd59e02e69c.nextInt(2000) < arg1_m19e45bd59e02e69c.getDifficulty().getId()) {
         while (arg1_m19e45bd59e02e69c.getBlockState(arg2_m19e45bd59e02e69c).is(this)) {
            arg2_m19e45bd59e02e69c = arg2_m19e45bd59e02e69c.below();
         }

         if (arg1_m19e45bd59e02e69c.getBlockState(arg2_m19e45bd59e02e69c)
            .isValidSpawn(arg1_m19e45bd59e02e69c, arg2_m19e45bd59e02e69c, EntityType.ZOMBIFIED_PIGLIN)) {
            Entity local5_3_m19e45bd59e02e69c = EntityType.ZOMBIFIED_PIGLIN
               .spawn(arg1_m19e45bd59e02e69c, arg2_m19e45bd59e02e69c.above(), EntitySpawnReason.STRUCTURE);
            if (local5_3_m19e45bd59e02e69c != null) {
               local5_3_m19e45bd59e02e69c.setPortalCooldown();
               Entity local6_4_m19e45bd59e02e69c = local5_3_m19e45bd59e02e69c.getVehicle();
               if (local6_4_m19e45bd59e02e69c != null) {
                  local6_4_m19e45bd59e02e69c.setPortalCooldown();
               }
            }
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mfa0726171fcefa8f) {
      arg0_mfa0726171fcefa8f.add(AXIS);
   }

   private static TeleportTransition getDimensionTransitionFromExit(
      Entity arg0_m51a0d17117f2207e,
      BlockPos arg1_m51a0d17117f2207e,
      BlockUtil.FoundRectangle arg2_m51a0d17117f2207e,
      ServerLevel arg3_m51a0d17117f2207e,
      TeleportTransition.PostTeleportTransition arg4_m51a0d17117f2207e
   ) {
      BlockState local5_1_m51a0d17117f2207e = arg0_m51a0d17117f2207e.level().getBlockState(arg1_m51a0d17117f2207e);
      Direction.Axis local6_2_m51a0d17117f2207e;
      Vec3 local7_4_m51a0d17117f2207e;
      if (local5_1_m51a0d17117f2207e.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         local6_2_m51a0d17117f2207e = local5_1_m51a0d17117f2207e.getValue(BlockStateProperties.HORIZONTAL_AXIS);
         BlockUtil.FoundRectangle local8_3_m51a0d17117f2207e = BlockUtil.getLargestRectangleAround(
            arg1_m51a0d17117f2207e,
            local6_2_m51a0d17117f2207e,
            21,
            Direction.Axis.Y,
            21,
            arg2_m14df885a0569dde3 -> arg0_m51a0d17117f2207e.level().getBlockState(arg2_m14df885a0569dde3) == local5_1_m51a0d17117f2207e
         );
         local7_4_m51a0d17117f2207e = arg0_m51a0d17117f2207e.getRelativePortalPosition(local6_2_m51a0d17117f2207e, local8_3_m51a0d17117f2207e);
      } else {
         local6_2_m51a0d17117f2207e = Direction.Axis.X;
         local7_4_m51a0d17117f2207e = new Vec3(0.5, 0.0, 0.0);
      }

      return createDimensionTransition(
         arg3_m51a0d17117f2207e, arg2_m51a0d17117f2207e, local6_2_m51a0d17117f2207e, local7_4_m51a0d17117f2207e, arg0_m51a0d17117f2207e, arg4_m51a0d17117f2207e
      );
   }

   @Override
   public void animateTick(
      BlockState arg0_me71b50d74f8e9521, Level arg1_me71b50d74f8e9521, BlockPos arg2_me71b50d74f8e9521, RandomSource arg3_me71b50d74f8e9521
   ) {
      if (arg3_me71b50d74f8e9521.nextInt(100) == 0) {
         arg1_me71b50d74f8e9521.playLocalSound(
            arg2_me71b50d74f8e9521.getX() + 0.5,
            arg2_me71b50d74f8e9521.getY() + 0.5,
            arg2_me71b50d74f8e9521.getZ() + 0.5,
            SoundEvents.PORTAL_AMBIENT,
            SoundSource.BLOCKS,
            0.5F,
            arg3_me71b50d74f8e9521.nextFloat() * 0.4F + 0.8F,
            false
         );
      }

      for (int local5_2_me71b50d74f8e9521 = 0; local5_2_me71b50d74f8e9521 < 4; local5_2_me71b50d74f8e9521++) {
         double local6_3_me71b50d74f8e9521 = arg2_me71b50d74f8e9521.getX() + arg3_me71b50d74f8e9521.nextDouble();
         double local8_4_me71b50d74f8e9521 = arg2_me71b50d74f8e9521.getY() + arg3_me71b50d74f8e9521.nextDouble();
         double local10_5_me71b50d74f8e9521 = arg2_me71b50d74f8e9521.getZ() + arg3_me71b50d74f8e9521.nextDouble();
         double local12_6_me71b50d74f8e9521 = (arg3_me71b50d74f8e9521.nextFloat() - 0.5) * 0.5;
         double local14_7_me71b50d74f8e9521 = (arg3_me71b50d74f8e9521.nextFloat() - 0.5) * 0.5;
         double local16_8_me71b50d74f8e9521 = (arg3_me71b50d74f8e9521.nextFloat() - 0.5) * 0.5;
         int local18_9_me71b50d74f8e9521 = arg3_me71b50d74f8e9521.nextInt(2) * 2 - 1;
         if (!arg1_me71b50d74f8e9521.getBlockState(arg2_me71b50d74f8e9521.west()).is(this)
            && !arg1_me71b50d74f8e9521.getBlockState(arg2_me71b50d74f8e9521.east()).is(this)) {
            local6_3_me71b50d74f8e9521 = arg2_me71b50d74f8e9521.getX() + 0.5 + 0.25 * local18_9_me71b50d74f8e9521;
            local12_6_me71b50d74f8e9521 = arg3_me71b50d74f8e9521.nextFloat() * 2.0F * local18_9_me71b50d74f8e9521;
         } else {
            local10_5_me71b50d74f8e9521 = arg2_me71b50d74f8e9521.getZ() + 0.5 + 0.25 * local18_9_me71b50d74f8e9521;
            local16_8_me71b50d74f8e9521 = arg3_me71b50d74f8e9521.nextFloat() * 2.0F * local18_9_me71b50d74f8e9521;
         }

         arg1_me71b50d74f8e9521.addParticle(
            ParticleTypes.PORTAL,
            local6_3_me71b50d74f8e9521,
            local8_4_me71b50d74f8e9521,
            local10_5_me71b50d74f8e9521,
            local12_6_me71b50d74f8e9521,
            local14_7_me71b50d74f8e9521,
            local16_8_me71b50d74f8e9521
         );
      }
   }
}
