package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class EndPortalBlock extends BaseEntityBlock implements Portal {
   public static final MapCodec<EndPortalBlock> CODEC = simpleCodec(EndPortalBlock::new);
   protected static final VoxelShape SHAPE = Block.box(0.0, 6.0, 0.0, 16.0, 12.0, 16.0);

   @Override
   public void animateTick(
      BlockState arg0_m4d54d8cef1737f09, Level arg1_m4d54d8cef1737f09, BlockPos arg2_m4d54d8cef1737f09, RandomSource arg3_m4d54d8cef1737f09
   ) {
      double local5_1_m4d54d8cef1737f09 = arg2_m4d54d8cef1737f09.getX() + arg3_m4d54d8cef1737f09.nextDouble();
      double local7_2_m4d54d8cef1737f09 = arg2_m4d54d8cef1737f09.getY() + 0.8;
      double local9_3_m4d54d8cef1737f09 = arg2_m4d54d8cef1737f09.getZ() + arg3_m4d54d8cef1737f09.nextDouble();
      arg1_m4d54d8cef1737f09.addParticle(ParticleTypes.SMOKE, local5_1_m4d54d8cef1737f09, local7_2_m4d54d8cef1737f09, local9_3_m4d54d8cef1737f09, 0.0, 0.0, 0.0);
   }

   @Override
   public MapCodec<EndPortalBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getEntityInsideCollisionShape(BlockState arg0_m50d3c7af697c4050, Level arg1_m50d3c7af697c4050, BlockPos arg2_m50d3c7af697c4050) {
      return arg0_m50d3c7af697c4050.getShape(arg1_m50d3c7af697c4050, arg2_m50d3c7af697c4050);
   }

   protected EndPortalBlock(BlockBehaviour.Properties arg0_m03372678de0aa9fa) {
      super(arg0_m03372678de0aa9fa);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m9d7efcf83b45f04c, BlockState arg1_m9d7efcf83b45f04c) {
      return new TheEndPortalBlockEntity(arg0_m9d7efcf83b45f04c, arg1_m9d7efcf83b45f04c);
   }

   @Override
   public TeleportTransition getPortalDestination(ServerLevel arg0_m8153eb44d0d00f53, Entity arg1_m8153eb44d0d00f53, BlockPos arg2_m8153eb44d0d00f53) {
      ResourceKey<Level> local4_3_m8153eb44d0d00f53 = arg0_m8153eb44d0d00f53.dimension() == Level.END ? Level.OVERWORLD : Level.END;
      ServerLevel local5_4_m8153eb44d0d00f53 = arg0_m8153eb44d0d00f53.getServer().getLevel(local4_3_m8153eb44d0d00f53);
      if (local5_4_m8153eb44d0d00f53 == null) {
         return null;
      }

      boolean local6_8_m8153eb44d0d00f53 = local4_3_m8153eb44d0d00f53 == Level.END;
      BlockPos local7_11_m8153eb44d0d00f53 = local6_8_m8153eb44d0d00f53 ? ServerLevel.END_SPAWN_POINT : local5_4_m8153eb44d0d00f53.getSharedSpawnPos();
      Vec3 local8_12_m8153eb44d0d00f53 = local7_11_m8153eb44d0d00f53.getBottomCenter();
      float local9_13_m8153eb44d0d00f53;
      Set<Relative> local10_14_m8153eb44d0d00f53;
      if (local6_8_m8153eb44d0d00f53) {
         EndPlatformFeature.createEndPlatform(local5_4_m8153eb44d0d00f53, BlockPos.containing(local8_12_m8153eb44d0d00f53).below(), true);
         local9_13_m8153eb44d0d00f53 = Direction.WEST.toYRot();
         local10_14_m8153eb44d0d00f53 = Relative.union(Relative.DELTA, Set.of(Relative.X_ROT));
         if (arg1_m8153eb44d0d00f53 instanceof ServerPlayer) {
            local8_12_m8153eb44d0d00f53 = local8_12_m8153eb44d0d00f53.subtract(0.0, 1.0, 0.0);
         }
      } else {
         local9_13_m8153eb44d0d00f53 = 0.0F;
         local10_14_m8153eb44d0d00f53 = Relative.union(Relative.DELTA, Relative.ROTATION);
         if (arg1_m8153eb44d0d00f53 instanceof ServerPlayer local11_18_m8153eb44d0d00f53) {
            return local11_18_m8153eb44d0d00f53.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
         }

         local8_12_m8153eb44d0d00f53 = arg1_m8153eb44d0d00f53.adjustSpawnLocation(local5_4_m8153eb44d0d00f53, local7_11_m8153eb44d0d00f53).getBottomCenter();
      }

      return new TeleportTransition(
         local5_4_m8153eb44d0d00f53,
         local8_12_m8153eb44d0d00f53,
         Vec3.ZERO,
         local9_13_m8153eb44d0d00f53,
         0.0F,
         local10_14_m8153eb44d0d00f53,
         TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
      );
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_mb0f1fdd2f05de22c, Fluid arg1_mb0f1fdd2f05de22c) {
      return false;
   }

   @Override
   protected RenderShape getRenderShape(BlockState arg0_m02816c183e22e085) {
      return RenderShape.INVISIBLE;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m2f45d45d01a311af, BlockGetter arg1_m2f45d45d01a311af, BlockPos arg2_m2f45d45d01a311af, CollisionContext arg3_m2f45d45d01a311af
   ) {
      return SHAPE;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m496de587c04c771a, BlockPos arg1_m496de587c04c771a, BlockState arg2_m496de587c04c771a, boolean arg3_m496de587c04c771a
   ) {
      return ItemStack.EMPTY;
   }

   @Override
   protected void entityInside(BlockState arg0_mab78f748e0a5d470, Level arg1_mab78f748e0a5d470, BlockPos arg2_mab78f748e0a5d470, Entity arg3_mab78f748e0a5d470) {
      if (arg3_mab78f748e0a5d470.canUsePortal(false)) {
         if (!arg1_mab78f748e0a5d470.isClientSide
            && arg1_mab78f748e0a5d470.dimension() == Level.END
            && arg3_mab78f748e0a5d470 instanceof ServerPlayer local5_1_mab78f748e0a5d470
            && !local5_1_mab78f748e0a5d470.seenCredits) {
            local5_1_mab78f748e0a5d470.showEndCredits();
            return;
         }

         arg3_mab78f748e0a5d470.setAsInsidePortal(this, arg2_mab78f748e0a5d470);
      }
   }
}
