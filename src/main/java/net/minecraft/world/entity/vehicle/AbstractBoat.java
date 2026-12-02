package net.minecraft.world.entity.vehicle;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractBoat extends VehicleEntity implements Leashable {
   private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_LEFT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_ID_PADDLE_RIGHT = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_ID_BUBBLE_TIME = SynchedEntityData.defineId(AbstractBoat.class, EntityDataSerializers.INT);
   public static final int PADDLE_LEFT = 0;
   public static final int PADDLE_RIGHT = 1;
   private static final int TIME_TO_EJECT = 60;
   private static final float PADDLE_SPEED = (float) (Math.PI / 8);
   public static final double PADDLE_SOUND_TIME = (float) (Math.PI / 4);
   public static final int BUBBLE_TIME = 60;
   private final float[] paddlePositions = new float[2];
   private float invFriction;
   private float outOfControlTicks;
   private float deltaRotation;
   private int lerpSteps;
   private double lerpX;
   private double lerpY;
   private double lerpZ;
   private double lerpYRot;
   private double lerpXRot;
   private boolean inputLeft;
   private boolean inputRight;
   private boolean inputUp;
   private boolean inputDown;
   private double waterLevel;
   private float landFriction;
   private AbstractBoat.Status status;
   private AbstractBoat.Status oldStatus;
   private double lastYd;
   private boolean isAboveBubbleColumn;
   private boolean bubbleColumnDirectionIsDown;
   private float bubbleMultiplier;
   private float bubbleAngle;
   private float bubbleAngleO;
   @Nullable
   private Leashable.LeashData leashData;
   private final Supplier<Item> dropItem;

   public boolean hasEnoughSpaceFor(Entity arg0_m8b99f49a997fb538) {
      return arg0_m8b99f49a997fb538.getBbWidth() < this.getBbWidth();
   }

   @Nullable
   private AbstractBoat.Status isUnderwater() {
      AABB local1_1_medb8720042e9641b = this.getBoundingBox();
      double local2_2_medb8720042e9641b = local1_1_medb8720042e9641b.maxY + 0.001;
      int local4_3_medb8720042e9641b = Mth.floor(local1_1_medb8720042e9641b.minX);
      int local5_4_medb8720042e9641b = Mth.ceil(local1_1_medb8720042e9641b.maxX);
      int local6_5_medb8720042e9641b = Mth.floor(local1_1_medb8720042e9641b.maxY);
      int local7_6_medb8720042e9641b = Mth.ceil(local2_2_medb8720042e9641b);
      int local8_7_medb8720042e9641b = Mth.floor(local1_1_medb8720042e9641b.minZ);
      int local9_8_medb8720042e9641b = Mth.ceil(local1_1_medb8720042e9641b.maxZ);
      boolean local10_9_medb8720042e9641b = false;
      BlockPos.MutableBlockPos local11_10_medb8720042e9641b = new BlockPos.MutableBlockPos();

      for (int local12_11_medb8720042e9641b = local4_3_medb8720042e9641b;
         local12_11_medb8720042e9641b < local5_4_medb8720042e9641b;
         local12_11_medb8720042e9641b++
      ) {
         for (int local13_12_medb8720042e9641b = local6_5_medb8720042e9641b;
            local13_12_medb8720042e9641b < local7_6_medb8720042e9641b;
            local13_12_medb8720042e9641b++
         ) {
            for (int local14_13_medb8720042e9641b = local8_7_medb8720042e9641b;
               local14_13_medb8720042e9641b < local9_8_medb8720042e9641b;
               local14_13_medb8720042e9641b++
            ) {
               local11_10_medb8720042e9641b.set(local12_11_medb8720042e9641b, local13_12_medb8720042e9641b, local14_13_medb8720042e9641b);
               FluidState local15_14_medb8720042e9641b = this.level().getFluidState(local11_10_medb8720042e9641b);
               if (local15_14_medb8720042e9641b.is(FluidTags.WATER)
                  && local2_2_medb8720042e9641b
                     < local11_10_medb8720042e9641b.getY() + local15_14_medb8720042e9641b.getHeight(this.level(), local11_10_medb8720042e9641b)) {
                  if (!local15_14_medb8720042e9641b.isSource()) {
                     return AbstractBoat.Status.UNDER_FLOWING_WATER;
                  }

                  local10_9_medb8720042e9641b = true;
               }
            }
         }
      }

      return local10_9_medb8720042e9641b ? AbstractBoat.Status.UNDER_WATER : null;
   }

   @Override
   public void setLeashData(@Nullable Leashable.LeashData arg0_mc9e1a9cb8271a7a2) {
      this.leashData = arg0_mc9e1a9cb8271a7a2;
   }

   public AbstractBoat(EntityType<? extends AbstractBoat> arg0_mdc6bf7b8424e2454, Level arg1_mdc6bf7b8424e2454, Supplier<Item> arg2_mdc6bf7b8424e2454) {
      super(arg0_mdc6bf7b8424e2454, arg1_mdc6bf7b8424e2454);
      this.dropItem = arg2_mdc6bf7b8424e2454;
      this.blocksBuilding = true;
   }

   public float getBubbleAngle(float arg0_m9bd679f3e1036e3f) {
      return Mth.lerp(arg0_m9bd679f3e1036e3f, this.bubbleAngleO, this.bubbleAngle);
   }

   public float getGroundFriction() {
      AABB local1_1_mfd8b295de4ba083a = this.getBoundingBox();
      AABB local2_2_mfd8b295de4ba083a = new AABB(
         local1_1_mfd8b295de4ba083a.minX,
         local1_1_mfd8b295de4ba083a.minY - 0.001,
         local1_1_mfd8b295de4ba083a.minZ,
         local1_1_mfd8b295de4ba083a.maxX,
         local1_1_mfd8b295de4ba083a.minY,
         local1_1_mfd8b295de4ba083a.maxZ
      );
      int local3_3_mfd8b295de4ba083a = Mth.floor(local2_2_mfd8b295de4ba083a.minX) - 1;
      int local4_4_mfd8b295de4ba083a = Mth.ceil(local2_2_mfd8b295de4ba083a.maxX) + 1;
      int local5_5_mfd8b295de4ba083a = Mth.floor(local2_2_mfd8b295de4ba083a.minY) - 1;
      int local6_6_mfd8b295de4ba083a = Mth.ceil(local2_2_mfd8b295de4ba083a.maxY) + 1;
      int local7_7_mfd8b295de4ba083a = Mth.floor(local2_2_mfd8b295de4ba083a.minZ) - 1;
      int local8_8_mfd8b295de4ba083a = Mth.ceil(local2_2_mfd8b295de4ba083a.maxZ) + 1;
      VoxelShape local9_9_mfd8b295de4ba083a = Shapes.create(local2_2_mfd8b295de4ba083a);
      float local10_10_mfd8b295de4ba083a = 0.0F;
      int local11_11_mfd8b295de4ba083a = 0;
      BlockPos.MutableBlockPos local12_12_mfd8b295de4ba083a = new BlockPos.MutableBlockPos();

      for (int local13_13_mfd8b295de4ba083a = local3_3_mfd8b295de4ba083a;
         local13_13_mfd8b295de4ba083a < local4_4_mfd8b295de4ba083a;
         local13_13_mfd8b295de4ba083a++
      ) {
         for (int local14_14_mfd8b295de4ba083a = local7_7_mfd8b295de4ba083a;
            local14_14_mfd8b295de4ba083a < local8_8_mfd8b295de4ba083a;
            local14_14_mfd8b295de4ba083a++
         ) {
            int local15_19_mfd8b295de4ba083a = (
                  local13_13_mfd8b295de4ba083a != local3_3_mfd8b295de4ba083a && local13_13_mfd8b295de4ba083a != local4_4_mfd8b295de4ba083a - 1 ? 0 : 1
               )
               + (local14_14_mfd8b295de4ba083a != local7_7_mfd8b295de4ba083a && local14_14_mfd8b295de4ba083a != local8_8_mfd8b295de4ba083a - 1 ? 0 : 1);
            if (local15_19_mfd8b295de4ba083a != 2) {
               for (int local16_20_mfd8b295de4ba083a = local5_5_mfd8b295de4ba083a;
                  local16_20_mfd8b295de4ba083a < local6_6_mfd8b295de4ba083a;
                  local16_20_mfd8b295de4ba083a++
               ) {
                  if (local15_19_mfd8b295de4ba083a <= 0
                     || local16_20_mfd8b295de4ba083a != local5_5_mfd8b295de4ba083a && local16_20_mfd8b295de4ba083a != local6_6_mfd8b295de4ba083a - 1) {
                     local12_12_mfd8b295de4ba083a.set(local13_13_mfd8b295de4ba083a, local16_20_mfd8b295de4ba083a, local14_14_mfd8b295de4ba083a);
                     BlockState local17_22_mfd8b295de4ba083a = this.level().getBlockState(local12_12_mfd8b295de4ba083a);
                     if (!(local17_22_mfd8b295de4ba083a.getBlock() instanceof WaterlilyBlock)
                        && Shapes.joinIsNotEmpty(
                           local17_22_mfd8b295de4ba083a.getCollisionShape(this.level(), local12_12_mfd8b295de4ba083a)
                              .move(local13_13_mfd8b295de4ba083a, local16_20_mfd8b295de4ba083a, local14_14_mfd8b295de4ba083a),
                           local9_9_mfd8b295de4ba083a,
                           BooleanOp.AND
                        )) {
                        local10_10_mfd8b295de4ba083a += local17_22_mfd8b295de4ba083a.getBlock().getFriction();
                        local11_11_mfd8b295de4ba083a++;
                     }
                  }
               }
            }
         }
      }

      return local10_10_mfd8b295de4ba083a / local11_11_mfd8b295de4ba083a;
   }

   private void tickLerp() {
      if (this.lerpSteps > 0) {
         this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
         this.lerpSteps--;
      }
   }

   @Override
   public void tick() {
      this.oldStatus = this.status;
      this.status = this.getStatus();
      if (this.status != AbstractBoat.Status.UNDER_WATER && this.status != AbstractBoat.Status.UNDER_FLOWING_WATER) {
         this.outOfControlTicks = 0.0F;
      } else {
         this.outOfControlTicks++;
      }

      if (!this.level().isClientSide && this.outOfControlTicks >= 60.0F) {
         this.ejectPassengers();
      }

      if (this.getHurtTime() > 0) {
         this.setHurtTime(this.getHurtTime() - 1);
      }

      if (this.getDamage() > 0.0F) {
         this.setDamage(this.getDamage() - 1.0F);
      }

      super.tick();
      this.tickLerp();
      if (this.isControlledByLocalInstance()) {
         if (!(this.getFirstPassenger() instanceof Player)) {
            this.setPaddleState(false, false);
         }

         this.floatBoat();
         if (this.level().isClientSide) {
            this.controlBoat();
            this.level().sendPacketToServer(new ServerboundPaddleBoatPacket(this.getPaddleState(0), this.getPaddleState(1)));
         }

         this.move(MoverType.SELF, this.getDeltaMovement());
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }

      this.applyEffectsFromBlocks();
      this.applyEffectsFromBlocks();
      this.tickBubbleColumn();

      for (int local1_10_m1a27495a9c149de4 = 0; local1_10_m1a27495a9c149de4 <= 1; local1_10_m1a27495a9c149de4++) {
         if (this.getPaddleState(local1_10_m1a27495a9c149de4)) {
            if (!this.isSilent()
               && this.paddlePositions[local1_10_m1a27495a9c149de4] % (float) (Math.PI * 2) <= (float) (Math.PI / 4)
               && (this.paddlePositions[local1_10_m1a27495a9c149de4] + (float) (Math.PI / 8)) % (float) (Math.PI * 2) >= (float) (Math.PI / 4)) {
               SoundEvent local2_11_m1a27495a9c149de4 = this.getPaddleSound();
               if (local2_11_m1a27495a9c149de4 != null) {
                  Vec3 local3_12_m1a27495a9c149de4 = this.getViewVector(1.0F);
                  double local4_15_m1a27495a9c149de4 = local1_10_m1a27495a9c149de4 == 1 ? -local3_12_m1a27495a9c149de4.z : local3_12_m1a27495a9c149de4.z;
                  double local6_18_m1a27495a9c149de4 = local1_10_m1a27495a9c149de4 == 1 ? local3_12_m1a27495a9c149de4.x : -local3_12_m1a27495a9c149de4.x;
                  this.level()
                     .playSound(
                        null,
                        this.getX() + local4_15_m1a27495a9c149de4,
                        this.getY(),
                        this.getZ() + local6_18_m1a27495a9c149de4,
                        local2_11_m1a27495a9c149de4,
                        this.getSoundSource(),
                        1.0F,
                        0.8F + 0.4F * this.random.nextFloat()
                     );
               }
            }

            this.paddlePositions[local1_10_m1a27495a9c149de4] = this.paddlePositions[local1_10_m1a27495a9c149de4] + (float) (Math.PI / 8);
         } else {
            this.paddlePositions[local1_10_m1a27495a9c149de4] = 0.0F;
         }
      }

      List<Entity> local1_23_m1a27495a9c149de4 = this.level()
         .getEntities(this, this.getBoundingBox().inflate(0.2F, -0.01F, 0.2F), EntitySelector.pushableBy(this));
      if (!local1_23_m1a27495a9c149de4.isEmpty()) {
         boolean local2_26_m1a27495a9c149de4 = !this.level().isClientSide && !(this.getControllingPassenger() instanceof Player);

         for (Entity local4_28_m1a27495a9c149de4 : local1_23_m1a27495a9c149de4) {
            if (!local4_28_m1a27495a9c149de4.hasPassenger(this)) {
               if (local2_26_m1a27495a9c149de4
                  && this.getPassengers().size() < this.getMaxPassengers()
                  && !local4_28_m1a27495a9c149de4.isPassenger()
                  && this.hasEnoughSpaceFor(local4_28_m1a27495a9c149de4)
                  && local4_28_m1a27495a9c149de4 instanceof LivingEntity
                  && !(local4_28_m1a27495a9c149de4 instanceof WaterAnimal)
                  && !(local4_28_m1a27495a9c149de4 instanceof Player)
                  && !(local4_28_m1a27495a9c149de4 instanceof Creaking)) {
                  local4_28_m1a27495a9c149de4.startRiding(this);
               } else {
                  this.push(local4_28_m1a27495a9c149de4);
               }
            }
         }
      }
   }

   @Override
   public void elasticRangeLeashBehaviour(Entity arg0_m0b1fec6a57b8e2d3, float arg1_m0b1fec6a57b8e2d3) {
      Vec3 local3_1_m0b1fec6a57b8e2d3 = arg0_m0b1fec6a57b8e2d3.position().subtract(this.position()).normalize().scale(arg1_m0b1fec6a57b8e2d3 - 6.0);
      Vec3 local4_2_m0b1fec6a57b8e2d3 = this.getDeltaMovement();
      boolean local5_5_m0b1fec6a57b8e2d3 = local4_2_m0b1fec6a57b8e2d3.dot(local3_1_m0b1fec6a57b8e2d3) > 0.0;
      this.setDeltaMovement(local4_2_m0b1fec6a57b8e2d3.add(local3_1_m0b1fec6a57b8e2d3.scale(local5_5_m0b1fec6a57b8e2d3 ? 0.15F : 0.2F)));
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_mcb65a9274050c952) {
      this.readLeashData(arg0_mcb65a9274050c952);
   }

   @Override
   public float lerpTargetYRot() {
      return this.lerpSteps > 0 ? (float)this.lerpYRot : this.getYRot();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mfc13de93c101f8fe) {
      super.defineSynchedData(arg0_mfc13de93c101f8fe);
      arg0_mfc13de93c101f8fe.define(DATA_ID_PADDLE_LEFT, false);
      arg0_mfc13de93c101f8fe.define(DATA_ID_PADDLE_RIGHT, false);
      arg0_mfc13de93c101f8fe.define(DATA_ID_BUBBLE_TIME, 0);
   }

   @Override
   protected void checkFallDamage(
      double arg0_ma99d168a49831f79, boolean arg1_ma99d168a49831f79, BlockState arg2_ma99d168a49831f79, BlockPos arg3_ma99d168a49831f79
   ) {
      this.lastYd = this.getDeltaMovement().y;
      if (!this.isPassenger()) {
         if (arg1_ma99d168a49831f79) {
            this.resetFallDistance();
         } else if (!this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER) && arg0_ma99d168a49831f79 < 0.0) {
            this.fallDistance -= (float)arg0_ma99d168a49831f79;
         }
      }
   }

   protected float getSinglePassengerXOffset() {
      return 0.0F;
   }

   private void floatBoat() {
      double local1_1_maa49edeaa28d48ef = -this.getGravity();
      double local3_2_maa49edeaa28d48ef = 0.0;
      this.invFriction = 0.05F;
      if (this.oldStatus == AbstractBoat.Status.IN_AIR && this.status != AbstractBoat.Status.IN_AIR && this.status != AbstractBoat.Status.ON_LAND) {
         this.waterLevel = this.getY(1.0);
         double local5_3_maa49edeaa28d48ef = this.getWaterLevelAbove() - this.getBbHeight() + 0.101;
         if (this.level().noCollision(this, this.getBoundingBox().move(0.0, local5_3_maa49edeaa28d48ef - this.getY(), 0.0))) {
            this.setPos(this.getX(), local5_3_maa49edeaa28d48ef, this.getZ());
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            this.lastYd = 0.0;
         }

         this.status = AbstractBoat.Status.IN_WATER;
      } else {
         if (this.status == AbstractBoat.Status.IN_WATER) {
            local3_2_maa49edeaa28d48ef = (this.waterLevel - this.getY()) / this.getBbHeight();
            this.invFriction = 0.9F;
         } else if (this.status == AbstractBoat.Status.UNDER_FLOWING_WATER) {
            local1_1_maa49edeaa28d48ef = -7.0E-4;
            this.invFriction = 0.9F;
         } else if (this.status == AbstractBoat.Status.UNDER_WATER) {
            local3_2_maa49edeaa28d48ef = 0.01F;
            this.invFriction = 0.45F;
         } else if (this.status == AbstractBoat.Status.IN_AIR) {
            this.invFriction = 0.9F;
         } else if (this.status == AbstractBoat.Status.ON_LAND) {
            this.invFriction = this.landFriction;
            if (this.getControllingPassenger() instanceof Player) {
               this.landFriction /= 2.0F;
            }
         }

         Vec3 local5_12_maa49edeaa28d48ef = this.getDeltaMovement();
         this.setDeltaMovement(
            local5_12_maa49edeaa28d48ef.x * this.invFriction,
            local5_12_maa49edeaa28d48ef.y + local1_1_maa49edeaa28d48ef,
            local5_12_maa49edeaa28d48ef.z * this.invFriction
         );
         this.deltaRotation = this.deltaRotation * this.invFriction;
         if (local3_2_maa49edeaa28d48ef > 0.0) {
            Vec3 local6_13_maa49edeaa28d48ef = this.getDeltaMovement();
            this.setDeltaMovement(
               local6_13_maa49edeaa28d48ef.x,
               (local6_13_maa49edeaa28d48ef.y + local3_2_maa49edeaa28d48ef * (this.getDefaultGravity() / 0.65)) * 0.75,
               local6_13_maa49edeaa28d48ef.z
            );
         }
      }
   }

   @Nullable
   @Override
   public LivingEntity getControllingPassenger() {
      return this.getFirstPassenger() instanceof LivingEntity local1_1_m0a3ba9a74b2e2316 ? local1_1_m0a3ba9a74b2e2316 : super.getControllingPassenger();
   }

   protected void clampRotation(Entity arg0_m4094632141b57129) {
      arg0_m4094632141b57129.setYBodyRot(this.getYRot());
      float local2_1_m4094632141b57129 = Mth.wrapDegrees(arg0_m4094632141b57129.getYRot() - this.getYRot());
      float local3_2_m4094632141b57129 = Mth.clamp(local2_1_m4094632141b57129, -105.0F, 105.0F);
      arg0_m4094632141b57129.yRotO += local3_2_m4094632141b57129 - local2_1_m4094632141b57129;
      arg0_m4094632141b57129.setYRot(arg0_m4094632141b57129.getYRot() + local3_2_m4094632141b57129 - local2_1_m4094632141b57129);
      arg0_m4094632141b57129.setYHeadRot(arg0_m4094632141b57129.getYRot());
   }

   protected int getMaxPassengers() {
      return 2;
   }

   @Override
   public void push(Entity arg0_mc4d234a85a3eac18) {
      if (arg0_mc4d234a85a3eac18 instanceof AbstractBoat) {
         if (arg0_mc4d234a85a3eac18.getBoundingBox().minY < this.getBoundingBox().maxY) {
            super.push(arg0_mc4d234a85a3eac18);
         }
      } else if (arg0_mc4d234a85a3eac18.getBoundingBox().minY <= this.getBoundingBox().minY) {
         super.push(arg0_mc4d234a85a3eac18);
      }
   }

   @Override
   public void onPassengerTurned(Entity arg0_m796a2a1fec5beb1d) {
      this.clampRotation(arg0_m796a2a1fec5beb1d);
   }

   @Override
   public void animateHurt(float arg0_m356d18fd71dd2a11) {
      this.setHurtDir(-this.getHurtDir());
      this.setHurtTime(10);
      this.setDamage(this.getDamage() * 11.0F);
   }

   public float getWaterLevelAbove() {
      AABB local1_1_m3cadf050d0d6b61d = this.getBoundingBox();
      int local2_2_m3cadf050d0d6b61d = Mth.floor(local1_1_m3cadf050d0d6b61d.minX);
      int local3_3_m3cadf050d0d6b61d = Mth.ceil(local1_1_m3cadf050d0d6b61d.maxX);
      int local4_4_m3cadf050d0d6b61d = Mth.floor(local1_1_m3cadf050d0d6b61d.maxY);
      int local5_5_m3cadf050d0d6b61d = Mth.ceil(local1_1_m3cadf050d0d6b61d.maxY - this.lastYd);
      int local6_6_m3cadf050d0d6b61d = Mth.floor(local1_1_m3cadf050d0d6b61d.minZ);
      int local7_7_m3cadf050d0d6b61d = Mth.ceil(local1_1_m3cadf050d0d6b61d.maxZ);
      BlockPos.MutableBlockPos local8_8_m3cadf050d0d6b61d = new BlockPos.MutableBlockPos();

      label39:
      for (int local9_9_m3cadf050d0d6b61d = local4_4_m3cadf050d0d6b61d; local9_9_m3cadf050d0d6b61d < local5_5_m3cadf050d0d6b61d; local9_9_m3cadf050d0d6b61d++) {
         float local10_10_m3cadf050d0d6b61d = 0.0F;

         for (int local11_11_m3cadf050d0d6b61d = local2_2_m3cadf050d0d6b61d;
            local11_11_m3cadf050d0d6b61d < local3_3_m3cadf050d0d6b61d;
            local11_11_m3cadf050d0d6b61d++
         ) {
            for (int local12_12_m3cadf050d0d6b61d = local6_6_m3cadf050d0d6b61d;
               local12_12_m3cadf050d0d6b61d < local7_7_m3cadf050d0d6b61d;
               local12_12_m3cadf050d0d6b61d++
            ) {
               local8_8_m3cadf050d0d6b61d.set(local11_11_m3cadf050d0d6b61d, local9_9_m3cadf050d0d6b61d, local12_12_m3cadf050d0d6b61d);
               FluidState local13_13_m3cadf050d0d6b61d = this.level().getFluidState(local8_8_m3cadf050d0d6b61d);
               if (local13_13_m3cadf050d0d6b61d.is(FluidTags.WATER)) {
                  local10_10_m3cadf050d0d6b61d = Math.max(
                     local10_10_m3cadf050d0d6b61d, local13_13_m3cadf050d0d6b61d.getHeight(this.level(), local8_8_m3cadf050d0d6b61d)
                  );
               }

               if (local10_10_m3cadf050d0d6b61d >= 1.0F) {
                  continue label39;
               }
            }
         }

         if (local10_10_m3cadf050d0d6b61d < 1.0F) {
            return local8_8_m3cadf050d0d6b61d.getY() + local10_10_m3cadf050d0d6b61d;
         }
      }

      return local5_5_m3cadf050d0d6b61d + 1;
   }

   @Override
   public void cancelLerp() {
      this.lerpSteps = 0;
   }

   private AbstractBoat.Status getStatus() {
      AbstractBoat.Status local1_1_m139262543a7578e1 = this.isUnderwater();
      if (local1_1_m139262543a7578e1 != null) {
         this.waterLevel = this.getBoundingBox().maxY;
         return local1_1_m139262543a7578e1;
      } else if (this.checkInWater()) {
         return AbstractBoat.Status.IN_WATER;
      } else {
         float local2_4_m139262543a7578e1 = this.getGroundFriction();
         if (local2_4_m139262543a7578e1 > 0.0F) {
            this.landFriction = local2_4_m139262543a7578e1;
            return AbstractBoat.Status.ON_LAND;
         } else {
            return AbstractBoat.Status.IN_AIR;
         }
      }
   }

   public static boolean canVehicleCollide(Entity arg0_m6b480d043929947a, Entity arg1_m6b480d043929947a) {
      return (arg1_m6b480d043929947a.canBeCollidedWith() || arg1_m6b480d043929947a.isPushable())
         && !arg0_m6b480d043929947a.isPassengerOfSameVehicle(arg1_m6b480d043929947a);
   }

   @Override
   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_m42a7ff1a36f6fca6) {
      Vec3 local2_1_m42a7ff1a36f6fca6 = getCollisionHorizontalEscapeVector(
         this.getBbWidth() * Mth.SQRT_OF_TWO, arg0_m42a7ff1a36f6fca6.getBbWidth(), arg0_m42a7ff1a36f6fca6.getYRot()
      );
      double local3_2_m42a7ff1a36f6fca6 = this.getX() + local2_1_m42a7ff1a36f6fca6.x;
      double local5_3_m42a7ff1a36f6fca6 = this.getZ() + local2_1_m42a7ff1a36f6fca6.z;
      BlockPos local7_4_m42a7ff1a36f6fca6 = BlockPos.containing(local3_2_m42a7ff1a36f6fca6, this.getBoundingBox().maxY, local5_3_m42a7ff1a36f6fca6);
      BlockPos local8_5_m42a7ff1a36f6fca6 = local7_4_m42a7ff1a36f6fca6.below();
      if (!this.level().isWaterAt(local8_5_m42a7ff1a36f6fca6)) {
         List<Vec3> local9_6_m42a7ff1a36f6fca6 = Lists.newArrayList();
         double local10_7_m42a7ff1a36f6fca6 = this.level().getBlockFloorHeight(local7_4_m42a7ff1a36f6fca6);
         if (DismountHelper.isBlockFloorValid(local10_7_m42a7ff1a36f6fca6)) {
            local9_6_m42a7ff1a36f6fca6.add(
               new Vec3(local3_2_m42a7ff1a36f6fca6, local7_4_m42a7ff1a36f6fca6.getY() + local10_7_m42a7ff1a36f6fca6, local5_3_m42a7ff1a36f6fca6)
            );
         }

         double local12_9_m42a7ff1a36f6fca6 = this.level().getBlockFloorHeight(local8_5_m42a7ff1a36f6fca6);
         if (DismountHelper.isBlockFloorValid(local12_9_m42a7ff1a36f6fca6)) {
            local9_6_m42a7ff1a36f6fca6.add(
               new Vec3(local3_2_m42a7ff1a36f6fca6, local8_5_m42a7ff1a36f6fca6.getY() + local12_9_m42a7ff1a36f6fca6, local5_3_m42a7ff1a36f6fca6)
            );
         }

         for (Pose local15_12_m42a7ff1a36f6fca6 : arg0_m42a7ff1a36f6fca6.getDismountPoses()) {
            for (Vec3 local17_14_m42a7ff1a36f6fca6 : local9_6_m42a7ff1a36f6fca6) {
               if (DismountHelper.canDismountTo(this.level(), local17_14_m42a7ff1a36f6fca6, arg0_m42a7ff1a36f6fca6, local15_12_m42a7ff1a36f6fca6)) {
                  arg0_m42a7ff1a36f6fca6.setPose(local15_12_m42a7ff1a36f6fca6);
                  return local17_14_m42a7ff1a36f6fca6;
               }
            }
         }
      }

      return super.getDismountLocationForPassenger(arg0_m42a7ff1a36f6fca6);
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   private void controlBoat() {
      if (this.isVehicle()) {
         float local1_1_m3a9a708f1349c73a = 0.0F;
         if (this.inputLeft) {
            this.deltaRotation--;
         }

         if (this.inputRight) {
            this.deltaRotation++;
         }

         if (this.inputRight != this.inputLeft && !this.inputUp && !this.inputDown) {
            local1_1_m3a9a708f1349c73a += 0.005F;
         }

         this.setYRot(this.getYRot() + this.deltaRotation);
         if (this.inputUp) {
            local1_1_m3a9a708f1349c73a += 0.04F;
         }

         if (this.inputDown) {
            local1_1_m3a9a708f1349c73a -= 0.005F;
         }

         this.setDeltaMovement(
            this.getDeltaMovement()
               .add(
                  Mth.sin(-this.getYRot() * (float) (Math.PI / 180.0)) * local1_1_m3a9a708f1349c73a,
                  0.0,
                  Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)) * local1_1_m3a9a708f1349c73a
               )
         );
         this.setPaddleState(this.inputRight && !this.inputLeft || this.inputUp, this.inputLeft && !this.inputRight || this.inputUp);
      }
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.88F * this.getEyeHeight(), this.getBbWidth() * 0.64F);
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_mf4e4e9e4f97d4e18, EntityDimensions arg1_mf4e4e9e4f97d4e18, float arg2_mf4e4e9e4f97d4e18) {
      float local4_1_mf4e4e9e4f97d4e18 = this.getSinglePassengerXOffset();
      if (this.getPassengers().size() > 1) {
         int local5_2_mf4e4e9e4f97d4e18 = this.getPassengers().indexOf(arg0_mf4e4e9e4f97d4e18);
         if (local5_2_mf4e4e9e4f97d4e18 == 0) {
            local4_1_mf4e4e9e4f97d4e18 = 0.2F;
         } else {
            local4_1_mf4e4e9e4f97d4e18 = -0.6F;
         }

         if (arg0_mf4e4e9e4f97d4e18 instanceof Animal) {
            local4_1_mf4e4e9e4f97d4e18 += 0.2F;
         }
      }

      return new Vec3(0.0, this.rideHeight(arg1_mf4e4e9e4f97d4e18), local4_1_mf4e4e9e4f97d4e18).yRot(-this.getYRot() * (float) (Math.PI / 180.0));
   }

   public boolean getPaddleState(int arg0_m2a500be706ecad9b) {
      return this.entityData.get(arg0_m2a500be706ecad9b == 0 ? DATA_ID_PADDLE_LEFT : DATA_ID_PADDLE_RIGHT) && this.getControllingPassenger() != null;
   }

   @Override
   public InteractionResult interact(Player arg0_mc7ca6c3f4b24d967, InteractionHand arg1_mc7ca6c3f4b24d967) {
      InteractionResult local3_1_mc7ca6c3f4b24d967 = super.interact(arg0_mc7ca6c3f4b24d967, arg1_mc7ca6c3f4b24d967);
      return local3_1_mc7ca6c3f4b24d967 != InteractionResult.PASS
         ? local3_1_mc7ca6c3f4b24d967
         : (InteractionResult)(
            !arg0_mc7ca6c3f4b24d967.isSecondaryUseActive()
                  && this.outOfControlTicks < 60.0F
                  && (this.level().isClientSide || arg0_mc7ca6c3f4b24d967.startRiding(this))
               ? InteractionResult.SUCCESS
               : InteractionResult.PASS
         );
   }

   @Override
   public float lerpTargetXRot() {
      return this.lerpSteps > 0 ? (float)this.lerpXRot : this.getXRot();
   }

   @Override
   public double lerpTargetZ() {
      return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
   }

   private int getBubbleTime() {
      return this.entityData.get(DATA_ID_BUBBLE_TIME);
   }

   protected abstract double rideHeight(EntityDimensions var1);

   @Override
   protected void positionRider(Entity arg0_mdb5d7cf0c6417fc5, Entity.MoveFunction arg1_mdb5d7cf0c6417fc5) {
      super.positionRider(arg0_mdb5d7cf0c6417fc5, arg1_mdb5d7cf0c6417fc5);
      if (!arg0_mdb5d7cf0c6417fc5.getType().is(EntityTypeTags.CAN_TURN_IN_BOATS)) {
         arg0_mdb5d7cf0c6417fc5.setYRot(arg0_mdb5d7cf0c6417fc5.getYRot() + this.deltaRotation);
         arg0_mdb5d7cf0c6417fc5.setYHeadRot(arg0_mdb5d7cf0c6417fc5.getYHeadRot() + this.deltaRotation);
         this.clampRotation(arg0_mdb5d7cf0c6417fc5);
         if (arg0_mdb5d7cf0c6417fc5 instanceof Animal && this.getPassengers().size() == this.getMaxPassengers()) {
            int local3_3_mdb5d7cf0c6417fc5 = arg0_mdb5d7cf0c6417fc5.getId() % 2 == 0 ? 90 : 270;
            arg0_mdb5d7cf0c6417fc5.setYBodyRot(((Animal)arg0_mdb5d7cf0c6417fc5).yBodyRot + local3_3_mdb5d7cf0c6417fc5);
            arg0_mdb5d7cf0c6417fc5.setYHeadRot(arg0_mdb5d7cf0c6417fc5.getYHeadRot() + local3_3_mdb5d7cf0c6417fc5);
         }
      }
   }

   private void tickBubbleColumn() {
      if (this.level().isClientSide) {
         int local1_1_m401a17536b23481f = this.getBubbleTime();
         if (local1_1_m401a17536b23481f > 0) {
            this.bubbleMultiplier += 0.05F;
         } else {
            this.bubbleMultiplier -= 0.1F;
         }

         this.bubbleMultiplier = Mth.clamp(this.bubbleMultiplier, 0.0F, 1.0F);
         this.bubbleAngleO = this.bubbleAngle;
         this.bubbleAngle = 10.0F * (float)Math.sin(0.5F * (float)this.level().getGameTime()) * this.bubbleMultiplier;
      } else {
         if (!this.isAboveBubbleColumn) {
            this.setBubbleTime(0);
         }

         int local1_7_m401a17536b23481f = this.getBubbleTime();
         if (local1_7_m401a17536b23481f > 0) {
            this.setBubbleTime(--local1_7_m401a17536b23481f);
            int local2_8_m401a17536b23481f = 60 - local1_7_m401a17536b23481f - 1;
            if (local2_8_m401a17536b23481f > 0 && local1_7_m401a17536b23481f == 0) {
               this.setBubbleTime(0);
               Vec3 local3_9_m401a17536b23481f = this.getDeltaMovement();
               if (this.bubbleColumnDirectionIsDown) {
                  this.setDeltaMovement(local3_9_m401a17536b23481f.add(0.0, -0.7, 0.0));
                  this.ejectPassengers();
               } else {
                  this.setDeltaMovement(
                     local3_9_m401a17536b23481f.x,
                     this.hasPassenger(arg0_m830f9f8bb84dc96c -> arg0_m830f9f8bb84dc96c instanceof Player) ? 2.7 : 0.6,
                     local3_9_m401a17536b23481f.z
                  );
               }
            }

            this.isAboveBubbleColumn = false;
         }
      }
   }

   public void setInput(boolean arg0_mbdc1a424e485b67f, boolean arg1_mbdc1a424e485b67f, boolean arg2_mbdc1a424e485b67f, boolean arg3_mbdc1a424e485b67f) {
      this.inputLeft = arg0_mbdc1a424e485b67f;
      this.inputRight = arg1_mbdc1a424e485b67f;
      this.inputUp = arg2_mbdc1a424e485b67f;
      this.inputDown = arg3_mbdc1a424e485b67f;
   }

   @Override
   public Direction getMotionDirection() {
      return this.getDirection().getClockWise();
   }

   public float getRowingTime(int arg0_m571bf9ff61632733, float arg1_m571bf9ff61632733) {
      return this.getPaddleState(arg0_m571bf9ff61632733)
         ? Mth.clampedLerp(
            this.paddlePositions[arg0_m571bf9ff61632733] - (float) (Math.PI / 8), this.paddlePositions[arg0_m571bf9ff61632733], arg1_m571bf9ff61632733
         )
         : 0.0F;
   }

   @Override
   public void remove(Entity.RemovalReason arg0_mc16cd0cca75e7d9e) {
      if (!this.level().isClientSide && arg0_mc16cd0cca75e7d9e.shouldDestroy() && this.isLeashed()) {
         this.dropLeash();
      }

      super.remove(arg0_mc16cd0cca75e7d9e);
   }

   @Override
   public final ItemStack getPickResult() {
      return new ItemStack(this.dropItem.get());
   }

   @Override
   public boolean isPushable() {
      return true;
   }

   @Override
   protected final Item getDropItem() {
      return this.dropItem.get();
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m775449fde49500fa) {
      this.writeLeashData(arg0_m775449fde49500fa, this.leashData);
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_m695b03a2dd4588f7) {
      return this.getPassengers().size() < this.getMaxPassengers() && !this.isEyeInFluid(FluidTags.WATER);
   }

   public void setPaddleState(boolean arg0_m75cce94895974adf, boolean arg1_m75cce94895974adf) {
      this.entityData.set(DATA_ID_PADDLE_LEFT, arg0_m75cce94895974adf);
      this.entityData.set(DATA_ID_PADDLE_RIGHT, arg1_m75cce94895974adf);
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   public void lerpTo(
      double arg0_m93f44253040cbf5d,
      double arg1_m93f44253040cbf5d,
      double arg2_m93f44253040cbf5d,
      float arg3_m93f44253040cbf5d,
      float arg4_m93f44253040cbf5d,
      int arg5_m93f44253040cbf5d
   ) {
      this.lerpX = arg0_m93f44253040cbf5d;
      this.lerpY = arg1_m93f44253040cbf5d;
      this.lerpZ = arg2_m93f44253040cbf5d;
      this.lerpYRot = arg3_m93f44253040cbf5d;
      this.lerpXRot = arg4_m93f44253040cbf5d;
      this.lerpSteps = arg5_m93f44253040cbf5d;
   }

   @Override
   public Vec3 getRelativePortalPosition(Direction.Axis arg0_m81dda49f0968392d, BlockUtil.FoundRectangle arg1_m81dda49f0968392d) {
      return LivingEntity.resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(arg0_m81dda49f0968392d, arg1_m81dda49f0968392d));
   }

   @Override
   public boolean isUnderWater() {
      return this.status == AbstractBoat.Status.UNDER_WATER || this.status == AbstractBoat.Status.UNDER_FLOWING_WATER;
   }

   @Override
   public boolean canCollideWith(Entity arg0_m60c2cb58f5cedc1c) {
      return canVehicleCollide(this, arg0_m60c2cb58f5cedc1c);
   }

   public void setInitialPos(double arg0_mb517210af66a654d, double arg1_mb517210af66a654d, double arg2_mb517210af66a654d) {
      this.setPos(arg0_mb517210af66a654d, arg1_mb517210af66a654d, arg2_mb517210af66a654d);
      this.xo = arg0_mb517210af66a654d;
      this.yo = arg1_mb517210af66a654d;
      this.zo = arg2_mb517210af66a654d;
   }

   @Nullable
   protected SoundEvent getPaddleSound() {
      switch (this.getStatus()) {
         case IN_WATER:
         case UNDER_WATER:
         case UNDER_FLOWING_WATER:
            return SoundEvents.BOAT_PADDLE_WATER;
         case ON_LAND:
            return SoundEvents.BOAT_PADDLE_LAND;
         case IN_AIR:
         default:
            return null;
      }
   }

   @Override
   public void onAboveBubbleCol(boolean arg0_m7a9ddb2f0a22d28e) {
      if (!this.level().isClientSide) {
         this.isAboveBubbleColumn = true;
         this.bubbleColumnDirectionIsDown = arg0_m7a9ddb2f0a22d28e;
         if (this.getBubbleTime() == 0) {
            this.setBubbleTime(60);
         }
      }

      this.level()
         .addParticle(ParticleTypes.SPLASH, this.getX() + this.random.nextFloat(), this.getY() + 0.7, this.getZ() + this.random.nextFloat(), 0.0, 0.0, 0.0);
      if (this.random.nextInt(20) == 0) {
         this.level()
            .playLocalSound(
               this.getX(), this.getY(), this.getZ(), this.getSwimSplashSound(), this.getSoundSource(), 1.0F, 0.8F + 0.4F * this.random.nextFloat(), false
            );
         this.gameEvent(GameEvent.SPLASH, this.getControllingPassenger());
      }
   }

   @Override
   protected double getDefaultGravity() {
      return 0.04;
   }

   @Override
   public double lerpTargetY() {
      return this.lerpSteps > 0 ? this.lerpY : this.getY();
   }

   private boolean checkInWater() {
      AABB local1_1_m0fe9b07e49ad5eda = this.getBoundingBox();
      int local2_2_m0fe9b07e49ad5eda = Mth.floor(local1_1_m0fe9b07e49ad5eda.minX);
      int local3_3_m0fe9b07e49ad5eda = Mth.ceil(local1_1_m0fe9b07e49ad5eda.maxX);
      int local4_4_m0fe9b07e49ad5eda = Mth.floor(local1_1_m0fe9b07e49ad5eda.minY);
      int local5_5_m0fe9b07e49ad5eda = Mth.ceil(local1_1_m0fe9b07e49ad5eda.minY + 0.001);
      int local6_6_m0fe9b07e49ad5eda = Mth.floor(local1_1_m0fe9b07e49ad5eda.minZ);
      int local7_7_m0fe9b07e49ad5eda = Mth.ceil(local1_1_m0fe9b07e49ad5eda.maxZ);
      boolean local8_8_m0fe9b07e49ad5eda = false;
      this.waterLevel = -Double.MAX_VALUE;
      BlockPos.MutableBlockPos local9_9_m0fe9b07e49ad5eda = new BlockPos.MutableBlockPos();

      for (int local10_10_m0fe9b07e49ad5eda = local2_2_m0fe9b07e49ad5eda;
         local10_10_m0fe9b07e49ad5eda < local3_3_m0fe9b07e49ad5eda;
         local10_10_m0fe9b07e49ad5eda++
      ) {
         for (int local11_11_m0fe9b07e49ad5eda = local4_4_m0fe9b07e49ad5eda;
            local11_11_m0fe9b07e49ad5eda < local5_5_m0fe9b07e49ad5eda;
            local11_11_m0fe9b07e49ad5eda++
         ) {
            for (int local12_12_m0fe9b07e49ad5eda = local6_6_m0fe9b07e49ad5eda;
               local12_12_m0fe9b07e49ad5eda < local7_7_m0fe9b07e49ad5eda;
               local12_12_m0fe9b07e49ad5eda++
            ) {
               local9_9_m0fe9b07e49ad5eda.set(local10_10_m0fe9b07e49ad5eda, local11_11_m0fe9b07e49ad5eda, local12_12_m0fe9b07e49ad5eda);
               FluidState local13_13_m0fe9b07e49ad5eda = this.level().getFluidState(local9_9_m0fe9b07e49ad5eda);
               if (local13_13_m0fe9b07e49ad5eda.is(FluidTags.WATER)) {
                  float local14_14_m0fe9b07e49ad5eda = local11_11_m0fe9b07e49ad5eda
                     + local13_13_m0fe9b07e49ad5eda.getHeight(this.level(), local9_9_m0fe9b07e49ad5eda);
                  this.waterLevel = Math.max(local14_14_m0fe9b07e49ad5eda, this.waterLevel);
                  local8_8_m0fe9b07e49ad5eda |= local1_1_m0fe9b07e49ad5eda.minY < local14_14_m0fe9b07e49ad5eda;
               }
            }
         }
      }

      return local8_8_m0fe9b07e49ad5eda;
   }

   private void setBubbleTime(int arg0_m74daf4e4c65b644e) {
      this.entityData.set(DATA_ID_BUBBLE_TIME, arg0_m74daf4e4c65b644e);
   }

   @Override
   public double lerpTargetX() {
      return this.lerpSteps > 0 ? this.lerpX : this.getX();
   }

   @Nullable
   @Override
   public Leashable.LeashData getLeashData() {
      return this.leashData;
   }

   public enum Status {
      IN_WATER,
      UNDER_WATER,
      UNDER_FLOWING_WATER,
      ON_LAND,
      IN_AIR;
   }
}
