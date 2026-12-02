package net.minecraft.world.entity.vehicle;

import com.mojang.datafixers.util.Pair;
import io.netty.buffer.ByteBuf;
import java.util.LinkedList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NewMinecartBehavior extends MinecartBehavior {
   public static final int POS_ROT_LERP_TICKS = 3;
   public static final double ON_RAIL_Y_OFFSET = 0.1;
   public static final double OPPOSING_SLOPES_REST_AT_SPEED_THRESHOLD = 0.005;
   @Nullable
   private NewMinecartBehavior.StepPartialTicks cacheIndexAlpha;
   private int cachedLerpDelay;
   private float cachedPartialTick;
   private int lerpDelay = 0;
   public final List<NewMinecartBehavior.MinecartStep> lerpSteps = new LinkedList<>();
   public final List<NewMinecartBehavior.MinecartStep> currentLerpSteps = new LinkedList<>();
   public double currentLerpStepsTotalWeight = 0.0;
   public NewMinecartBehavior.MinecartStep oldLerp = NewMinecartBehavior.MinecartStep.ZERO;

   public float getCartLerpXRot(float arg0_m7924561bcb44973b) {
      NewMinecartBehavior.StepPartialTicks local2_1_m7924561bcb44973b = this.getCurrentLerpStep(arg0_m7924561bcb44973b);
      return Mth.rotLerp(
         local2_1_m7924561bcb44973b.partialTicksInStep, local2_1_m7924561bcb44973b.previousStep.xRot, local2_1_m7924561bcb44973b.currentStep.xRot
      );
   }

   @Override
   public double stepAlongTrack(BlockPos arg0_m81c7e2ceaff06c55, RailShape arg1_m81c7e2ceaff06c55, double arg2_m81c7e2ceaff06c55) {
      if (arg2_m81c7e2ceaff06c55 < 1.0E-5F) {
         return 0.0;
      }

      Vec3 local5_2_m81c7e2ceaff06c55 = this.position();
      Pair<Vec3i, Vec3i> local6_3_m81c7e2ceaff06c55 = AbstractMinecart.exits(arg1_m81c7e2ceaff06c55);
      Vec3i local7_4_m81c7e2ceaff06c55 = local6_3_m81c7e2ceaff06c55.getFirst();
      Vec3i local8_5_m81c7e2ceaff06c55 = local6_3_m81c7e2ceaff06c55.getSecond();
      Vec3 local9_6_m81c7e2ceaff06c55 = this.getDeltaMovement().horizontal();
      if (local9_6_m81c7e2ceaff06c55.length() < 1.0E-5F) {
         this.setDeltaMovement(Vec3.ZERO);
         return 0.0;
      }

      boolean local10_10_m81c7e2ceaff06c55 = local7_4_m81c7e2ceaff06c55.getY() != local8_5_m81c7e2ceaff06c55.getY();
      Vec3 local11_11_m81c7e2ceaff06c55 = new Vec3(local8_5_m81c7e2ceaff06c55).scale(0.5).horizontal();
      Vec3 local12_12_m81c7e2ceaff06c55 = new Vec3(local7_4_m81c7e2ceaff06c55).scale(0.5).horizontal();
      if (local9_6_m81c7e2ceaff06c55.dot(local12_12_m81c7e2ceaff06c55) < local9_6_m81c7e2ceaff06c55.dot(local11_11_m81c7e2ceaff06c55)) {
         local12_12_m81c7e2ceaff06c55 = local11_11_m81c7e2ceaff06c55;
      }

      Vec3 local13_14_m81c7e2ceaff06c55 = arg0_m81c7e2ceaff06c55.getBottomCenter()
         .add(local12_12_m81c7e2ceaff06c55)
         .add(0.0, 0.1, 0.0)
         .add(local12_12_m81c7e2ceaff06c55.normalize().scale(1.0E-5F));
      if (local10_10_m81c7e2ceaff06c55 && !this.isDecending(local9_6_m81c7e2ceaff06c55, arg1_m81c7e2ceaff06c55)) {
         local13_14_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55.add(0.0, 1.0, 0.0);
      }

      Vec3 local14_16_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55.subtract(this.position()).normalize();
      local9_6_m81c7e2ceaff06c55 = local14_16_m81c7e2ceaff06c55.scale(local9_6_m81c7e2ceaff06c55.length() / local14_16_m81c7e2ceaff06c55.horizontalDistance());
      Vec3 local15_19_m81c7e2ceaff06c55 = local5_2_m81c7e2ceaff06c55.add(
         local9_6_m81c7e2ceaff06c55.normalize().scale(arg2_m81c7e2ceaff06c55 * (local10_10_m81c7e2ceaff06c55 ? Mth.SQRT_OF_TWO : 1.0F))
      );
      if (local5_2_m81c7e2ceaff06c55.distanceToSqr(local13_14_m81c7e2ceaff06c55) <= local5_2_m81c7e2ceaff06c55.distanceToSqr(local15_19_m81c7e2ceaff06c55)) {
         arg2_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55.subtract(local15_19_m81c7e2ceaff06c55).horizontalDistance();
         local15_19_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55;
      } else {
         arg2_m81c7e2ceaff06c55 = 0.0;
      }

      this.minecart.move(MoverType.SELF, local15_19_m81c7e2ceaff06c55.subtract(local5_2_m81c7e2ceaff06c55));
      BlockState local16_22_m81c7e2ceaff06c55 = this.level().getBlockState(BlockPos.containing(local15_19_m81c7e2ceaff06c55));
      if (local10_10_m81c7e2ceaff06c55) {
         if (BaseRailBlock.isRail(local16_22_m81c7e2ceaff06c55)) {
            RailShape local17_23_m81c7e2ceaff06c55 = local16_22_m81c7e2ceaff06c55.getValue(
               ((BaseRailBlock)local16_22_m81c7e2ceaff06c55.getBlock()).getShapeProperty()
            );
            if (this.restAtVShape(arg1_m81c7e2ceaff06c55, local17_23_m81c7e2ceaff06c55)) {
               return 0.0;
            }
         }

         double local17_25_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55.horizontal().distanceTo(this.position().horizontal());
         double local19_28_m81c7e2ceaff06c55 = local13_14_m81c7e2ceaff06c55.y
            + (this.isDecending(local9_6_m81c7e2ceaff06c55, arg1_m81c7e2ceaff06c55) ? local17_25_m81c7e2ceaff06c55 : -local17_25_m81c7e2ceaff06c55);
         if (this.position().y < local19_28_m81c7e2ceaff06c55) {
            this.setPos(this.position().x, local19_28_m81c7e2ceaff06c55, this.position().z);
         }
      }

      if (this.position().distanceTo(local5_2_m81c7e2ceaff06c55) < 1.0E-5F && local15_19_m81c7e2ceaff06c55.distanceTo(local5_2_m81c7e2ceaff06c55) > 1.0E-5F) {
         this.setDeltaMovement(Vec3.ZERO);
         return 0.0;
      } else {
         this.setDeltaMovement(local9_6_m81c7e2ceaff06c55);
         return arg2_m81c7e2ceaff06c55;
      }
   }

   private void lerpClientPositionAndRotation() {
      if (--this.lerpDelay <= 0) {
         this.setOldLerpValues();
         this.currentLerpSteps.clear();
         if (!this.lerpSteps.isEmpty()) {
            this.currentLerpSteps.addAll(this.lerpSteps);
            this.lerpSteps.clear();
            this.currentLerpStepsTotalWeight = 0.0;

            for (NewMinecartBehavior.MinecartStep local2_2_m3874dcac2cd4213c : this.currentLerpSteps) {
               this.currentLerpStepsTotalWeight = this.currentLerpStepsTotalWeight + local2_2_m3874dcac2cd4213c.weight;
            }

            this.lerpDelay = this.currentLerpStepsTotalWeight == 0.0 ? 0 : 3;
         }
      }

      if (this.cartHasPosRotLerp()) {
         this.setPos(this.getCartLerpPosition(1.0F));
         this.setDeltaMovement(this.getCartLerpMovements(1.0F));
         this.setXRot(this.getCartLerpXRot(1.0F));
         this.setYRot(this.getCartLerpYRot(1.0F));
      }
   }

   private Vec3 calculateHaltTrackSpeed(Vec3 arg0_mf43a78b44e6538db, BlockState arg1_mf43a78b44e6538db) {
      if (arg1_mf43a78b44e6538db.is(Blocks.POWERED_RAIL) && !arg1_mf43a78b44e6538db.getValue(PoweredRailBlock.POWERED)) {
         return arg0_mf43a78b44e6538db.length() < 0.03 ? Vec3.ZERO : arg0_mf43a78b44e6538db.scale(0.5);
      } else {
         return arg0_mf43a78b44e6538db;
      }
   }

   private Vec3 calculatePlayerInputSpeed(Vec3 arg0_mecf2e3562b422ba7) {
      if (this.minecart.getFirstPassenger() instanceof ServerPlayer local2_1_mecf2e3562b422ba7) {
         Vec3 local3_2_mecf2e3562b422ba7 = local2_1_mecf2e3562b422ba7.getLastClientMoveIntent();
         if (local3_2_mecf2e3562b422ba7.lengthSqr() > 0.0) {
            Vec3 local4_3_mecf2e3562b422ba7 = local3_2_mecf2e3562b422ba7.normalize();
            double local5_4_mecf2e3562b422ba7 = arg0_mecf2e3562b422ba7.horizontalDistanceSqr();
            if (local4_3_mecf2e3562b422ba7.lengthSqr() > 0.0 && local5_4_mecf2e3562b422ba7 < 0.01) {
               return arg0_mecf2e3562b422ba7.add(new Vec3(local4_3_mecf2e3562b422ba7.x, 0.0, local4_3_mecf2e3562b422ba7.z).normalize().scale(0.001));
            }
         }

         return arg0_mecf2e3562b422ba7;
      } else {
         return arg0_mecf2e3562b422ba7;
      }
   }

   private boolean restAtVShape(RailShape arg0_m99cf540f225f19bd, RailShape arg1_m99cf540f225f19bd) {
      if (this.getDeltaMovement().lengthSqr() < 0.005
         && arg1_m99cf540f225f19bd.isSlope()
         && this.isDecending(this.getDeltaMovement(), arg0_m99cf540f225f19bd)
         && !this.isDecending(this.getDeltaMovement(), arg1_m99cf540f225f19bd)) {
         this.setDeltaMovement(Vec3.ZERO);
         return true;
      } else {
         return false;
      }
   }

   private Vec3 calculateBoostTrackSpeed(Vec3 arg0_m576d2a05d451dea4, BlockPos arg1_m576d2a05d451dea4, BlockState arg2_m576d2a05d451dea4) {
      if (arg2_m576d2a05d451dea4.is(Blocks.POWERED_RAIL) && arg2_m576d2a05d451dea4.getValue(PoweredRailBlock.POWERED)) {
         if (arg0_m576d2a05d451dea4.length() > 0.01) {
            return arg0_m576d2a05d451dea4.normalize().scale(arg0_m576d2a05d451dea4.length() + 0.06);
         }

         Vec3 local4_2_m576d2a05d451dea4 = this.minecart.getRedstoneDirection(arg1_m576d2a05d451dea4);
         return local4_2_m576d2a05d451dea4.lengthSqr() <= 0.0
            ? arg0_m576d2a05d451dea4
            : local4_2_m576d2a05d451dea4.scale(arg0_m576d2a05d451dea4.length() + 0.2);
      } else {
         return arg0_m576d2a05d451dea4;
      }
   }

   public NewMinecartBehavior(AbstractMinecart arg0_m4f747953aecc1c39) {
      super(arg0_m4f747953aecc1c39);
   }

   public void setOldLerpValues() {
      this.oldLerp = new NewMinecartBehavior.MinecartStep(this.position(), this.getDeltaMovement(), this.getYRot(), this.getXRot(), 0.0F);
   }

   @Override
   public void moveAlongTrack(ServerLevel arg0_mdd9e9a0868925fc3) {
      for (NewMinecartBehavior.TrackIteration local2_1_mdd9e9a0868925fc3 = new NewMinecartBehavior.TrackIteration();
         local2_1_mdd9e9a0868925fc3.shouldIterate() && this.minecart.isAlive();
         local2_1_mdd9e9a0868925fc3.firstIteration = false
      ) {
         Vec3 local3_2_mdd9e9a0868925fc3 = this.getDeltaMovement();
         BlockPos local4_3_mdd9e9a0868925fc3 = this.minecart.getCurrentBlockPosOrRailBelow();
         BlockState local5_4_mdd9e9a0868925fc3 = this.level().getBlockState(local4_3_mdd9e9a0868925fc3);
         boolean local6_5_mdd9e9a0868925fc3 = BaseRailBlock.isRail(local5_4_mdd9e9a0868925fc3);
         if (this.minecart.isOnRails() != local6_5_mdd9e9a0868925fc3) {
            this.minecart.setOnRails(local6_5_mdd9e9a0868925fc3);
            this.adjustToRails(local4_3_mdd9e9a0868925fc3, local5_4_mdd9e9a0868925fc3, false);
         }

         if (local6_5_mdd9e9a0868925fc3) {
            this.minecart.resetFallDistance();
            this.minecart.setOldPosAndRot();
            if (local5_4_mdd9e9a0868925fc3.is(Blocks.ACTIVATOR_RAIL)) {
               this.minecart
                  .activateMinecart(
                     local4_3_mdd9e9a0868925fc3.getX(),
                     local4_3_mdd9e9a0868925fc3.getY(),
                     local4_3_mdd9e9a0868925fc3.getZ(),
                     local5_4_mdd9e9a0868925fc3.getValue(PoweredRailBlock.POWERED)
                  );
            }

            RailShape local7_8_mdd9e9a0868925fc3 = local5_4_mdd9e9a0868925fc3.getValue(
               ((BaseRailBlock)local5_4_mdd9e9a0868925fc3.getBlock()).getShapeProperty()
            );
            Vec3 local8_9_mdd9e9a0868925fc3 = this.calculateTrackSpeed(
               arg0_mdd9e9a0868925fc3,
               local3_2_mdd9e9a0868925fc3.horizontal(),
               local2_1_mdd9e9a0868925fc3,
               local4_3_mdd9e9a0868925fc3,
               local5_4_mdd9e9a0868925fc3,
               local7_8_mdd9e9a0868925fc3
            );
            if (local2_1_mdd9e9a0868925fc3.firstIteration) {
               local2_1_mdd9e9a0868925fc3.movementLeft = local8_9_mdd9e9a0868925fc3.horizontalDistance();
            } else {
               local2_1_mdd9e9a0868925fc3.movementLeft = local2_1_mdd9e9a0868925fc3.movementLeft
                  + (local8_9_mdd9e9a0868925fc3.horizontalDistance() - local3_2_mdd9e9a0868925fc3.horizontalDistance());
            }

            this.setDeltaMovement(local8_9_mdd9e9a0868925fc3);
            local2_1_mdd9e9a0868925fc3.movementLeft = this.minecart
               .makeStepAlongTrack(local4_3_mdd9e9a0868925fc3, local7_8_mdd9e9a0868925fc3, local2_1_mdd9e9a0868925fc3.movementLeft);
         } else {
            this.minecart.comeOffTrack(arg0_mdd9e9a0868925fc3);
            local2_1_mdd9e9a0868925fc3.movementLeft = 0.0;
         }

         Vec3 local7_15_mdd9e9a0868925fc3 = this.position();
         Vec3 local8_16_mdd9e9a0868925fc3 = local7_15_mdd9e9a0868925fc3.subtract(this.minecart.oldPosition());
         double local9_17_mdd9e9a0868925fc3 = local8_16_mdd9e9a0868925fc3.length();
         if (local9_17_mdd9e9a0868925fc3 > 1.0E-5F) {
            if (!(local8_16_mdd9e9a0868925fc3.horizontalDistanceSqr() > 1.0E-5F)) {
               if (!this.minecart.isOnRails()) {
                  this.setXRot(this.minecart.onGround() ? 0.0F : Mth.rotLerp(0.2F, this.getXRot(), 0.0F));
               }
            } else {
               float local11_21_mdd9e9a0868925fc3 = 180.0F
                  - (float)(Math.atan2(local8_16_mdd9e9a0868925fc3.z, local8_16_mdd9e9a0868925fc3.x) * 180.0 / Math.PI);
               float local12_24_mdd9e9a0868925fc3 = this.minecart.onGround() && !this.minecart.isOnRails()
                  ? 0.0F
                  : 90.0F - (float)(Math.atan2(local8_16_mdd9e9a0868925fc3.horizontalDistance(), local8_16_mdd9e9a0868925fc3.y) * 180.0 / Math.PI);
               local11_21_mdd9e9a0868925fc3 += this.minecart.isFlipped() ? 180.0F : 0.0F;
               local12_24_mdd9e9a0868925fc3 *= this.minecart.isFlipped() ? -1.0F : 1.0F;
               this.setRotation(local11_21_mdd9e9a0868925fc3, local12_24_mdd9e9a0868925fc3);
            }

            this.lerpSteps
               .add(
                  new NewMinecartBehavior.MinecartStep(
                     local7_15_mdd9e9a0868925fc3,
                     this.getDeltaMovement(),
                     this.getYRot(),
                     this.getXRot(),
                     (float)Math.min(local9_17_mdd9e9a0868925fc3, this.getMaxSpeed(arg0_mdd9e9a0868925fc3))
                  )
               );
         } else if (local3_2_mdd9e9a0868925fc3.horizontalDistanceSqr() > 0.0) {
            this.lerpSteps
               .add(new NewMinecartBehavior.MinecartStep(local7_15_mdd9e9a0868925fc3, this.getDeltaMovement(), this.getYRot(), this.getXRot(), 1.0F));
         }

         if (local9_17_mdd9e9a0868925fc3 > 1.0E-5F || local2_1_mdd9e9a0868925fc3.firstIteration) {
            this.minecart.applyEffectsFromBlocks();
            this.minecart.applyEffectsFromBlocks();
         }
      }
   }

   private Vec3 calculateTrackSpeed(
      ServerLevel arg0_maa8e805c2b8d8fc4,
      Vec3 arg1_maa8e805c2b8d8fc4,
      NewMinecartBehavior.TrackIteration arg2_maa8e805c2b8d8fc4,
      BlockPos arg3_maa8e805c2b8d8fc4,
      BlockState arg4_maa8e805c2b8d8fc4,
      RailShape arg5_maa8e805c2b8d8fc4
   ) {
      Vec3 local7_1_maa8e805c2b8d8fc4 = arg1_maa8e805c2b8d8fc4;
      if (!arg2_maa8e805c2b8d8fc4.hasGainedSlopeSpeed) {
         Vec3 local8_2_maa8e805c2b8d8fc4 = this.calculateSlopeSpeed(arg1_maa8e805c2b8d8fc4, arg5_maa8e805c2b8d8fc4);
         if (local8_2_maa8e805c2b8d8fc4.horizontalDistanceSqr() != arg1_maa8e805c2b8d8fc4.horizontalDistanceSqr()) {
            arg2_maa8e805c2b8d8fc4.hasGainedSlopeSpeed = true;
            local7_1_maa8e805c2b8d8fc4 = local8_2_maa8e805c2b8d8fc4;
         }
      }

      if (arg2_maa8e805c2b8d8fc4.firstIteration) {
         Vec3 local8_4_maa8e805c2b8d8fc4 = this.calculatePlayerInputSpeed(local7_1_maa8e805c2b8d8fc4);
         if (local8_4_maa8e805c2b8d8fc4.horizontalDistanceSqr() != local7_1_maa8e805c2b8d8fc4.horizontalDistanceSqr()) {
            arg2_maa8e805c2b8d8fc4.hasHalted = true;
            local7_1_maa8e805c2b8d8fc4 = local8_4_maa8e805c2b8d8fc4;
         }
      }

      if (!arg2_maa8e805c2b8d8fc4.hasHalted) {
         Vec3 local8_6_maa8e805c2b8d8fc4 = this.calculateHaltTrackSpeed(local7_1_maa8e805c2b8d8fc4, arg4_maa8e805c2b8d8fc4);
         if (local8_6_maa8e805c2b8d8fc4.horizontalDistanceSqr() != local7_1_maa8e805c2b8d8fc4.horizontalDistanceSqr()) {
            arg2_maa8e805c2b8d8fc4.hasHalted = true;
            local7_1_maa8e805c2b8d8fc4 = local8_6_maa8e805c2b8d8fc4;
         }
      }

      if (arg2_maa8e805c2b8d8fc4.firstIteration) {
         local7_1_maa8e805c2b8d8fc4 = this.minecart.applyNaturalSlowdown(local7_1_maa8e805c2b8d8fc4);
         if (local7_1_maa8e805c2b8d8fc4.lengthSqr() > 0.0) {
            double local8_8_maa8e805c2b8d8fc4 = Math.min(local7_1_maa8e805c2b8d8fc4.length(), this.minecart.getMaxSpeed(arg0_maa8e805c2b8d8fc4));
            local7_1_maa8e805c2b8d8fc4 = local7_1_maa8e805c2b8d8fc4.normalize().scale(local8_8_maa8e805c2b8d8fc4);
         }
      }

      if (!arg2_maa8e805c2b8d8fc4.hasBoosted) {
         Vec3 local8_10_maa8e805c2b8d8fc4 = this.calculateBoostTrackSpeed(local7_1_maa8e805c2b8d8fc4, arg3_maa8e805c2b8d8fc4, arg4_maa8e805c2b8d8fc4);
         if (local8_10_maa8e805c2b8d8fc4.horizontalDistanceSqr() != local7_1_maa8e805c2b8d8fc4.horizontalDistanceSqr()) {
            arg2_maa8e805c2b8d8fc4.hasBoosted = true;
            local7_1_maa8e805c2b8d8fc4 = local8_10_maa8e805c2b8d8fc4;
         }
      }

      return local7_1_maa8e805c2b8d8fc4;
   }

   public boolean pushEntities(AABB arg0_m721f3dceeee61e6a) {
      boolean local2_1_m721f3dceeee61e6a = false;
      if (this.minecart.isRideable()) {
         List<Entity> local3_2_m721f3dceeee61e6a = this.level().getEntities(this.minecart, arg0_m721f3dceeee61e6a, EntitySelector.pushableBy(this.minecart));
         if (!local3_2_m721f3dceeee61e6a.isEmpty()) {
            for (Entity local5_4_m721f3dceeee61e6a : local3_2_m721f3dceeee61e6a) {
               if (local5_4_m721f3dceeee61e6a instanceof Player
                  || local5_4_m721f3dceeee61e6a instanceof IronGolem
                  || local5_4_m721f3dceeee61e6a instanceof AbstractMinecart
                  || this.minecart.isVehicle()
                  || local5_4_m721f3dceeee61e6a.isPassenger()) {
                  local5_4_m721f3dceeee61e6a.push(this.minecart);
                  local2_1_m721f3dceeee61e6a = true;
               }
            }
         }
      } else {
         for (Entity local4_10_m721f3dceeee61e6a : this.level().getEntities(this.minecart, arg0_m721f3dceeee61e6a)) {
            if (!this.minecart.hasPassenger(local4_10_m721f3dceeee61e6a)
               && local4_10_m721f3dceeee61e6a.isPushable()
               && local4_10_m721f3dceeee61e6a instanceof AbstractMinecart) {
               local4_10_m721f3dceeee61e6a.push(this.minecart);
               local2_1_m721f3dceeee61e6a = true;
            }
         }
      }

      return local2_1_m721f3dceeee61e6a;
   }

   public Vec3 getCartLerpPosition(float arg0_m40046f049188da2f) {
      NewMinecartBehavior.StepPartialTicks local2_1_m40046f049188da2f = this.getCurrentLerpStep(arg0_m40046f049188da2f);
      return Mth.lerp(
         local2_1_m40046f049188da2f.partialTicksInStep, local2_1_m40046f049188da2f.previousStep.position, local2_1_m40046f049188da2f.currentStep.position
      );
   }

   @Override
   public double getSlowdownFactor() {
      return this.minecart.isVehicle() ? 0.997 : 0.975;
   }

   public boolean cartHasPosRotLerp() {
      return !this.currentLerpSteps.isEmpty();
   }

   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel local1_1_md558071bff3b296f) {
         BlockPos local2_2_md558071bff3b296f = this.minecart.getCurrentBlockPosOrRailBelow();
         BlockState local3_3_md558071bff3b296f = this.level().getBlockState(local2_2_md558071bff3b296f);
         if (this.minecart.isFirstTick()) {
            this.minecart.setOnRails(BaseRailBlock.isRail(local3_3_md558071bff3b296f));
            this.adjustToRails(local2_2_md558071bff3b296f, local3_3_md558071bff3b296f, true);
         }

         this.minecart.applyGravity();
         this.minecart.moveAlongTrack(local1_1_md558071bff3b296f);
      } else {
         this.lerpClientPositionAndRotation();
         boolean local2_7_md558071bff3b296f = BaseRailBlock.isRail(this.level().getBlockState(this.minecart.getCurrentBlockPosOrRailBelow()));
         this.minecart.setOnRails(local2_7_md558071bff3b296f);
      }
   }

   @Override
   public double getMaxSpeed(ServerLevel arg0_mb2a320d696efcbf9) {
      return arg0_mb2a320d696efcbf9.getGameRules().getInt(GameRules.RULE_MINECART_MAX_SPEED) * (this.minecart.isInWater() ? 0.5 : 1.0) / 20.0;
   }

   private boolean isDecending(Vec3 arg0_m729606e4c9e3325d, RailShape arg1_m729606e4c9e3325d) {
      return switch (arg1_m729606e4c9e3325d) {
         case ASCENDING_EAST -> arg0_m729606e4c9e3325d.x < 0.0;
         case ASCENDING_WEST -> arg0_m729606e4c9e3325d.x > 0.0;
         case ASCENDING_NORTH -> arg0_m729606e4c9e3325d.z > 0.0;
         case ASCENDING_SOUTH -> arg0_m729606e4c9e3325d.z < 0.0;
         default -> false;
      };
   }

   public Vec3 getCartLerpMovements(float arg0_m6e01a7ef40254dc5) {
      NewMinecartBehavior.StepPartialTicks local2_1_m6e01a7ef40254dc5 = this.getCurrentLerpStep(arg0_m6e01a7ef40254dc5);
      return Mth.lerp(
         local2_1_m6e01a7ef40254dc5.partialTicksInStep, local2_1_m6e01a7ef40254dc5.previousStep.movement, local2_1_m6e01a7ef40254dc5.currentStep.movement
      );
   }

   public float getCartLerpYRot(float arg0_m546e5f596b6ea820) {
      NewMinecartBehavior.StepPartialTicks local2_1_m546e5f596b6ea820 = this.getCurrentLerpStep(arg0_m546e5f596b6ea820);
      return Mth.rotLerp(
         local2_1_m546e5f596b6ea820.partialTicksInStep, local2_1_m546e5f596b6ea820.previousStep.yRot, local2_1_m546e5f596b6ea820.currentStep.yRot
      );
   }

   @Override
   public boolean pushAndPickupEntities() {
      boolean local1_1_md35f314b06f6fc49 = this.pickupEntities(this.minecart.getBoundingBox().inflate(0.2, 0.0, 0.2));
      if (!this.minecart.horizontalCollision && !this.minecart.verticalCollision) {
         return false;
      }

      boolean local2_3_md35f314b06f6fc49 = this.pushEntities(this.minecart.getBoundingBox().inflate(1.0E-7));
      return local1_1_md35f314b06f6fc49 && !local2_3_md35f314b06f6fc49;
   }

   private Vec3 calculateSlopeSpeed(Vec3 arg0_me3a28573a3f8a3ad, RailShape arg1_me3a28573a3f8a3ad) {
      double local3_1_me3a28573a3f8a3ad = Math.max(0.0078125, arg0_me3a28573a3f8a3ad.horizontalDistance() * 0.02);
      if (this.minecart.isInWater()) {
         local3_1_me3a28573a3f8a3ad *= 0.2;
      }
      return switch (arg1_me3a28573a3f8a3ad) {
         case ASCENDING_EAST -> arg0_me3a28573a3f8a3ad.add(-local3_1_me3a28573a3f8a3ad, 0.0, 0.0);
         case ASCENDING_WEST -> arg0_me3a28573a3f8a3ad.add(local3_1_me3a28573a3f8a3ad, 0.0, 0.0);
         case ASCENDING_NORTH -> arg0_me3a28573a3f8a3ad.add(0.0, 0.0, local3_1_me3a28573a3f8a3ad);
         case ASCENDING_SOUTH -> arg0_me3a28573a3f8a3ad.add(0.0, 0.0, -local3_1_me3a28573a3f8a3ad);
         default -> arg0_me3a28573a3f8a3ad;
      };
   }

   public boolean pickupEntities(AABB arg0_me0f79a34f950b044) {
      if (this.minecart.isRideable() && !this.minecart.isVehicle()) {
         List<Entity> local2_1_me0f79a34f950b044 = this.level().getEntities(this.minecart, arg0_me0f79a34f950b044, EntitySelector.pushableBy(this.minecart));
         if (!local2_1_me0f79a34f950b044.isEmpty()) {
            for (Entity local4_3_me0f79a34f950b044 : local2_1_me0f79a34f950b044) {
               if (!(local4_3_me0f79a34f950b044 instanceof Player)
                  && !(local4_3_me0f79a34f950b044 instanceof IronGolem)
                  && !(local4_3_me0f79a34f950b044 instanceof AbstractMinecart)
                  && !this.minecart.isVehicle()
                  && !local4_3_me0f79a34f950b044.isPassenger()) {
                  boolean local5_4_me0f79a34f950b044 = local4_3_me0f79a34f950b044.startRiding(this.minecart);
                  if (local5_4_me0f79a34f950b044) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private void setRotation(float arg0_m2c58ebdf8b912740, float arg1_m2c58ebdf8b912740) {
      double local3_1_m2c58ebdf8b912740 = Math.abs(arg0_m2c58ebdf8b912740 - this.getYRot());
      if (local3_1_m2c58ebdf8b912740 >= 175.0 && local3_1_m2c58ebdf8b912740 <= 185.0) {
         this.minecart.setFlipped(!this.minecart.isFlipped());
         arg0_m2c58ebdf8b912740 -= 180.0F;
         arg1_m2c58ebdf8b912740 *= -1.0F;
      }

      arg1_m2c58ebdf8b912740 = Math.clamp(arg1_m2c58ebdf8b912740, -45.0F, 45.0F);
      this.setXRot(arg1_m2c58ebdf8b912740 % 360.0F);
      this.setYRot(arg0_m2c58ebdf8b912740 % 360.0F);
   }

   public void adjustToRails(BlockPos arg0_m7fb824327ab1515a, BlockState arg1_m7fb824327ab1515a, boolean arg2_m7fb824327ab1515a) {
      if (BaseRailBlock.isRail(arg1_m7fb824327ab1515a)) {
         RailShape local4_1_m7fb824327ab1515a = arg1_m7fb824327ab1515a.getValue(((BaseRailBlock)arg1_m7fb824327ab1515a.getBlock()).getShapeProperty());
         Pair<Vec3i, Vec3i> local5_2_m7fb824327ab1515a = AbstractMinecart.exits(local4_1_m7fb824327ab1515a);
         Vec3 local6_3_m7fb824327ab1515a = new Vec3(local5_2_m7fb824327ab1515a.getFirst()).scale(0.5);
         Vec3 local7_4_m7fb824327ab1515a = new Vec3(local5_2_m7fb824327ab1515a.getSecond()).scale(0.5);
         Vec3 local8_5_m7fb824327ab1515a = local6_3_m7fb824327ab1515a.horizontal();
         Vec3 local9_6_m7fb824327ab1515a = local7_4_m7fb824327ab1515a.horizontal();
         if (this.getDeltaMovement().length() > 1.0E-5F
               && this.getDeltaMovement().dot(local8_5_m7fb824327ab1515a) < this.getDeltaMovement().dot(local9_6_m7fb824327ab1515a)
            || this.isDecending(local9_6_m7fb824327ab1515a, local4_1_m7fb824327ab1515a)) {
            Vec3 local10_9_m7fb824327ab1515a = local8_5_m7fb824327ab1515a;
            local8_5_m7fb824327ab1515a = local9_6_m7fb824327ab1515a;
            local9_6_m7fb824327ab1515a = local10_9_m7fb824327ab1515a;
         }

         float local10_11_m7fb824327ab1515a = 180.0F - (float)(Math.atan2(local8_5_m7fb824327ab1515a.z, local8_5_m7fb824327ab1515a.x) * 180.0 / Math.PI);
         local10_11_m7fb824327ab1515a += this.minecart.isFlipped() ? 180.0F : 0.0F;
         Vec3 local11_14_m7fb824327ab1515a = this.position();
         boolean local12_17_m7fb824327ab1515a = local6_3_m7fb824327ab1515a.x() != local7_4_m7fb824327ab1515a.x()
            && local6_3_m7fb824327ab1515a.z() != local7_4_m7fb824327ab1515a.z();
         Vec3 local13_21_m7fb824327ab1515a;
         if (local12_17_m7fb824327ab1515a) {
            Vec3 local14_18_m7fb824327ab1515a = local7_4_m7fb824327ab1515a.subtract(local6_3_m7fb824327ab1515a);
            Vec3 local15_19_m7fb824327ab1515a = local11_14_m7fb824327ab1515a.subtract(arg0_m7fb824327ab1515a.getBottomCenter())
               .subtract(local6_3_m7fb824327ab1515a);
            Vec3 local16_20_m7fb824327ab1515a = local14_18_m7fb824327ab1515a.scale(
               local14_18_m7fb824327ab1515a.dot(local15_19_m7fb824327ab1515a) / local14_18_m7fb824327ab1515a.dot(local14_18_m7fb824327ab1515a)
            );
            local13_21_m7fb824327ab1515a = arg0_m7fb824327ab1515a.getBottomCenter().add(local6_3_m7fb824327ab1515a).add(local16_20_m7fb824327ab1515a);
            local10_11_m7fb824327ab1515a = 180.0F - (float)(Math.atan2(local16_20_m7fb824327ab1515a.z, local16_20_m7fb824327ab1515a.x) * 180.0 / Math.PI);
            local10_11_m7fb824327ab1515a += this.minecart.isFlipped() ? 180.0F : 0.0F;
         } else {
            boolean local14_28_m7fb824327ab1515a = local6_3_m7fb824327ab1515a.subtract(local7_4_m7fb824327ab1515a).x != 0.0;
            boolean local15_31_m7fb824327ab1515a = local6_3_m7fb824327ab1515a.subtract(local7_4_m7fb824327ab1515a).z != 0.0;
            local13_21_m7fb824327ab1515a = new Vec3(
               local15_31_m7fb824327ab1515a ? arg0_m7fb824327ab1515a.getCenter().x : local11_14_m7fb824327ab1515a.x,
               arg0_m7fb824327ab1515a.getY(),
               local14_28_m7fb824327ab1515a ? arg0_m7fb824327ab1515a.getCenter().z : local11_14_m7fb824327ab1515a.z
            );
         }

         Vec3 local14_37_m7fb824327ab1515a = local13_21_m7fb824327ab1515a.subtract(local11_14_m7fb824327ab1515a);
         this.setPos(local11_14_m7fb824327ab1515a.add(local14_37_m7fb824327ab1515a));
         float local15_38_m7fb824327ab1515a = 0.0F;
         boolean local16_41_m7fb824327ab1515a = local6_3_m7fb824327ab1515a.y() != local7_4_m7fb824327ab1515a.y();
         if (local16_41_m7fb824327ab1515a) {
            Vec3 local17_42_m7fb824327ab1515a = arg0_m7fb824327ab1515a.getBottomCenter().add(local9_6_m7fb824327ab1515a);
            double local18_43_m7fb824327ab1515a = local17_42_m7fb824327ab1515a.distanceTo(this.position());
            this.setPos(this.position().add(0.0, local18_43_m7fb824327ab1515a + 0.1, 0.0));
            local15_38_m7fb824327ab1515a = this.minecart.isFlipped() ? 45.0F : -45.0F;
         } else {
            this.setPos(this.position().add(0.0, 0.1, 0.0));
         }

         this.setRotation(local10_11_m7fb824327ab1515a, local15_38_m7fb824327ab1515a);
         double local17_49_m7fb824327ab1515a = local11_14_m7fb824327ab1515a.distanceTo(this.position());
         if (local17_49_m7fb824327ab1515a > 0.0) {
            this.lerpSteps
               .add(
                  new NewMinecartBehavior.MinecartStep(
                     this.position(),
                     this.getDeltaMovement(),
                     this.getYRot(),
                     this.getXRot(),
                     arg2_m7fb824327ab1515a ? 0.0F : (float)local17_49_m7fb824327ab1515a
                  )
               );
         }
      }
   }

   private NewMinecartBehavior.StepPartialTicks getCurrentLerpStep(float arg0_mb173c8cb5e29fe2f) {
      if (arg0_mb173c8cb5e29fe2f == this.cachedPartialTick && this.lerpDelay == this.cachedLerpDelay && this.cacheIndexAlpha != null) {
         return this.cacheIndexAlpha;
      }

      float local2_2_mb173c8cb5e29fe2f = (3 - this.lerpDelay + arg0_mb173c8cb5e29fe2f) / 3.0F;
      float local3_3_mb173c8cb5e29fe2f = 0.0F;
      float local4_4_mb173c8cb5e29fe2f = 1.0F;
      boolean local5_5_mb173c8cb5e29fe2f = false;

      int local6_6_mb173c8cb5e29fe2f;
      for (local6_6_mb173c8cb5e29fe2f = 0; local6_6_mb173c8cb5e29fe2f < this.currentLerpSteps.size(); local6_6_mb173c8cb5e29fe2f++) {
         float local7_7_mb173c8cb5e29fe2f = this.currentLerpSteps.get(local6_6_mb173c8cb5e29fe2f).weight;
         if (!(local7_7_mb173c8cb5e29fe2f <= 0.0F)) {
            local3_3_mb173c8cb5e29fe2f += local7_7_mb173c8cb5e29fe2f;
            if (local3_3_mb173c8cb5e29fe2f >= this.currentLerpStepsTotalWeight * local2_2_mb173c8cb5e29fe2f) {
               float local8_8_mb173c8cb5e29fe2f = local3_3_mb173c8cb5e29fe2f - local7_7_mb173c8cb5e29fe2f;
               local4_4_mb173c8cb5e29fe2f = (float)(
                  (local2_2_mb173c8cb5e29fe2f * this.currentLerpStepsTotalWeight - local8_8_mb173c8cb5e29fe2f) / local7_7_mb173c8cb5e29fe2f
               );
               local5_5_mb173c8cb5e29fe2f = true;
               break;
            }
         }
      }

      if (!local5_5_mb173c8cb5e29fe2f) {
         local6_6_mb173c8cb5e29fe2f = this.currentLerpSteps.size() - 1;
      }

      NewMinecartBehavior.MinecartStep local7_12_mb173c8cb5e29fe2f = this.currentLerpSteps.get(local6_6_mb173c8cb5e29fe2f);
      NewMinecartBehavior.MinecartStep local8_15_mb173c8cb5e29fe2f = local6_6_mb173c8cb5e29fe2f > 0
         ? this.currentLerpSteps.get(local6_6_mb173c8cb5e29fe2f - 1)
         : this.oldLerp;
      this.cacheIndexAlpha = new NewMinecartBehavior.StepPartialTicks(local4_4_mb173c8cb5e29fe2f, local7_12_mb173c8cb5e29fe2f, local8_15_mb173c8cb5e29fe2f);
      this.cachedLerpDelay = this.lerpDelay;
      this.cachedPartialTick = arg0_mb173c8cb5e29fe2f;
      return this.cacheIndexAlpha;
   }

   public record MinecartStep(Vec3 position, Vec3 movement, float yRot, float xRot, float weight) {
      public static final StreamCodec<ByteBuf, NewMinecartBehavior.MinecartStep> STREAM_CODEC = StreamCodec.composite(
         Vec3.STREAM_CODEC,
         NewMinecartBehavior.MinecartStep::position,
         Vec3.STREAM_CODEC,
         NewMinecartBehavior.MinecartStep::movement,
         ByteBufCodecs.ROTATION_BYTE,
         NewMinecartBehavior.MinecartStep::yRot,
         ByteBufCodecs.ROTATION_BYTE,
         NewMinecartBehavior.MinecartStep::xRot,
         ByteBufCodecs.FLOAT,
         NewMinecartBehavior.MinecartStep::weight,
         NewMinecartBehavior.MinecartStep::new
      );
      public static NewMinecartBehavior.MinecartStep ZERO = new NewMinecartBehavior.MinecartStep(Vec3.ZERO, Vec3.ZERO, 0.0F, 0.0F, 0.0F);
   }

   record StepPartialTicks(float partialTicksInStep, NewMinecartBehavior.MinecartStep currentStep, NewMinecartBehavior.MinecartStep previousStep) {
   }

   static class TrackIteration {
      double movementLeft = 0.0;
      boolean firstIteration = true;
      boolean hasGainedSlopeSpeed = false;
      boolean hasHalted = false;
      boolean hasBoosted = false;

      public boolean shouldIterate() {
         return this.firstIteration || this.movementLeft > 1.0E-5F;
      }
   }
}
