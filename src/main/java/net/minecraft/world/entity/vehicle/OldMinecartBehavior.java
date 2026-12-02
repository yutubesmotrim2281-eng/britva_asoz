package net.minecraft.world.entity.vehicle;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class OldMinecartBehavior extends MinecartBehavior {
   private static final double MINECART_RIDABLE_THRESHOLD = 0.01;
   private static final double MAX_SPEED_IN_WATER = 0.2;
   private static final double MAX_SPEED_ON_LAND = 0.4;
   private static final double ABSOLUTE_MAX_SPEED = 0.4;
   private int lerpSteps;
   private double lerpX;
   private double lerpY;
   private double lerpZ;
   private double lerpYRot;
   private double lerpXRot;
   private Vec3 targetDeltaMovement = Vec3.ZERO;

   @Nullable
   public Vec3 getPos(double arg0_m372925374ef2775f, double arg1_m372925374ef2775f, double arg2_m372925374ef2775f) {
      int local7_1_m372925374ef2775f = Mth.floor(arg0_m372925374ef2775f);
      int local8_2_m372925374ef2775f = Mth.floor(arg1_m372925374ef2775f);
      int local9_3_m372925374ef2775f = Mth.floor(arg2_m372925374ef2775f);
      if (this.level().getBlockState(new BlockPos(local7_1_m372925374ef2775f, local8_2_m372925374ef2775f - 1, local9_3_m372925374ef2775f)).is(BlockTags.RAILS)) {
         local8_2_m372925374ef2775f--;
      }

      BlockState local10_5_m372925374ef2775f = this.level()
         .getBlockState(new BlockPos(local7_1_m372925374ef2775f, local8_2_m372925374ef2775f, local9_3_m372925374ef2775f));
      if (BaseRailBlock.isRail(local10_5_m372925374ef2775f)) {
         RailShape local11_6_m372925374ef2775f = local10_5_m372925374ef2775f.getValue(
            ((BaseRailBlock)local10_5_m372925374ef2775f.getBlock()).getShapeProperty()
         );
         Pair<Vec3i, Vec3i> local12_7_m372925374ef2775f = AbstractMinecart.exits(local11_6_m372925374ef2775f);
         Vec3i local13_8_m372925374ef2775f = local12_7_m372925374ef2775f.getFirst();
         Vec3i local14_9_m372925374ef2775f = local12_7_m372925374ef2775f.getSecond();
         double local15_10_m372925374ef2775f = local7_1_m372925374ef2775f + 0.5 + local13_8_m372925374ef2775f.getX() * 0.5;
         double local17_11_m372925374ef2775f = local8_2_m372925374ef2775f + 0.0625 + local13_8_m372925374ef2775f.getY() * 0.5;
         double local19_12_m372925374ef2775f = local9_3_m372925374ef2775f + 0.5 + local13_8_m372925374ef2775f.getZ() * 0.5;
         double local21_13_m372925374ef2775f = local7_1_m372925374ef2775f + 0.5 + local14_9_m372925374ef2775f.getX() * 0.5;
         double local23_14_m372925374ef2775f = local8_2_m372925374ef2775f + 0.0625 + local14_9_m372925374ef2775f.getY() * 0.5;
         double local25_15_m372925374ef2775f = local9_3_m372925374ef2775f + 0.5 + local14_9_m372925374ef2775f.getZ() * 0.5;
         double local27_16_m372925374ef2775f = local21_13_m372925374ef2775f - local15_10_m372925374ef2775f;
         double local29_17_m372925374ef2775f = (local23_14_m372925374ef2775f - local17_11_m372925374ef2775f) * 2.0;
         double local31_18_m372925374ef2775f = local25_15_m372925374ef2775f - local19_12_m372925374ef2775f;
         double local33_19_m372925374ef2775f;
         if (local27_16_m372925374ef2775f == 0.0) {
            local33_19_m372925374ef2775f = arg2_m372925374ef2775f - local9_3_m372925374ef2775f;
         } else if (local31_18_m372925374ef2775f == 0.0) {
            local33_19_m372925374ef2775f = arg0_m372925374ef2775f - local7_1_m372925374ef2775f;
         } else {
            double local35_23_m372925374ef2775f = arg0_m372925374ef2775f - local15_10_m372925374ef2775f;
            double local37_24_m372925374ef2775f = arg2_m372925374ef2775f - local19_12_m372925374ef2775f;
            local33_19_m372925374ef2775f = (
                  local35_23_m372925374ef2775f * local27_16_m372925374ef2775f + local37_24_m372925374ef2775f * local31_18_m372925374ef2775f
               )
               * 2.0;
         }

         arg0_m372925374ef2775f = local15_10_m372925374ef2775f + local27_16_m372925374ef2775f * local33_19_m372925374ef2775f;
         arg1_m372925374ef2775f = local17_11_m372925374ef2775f + local29_17_m372925374ef2775f * local33_19_m372925374ef2775f;
         arg2_m372925374ef2775f = local19_12_m372925374ef2775f + local31_18_m372925374ef2775f * local33_19_m372925374ef2775f;
         if (local29_17_m372925374ef2775f < 0.0) {
            arg1_m372925374ef2775f++;
         } else if (local29_17_m372925374ef2775f > 0.0) {
            arg1_m372925374ef2775f += 0.5;
         }

         return new Vec3(arg0_m372925374ef2775f, arg1_m372925374ef2775f, arg2_m372925374ef2775f);
      } else {
         return null;
      }
   }

   @Override
   public void lerpTo(
      double arg0_mc75aa4f512b3ad33,
      double arg1_mc75aa4f512b3ad33,
      double arg2_mc75aa4f512b3ad33,
      float arg3_mc75aa4f512b3ad33,
      float arg4_mc75aa4f512b3ad33,
      int arg5_mc75aa4f512b3ad33
   ) {
      this.lerpX = arg0_mc75aa4f512b3ad33;
      this.lerpY = arg1_mc75aa4f512b3ad33;
      this.lerpZ = arg2_mc75aa4f512b3ad33;
      this.lerpYRot = arg3_mc75aa4f512b3ad33;
      this.lerpXRot = arg4_mc75aa4f512b3ad33;
      this.lerpSteps = arg5_mc75aa4f512b3ad33 + 2;
      this.setDeltaMovement(this.targetDeltaMovement);
   }

   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel local1_1_m5baf793bbed9edaa) {
         this.minecart.applyGravity();
         BlockPos local2_2_m5baf793bbed9edaa = this.minecart.getCurrentBlockPosOrRailBelow();
         BlockState local3_3_m5baf793bbed9edaa = this.level().getBlockState(local2_2_m5baf793bbed9edaa);
         boolean local4_4_m5baf793bbed9edaa = BaseRailBlock.isRail(local3_3_m5baf793bbed9edaa);
         this.minecart.setOnRails(local4_4_m5baf793bbed9edaa);
         if (local4_4_m5baf793bbed9edaa) {
            this.moveAlongTrack(local1_1_m5baf793bbed9edaa);
            if (local3_3_m5baf793bbed9edaa.is(Blocks.ACTIVATOR_RAIL)) {
               this.minecart
                  .activateMinecart(
                     local2_2_m5baf793bbed9edaa.getX(),
                     local2_2_m5baf793bbed9edaa.getY(),
                     local2_2_m5baf793bbed9edaa.getZ(),
                     local3_3_m5baf793bbed9edaa.getValue(PoweredRailBlock.POWERED)
                  );
            }
         } else {
            this.minecart.comeOffTrack(local1_1_m5baf793bbed9edaa);
         }

         this.minecart.applyEffectsFromBlocks();
         this.setXRot(0.0F);
         double local5_7_m5baf793bbed9edaa = this.minecart.xo - this.getX();
         double local7_8_m5baf793bbed9edaa = this.minecart.zo - this.getZ();
         if (local5_7_m5baf793bbed9edaa * local5_7_m5baf793bbed9edaa + local7_8_m5baf793bbed9edaa * local7_8_m5baf793bbed9edaa > 0.001) {
            this.setYRot((float)(Mth.atan2(local7_8_m5baf793bbed9edaa, local5_7_m5baf793bbed9edaa) * 180.0 / Math.PI));
            if (this.minecart.isFlipped()) {
               this.setYRot(this.getYRot() + 180.0F);
            }
         }

         double local9_10_m5baf793bbed9edaa = Mth.wrapDegrees(this.getYRot() - this.minecart.yRotO);
         if (local9_10_m5baf793bbed9edaa < -170.0 || local9_10_m5baf793bbed9edaa >= 170.0) {
            this.setYRot(this.getYRot() + 180.0F);
            this.minecart.setFlipped(!this.minecart.isFlipped());
         }

         this.setXRot(this.getXRot() % 360.0F);
         this.setYRot(this.getYRot() % 360.0F);
         this.pushAndPickupEntities();
      } else if (this.lerpSteps > 0) {
         this.minecart.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
         this.lerpSteps--;
      } else {
         this.minecart.reapplyPosition();
         this.setXRot(this.getXRot() % 360.0F);
         this.setYRot(this.getYRot() % 360.0F);
      }
   }

   @Override
   public double lerpTargetY() {
      return this.lerpSteps > 0 ? this.lerpY : this.minecart.getY();
   }

   @Override
   public double lerpTargetX() {
      return this.lerpSteps > 0 ? this.lerpX : this.minecart.getX();
   }

   @Override
   public boolean pushAndPickupEntities() {
      AABB local1_1_m94aa3f9990f9e1aa = this.minecart.getBoundingBox().inflate(0.2F, 0.0, 0.2F);
      if (this.minecart.isRideable() && this.getDeltaMovement().horizontalDistanceSqr() >= 0.01) {
         List<Entity> local2_2_m94aa3f9990f9e1aa = this.level()
            .getEntities(this.minecart, local1_1_m94aa3f9990f9e1aa, EntitySelector.pushableBy(this.minecart));
         if (!local2_2_m94aa3f9990f9e1aa.isEmpty()) {
            for (Entity local4_4_m94aa3f9990f9e1aa : local2_2_m94aa3f9990f9e1aa) {
               if (!(local4_4_m94aa3f9990f9e1aa instanceof Player)
                  && !(local4_4_m94aa3f9990f9e1aa instanceof IronGolem)
                  && !(local4_4_m94aa3f9990f9e1aa instanceof AbstractMinecart)
                  && !this.minecart.isVehicle()
                  && !local4_4_m94aa3f9990f9e1aa.isPassenger()) {
                  local4_4_m94aa3f9990f9e1aa.startRiding(this.minecart);
               } else {
                  local4_4_m94aa3f9990f9e1aa.push(this.minecart);
               }
            }
         }
      } else {
         for (Entity local3_10_m94aa3f9990f9e1aa : this.level().getEntities(this.minecart, local1_1_m94aa3f9990f9e1aa)) {
            if (!this.minecart.hasPassenger(local3_10_m94aa3f9990f9e1aa)
               && local3_10_m94aa3f9990f9e1aa.isPushable()
               && local3_10_m94aa3f9990f9e1aa instanceof AbstractMinecart) {
               local3_10_m94aa3f9990f9e1aa.push(this.minecart);
            }
         }
      }

      return false;
   }

   @Override
   public float lerpTargetXRot() {
      return this.lerpSteps > 0 ? (float)this.lerpXRot : this.getXRot();
   }

   @Override
   public void moveAlongTrack(ServerLevel arg0_m332f637ab752213a) {
      BlockPos local2_1_m332f637ab752213a = this.minecart.getCurrentBlockPosOrRailBelow();
      BlockState local3_2_m332f637ab752213a = this.level().getBlockState(local2_1_m332f637ab752213a);
      this.minecart.resetFallDistance();
      double local4_3_m332f637ab752213a = this.minecart.getX();
      double local6_4_m332f637ab752213a = this.minecart.getY();
      double local8_5_m332f637ab752213a = this.minecart.getZ();
      Vec3 local10_6_m332f637ab752213a = this.getPos(local4_3_m332f637ab752213a, local6_4_m332f637ab752213a, local8_5_m332f637ab752213a);
      local6_4_m332f637ab752213a = local2_1_m332f637ab752213a.getY();
      boolean local11_7_m332f637ab752213a = false;
      boolean local12_8_m332f637ab752213a = false;
      if (local3_2_m332f637ab752213a.is(Blocks.POWERED_RAIL)) {
         local11_7_m332f637ab752213a = local3_2_m332f637ab752213a.getValue(PoweredRailBlock.POWERED);
         local12_8_m332f637ab752213a = !local11_7_m332f637ab752213a;
      }

      double local13_12_m332f637ab752213a = 0.0078125;
      if (this.minecart.isInWater()) {
         local13_12_m332f637ab752213a *= 0.2;
      }

      Vec3 local15_14_m332f637ab752213a = this.getDeltaMovement();
      RailShape local16_15_m332f637ab752213a = local3_2_m332f637ab752213a.getValue(((BaseRailBlock)local3_2_m332f637ab752213a.getBlock()).getShapeProperty());
      switch (local16_15_m332f637ab752213a) {
         case ASCENDING_EAST:
            this.setDeltaMovement(local15_14_m332f637ab752213a.add(-local13_12_m332f637ab752213a, 0.0, 0.0));
            local6_4_m332f637ab752213a++;
            break;
         case ASCENDING_WEST:
            this.setDeltaMovement(local15_14_m332f637ab752213a.add(local13_12_m332f637ab752213a, 0.0, 0.0));
            local6_4_m332f637ab752213a++;
            break;
         case ASCENDING_NORTH:
            this.setDeltaMovement(local15_14_m332f637ab752213a.add(0.0, 0.0, local13_12_m332f637ab752213a));
            local6_4_m332f637ab752213a++;
            break;
         case ASCENDING_SOUTH:
            this.setDeltaMovement(local15_14_m332f637ab752213a.add(0.0, 0.0, -local13_12_m332f637ab752213a));
            local6_4_m332f637ab752213a++;
      }

      local15_14_m332f637ab752213a = this.getDeltaMovement();
      Pair<Vec3i, Vec3i> local17_21_m332f637ab752213a = AbstractMinecart.exits(local16_15_m332f637ab752213a);
      Vec3i local18_22_m332f637ab752213a = local17_21_m332f637ab752213a.getFirst();
      Vec3i local19_23_m332f637ab752213a = local17_21_m332f637ab752213a.getSecond();
      double local20_24_m332f637ab752213a = local19_23_m332f637ab752213a.getX() - local18_22_m332f637ab752213a.getX();
      double local22_25_m332f637ab752213a = local19_23_m332f637ab752213a.getZ() - local18_22_m332f637ab752213a.getZ();
      double local24_26_m332f637ab752213a = Math.sqrt(
         local20_24_m332f637ab752213a * local20_24_m332f637ab752213a + local22_25_m332f637ab752213a * local22_25_m332f637ab752213a
      );
      double local26_27_m332f637ab752213a = local15_14_m332f637ab752213a.x * local20_24_m332f637ab752213a
         + local15_14_m332f637ab752213a.z * local22_25_m332f637ab752213a;
      if (local26_27_m332f637ab752213a < 0.0) {
         local20_24_m332f637ab752213a = -local20_24_m332f637ab752213a;
         local22_25_m332f637ab752213a = -local22_25_m332f637ab752213a;
      }

      double local28_29_m332f637ab752213a = Math.min(2.0, local15_14_m332f637ab752213a.horizontalDistance());
      local15_14_m332f637ab752213a = new Vec3(
         local28_29_m332f637ab752213a * local20_24_m332f637ab752213a / local24_26_m332f637ab752213a,
         local15_14_m332f637ab752213a.y,
         local28_29_m332f637ab752213a * local22_25_m332f637ab752213a / local24_26_m332f637ab752213a
      );
      this.setDeltaMovement(local15_14_m332f637ab752213a);
      Entity local30_30_m332f637ab752213a = this.minecart.getFirstPassenger();
      Vec3 local31_32_m332f637ab752213a;
      if (this.minecart.getFirstPassenger() instanceof ServerPlayer local32_31_m332f637ab752213a) {
         local31_32_m332f637ab752213a = local32_31_m332f637ab752213a.getLastClientMoveIntent();
      } else {
         local31_32_m332f637ab752213a = Vec3.ZERO;
      }

      if (local30_30_m332f637ab752213a instanceof Player && local31_32_m332f637ab752213a.lengthSqr() > 0.0) {
         Vec3 local32_35_m332f637ab752213a = local31_32_m332f637ab752213a.normalize();
         double local33_36_m332f637ab752213a = this.getDeltaMovement().horizontalDistanceSqr();
         if (local32_35_m332f637ab752213a.lengthSqr() > 0.0 && local33_36_m332f637ab752213a < 0.01) {
            this.setDeltaMovement(this.getDeltaMovement().add(local31_32_m332f637ab752213a.x * 0.001, 0.0, local31_32_m332f637ab752213a.z * 0.001));
            local12_8_m332f637ab752213a = false;
         }
      }

      if (local12_8_m332f637ab752213a) {
         double local32_38_m332f637ab752213a = this.getDeltaMovement().horizontalDistance();
         if (local32_38_m332f637ab752213a < 0.03) {
            this.setDeltaMovement(Vec3.ZERO);
         } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.0, 0.5));
         }
      }

      double local32_41_m332f637ab752213a = local2_1_m332f637ab752213a.getX() + 0.5 + local18_22_m332f637ab752213a.getX() * 0.5;
      double local34_42_m332f637ab752213a = local2_1_m332f637ab752213a.getZ() + 0.5 + local18_22_m332f637ab752213a.getZ() * 0.5;
      double local36_43_m332f637ab752213a = local2_1_m332f637ab752213a.getX() + 0.5 + local19_23_m332f637ab752213a.getX() * 0.5;
      double local38_44_m332f637ab752213a = local2_1_m332f637ab752213a.getZ() + 0.5 + local19_23_m332f637ab752213a.getZ() * 0.5;
      local20_24_m332f637ab752213a = local36_43_m332f637ab752213a - local32_41_m332f637ab752213a;
      local22_25_m332f637ab752213a = local38_44_m332f637ab752213a - local34_42_m332f637ab752213a;
      double local40_45_m332f637ab752213a;
      if (local20_24_m332f637ab752213a == 0.0) {
         local40_45_m332f637ab752213a = local8_5_m332f637ab752213a - local2_1_m332f637ab752213a.getZ();
      } else if (local22_25_m332f637ab752213a == 0.0) {
         local40_45_m332f637ab752213a = local4_3_m332f637ab752213a - local2_1_m332f637ab752213a.getX();
      } else {
         double local42_49_m332f637ab752213a = local4_3_m332f637ab752213a - local32_41_m332f637ab752213a;
         double local44_50_m332f637ab752213a = local8_5_m332f637ab752213a - local34_42_m332f637ab752213a;
         local40_45_m332f637ab752213a = (
               local42_49_m332f637ab752213a * local20_24_m332f637ab752213a + local44_50_m332f637ab752213a * local22_25_m332f637ab752213a
            )
            * 2.0;
      }

      local4_3_m332f637ab752213a = local32_41_m332f637ab752213a + local20_24_m332f637ab752213a * local40_45_m332f637ab752213a;
      local8_5_m332f637ab752213a = local34_42_m332f637ab752213a + local22_25_m332f637ab752213a * local40_45_m332f637ab752213a;
      this.setPos(local4_3_m332f637ab752213a, local6_4_m332f637ab752213a, local8_5_m332f637ab752213a);
      double local42_54_m332f637ab752213a = this.minecart.isVehicle() ? 0.75 : 1.0;
      double local44_55_m332f637ab752213a = this.minecart.getMaxSpeed(arg0_m332f637ab752213a);
      local15_14_m332f637ab752213a = this.getDeltaMovement();
      this.minecart
         .move(
            MoverType.SELF,
            new Vec3(
               Mth.clamp(local42_54_m332f637ab752213a * local15_14_m332f637ab752213a.x, -local44_55_m332f637ab752213a, local44_55_m332f637ab752213a),
               0.0,
               Mth.clamp(local42_54_m332f637ab752213a * local15_14_m332f637ab752213a.z, -local44_55_m332f637ab752213a, local44_55_m332f637ab752213a)
            )
         );
      if (local18_22_m332f637ab752213a.getY() != 0
         && Mth.floor(this.minecart.getX()) - local2_1_m332f637ab752213a.getX() == local18_22_m332f637ab752213a.getX()
         && Mth.floor(this.minecart.getZ()) - local2_1_m332f637ab752213a.getZ() == local18_22_m332f637ab752213a.getZ()) {
         this.setPos(this.minecart.getX(), this.minecart.getY() + local18_22_m332f637ab752213a.getY(), this.minecart.getZ());
      } else if (local19_23_m332f637ab752213a.getY() != 0
         && Mth.floor(this.minecart.getX()) - local2_1_m332f637ab752213a.getX() == local19_23_m332f637ab752213a.getX()
         && Mth.floor(this.minecart.getZ()) - local2_1_m332f637ab752213a.getZ() == local19_23_m332f637ab752213a.getZ()) {
         this.setPos(this.minecart.getX(), this.minecart.getY() + local19_23_m332f637ab752213a.getY(), this.minecart.getZ());
      }

      this.setDeltaMovement(this.minecart.applyNaturalSlowdown(this.getDeltaMovement()));
      Vec3 local46_58_m332f637ab752213a = this.getPos(this.minecart.getX(), this.minecart.getY(), this.minecart.getZ());
      if (local46_58_m332f637ab752213a != null && local10_6_m332f637ab752213a != null) {
         double local47_59_m332f637ab752213a = (local10_6_m332f637ab752213a.y - local46_58_m332f637ab752213a.y) * 0.05;
         Vec3 local49_60_m332f637ab752213a = this.getDeltaMovement();
         double local50_61_m332f637ab752213a = local49_60_m332f637ab752213a.horizontalDistance();
         if (local50_61_m332f637ab752213a > 0.0) {
            this.setDeltaMovement(
               local49_60_m332f637ab752213a.multiply(
                  (local50_61_m332f637ab752213a + local47_59_m332f637ab752213a) / local50_61_m332f637ab752213a,
                  1.0,
                  (local50_61_m332f637ab752213a + local47_59_m332f637ab752213a) / local50_61_m332f637ab752213a
               )
            );
         }

         this.setPos(this.minecart.getX(), local46_58_m332f637ab752213a.y, this.minecart.getZ());
      }

      int local47_64_m332f637ab752213a = Mth.floor(this.minecart.getX());
      int local48_65_m332f637ab752213a = Mth.floor(this.minecart.getZ());
      if (local47_64_m332f637ab752213a != local2_1_m332f637ab752213a.getX() || local48_65_m332f637ab752213a != local2_1_m332f637ab752213a.getZ()) {
         Vec3 local49_67_m332f637ab752213a = this.getDeltaMovement();
         double local50_68_m332f637ab752213a = local49_67_m332f637ab752213a.horizontalDistance();
         this.setDeltaMovement(
            local50_68_m332f637ab752213a * (local47_64_m332f637ab752213a - local2_1_m332f637ab752213a.getX()),
            local49_67_m332f637ab752213a.y,
            local50_68_m332f637ab752213a * (local48_65_m332f637ab752213a - local2_1_m332f637ab752213a.getZ())
         );
      }

      if (local11_7_m332f637ab752213a) {
         Vec3 local49_70_m332f637ab752213a = this.getDeltaMovement();
         double local50_71_m332f637ab752213a = local49_70_m332f637ab752213a.horizontalDistance();
         if (local50_71_m332f637ab752213a > 0.01) {
            double local52_72_m332f637ab752213a = 0.06;
            this.setDeltaMovement(
               local49_70_m332f637ab752213a.add(
                  local49_70_m332f637ab752213a.x / local50_71_m332f637ab752213a * 0.06,
                  0.0,
                  local49_70_m332f637ab752213a.z / local50_71_m332f637ab752213a * 0.06
               )
            );
         } else {
            Vec3 local52_75_m332f637ab752213a = this.getDeltaMovement();
            double local53_76_m332f637ab752213a = local52_75_m332f637ab752213a.x;
            double local55_77_m332f637ab752213a = local52_75_m332f637ab752213a.z;
            if (local16_15_m332f637ab752213a == RailShape.EAST_WEST) {
               if (this.minecart.isRedstoneConductor(local2_1_m332f637ab752213a.west())) {
                  local53_76_m332f637ab752213a = 0.02;
               } else if (this.minecart.isRedstoneConductor(local2_1_m332f637ab752213a.east())) {
                  local53_76_m332f637ab752213a = -0.02;
               }
            } else {
               if (local16_15_m332f637ab752213a != RailShape.NORTH_SOUTH) {
                  return;
               }

               if (this.minecart.isRedstoneConductor(local2_1_m332f637ab752213a.north())) {
                  local55_77_m332f637ab752213a = 0.02;
               } else if (this.minecart.isRedstoneConductor(local2_1_m332f637ab752213a.south())) {
                  local55_77_m332f637ab752213a = -0.02;
               }
            }

            this.setDeltaMovement(local53_76_m332f637ab752213a, local52_75_m332f637ab752213a.y, local55_77_m332f637ab752213a);
         }
      }
   }

   @Override
   public void lerpMotion(double arg0_m190ca0c19a725f2d, double arg1_m190ca0c19a725f2d, double arg2_m190ca0c19a725f2d) {
      this.targetDeltaMovement = new Vec3(arg0_m190ca0c19a725f2d, arg1_m190ca0c19a725f2d, arg2_m190ca0c19a725f2d);
      this.setDeltaMovement(this.targetDeltaMovement);
   }

   public OldMinecartBehavior(AbstractMinecart arg0_m484d71189f813cff) {
      super(arg0_m484d71189f813cff);
   }

   @Override
   public double stepAlongTrack(BlockPos arg0_m8df35a7eacf8c896, RailShape arg1_m8df35a7eacf8c896, double arg2_m8df35a7eacf8c896) {
      return 0.0;
   }

   @Override
   public double getSlowdownFactor() {
      return this.minecart.isVehicle() ? 0.997 : 0.96;
   }

   @Override
   public float lerpTargetYRot() {
      return this.lerpSteps > 0 ? (float)this.lerpYRot : this.getYRot();
   }

   @Override
   public Vec3 getKnownMovement(Vec3 arg0_ma39711b2936b94f1) {
      return new Vec3(Mth.clamp(arg0_ma39711b2936b94f1.x, -0.4, 0.4), arg0_ma39711b2936b94f1.y, Mth.clamp(arg0_ma39711b2936b94f1.z, -0.4, 0.4));
   }

   @Override
   public double getMaxSpeed(ServerLevel arg0_m965f5a9fcad9e823) {
      return this.minecart.isInWater() ? 0.2 : 0.4;
   }

   @Override
   public Direction getMotionDirection() {
      return this.minecart.isFlipped() ? this.minecart.getDirection().getOpposite().getClockWise() : this.minecart.getDirection().getClockWise();
   }

   @Override
   public void cancelLerp() {
      this.lerpSteps = 0;
   }

   @Nullable
   public Vec3 getPosOffs(double arg0_m5949090e165286d0, double arg1_m5949090e165286d0, double arg2_m5949090e165286d0, double arg3_m5949090e165286d0) {
      int local9_1_m5949090e165286d0 = Mth.floor(arg0_m5949090e165286d0);
      int local10_2_m5949090e165286d0 = Mth.floor(arg1_m5949090e165286d0);
      int local11_3_m5949090e165286d0 = Mth.floor(arg2_m5949090e165286d0);
      if (this.level()
         .getBlockState(new BlockPos(local9_1_m5949090e165286d0, local10_2_m5949090e165286d0 - 1, local11_3_m5949090e165286d0))
         .is(BlockTags.RAILS)) {
         local10_2_m5949090e165286d0--;
      }

      BlockState local12_5_m5949090e165286d0 = this.level()
         .getBlockState(new BlockPos(local9_1_m5949090e165286d0, local10_2_m5949090e165286d0, local11_3_m5949090e165286d0));
      if (BaseRailBlock.isRail(local12_5_m5949090e165286d0)) {
         RailShape local13_6_m5949090e165286d0 = local12_5_m5949090e165286d0.getValue(
            ((BaseRailBlock)local12_5_m5949090e165286d0.getBlock()).getShapeProperty()
         );
         arg1_m5949090e165286d0 = local10_2_m5949090e165286d0;
         if (local13_6_m5949090e165286d0.isSlope()) {
            arg1_m5949090e165286d0 = local10_2_m5949090e165286d0 + 1;
         }

         Pair<Vec3i, Vec3i> local14_8_m5949090e165286d0 = AbstractMinecart.exits(local13_6_m5949090e165286d0);
         Vec3i local15_9_m5949090e165286d0 = local14_8_m5949090e165286d0.getFirst();
         Vec3i local16_10_m5949090e165286d0 = local14_8_m5949090e165286d0.getSecond();
         double local17_11_m5949090e165286d0 = local16_10_m5949090e165286d0.getX() - local15_9_m5949090e165286d0.getX();
         double local19_12_m5949090e165286d0 = local16_10_m5949090e165286d0.getZ() - local15_9_m5949090e165286d0.getZ();
         double local21_13_m5949090e165286d0 = Math.sqrt(
            local17_11_m5949090e165286d0 * local17_11_m5949090e165286d0 + local19_12_m5949090e165286d0 * local19_12_m5949090e165286d0
         );
         local17_11_m5949090e165286d0 /= local21_13_m5949090e165286d0;
         local19_12_m5949090e165286d0 /= local21_13_m5949090e165286d0;
         arg0_m5949090e165286d0 += local17_11_m5949090e165286d0 * arg3_m5949090e165286d0;
         arg2_m5949090e165286d0 += local19_12_m5949090e165286d0 * arg3_m5949090e165286d0;
         if (local15_9_m5949090e165286d0.getY() != 0
            && Mth.floor(arg0_m5949090e165286d0) - local9_1_m5949090e165286d0 == local15_9_m5949090e165286d0.getX()
            && Mth.floor(arg2_m5949090e165286d0) - local11_3_m5949090e165286d0 == local15_9_m5949090e165286d0.getZ()) {
            arg1_m5949090e165286d0 += local15_9_m5949090e165286d0.getY();
         } else if (local16_10_m5949090e165286d0.getY() != 0
            && Mth.floor(arg0_m5949090e165286d0) - local9_1_m5949090e165286d0 == local16_10_m5949090e165286d0.getX()
            && Mth.floor(arg2_m5949090e165286d0) - local11_3_m5949090e165286d0 == local16_10_m5949090e165286d0.getZ()) {
            arg1_m5949090e165286d0 += local16_10_m5949090e165286d0.getY();
         }

         return this.getPos(arg0_m5949090e165286d0, arg1_m5949090e165286d0, arg2_m5949090e165286d0);
      } else {
         return null;
      }
   }

   @Override
   public double lerpTargetZ() {
      return this.lerpSteps > 0 ? this.lerpZ : this.minecart.getZ();
   }
}
