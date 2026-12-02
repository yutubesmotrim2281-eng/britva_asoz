package sg;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.world.entity.Pose;

public final class PlayerPoseCache {
   private static final int ХУ = 4;
   private static final Int2ObjectMap<sg.PlayerPoseCache.Pose3D> poses = new Int2ObjectOpenHashMap<>();
   private static int captureFrame;
   public static final int Х5 = 2;
   private static int activeGroupMask;

   public static int activeGroupMask() {
      return activeGroupMask;
   }

   public static void capture(PlayerRenderState renderState, PlayerModel model) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.entityEffectEnabled) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player == null || renderState.britvaId != minecraft.player.getId()) {
            int effectGroup = settings.getEntityEffectColor(renderState.britvaId);
            if (effectGroup < 0) {
               poses.remove(renderState.britvaId);
            } else {
               sg.PlayerPoseCache.Pose3D pose = poses.get(renderState.britvaId);
               if (pose == null) {
                  pose = new sg.PlayerPoseCache.Pose3D();
                  poses.put(renderState.britvaId, pose);
               }

               pose.effectGroup = effectGroup;
               pose.capture(renderState, model, captureFrame);
            }
         }
      }
   }

   public static Iterable<sg.PlayerPoseCache.Pose3D> advanceFrameAndGetPoses() {
      captureFrame++;
      poses.values().removeIf(pose -> captureFrame - pose.capturedAtFrame > 4);
      int groupMask = 0;

      for (sg.PlayerPoseCache.Pose3D pose : poses.values()) {
         groupMask |= 1 << pose.effectGroup;
      }

      activeGroupMask = groupMask;
      return poses.values();
   }

   public static final class Pose3D {
      public static final int ДЪ = 6;
      public static final int ДЧ = 12;
      double x;
      double y;
      double z;
      float bodyYaw;
      float scale = 1.0F;
      float pitch;
      float swimAmount;
      float fallFlyingScale;
      float flyingYaw;
      float ageInTicks;
      boolean fallFlying;
      boolean applyFlyingYaw;
      boolean inWater;
      boolean visuallySwimming;
      boolean autoSpinAttack;
      boolean sleeping;
      boolean crouching;
      int capturedAtFrame;
      int effectGroup;
      final float[] partData = new float[72];
      private static final String RIGHT_ARM_BOX = "right_arm_box";
      private static final String LEFT_ARM_BOX = "left_arm_box";

      private static ModelPart findCubePart(ModelPart part, String preferredChildName) {
         if (preferredChildName != null) {
            try {
               ModelPart preferredChild = part.getChild(preferredChildName);
               if (!preferredChild.cubes.isEmpty()) {
                  return preferredChild;
               }
            } catch (Throwable var4) {
            }
         }

         for (ModelPart child : part.getAllParts().skip(1L).toList()) {
            if (!child.cubes.isEmpty()
               && child.x == 0.0F
               && child.y == 0.0F
               && child.z == 0.0F
               && child.xRot == 0.0F
               && child.yRot == 0.0F
               && child.zRot == 0.0F) {
               return child;
            }
         }

         return null;
      }

      private void capturePart(int partIndex, ModelPart part, String preferredChildName) {
         int offset = partIndex * 12;
         this.partData[offset] = part.x;
         this.partData[offset + 1] = part.y;
         this.partData[offset + 2] = part.z;
         this.partData[offset + 3] = part.xRot;
         this.partData[offset + 4] = part.yRot;
         this.partData[offset + 5] = part.zRot;
         ModelPart cubePart = part.cubes.isEmpty()
            ? findCubePart(part, preferredChildName)
            : part;
         if (cubePart != null && !cubePart.cubes.isEmpty()) {
            ModelPart.Cube cube = cubePart.cubes.get(0);
            this.partData[offset + 6] = cube.minX;
            this.partData[offset + 7] = cube.minY;
            this.partData[offset + 8] = cube.minZ;
            this.partData[offset + 9] = cube.maxX;
            this.partData[offset + 10] = cube.maxY;
            this.partData[offset + 11] = cube.maxZ;
         } else {
            this.partData[offset + 6] = 0.0F;
            this.partData[offset + 9] = 0.0F;
         }
      }

      public double x() {
         return this.x;
      }

      public float partValue(int partIndex, int componentIndex) {
         return this.partData[partIndex * 12 + componentIndex];
      }

      void capture(PlayerRenderState renderState, PlayerModel model, int frame) {
         this.x = renderState.x;
         this.y = renderState.y;
         this.z = renderState.z;
         this.bodyYaw = renderState.bodyRot;
         this.scale = renderState.scale;
         this.pitch = renderState.xRot;
         this.swimAmount = renderState.swimAmount;
         this.fallFlying = renderState.isFallFlying;
         this.fallFlyingScale = renderState.fallFlyingScale();
         this.applyFlyingYaw = renderState.shouldApplyFlyingYRot;
         this.flyingYaw = renderState.flyingYRot;
         this.ageInTicks = renderState.ageInTicks;
         this.inWater = renderState.isInWater;
         this.visuallySwimming = renderState.isVisuallySwimming;
         this.autoSpinAttack = renderState.isAutoSpinAttack;
         this.sleeping = renderState.pose == Pose.SLEEPING;
         this.crouching = renderState.isCrouching;
         this.capturedAtFrame = frame;
         this.capturePart(0, model.head, null);
         this.capturePart(1, model.body, null);
         this.capturePart(2, model.rightArm, RIGHT_ARM_BOX);
         this.capturePart(3, model.leftArm, LEFT_ARM_BOX);
         this.capturePart(4, model.rightLeg, null);
         this.capturePart(5, model.leftLeg, null);
      }

      public double y() {
         return this.y;
      }

      public double z() {
         return this.z;
      }
   }
}
