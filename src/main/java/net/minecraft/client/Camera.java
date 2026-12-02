package net.minecraft.client;

import britva.client.BritvaClient;
import britva.client.event.impl.CameraDistanceEvent;
import britva.client.event.impl.CameraSetupEvent;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.module.impl.utils.FreeLook;
import britva.client.util.math.MutableVec2;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.SnowEffectController;
import sg.AnimationMath;
import sg.ThirdPersonCameraDistance;
import sg.FpvDroneCameraController;

@OnlyIn(Dist.CLIENT)
public class Camera {
   private static final float DEFAULT_CAMERA_DISTANCE = 4.0F;
   private static final Vector3f FORWARDS = new Vector3f(0.0F, 0.0F, -1.0F);
   private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);
   private static final Vector3f LEFT = new Vector3f(-1.0F, 0.0F, 0.0F);
   private boolean initialized;
   private BlockGetter level;
   private Entity entity;
   private Vec3 position = Vec3.ZERO;
   private final BlockPos.MutableBlockPos blockPosition = new BlockPos.MutableBlockPos();
   private final Vector3f forwards = new Vector3f(FORWARDS);
   private final Vector3f up = new Vector3f(UP);
   private final Vector3f left = new Vector3f(LEFT);
   private float xRot;
   private float yRot;
   private final Quaternionf rotation = new Quaternionf();
   private boolean detached;
   private float eyeHeight;
   private float eyeHeightOld;
   private float partialTickTime;
   public static final float FOG_DISTANCE_SCALE = 0.083333336F;
   private final Animation cameraDistAnim = new Animation().setValue(0.0).setToValue(0.0);
   private CameraType lastCameraType = null;
   private float lastTargetDist = 4.0F;

   protected void move(float arg0_m463eb297e9d9e60c, float arg1_m463eb297e9d9e60c, float arg2_m463eb297e9d9e60c) {
      Vector3f local4_1_m463eb297e9d9e60c = new Vector3f(arg2_m463eb297e9d9e60c, arg1_m463eb297e9d9e60c, -arg0_m463eb297e9d9e60c).rotate(this.rotation);
      this.setPosition(
         new Vec3(
            this.position.x + local4_1_m463eb297e9d9e60c.x, this.position.y + local4_1_m463eb297e9d9e60c.y, this.position.z + local4_1_m463eb297e9d9e60c.z
         )
      );
   }

   public float getPartialTickTime() {
      return this.partialTickTime;
   }

   private float getMaxZoom(float arg0_mf91ccad375608f8d) {
      boolean var13;
      label31: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Камера")) {
               var13 = true;
               break label31;
            }
         }

         var13 = false;
      }

      boolean local2_3_mf91ccad375608f8d = var13;
      float local3_4_mf91ccad375608f8d = 0.1F;

      for (int local4_5_mf91ccad375608f8d = 0; local4_5_mf91ccad375608f8d < 8; local4_5_mf91ccad375608f8d++) {
         float local5_6_mf91ccad375608f8d = (local4_5_mf91ccad375608f8d & 1) * 2 - 1;
         float local6_7_mf91ccad375608f8d = (local4_5_mf91ccad375608f8d >> 1 & 1) * 2 - 1;
         float local7_8_mf91ccad375608f8d = (local4_5_mf91ccad375608f8d >> 2 & 1) * 2 - 1;
         Vec3 local8_9_mf91ccad375608f8d = this.position
            .add(local5_6_mf91ccad375608f8d * 0.1F, local6_7_mf91ccad375608f8d * 0.1F, local7_8_mf91ccad375608f8d * 0.1F);
         Vec3 local9_10_mf91ccad375608f8d = local8_9_mf91ccad375608f8d.add(new Vec3(this.forwards).scale(-arg0_mf91ccad375608f8d));
         HitResult local10_11_mf91ccad375608f8d = this.level
            .clip(new ClipContext(local8_9_mf91ccad375608f8d, local9_10_mf91ccad375608f8d, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, this.entity));
         if (!local2_3_mf91ccad375608f8d && local10_11_mf91ccad375608f8d.getType() != HitResult.Type.MISS) {
            float local11_12_mf91ccad375608f8d = (float)local10_11_mf91ccad375608f8d.getLocation().distanceToSqr(this.position);
            if (local11_12_mf91ccad375608f8d < Mth.square(arg0_mf91ccad375608f8d)) {
               arg0_mf91ccad375608f8d = Mth.sqrt(local11_12_mf91ccad375608f8d);
            }
         }
      }

      CameraDistanceEvent local4_15_mf91ccad375608f8d = new CameraDistanceEvent(arg0_mf91ccad375608f8d);
      BritvaClient.getInstance().getEventBus().post(local4_15_mf91ccad375608f8d);
      return local4_15_mf91ccad375608f8d.isCancelled() ? (float)local4_15_mf91ccad375608f8d.getDistance() : arg0_mf91ccad375608f8d;
   }

   public void tick() {
      if (this.entity != null) {
         this.eyeHeightOld = this.eyeHeight;
         this.eyeHeight = this.eyeHeight + (this.entity.getEyeHeight() - this.eyeHeight) * 0.5F;
      }
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public Camera.NearPlane getNearPlane() {
      Minecraft local1_1_m747321836b80cf6c = Minecraft.getInstance();
      double local2_2_m747321836b80cf6c = (double)local1_1_m747321836b80cf6c.getWindow().getWidth() / local1_1_m747321836b80cf6c.getWindow().getHeight();
      double local4_3_m747321836b80cf6c = Math.tan(local1_1_m747321836b80cf6c.options.fov().get().intValue() * (float) (Math.PI / 180.0) / 2.0) * 0.05F;
      double local6_4_m747321836b80cf6c = local4_3_m747321836b80cf6c * local2_2_m747321836b80cf6c;
      Vec3 local8_5_m747321836b80cf6c = new Vec3(this.forwards).scale(0.05F);
      Vec3 local9_6_m747321836b80cf6c = new Vec3(this.left).scale(local6_4_m747321836b80cf6c);
      Vec3 local10_7_m747321836b80cf6c = new Vec3(this.up).scale(local4_3_m747321836b80cf6c);
      return new Camera.NearPlane(local8_5_m747321836b80cf6c, local9_6_m747321836b80cf6c, local10_7_m747321836b80cf6c);
   }

   public final Vector3f getLeftVector() {
      return this.left;
   }

   public final Vector3f getLookVector() {
      return this.forwards;
   }

   public BlockPos getBlockPosition() {
      return this.blockPosition;
   }

   protected void setPosition(double arg0_mf6bc5f1c0e264278, double arg1_mf6bc5f1c0e264278, double arg2_mf6bc5f1c0e264278) {
      this.setPosition(new Vec3(arg0_mf6bc5f1c0e264278, arg1_mf6bc5f1c0e264278, arg2_mf6bc5f1c0e264278));
   }

   public Vec3 getPosition() {
      return this.position;
   }

   protected void setPosition(Vec3 arg0_m6ce9246e40028e93) {
      this.position = arg0_m6ce9246e40028e93;
      this.blockPosition.set(arg0_m6ce9246e40028e93.x, arg0_m6ce9246e40028e93.y, arg0_m6ce9246e40028e93.z);
   }

   public float getLastTargetDist() {
      return this.lastTargetDist;
   }

   public void reset() {
      this.level = null;
      this.entity = null;
      this.initialized = false;
   }

   public Quaternionf rotation() {
      return this.rotation;
   }

   public float getXRot() {
      return this.xRot;
   }

   protected void setRotation(float arg0_m1b273e1271648a87, float arg1_m1b273e1271648a87) {
      this.xRot = arg1_m1b273e1271648a87;
      this.yRot = arg0_m1b273e1271648a87;
      this.rotation
         .rotationYXZ((float) Math.PI - arg0_m1b273e1271648a87 * (float) (Math.PI / 180.0), -arg1_m1b273e1271648a87 * (float) (Math.PI / 180.0), 0.0F);
      FORWARDS.rotate(this.rotation, this.forwards);
      UP.rotate(this.rotation, this.up);
      LEFT.rotate(this.rotation, this.left);
   }

   public boolean isDetached() {
      return this.detached;
   }

   public float getYRot() {
      return this.yRot;
   }

   public final Vector3f getUpVector() {
      return this.up;
   }

   public void setup(
      BlockGetter arg0_mcbc3a2957efe33a0,
      Entity arg1_mcbc3a2957efe33a0,
      boolean arg2_mcbc3a2957efe33a0,
      boolean arg3_mcbc3a2957efe33a0,
      float arg4_mcbc3a2957efe33a0
   ) {
      this.initialized = true;
      this.level = arg0_mcbc3a2957efe33a0;
      this.entity = arg1_mcbc3a2957efe33a0;
      this.detached = arg2_mcbc3a2957efe33a0 || sg.FpvDroneCameraController.isActive();
      this.partialTickTime = arg4_mcbc3a2957efe33a0;
      CameraSetupEvent local6_4_mcbc3a2957efe33a0 = new CameraSetupEvent(
         new Vec3(
            Mth.lerp(arg4_mcbc3a2957efe33a0, arg1_mcbc3a2957efe33a0.xOld, arg1_mcbc3a2957efe33a0.getX()),
            Mth.lerp(arg4_mcbc3a2957efe33a0, arg1_mcbc3a2957efe33a0.yOld, arg1_mcbc3a2957efe33a0.getY())
               + Mth.lerp(arg4_mcbc3a2957efe33a0, this.eyeHeightOld, this.eyeHeight),
            Mth.lerp(arg4_mcbc3a2957efe33a0, arg1_mcbc3a2957efe33a0.zOld, arg1_mcbc3a2957efe33a0.getZ())
         ),
         new MutableVec2(arg1_mcbc3a2957efe33a0.getYRot(arg4_mcbc3a2957efe33a0), arg1_mcbc3a2957efe33a0.getXRot(arg4_mcbc3a2957efe33a0))
      );
      BritvaClient.getInstance().getEventBus().post(local6_4_mcbc3a2957efe33a0);
      float local7_5_mcbc3a2957efe33a0 = sg.SnowEffectController.yawJitter;
      float local8_6_mcbc3a2957efe33a0 = sg.SnowEffectController.pitchJitter;
      if (arg1_mcbc3a2957efe33a0.isPassenger()
         && arg1_mcbc3a2957efe33a0.getVehicle() instanceof Minecart local9_7_mcbc3a2957efe33a0
         && local9_7_mcbc3a2957efe33a0.getBehavior() instanceof NewMinecartBehavior local10_8_mcbc3a2957efe33a0
         && local10_8_mcbc3a2957efe33a0.cartHasPosRotLerp()) {
         Vec3 local11_9_mcbc3a2957efe33a0 = local9_7_mcbc3a2957efe33a0.getPassengerRidingPosition(arg1_mcbc3a2957efe33a0)
            .subtract(local9_7_mcbc3a2957efe33a0.position())
            .subtract(arg1_mcbc3a2957efe33a0.getVehicleAttachmentPoint(local9_7_mcbc3a2957efe33a0))
            .add(new Vec3(0.0, Mth.lerp(arg4_mcbc3a2957efe33a0, this.eyeHeightOld, this.eyeHeight), 0.0));
         this.setRotation(
            local6_4_mcbc3a2957efe33a0.getRotation().x + local7_5_mcbc3a2957efe33a0, local6_4_mcbc3a2957efe33a0.getRotation().y + local8_6_mcbc3a2957efe33a0
         );
         this.setPosition(local6_4_mcbc3a2957efe33a0.getPosition().x, local6_4_mcbc3a2957efe33a0.getPosition().y, local6_4_mcbc3a2957efe33a0.getPosition().z);
      } else {
         this.setRotation(
            local6_4_mcbc3a2957efe33a0.getRotation().x + local7_5_mcbc3a2957efe33a0, local6_4_mcbc3a2957efe33a0.getRotation().y + local8_6_mcbc3a2957efe33a0
         );
         this.setPosition(local6_4_mcbc3a2957efe33a0.getPosition().x, local6_4_mcbc3a2957efe33a0.getPosition().y, local6_4_mcbc3a2957efe33a0.getPosition().z);
      }

      if (arg2_mcbc3a2957efe33a0) {
         if (arg3_mcbc3a2957efe33a0) {
            this.setRotation(local6_4_mcbc3a2957efe33a0.getRotation().x + 180.0F, -local6_4_mcbc3a2957efe33a0.getRotation().y);
         }

         boolean var28;
         label111: {
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Камера")) {
                  var28 = true;
                  break label111;
               }
            }

            var28 = false;
         }

         boolean local9_16_mcbc3a2957efe33a0 = var28;
         float local10_20_mcbc3a2957efe33a0 = arg1_mcbc3a2957efe33a0 instanceof LivingEntity local11_17_mcbc3a2957efe33a0
            ? local11_17_mcbc3a2957efe33a0.getScale()
            : 1.0F;
         float local11_23_mcbc3a2957efe33a0 = local9_16_mcbc3a2957efe33a0
            ? BetterMinecraft.INSTANCE.get().cameraDistance.getValue().intValue()
            : 4.0F * local10_20_mcbc3a2957efe33a0;
         sg.ThirdPersonCameraDistance.setDistance(local11_23_mcbc3a2957efe33a0);
         float local12_24_mcbc3a2957efe33a0 = FreeLook.getCameraDistanceOverride();
         boolean local13_27_mcbc3a2957efe33a0 = local12_24_mcbc3a2957efe33a0 >= 0.0F;
         float local14_30_mcbc3a2957efe33a0 = this.getMaxZoom(local13_27_mcbc3a2957efe33a0 ? local12_24_mcbc3a2957efe33a0 : local11_23_mcbc3a2957efe33a0);
         this.lastTargetDist = local14_30_mcbc3a2957efe33a0;
         if (local9_16_mcbc3a2957efe33a0) {
            Minecraft local15_31_mcbc3a2957efe33a0 = Minecraft.getInstance();
            CameraType local16_32_mcbc3a2957efe33a0 = local15_31_mcbc3a2957efe33a0.options.getCameraType();
            float local17_33_mcbc3a2957efe33a0 = Minecraft.getInstance().gameRenderer.getFirstPersonEntryOffset();
            if (this.lastCameraType != local16_32_mcbc3a2957efe33a0) {
               if (local16_32_mcbc3a2957efe33a0 == CameraType.THIRD_PERSON_BACK) {
                  this.cameraDistAnim.setValue(0.0).setFromValue(0.0).setToValue(0.0);
                  this.cameraDistAnim.animate(local14_30_mcbc3a2957efe33a0, 0.4, Easings.QUINT_OUT);
               } else if (local16_32_mcbc3a2957efe33a0 == CameraType.THIRD_PERSON_FRONT) {
                  this.cameraDistAnim
                     .setValue(local14_30_mcbc3a2957efe33a0 * 2.0)
                     .setFromValue(local14_30_mcbc3a2957efe33a0 * 2.0)
                     .setToValue(local14_30_mcbc3a2957efe33a0 * 2.0);
                  this.cameraDistAnim.animate(local14_30_mcbc3a2957efe33a0, 0.4, Easings.QUINT_OUT);
               } else if (local16_32_mcbc3a2957efe33a0 == CameraType.FIRST_PERSON) {
                  this.cameraDistAnim
                     .setValue(local14_30_mcbc3a2957efe33a0)
                     .setFromValue(local14_30_mcbc3a2957efe33a0)
                     .setToValue(local14_30_mcbc3a2957efe33a0);
                  this.cameraDistAnim.animate(0.0, 0.3, Easings.QUINT_IN);
               }

               this.lastCameraType = local16_32_mcbc3a2957efe33a0;
            }

            this.cameraDistAnim.update();
            float local18_38_mcbc3a2957efe33a0;
            if (Minecraft.getInstance().gameRenderer.isPendingFirstPerson()) {
               local18_38_mcbc3a2957efe33a0 = local17_33_mcbc3a2957efe33a0;
            } else if (local13_27_mcbc3a2957efe33a0) {
               local18_38_mcbc3a2957efe33a0 = local14_30_mcbc3a2957efe33a0;
            } else {
               local18_38_mcbc3a2957efe33a0 = (float)this.cameraDistAnim.getValue();
            }

            if (local18_38_mcbc3a2957efe33a0 == 0.0F) {
               this.move(-4.0F, 0.0F, 0.0F);
            } else {
               this.move(-local18_38_mcbc3a2957efe33a0, 0.0F, 0.0F);
            }
         } else {
            this.move(-local14_30_mcbc3a2957efe33a0, 0.0F, 0.0F);
         }
      } else if (arg1_mcbc3a2957efe33a0 instanceof LivingEntity && ((LivingEntity)arg1_mcbc3a2957efe33a0).isSleeping()) {
         Direction local9_48_mcbc3a2957efe33a0 = ((LivingEntity)arg1_mcbc3a2957efe33a0).getBedOrientation();
         this.setRotation(local9_48_mcbc3a2957efe33a0 != null ? local9_48_mcbc3a2957efe33a0.toYRot() - 180.0F : 0.0F, 0.0F);
         this.move(0.0F, 0.3F, 0.0F);
      }

      if (sg.FpvDroneCameraController.isActive() && arg0_mcbc3a2957efe33a0 instanceof Level local9_52_mcbc3a2957efe33a0) {
         sg.FpvDroneCameraController.CamPose local10_53_mcbc3a2957efe33a0 = sg.FpvDroneCameraController.updatePose(arg4_mcbc3a2957efe33a0, local9_52_mcbc3a2957efe33a0);
         if (local10_53_mcbc3a2957efe33a0 != null) {
            this.setRotation(local10_53_mcbc3a2957efe33a0.yaw(), local10_53_mcbc3a2957efe33a0.pitch());
            if (local10_53_mcbc3a2957efe33a0.flip() != 0.0F || local10_53_mcbc3a2957efe33a0.roll() != 0.0F) {
               if (local10_53_mcbc3a2957efe33a0.flip() != 0.0F) {
                  this.rotation.rotateX(sg.AnimationMath.toRadians(-local10_53_mcbc3a2957efe33a0.flip()));
               }

               if (local10_53_mcbc3a2957efe33a0.roll() != 0.0F) {
                  this.rotation.rotateZ(sg.AnimationMath.toRadians(local10_53_mcbc3a2957efe33a0.roll()));
               }

               this.forwards.set(FORWARDS).rotate(this.rotation);
               this.up.set(UP).rotate(this.rotation);
               this.left.set(LEFT).rotate(this.rotation);
            }

            this.setPosition(local10_53_mcbc3a2957efe33a0.pos().x, local10_53_mcbc3a2957efe33a0.pos().y, local10_53_mcbc3a2957efe33a0.pos().z);
         }
      }
   }

   public void resetCameraTypeAnim() {
      this.lastCameraType = null;
      this.cameraDistAnim.setValue(0.0).setFromValue(0.0).setToValue(0.0);
   }

   public FogType getFluidInCamera() {
      if (!this.initialized) {
         return FogType.NONE;
      }

      FluidState local1_2_m6683a86922988a38 = this.level.getFluidState(this.blockPosition);
      if (local1_2_m6683a86922988a38.is(FluidTags.WATER)
         && this.position.y < this.blockPosition.getY() + local1_2_m6683a86922988a38.getHeight(this.level, this.blockPosition)) {
         return FogType.WATER;
      }

      Camera.NearPlane local2_4_m6683a86922988a38 = this.getNearPlane();

      for (Vec3 local4_6_m6683a86922988a38 : Arrays.asList(
         local2_4_m6683a86922988a38.forward,
         local2_4_m6683a86922988a38.getTopLeft(),
         local2_4_m6683a86922988a38.getTopRight(),
         local2_4_m6683a86922988a38.getBottomLeft(),
         local2_4_m6683a86922988a38.getBottomRight()
      )) {
         Vec3 local5_7_m6683a86922988a38 = this.position.add(local4_6_m6683a86922988a38);
         BlockPos local6_8_m6683a86922988a38 = BlockPos.containing(local5_7_m6683a86922988a38);
         FluidState local7_9_m6683a86922988a38 = this.level.getFluidState(local6_8_m6683a86922988a38);
         if (local7_9_m6683a86922988a38.is(FluidTags.LAVA)) {
            if (local5_7_m6683a86922988a38.y
               <= local7_9_m6683a86922988a38.getHeight(this.level, local6_8_m6683a86922988a38) + local6_8_m6683a86922988a38.getY()) {
               return FogType.LAVA;
            }
         } else {
            BlockState local8_11_m6683a86922988a38 = this.level.getBlockState(local6_8_m6683a86922988a38);
            if (local8_11_m6683a86922988a38.is(Blocks.POWDER_SNOW)) {
               return FogType.POWDER_SNOW;
            }
         }
      }

      return FogType.NONE;
   }

   public Entity getEntity() {
      return this.entity;
   }

   @OnlyIn(Dist.CLIENT)
   public static class NearPlane {
      final Vec3 forward;
      private final Vec3 left;
      private final Vec3 up;

      NearPlane(Vec3 arg0_m9e9385deb83710a7, Vec3 arg1_m9e9385deb83710a7, Vec3 arg2_m9e9385deb83710a7) {
         this.forward = arg0_m9e9385deb83710a7;
         this.left = arg1_m9e9385deb83710a7;
         this.up = arg2_m9e9385deb83710a7;
      }

      public Vec3 getPointOnPlane(float arg0_m99f25636cf3cb41b, float arg1_m99f25636cf3cb41b) {
         return this.forward.add(this.up.scale(arg1_m99f25636cf3cb41b)).subtract(this.left.scale(arg0_m99f25636cf3cb41b));
      }

      public Vec3 getBottomLeft() {
         return this.forward.subtract(this.up).add(this.left);
      }

      public Vec3 getTopLeft() {
         return this.forward.add(this.up).add(this.left);
      }

      public Vec3 getTopRight() {
         return this.forward.add(this.up).subtract(this.left);
      }

      public Vec3 getBottomRight() {
         return this.forward.subtract(this.up).subtract(this.left);
      }
   }
}
