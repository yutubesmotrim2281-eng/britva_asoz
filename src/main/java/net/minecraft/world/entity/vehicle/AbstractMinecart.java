package net.minecraft.world.entity.vehicle;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractMinecart extends VehicleEntity {
   private static final Vec3 LOWERED_PASSENGER_ATTACHMENT = new Vec3(0.0, 0.0, 0.0);
   private static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_BLOCK = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_ID_DISPLAY_OFFSET = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_ID_CUSTOM_DISPLAY = SynchedEntityData.defineId(AbstractMinecart.class, EntityDataSerializers.BOOLEAN);
   private static final ImmutableMap<Pose, ImmutableList<Integer>> POSE_DISMOUNT_HEIGHTS = ImmutableMap.of(
      Pose.STANDING, ImmutableList.of(0, 1, -1), Pose.CROUCHING, ImmutableList.of(0, 1, -1), Pose.SWIMMING, ImmutableList.of(0, 1)
   );
   protected static final float WATER_SLOWDOWN_FACTOR = 0.95F;
   private boolean onRails;
   private boolean flipped;
   private final MinecartBehavior behavior;
   private static final Map<RailShape, Pair<Vec3i, Vec3i>> EXITS = Util.make(Maps.newEnumMap(RailShape.class), arg0_m1413bd149dcd80eb -> {
      Vec3i local1_1_m1413bd149dcd80eb = Direction.WEST.getUnitVec3i();
      Vec3i local2_2_m1413bd149dcd80eb = Direction.EAST.getUnitVec3i();
      Vec3i local3_3_m1413bd149dcd80eb = Direction.NORTH.getUnitVec3i();
      Vec3i local4_4_m1413bd149dcd80eb = Direction.SOUTH.getUnitVec3i();
      Vec3i local5_5_m1413bd149dcd80eb = local1_1_m1413bd149dcd80eb.below();
      Vec3i local6_6_m1413bd149dcd80eb = local2_2_m1413bd149dcd80eb.below();
      Vec3i local7_7_m1413bd149dcd80eb = local3_3_m1413bd149dcd80eb.below();
      Vec3i local8_8_m1413bd149dcd80eb = local4_4_m1413bd149dcd80eb.below();
      arg0_m1413bd149dcd80eb.put(RailShape.NORTH_SOUTH, Pair.of(local3_3_m1413bd149dcd80eb, local4_4_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.EAST_WEST, Pair.of(local1_1_m1413bd149dcd80eb, local2_2_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.ASCENDING_EAST, Pair.of(local5_5_m1413bd149dcd80eb, local2_2_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.ASCENDING_WEST, Pair.of(local1_1_m1413bd149dcd80eb, local6_6_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.ASCENDING_NORTH, Pair.of(local3_3_m1413bd149dcd80eb, local8_8_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.ASCENDING_SOUTH, Pair.of(local7_7_m1413bd149dcd80eb, local4_4_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.SOUTH_EAST, Pair.of(local4_4_m1413bd149dcd80eb, local2_2_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.SOUTH_WEST, Pair.of(local4_4_m1413bd149dcd80eb, local1_1_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.NORTH_WEST, Pair.of(local3_3_m1413bd149dcd80eb, local1_1_m1413bd149dcd80eb));
      arg0_m1413bd149dcd80eb.put(RailShape.NORTH_EAST, Pair.of(local3_3_m1413bd149dcd80eb, local2_2_m1413bd149dcd80eb));
   });

   public static Pair<Vec3i, Vec3i> exits(RailShape arg0_m4e056fa28b77d745) {
      return EXITS.get(arg0_m4e056fa28b77d745);
   }

   @Override
   public float lerpTargetYRot() {
      return this.behavior.lerpTargetYRot();
   }

   @Override
   public void lerpMotion(double arg0_mc352378796821a72, double arg1_mc352378796821a72, double arg2_mc352378796821a72) {
      this.behavior.lerpMotion(arg0_mc352378796821a72, arg1_mc352378796821a72, arg2_mc352378796821a72);
   }

   @Override
   public boolean isOnRails() {
      return this.onRails;
   }

   public BlockState getDefaultDisplayBlockState() {
      return Blocks.AIR.defaultBlockState();
   }

   public BlockState getDisplayBlockState() {
      return !this.hasCustomDisplay() ? this.getDefaultDisplayBlockState() : Block.stateById(this.getEntityData().get(DATA_ID_DISPLAY_BLOCK));
   }

   protected double makeStepAlongTrack(BlockPos arg0_m90218aa192fa290a, RailShape arg1_m90218aa192fa290a, double arg2_m90218aa192fa290a) {
      return this.behavior.stepAlongTrack(arg0_m90218aa192fa290a, arg1_m90218aa192fa290a, arg2_m90218aa192fa290a);
   }

   @Override
   public double lerpTargetX() {
      return this.behavior.lerpTargetX();
   }

   public MinecartBehavior getBehavior() {
      return this.behavior;
   }

   public void setDisplayOffset(int arg0_m4bf41f7636a7bc86) {
      this.getEntityData().set(DATA_ID_DISPLAY_OFFSET, arg0_m4bf41f7636a7bc86);
      this.setCustomDisplay(true);
   }

   public void setFlipped(boolean arg0_m933f0d11eed01de1) {
      this.flipped = arg0_m933f0d11eed01de1;
   }

   @Override
   public void tick() {
      if (this.getHurtTime() > 0) {
         this.setHurtTime(this.getHurtTime() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      this.checkBelowWorld();
      this.handlePortal();
      this.behavior.tick();
      this.updateInWaterStateAndDoFluidPushing();
      if (this.isInLava()) {
         this.lavaHurt();
         this.fallDistance *= 0.5F;
      }

      this.firstTick = false;
   }

   @Override
   public double lerpTargetZ() {
      return this.behavior.lerpTargetZ();
   }

   @Override
   protected float getBlockSpeedFactor() {
      BlockState local1_1_m53d92817455dbab2 = this.level().getBlockState(this.blockPosition());
      return local1_1_m53d92817455dbab2.is(BlockTags.RAILS) ? 1.0F : super.getBlockSpeedFactor();
   }

   protected void moveAlongTrack(ServerLevel arg0_m224a6f97d6a56930) {
      this.behavior.moveAlongTrack(arg0_m224a6f97d6a56930);
   }

   public boolean isFlipped() {
      return this.flipped;
   }

   @Override
   public void push(Entity arg0_mdddbf18c16ee589e) {
      if (!this.level().isClientSide && !arg0_mdddbf18c16ee589e.noPhysics && !this.noPhysics && !this.hasPassenger(arg0_mdddbf18c16ee589e)) {
         double local2_1_mdddbf18c16ee589e = arg0_mdddbf18c16ee589e.getX() - this.getX();
         double local4_2_mdddbf18c16ee589e = arg0_mdddbf18c16ee589e.getZ() - this.getZ();
         double local6_3_mdddbf18c16ee589e = local2_1_mdddbf18c16ee589e * local2_1_mdddbf18c16ee589e + local4_2_mdddbf18c16ee589e * local4_2_mdddbf18c16ee589e;
         if (local6_3_mdddbf18c16ee589e >= 1.0E-4F) {
            local6_3_mdddbf18c16ee589e = Math.sqrt(local6_3_mdddbf18c16ee589e);
            local2_1_mdddbf18c16ee589e /= local6_3_mdddbf18c16ee589e;
            local4_2_mdddbf18c16ee589e /= local6_3_mdddbf18c16ee589e;
            double local8_4_mdddbf18c16ee589e = 1.0 / local6_3_mdddbf18c16ee589e;
            if (local8_4_mdddbf18c16ee589e > 1.0) {
               local8_4_mdddbf18c16ee589e = 1.0;
            }

            local2_1_mdddbf18c16ee589e *= local8_4_mdddbf18c16ee589e;
            local4_2_mdddbf18c16ee589e *= local8_4_mdddbf18c16ee589e;
            local2_1_mdddbf18c16ee589e *= 0.1F;
            local4_2_mdddbf18c16ee589e *= 0.1F;
            local2_1_mdddbf18c16ee589e *= 0.5;
            local4_2_mdddbf18c16ee589e *= 0.5;
            if (arg0_mdddbf18c16ee589e instanceof AbstractMinecart local10_6_mdddbf18c16ee589e) {
               this.pushOtherMinecart(local10_6_mdddbf18c16ee589e, local2_1_mdddbf18c16ee589e, local4_2_mdddbf18c16ee589e);
            } else {
               this.push(-local2_1_mdddbf18c16ee589e, 0.0, -local4_2_mdddbf18c16ee589e);
               arg0_mdddbf18c16ee589e.push(local2_1_mdddbf18c16ee589e / 4.0, 0.0, local4_2_mdddbf18c16ee589e / 4.0);
            }
         }
      }
   }

   @Override
   protected double getDefaultGravity() {
      return this.isInWater() ? 0.005 : 0.04;
   }

   @Override
   public boolean isPushable() {
      return true;
   }

   private void pushOtherMinecart(AbstractMinecart arg0_md0d3cc2eb0a7c3df, double arg1_md0d3cc2eb0a7c3df, double arg2_md0d3cc2eb0a7c3df) {
      double local6_1_md0d3cc2eb0a7c3df;
      double local8_2_md0d3cc2eb0a7c3df;
      if (useExperimentalMovement(this.level())) {
         local6_1_md0d3cc2eb0a7c3df = this.getDeltaMovement().x;
         local8_2_md0d3cc2eb0a7c3df = this.getDeltaMovement().z;
      } else {
         local6_1_md0d3cc2eb0a7c3df = arg0_md0d3cc2eb0a7c3df.getX() - this.getX();
         local8_2_md0d3cc2eb0a7c3df = arg0_md0d3cc2eb0a7c3df.getZ() - this.getZ();
      }

      Vec3 local10_6_md0d3cc2eb0a7c3df = new Vec3(local6_1_md0d3cc2eb0a7c3df, 0.0, local8_2_md0d3cc2eb0a7c3df).normalize();
      Vec3 local11_7_md0d3cc2eb0a7c3df = new Vec3(Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)), 0.0, Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)))
         .normalize();
      double local12_8_md0d3cc2eb0a7c3df = Math.abs(local10_6_md0d3cc2eb0a7c3df.dot(local11_7_md0d3cc2eb0a7c3df));
      if (!(local12_8_md0d3cc2eb0a7c3df < 0.8F) || useExperimentalMovement(this.level())) {
         Vec3 local14_10_md0d3cc2eb0a7c3df = this.getDeltaMovement();
         Vec3 local15_11_md0d3cc2eb0a7c3df = arg0_md0d3cc2eb0a7c3df.getDeltaMovement();
         if (arg0_md0d3cc2eb0a7c3df.isFurnace() && !this.isFurnace()) {
            this.setDeltaMovement(local14_10_md0d3cc2eb0a7c3df.multiply(0.2, 1.0, 0.2));
            this.push(local15_11_md0d3cc2eb0a7c3df.x - arg1_md0d3cc2eb0a7c3df, 0.0, local15_11_md0d3cc2eb0a7c3df.z - arg2_md0d3cc2eb0a7c3df);
            arg0_md0d3cc2eb0a7c3df.setDeltaMovement(local15_11_md0d3cc2eb0a7c3df.multiply(0.95, 1.0, 0.95));
         } else if (!arg0_md0d3cc2eb0a7c3df.isFurnace() && this.isFurnace()) {
            arg0_md0d3cc2eb0a7c3df.setDeltaMovement(local15_11_md0d3cc2eb0a7c3df.multiply(0.2, 1.0, 0.2));
            arg0_md0d3cc2eb0a7c3df.push(local14_10_md0d3cc2eb0a7c3df.x + arg1_md0d3cc2eb0a7c3df, 0.0, local14_10_md0d3cc2eb0a7c3df.z + arg2_md0d3cc2eb0a7c3df);
            this.setDeltaMovement(local14_10_md0d3cc2eb0a7c3df.multiply(0.95, 1.0, 0.95));
         } else {
            double local16_14_md0d3cc2eb0a7c3df = (local15_11_md0d3cc2eb0a7c3df.x + local14_10_md0d3cc2eb0a7c3df.x) / 2.0;
            double local18_15_md0d3cc2eb0a7c3df = (local15_11_md0d3cc2eb0a7c3df.z + local14_10_md0d3cc2eb0a7c3df.z) / 2.0;
            this.setDeltaMovement(local14_10_md0d3cc2eb0a7c3df.multiply(0.2, 1.0, 0.2));
            this.push(local16_14_md0d3cc2eb0a7c3df - arg1_md0d3cc2eb0a7c3df, 0.0, local18_15_md0d3cc2eb0a7c3df - arg2_md0d3cc2eb0a7c3df);
            arg0_md0d3cc2eb0a7c3df.setDeltaMovement(local15_11_md0d3cc2eb0a7c3df.multiply(0.2, 1.0, 0.2));
            arg0_md0d3cc2eb0a7c3df.push(local16_14_md0d3cc2eb0a7c3df + arg1_md0d3cc2eb0a7c3df, 0.0, local18_15_md0d3cc2eb0a7c3df + arg2_md0d3cc2eb0a7c3df);
         }
      }
   }

   public boolean isFirstTick() {
      return this.firstTick;
   }

   public boolean isFurnace() {
      return false;
   }

   @Override
   public boolean canCollideWith(Entity arg0_m466ca70713dc70dc) {
      return AbstractBoat.canVehicleCollide(this, arg0_m466ca70713dc70dc);
   }

   @Override
   public Vec3 getKnownMovement() {
      return this.behavior.getKnownMovement(super.getKnownMovement());
   }

   @Override
   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_m2dae45d4f377e638) {
      Direction local2_1_m2dae45d4f377e638 = this.getMotionDirection();
      if (local2_1_m2dae45d4f377e638.getAxis() == Direction.Axis.Y) {
         return super.getDismountLocationForPassenger(arg0_m2dae45d4f377e638);
      }

      int[][] local3_3_m2dae45d4f377e638 = DismountHelper.offsetsForDirection(local2_1_m2dae45d4f377e638);
      BlockPos local4_4_m2dae45d4f377e638 = this.blockPosition();
      BlockPos.MutableBlockPos local5_5_m2dae45d4f377e638 = new BlockPos.MutableBlockPos();
      ImmutableList<Pose> local6_6_m2dae45d4f377e638 = arg0_m2dae45d4f377e638.getDismountPoses();

      for (Pose local8_8_m2dae45d4f377e638 : local6_6_m2dae45d4f377e638) {
         EntityDimensions local9_9_m2dae45d4f377e638 = arg0_m2dae45d4f377e638.getDimensions(local8_8_m2dae45d4f377e638);
         float local10_10_m2dae45d4f377e638 = Math.min(local9_9_m2dae45d4f377e638.width(), 1.0F) / 2.0F;

         for (int local12_12_m2dae45d4f377e638 : POSE_DISMOUNT_HEIGHTS.get(local8_8_m2dae45d4f377e638)) {
            for (int[] local16_14_m2dae45d4f377e638 : local3_3_m2dae45d4f377e638) {
               local5_5_m2dae45d4f377e638.set(
                  local4_4_m2dae45d4f377e638.getX() + local16_14_m2dae45d4f377e638[0],
                  local4_4_m2dae45d4f377e638.getY() + local12_12_m2dae45d4f377e638,
                  local4_4_m2dae45d4f377e638.getZ() + local16_14_m2dae45d4f377e638[1]
               );
               double local17_15_m2dae45d4f377e638 = this.level()
                  .getBlockFloorHeight(
                     DismountHelper.nonClimbableShape(this.level(), local5_5_m2dae45d4f377e638),
                     () -> DismountHelper.nonClimbableShape(this.level(), local5_5_m2dae45d4f377e638.below())
                  );
               if (DismountHelper.isBlockFloorValid(local17_15_m2dae45d4f377e638)) {
                  AABB local19_16_m2dae45d4f377e638 = new AABB(
                     -local10_10_m2dae45d4f377e638,
                     0.0,
                     -local10_10_m2dae45d4f377e638,
                     local10_10_m2dae45d4f377e638,
                     local9_9_m2dae45d4f377e638.height(),
                     local10_10_m2dae45d4f377e638
                  );
                  Vec3 local20_17_m2dae45d4f377e638 = Vec3.upFromBottomCenterOf(local5_5_m2dae45d4f377e638, local17_15_m2dae45d4f377e638);
                  if (DismountHelper.canDismountTo(this.level(), arg0_m2dae45d4f377e638, local19_16_m2dae45d4f377e638.move(local20_17_m2dae45d4f377e638))) {
                     arg0_m2dae45d4f377e638.setPose(local8_8_m2dae45d4f377e638);
                     return local20_17_m2dae45d4f377e638;
                  }
               }
            }
         }
      }

      double local7_22_m2dae45d4f377e638 = this.getBoundingBox().maxY;
      local5_5_m2dae45d4f377e638.set(local4_4_m2dae45d4f377e638.getX(), local7_22_m2dae45d4f377e638, local4_4_m2dae45d4f377e638.getZ());

      for (Pose local10_24_m2dae45d4f377e638 : local6_6_m2dae45d4f377e638) {
         double local11_25_m2dae45d4f377e638 = arg0_m2dae45d4f377e638.getDimensions(local10_24_m2dae45d4f377e638).height();
         int local13_26_m2dae45d4f377e638 = Mth.ceil(local7_22_m2dae45d4f377e638 - local5_5_m2dae45d4f377e638.getY() + local11_25_m2dae45d4f377e638);
         double local14_27_m2dae45d4f377e638 = DismountHelper.findCeilingFrom(
            local5_5_m2dae45d4f377e638,
            local13_26_m2dae45d4f377e638,
            arg0_mc95957712a4791a0 -> this.level().getBlockState(arg0_mc95957712a4791a0).getCollisionShape(this.level(), arg0_mc95957712a4791a0)
         );
         if (local7_22_m2dae45d4f377e638 + local11_25_m2dae45d4f377e638 <= local14_27_m2dae45d4f377e638) {
            arg0_m2dae45d4f377e638.setPose(local10_24_m2dae45d4f377e638);
            break;
         }
      }

      return super.getDismountLocationForPassenger(arg0_m2dae45d4f377e638);
   }

   @Override
   public void applyGravity() {
      super.applyGravity();
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_maedf6e58584e62ae, EntityDimensions arg1_maedf6e58584e62ae, float arg2_maedf6e58584e62ae) {
      boolean local4_4_maedf6e58584e62ae = arg0_maedf6e58584e62ae instanceof Villager || arg0_maedf6e58584e62ae instanceof WanderingTrader;
      return local4_4_maedf6e58584e62ae
         ? LOWERED_PASSENGER_ATTACHMENT
         : super.getPassengerAttachmentPoint(arg0_maedf6e58584e62ae, arg1_maedf6e58584e62ae, arg2_maedf6e58584e62ae);
   }

   public int getDefaultDisplayOffset() {
      return 6;
   }

   public static boolean useExperimentalMovement(Level arg0_m96cf47236dc4cba6) {
      return arg0_m96cf47236dc4cba6.enabledFeatures().contains(FeatureFlags.MINECART_IMPROVEMENTS);
   }

   @Override
   public float lerpTargetXRot() {
      return this.behavior.lerpTargetXRot();
   }

   public void setDisplayBlockState(BlockState arg0_ma9cb16db2ccbd5fb) {
      this.getEntityData().set(DATA_ID_DISPLAY_BLOCK, Block.getId(arg0_ma9cb16db2ccbd5fb));
      this.setCustomDisplay(true);
   }

   public void setOnRails(boolean arg0_m9fb41f1fefe94110) {
      this.onRails = arg0_m9fb41f1fefe94110;
   }

   public void setCustomDisplay(boolean arg0_m537d91f229d3fcc2) {
      this.getEntityData().set(DATA_ID_CUSTOM_DISPLAY, arg0_m537d91f229d3fcc2);
   }

   public int getDisplayOffset() {
      return !this.hasCustomDisplay() ? this.getDefaultDisplayOffset() : this.getEntityData().get(DATA_ID_DISPLAY_OFFSET);
   }

   @Override
   public boolean updateInWaterStateAndDoFluidPushing() {
      return super.updateInWaterStateAndDoFluidPushing();
   }

   public boolean hasCustomDisplay() {
      return this.getEntityData().get(DATA_ID_CUSTOM_DISPLAY);
   }

   protected void comeOffTrack(ServerLevel arg0_m2edf4e2d547525b0) {
      double local2_1_m2edf4e2d547525b0 = this.getMaxSpeed(arg0_m2edf4e2d547525b0);
      Vec3 local4_2_m2edf4e2d547525b0 = this.getDeltaMovement();
      this.setDeltaMovement(
         Mth.clamp(local4_2_m2edf4e2d547525b0.x, -local2_1_m2edf4e2d547525b0, local2_1_m2edf4e2d547525b0),
         local4_2_m2edf4e2d547525b0.y,
         Mth.clamp(local4_2_m2edf4e2d547525b0.z, -local2_1_m2edf4e2d547525b0, local2_1_m2edf4e2d547525b0)
      );
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
      }

      this.move(MoverType.SELF, this.getDeltaMovement());
      if (!this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.95));
      }
   }

   protected AbstractMinecart(
      EntityType<?> arg0_mc2804cabdc583149,
      Level arg1_mc2804cabdc583149,
      double arg2_mc2804cabdc583149,
      double arg3_mc2804cabdc583149,
      double arg4_mc2804cabdc583149
   ) {
      this(arg0_mc2804cabdc583149, arg1_mc2804cabdc583149);
      this.setInitialPos(arg2_mc2804cabdc583149, arg3_mc2804cabdc583149, arg4_mc2804cabdc583149);
   }

   @Override
   public void lerpPositionAndRotationStep(
      int arg0_m1562de33a77437d4,
      double arg1_m1562de33a77437d4,
      double arg2_m1562de33a77437d4,
      double arg3_m1562de33a77437d4,
      double arg4_m1562de33a77437d4,
      double arg5_m1562de33a77437d4
   ) {
      super.lerpPositionAndRotationStep(
         arg0_m1562de33a77437d4, arg1_m1562de33a77437d4, arg2_m1562de33a77437d4, arg3_m1562de33a77437d4, arg4_m1562de33a77437d4, arg5_m1562de33a77437d4
      );
   }

   @Override
   public Vec3 getRelativePortalPosition(Direction.Axis arg0_mb772dec016ef33e6, BlockUtil.FoundRectangle arg1_mb772dec016ef33e6) {
      return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(arg0_mb772dec016ef33e6, arg1_mb772dec016ef33e6));
   }

   protected AbstractMinecart(EntityType<?> arg0_ma0f77ee56f42f232, Level arg1_ma0f77ee56f42f232) {
      super(arg0_ma0f77ee56f42f232, arg1_ma0f77ee56f42f232);
      this.blocksBuilding = true;
      if (useExperimentalMovement(arg1_ma0f77ee56f42f232)) {
         this.behavior = new NewMinecartBehavior(this);
      } else {
         this.behavior = new OldMinecartBehavior(this);
      }
   }

   @Override
   public Direction getMotionDirection() {
      return this.behavior.getMotionDirection();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mbb409dec6f367ffd) {
      super.defineSynchedData(arg0_mbb409dec6f367ffd);
      arg0_mbb409dec6f367ffd.define(DATA_ID_DISPLAY_BLOCK, Block.getId(Blocks.AIR.defaultBlockState()));
      arg0_mbb409dec6f367ffd.define(DATA_ID_DISPLAY_OFFSET, 6);
      arg0_mbb409dec6f367ffd.define(DATA_ID_CUSTOM_DISPLAY, false);
   }

   @Nullable
   public static <T extends AbstractMinecart> T createMinecart(
      Level arg0_mc9441a99621b8c30,
      double arg1_mc9441a99621b8c30,
      double arg2_mc9441a99621b8c30,
      double arg3_mc9441a99621b8c30,
      EntityType<T> arg4_mc9441a99621b8c30,
      EntitySpawnReason arg5_mc9441a99621b8c30,
      ItemStack arg6_mc9441a99621b8c30,
      @Nullable Player arg7_mc9441a99621b8c30
   ) {
      T local11_1_mc9441a99621b8c30 = (T)arg4_mc9441a99621b8c30.create(arg0_mc9441a99621b8c30, arg5_mc9441a99621b8c30);
      if (local11_1_mc9441a99621b8c30 != null) {
         local11_1_mc9441a99621b8c30.setInitialPos(arg1_mc9441a99621b8c30, arg2_mc9441a99621b8c30, arg3_mc9441a99621b8c30);
         EntityType.createDefaultStackConfig(arg0_mc9441a99621b8c30, arg6_mc9441a99621b8c30, arg7_mc9441a99621b8c30).accept(local11_1_mc9441a99621b8c30);
         if (local11_1_mc9441a99621b8c30.getBehavior() instanceof NewMinecartBehavior local12_2_mc9441a99621b8c30) {
            BlockPos local13_3_mc9441a99621b8c30 = local11_1_mc9441a99621b8c30.getCurrentBlockPosOrRailBelow();
            BlockState local14_4_mc9441a99621b8c30 = arg0_mc9441a99621b8c30.getBlockState(local13_3_mc9441a99621b8c30);
            local12_2_mc9441a99621b8c30.adjustToRails(local13_3_mc9441a99621b8c30, local14_4_mc9441a99621b8c30, true);
         }
      }

      return local11_1_mc9441a99621b8c30;
   }

   protected double getMaxSpeed(ServerLevel arg0_mc0295dbe5b82d385) {
      return this.behavior.getMaxSpeed(arg0_mc0295dbe5b82d385);
   }

   public Vec3 getRedstoneDirection(BlockPos arg0_m072db81f51f5cf7e) {
      BlockState local2_1_m072db81f51f5cf7e = this.level().getBlockState(arg0_m072db81f51f5cf7e);
      if (local2_1_m072db81f51f5cf7e.is(Blocks.POWERED_RAIL) && local2_1_m072db81f51f5cf7e.getValue(PoweredRailBlock.POWERED)) {
         RailShape local3_2_m072db81f51f5cf7e = local2_1_m072db81f51f5cf7e.getValue(((BaseRailBlock)local2_1_m072db81f51f5cf7e.getBlock()).getShapeProperty());
         if (local3_2_m072db81f51f5cf7e == RailShape.EAST_WEST) {
            if (this.isRedstoneConductor(arg0_m072db81f51f5cf7e.west())) {
               return new Vec3(1.0, 0.0, 0.0);
            }

            if (this.isRedstoneConductor(arg0_m072db81f51f5cf7e.east())) {
               return new Vec3(-1.0, 0.0, 0.0);
            }
         } else if (local3_2_m072db81f51f5cf7e == RailShape.NORTH_SOUTH) {
            if (this.isRedstoneConductor(arg0_m072db81f51f5cf7e.north())) {
               return new Vec3(0.0, 0.0, 1.0);
            }

            if (this.isRedstoneConductor(arg0_m072db81f51f5cf7e.south())) {
               return new Vec3(0.0, 0.0, -1.0);
            }
         }

         return Vec3.ZERO;
      } else {
         return Vec3.ZERO;
      }
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   public void reapplyPosition() {
      super.reapplyPosition();
   }

   public void activateMinecart(int arg0_m4fee906e8ecb3b60, int arg1_m4fee906e8ecb3b60, int arg2_m4fee906e8ecb3b60, boolean arg3_m4fee906e8ecb3b60) {
   }

   @Override
   public void cancelLerp() {
      this.behavior.cancelLerp();
   }

   @Override
   public void applyEffectsFromBlocks() {
      if (!useExperimentalMovement(this.level())) {
         this.applyEffectsFromBlocks(this.position(), this.position());
      } else {
         super.applyEffectsFromBlocks();
      }
   }

   @Override
   public void lerpTo(
      double arg0_mfb1cab9bcecb5f2d,
      double arg1_mfb1cab9bcecb5f2d,
      double arg2_mfb1cab9bcecb5f2d,
      float arg3_mfb1cab9bcecb5f2d,
      float arg4_mfb1cab9bcecb5f2d,
      int arg5_mfb1cab9bcecb5f2d
   ) {
      this.behavior
         .lerpTo(arg0_mfb1cab9bcecb5f2d, arg1_mfb1cab9bcecb5f2d, arg2_mfb1cab9bcecb5f2d, arg3_mfb1cab9bcecb5f2d, arg4_mfb1cab9bcecb5f2d, arg5_mfb1cab9bcecb5f2d);
   }

   @Override
   public void animateHurt(float arg0_m23b6630462230bd0) {
      this.setHurtDir(-this.getHurtDir());
      this.setHurtTime(10);
      this.setDamage(this.getDamage() + this.getDamage() * 10.0F);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_ma4b8ad502f987358) {
      if (arg0_ma4b8ad502f987358.getBoolean("CustomDisplayTile")) {
         this.setDisplayBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), arg0_ma4b8ad502f987358.getCompound("DisplayState")));
         this.setDisplayOffset(arg0_ma4b8ad502f987358.getInt("DisplayOffset"));
      }

      this.flipped = arg0_ma4b8ad502f987358.getBoolean("FlippedRotation");
      this.firstTick = arg0_ma4b8ad502f987358.getBoolean("HasTicked");
   }

   public BlockPos getCurrentBlockPosOrRailBelow() {
      int local1_1_m42f52d38dcf73baa = Mth.floor(this.getX());
      int local2_2_m42f52d38dcf73baa = Mth.floor(this.getY());
      int local3_3_m42f52d38dcf73baa = Mth.floor(this.getZ());
      if (useExperimentalMovement(this.level())) {
         double local4_4_m42f52d38dcf73baa = this.getY() - 0.1 - 1.0E-5F;
         if (this.level()
            .getBlockState(BlockPos.containing(local1_1_m42f52d38dcf73baa, local4_4_m42f52d38dcf73baa, local3_3_m42f52d38dcf73baa))
            .is(BlockTags.RAILS)) {
            local2_2_m42f52d38dcf73baa = Mth.floor(local4_4_m42f52d38dcf73baa);
         }
      } else if (this.level()
         .getBlockState(new BlockPos(local1_1_m42f52d38dcf73baa, local2_2_m42f52d38dcf73baa - 1, local3_3_m42f52d38dcf73baa))
         .is(BlockTags.RAILS)) {
         local2_2_m42f52d38dcf73baa--;
      }

      return new BlockPos(local1_1_m42f52d38dcf73baa, local2_2_m42f52d38dcf73baa, local3_3_m42f52d38dcf73baa);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m78dba46983944267) {
      if (this.hasCustomDisplay()) {
         arg0_m78dba46983944267.putBoolean("CustomDisplayTile", true);
         arg0_m78dba46983944267.put("DisplayState", NbtUtils.writeBlockState(this.getDisplayBlockState()));
         arg0_m78dba46983944267.putInt("DisplayOffset", this.getDisplayOffset());
      }

      arg0_m78dba46983944267.putBoolean("FlippedRotation", this.flipped);
      arg0_m78dba46983944267.putBoolean("HasTicked", this.firstTick);
   }

   public boolean isRedstoneConductor(BlockPos arg0_m923860b01b5bc199) {
      return this.level().getBlockState(arg0_m923860b01b5bc199).isRedstoneConductor(this.level(), arg0_m923860b01b5bc199);
   }

   public boolean isRideable() {
      return false;
   }

   @Override
   public double lerpTargetY() {
      return this.behavior.lerpTargetY();
   }

   protected Vec3 applyNaturalSlowdown(Vec3 arg0_m4f5cc5128d01f445) {
      double local2_1_m4f5cc5128d01f445 = this.behavior.getSlowdownFactor();
      Vec3 local4_2_m4f5cc5128d01f445 = arg0_m4f5cc5128d01f445.multiply(local2_1_m4f5cc5128d01f445, 0.0, local2_1_m4f5cc5128d01f445);
      if (this.isInWater()) {
         local4_2_m4f5cc5128d01f445 = local4_2_m4f5cc5128d01f445.scale(0.95F);
      }

      return local4_2_m4f5cc5128d01f445;
   }

   public void setInitialPos(double arg0_m3916c56881e5b27b, double arg1_m3916c56881e5b27b, double arg2_m3916c56881e5b27b) {
      this.setPos(arg0_m3916c56881e5b27b, arg1_m3916c56881e5b27b, arg2_m3916c56881e5b27b);
      this.xo = arg0_m3916c56881e5b27b;
      this.yo = arg1_m3916c56881e5b27b;
      this.zo = arg2_m3916c56881e5b27b;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   public void move(MoverType arg0_mdc9da4f2e5cb655a, Vec3 arg1_mdc9da4f2e5cb655a) {
      if (useExperimentalMovement(this.level())) {
         Vec3 local3_1_mdc9da4f2e5cb655a = this.position().add(arg1_mdc9da4f2e5cb655a);
         super.move(arg0_mdc9da4f2e5cb655a, arg1_mdc9da4f2e5cb655a);
         boolean local4_2_mdc9da4f2e5cb655a = this.behavior.pushAndPickupEntities();
         if (local4_2_mdc9da4f2e5cb655a) {
            super.move(arg0_mdc9da4f2e5cb655a, local3_1_mdc9da4f2e5cb655a.subtract(this.position()));
         }

         if (arg0_mdc9da4f2e5cb655a.equals(MoverType.PISTON)) {
            this.onRails = false;
         }
      } else {
         super.move(arg0_mdc9da4f2e5cb655a, arg1_mdc9da4f2e5cb655a);
         this.applyEffectsFromBlocks();
      }
   }

   @Override
   public abstract ItemStack getPickResult();
}
