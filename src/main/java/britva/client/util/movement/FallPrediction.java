package britva.client.util.movement;

import britva.client.api.MinecraftAccess;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FallPrediction implements MinecraftAccess {
   private static final double р诶 = 0.9799995613681012;
   private static final double р6 = 9.999995999686725E-5;
   private static final double рг = 9.999995680744685E-5;
   private static final double X_DRAG = 0.9799995613681012;
   private static final double Y_DRAG = 0.9799995613681012;
   private static final double Z_DRAG = 0.9799995613681012;
   private static final double LANDING_MIN_DOWNWARD_SPEED = -9.999995680744685E-5;
   private static final double LANDING_COLLISION_EPSILON = 9.999995999686725E-5;
   private static final double X_COLLISION_EPSILON = 9.999995999686725E-5;
   private static final double Y_COLLISION_EPSILON = 9.999995999686725E-5;
   private static final double Z_COLLISION_EPSILON = 9.999995999686725E-5;
   private static final double MIN_VELOCITY_SQUARED = 1.0000000090069629E-12;
   private static final double REST_MIN_VERTICAL_SPEED = -9.999995680744685E-5;
   private static final double SLOWING_BLOCK_Y_DRAG = 0.9799995613681012;

   private FallPrediction() {
   }

   private static boolean containsFluid(Level level, AABB bounds) {
      for (BlockPos position : BlockPos.betweenClosed(
         BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
         BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ)
      )) {
         FluidState fluid = level.getBlockState(position).getFluidState();
         if (!fluid.isEmpty() && (fluid.is(FluidTags.WATER) || fluid.is(FluidTags.LAVA))) {
            return true;
         }
      }

      return false;
   }

   private static boolean containsSlowingBlock(Level level, AABB bounds) {
      for (BlockPos position : BlockPos.betweenClosed(
         BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
         BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ)
      )) {
         BlockState state = level.getBlockState(position);
         if (!state.is(Blocks.COBWEB) && !state.is(Blocks.SWEET_BERRY_BUSH)) {
            FluidState fluid = state.getFluidState();
            if (fluid.isEmpty() || !fluid.is(FluidTags.WATER) && !fluid.is(FluidTags.LAVA)) {
               continue;
            }

            return true;
         }

         return true;
      }

      return false;
   }

   public static Optional<Vec3> predictLandingPosition(LocalPlayer player, Level level) {
      if (level == null || player.onGround()) {
         return Optional.empty();
      }

      if (player.getAbilities().flying
         || player.isFallFlying()
         || player.isPassenger()
         || player.onClimbable()) {
         return Optional.empty();
      }

      if (player.hasEffect(MobEffects.LEVITATION)) {
         return Optional.empty();
      }

      if (!player.isInWater() && !player.isInLava()) {
         double gravity = player.getGravity();
         AABB initialBounds = player.getBoundingBox();
         double xOffset = 0.0;
         double yOffset = 0.0;
         double zOffset = 0.0;
         Vec3 velocity = player.getDeltaMovement();

         for (int tick = 0; tick < 400; tick++) {
            double xVelocity = velocity.x * X_DRAG;
            double yVelocity = (velocity.y - gravity) * Y_DRAG;
            double zVelocity = velocity.z * Z_DRAG;
            Vec3 desiredMovement = new Vec3(xVelocity, yVelocity, zVelocity);
            AABB bounds = initialBounds.move(
               xOffset, yOffset, zOffset
            );
            Vec3 actualMovement = Entity.collideBoundingBox(
               player, desiredMovement, bounds, level, List.of()
            );
            if (desiredMovement.y < LANDING_MIN_DOWNWARD_SPEED && actualMovement.y > desiredMovement.y + LANDING_COLLISION_EPSILON) {
               return Optional.of(
                  player.position()
                     .add(
                        xOffset + actualMovement.x,
                        yOffset + actualMovement.y,
                        zOffset + actualMovement.z
                     )
               );
            }

            xOffset += actualMovement.x;
            yOffset += actualMovement.y;
            zOffset += actualMovement.z;
            if (containsFluid(
               level, initialBounds.move(xOffset, yOffset, zOffset)
            )) {
               return Optional.of(player.position().add(xOffset, yOffset, zOffset));
            }

            if (Math.abs(actualMovement.x - desiredMovement.x) > X_COLLISION_EPSILON) {
               xVelocity = 0.0;
            }

            if (Math.abs(actualMovement.y - desiredMovement.y) > Y_COLLISION_EPSILON) {
               yVelocity = 0.0;
            }

            if (Math.abs(actualMovement.z - desiredMovement.z) > Z_COLLISION_EPSILON) {
               zVelocity = 0.0;
            }

            velocity = new Vec3(xVelocity, yVelocity, zVelocity);
            if (velocity.lengthSqr() < MIN_VELOCITY_SQUARED && desiredMovement.y >= REST_MIN_VERTICAL_SPEED) {
               break;
            }
         }

         return Optional.empty();
      } else {
         return Optional.empty();
      }
   }

   public static boolean willEnterSlowingBlock() {
      if (mc.level != null && mc.player != null) {
         LocalPlayer player = mc.player;
         double yOffset = 0.0;
         Vec3 velocity = player.getDeltaMovement();

         for (int tick = 0; tick < 2; tick++) {
            double yVelocity = (velocity.y - player.getGravity()) * SLOWING_BLOCK_Y_DRAG;
            Vec3 desiredMovement = new Vec3(0.0, yVelocity, 0.0);
            AABB bounds = player.getBoundingBox().move(0.0, yOffset, 0.0);
            Vec3 actualMovement = Entity.collideBoundingBox(
               player, desiredMovement, bounds, mc.level, List.of()
            );
            if (yVelocity < 0.0
               && containsSlowingBlock(
                  mc.level, bounds.move(actualMovement.x, actualMovement.y, actualMovement.z)
               )) {
               return true;
            }

            yOffset += actualMovement.y;
            velocity = new Vec3(velocity.x, actualMovement.y, velocity.z);
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isHoldingMace() {
      return mc.player != null && mc.player.getMainHandItem().is(Items.MACE);
   }
}
