package sg;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.FloatBuffer;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class CombatAbilityPreviewRenderer {
   private static final float ш_ = 0.01F;
   private static final float шм = (float) (Math.PI * 2);
   private static final sg.AnimatedBoundingBox trapBounds = new sg.AnimatedBoundingBox();
   private static final sg.AnimatedBoundingBox plateBounds = new sg.AnimatedBoundingBox();
   private static final sg.AnimatedBoundingBox disorientCenter = new sg.AnimatedBoundingBox();
   private static final sg.CombatAbilityPreviewRenderer.Plate sharedPlate = new sg.CombatAbilityPreviewRenderer.Plate();
   private static final float MIN_VISIBLE_OPACITY = 0.004F;
   private static final long ANIMATION_CYCLE_TICKS = 24000L;
   private static final float TICK_SECONDS = 0.05F;
   private static final float DASH_ANIMATION_SPEED = 0.9F;
   private static final float THROUGH_WALL_OPACITY_SCALE = 0.3F;
   private static final float SHADER_FILL_OPACITY_SCALE = 0.1F;
   private static final float SHADER_EDGE_OPACITY_SCALE = 0.5F;
   private static final float SHADER_MIN_X_PADDING = 0.01F;
   private static final float SHADER_MIN_Y_PADDING = 0.01F;
   private static final float SHADER_MIN_Z_PADDING = 0.01F;
   private static final float SHADER_WIDTH_PADDING = 0.02F;
   private static final float SHADER_HEIGHT_PADDING = 0.02F;
   private static final float SHADER_DEPTH_PADDING = 0.02F;
   private static final float TRAP_SMOOTHING = 0.15F;
   private static final float PLATE_SMOOTHING = 0.15F;
   private static final float UPWARD_PLATE_PITCH_THRESHOLD = -45.0F;
   private static final float DOWNWARD_PLATE_PITCH_THRESHOLD = 45.0F;
   private static final float YAW_OCTANT_DEGREES = 45.0F;
   private static final float YAW_OCTANT_ANGLE_SCALE = 45.0F;
   private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);
   private static final double DISORIENT_BLOCK_CENTER_X = 0.5;
   private static final double DISORIENT_BLOCK_CENTER_Z = 0.5;
   private static final float DISORIENT_SMOOTHING = 0.15F;
   private static final float FILL_RING_RADIUS = 12.0F;
   private static final float MIN_FILL_RING_HEIGHT = 0.25F;
   private static final float FILL_RING_HEIGHT = 1.5F;
   private static final float FILL_RING_FULL_TURN = (float) (Math.PI * 2);
   private static final float TARGET_FILL_SEGMENT_LENGTH = 1.5F;
   private static final float FILL_RING_OPACITY_SCALE = 0.12F;
   private static final int RGB_MASK = 16777215;
   private static final float MAX_FILL_FADE_HEIGHT_FRACTION = 0.25F;
   private static final float OUTLINE_RING_RADIUS = 12.0F;
   private static final float MIN_OUTLINE_RING_HEIGHT = 0.25F;
   private static final float OUTLINE_RING_HEIGHT = 1.5F;
   private static final float OUTLINE_RING_OPACITY_SCALE = 0.5F;
   private static final float OUTLINE_CIRCUMFERENCE_ANGLE = (float) (Math.PI * 2);
   private static final float MIN_OUTLINE_SEGMENT_LENGTH = 0.3F;
   private static final float OUTLINE_SEGMENT_RADIUS_FRACTION = 0.12F;
   private static final float OUTLINE_START_ANGLE_SCALE = (float) (Math.PI * 2);
   private static final float OUTLINE_END_ANGLE_SCALE = (float) (Math.PI * 2);
   private static final float OUTLINE_SEGMENT_VISIBLE_FRACTION = 0.55F;
   private static final float TOP_OUTLINE_NORMAL_Y = -1.0F;
   private static final float DISORIENT_BASE_Y_OFFSET = 0.1F;
   private static final float MIN_RING_CHORD_LENGTH = 1.0E-5F;
   private static final float ANGLE_MIDPOINT_SCALE = 0.5F;

   private static void appendDisorientFill(
      BufferBuilder buffer,
      sg.RenderEffectSettings settings,
      Vec3 cameraPosition,
      double[] center,
      float opacity,
      float pixelScale
   ) {
      Objects.requireNonNull(settings);
      float radius = Math.max(1.0F, FILL_RING_RADIUS);
      float minY = disorientBaseY(cameraPosition, center);
      float minHeight = MIN_FILL_RING_HEIGHT;
      Objects.requireNonNull(settings);
      float maxY = minY + Math.max(minHeight, FILL_RING_HEIGHT);
      float centerX = (float)(center[0] - cameraPosition.x());
      float centerZ = (float)(center[2] - cameraPosition.z());
      float circumference = FILL_RING_FULL_TURN * radius;
      int segmentCount = Mth.clamp(Math.round(circumference / TARGET_FILL_SEGMENT_LENGTH), 16, 160);
      sg.WorldOverlayGeometry.Pen pen = sg.WorldOverlayGeometry.pen()
         .configure(
            buffer,
            (vertexBuffer, arcLength, y, color) -> {
               float angle = arcLength / radius;
               vertexBuffer.addVertex(
                     centerX + Mth.sin(angle) * radius,
                     y,
                     centerZ + Mth.cos(angle) * radius
                  )
                  .setColor(color);
            },
            0.0F
         );
      int fillColor = sg.WorldOverlayGeometry.withAlpha(settings.disorientPreviewColor, opacity * FILL_RING_OPACITY_SCALE);
      int transparentColor = fillColor & RGB_MASK;
      float segmentLength = circumference / segmentCount;
      float fadeHeight = Math.min(
         sg.WorldOverlayGeometry.worldStrokeWidth(pixelScale, radius), (maxY - minY) * MAX_FILL_FADE_HEIGHT_FRACTION
      );

      for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
         float start = segmentIndex * segmentLength;
         float end = start + segmentLength;
         pen.quad(
            start,
            minY + fadeHeight,
            end,
            minY + fadeHeight,
            end,
            maxY - fadeHeight,
            start,
            maxY - fadeHeight,
            fillColor,
            fillColor,
            fillColor,
            fillColor
         );
         pen.quad(
            start,
            minY,
            end,
            minY,
            end,
            minY + fadeHeight,
            start,
            minY + fadeHeight,
            transparentColor,
            transparentColor,
            fillColor,
            fillColor
         );
         pen.quad(
            start,
            maxY - fadeHeight,
            end,
            maxY - fadeHeight,
            end,
            maxY,
            start,
            maxY,
            fillColor,
            fillColor,
            transparentColor,
            transparentColor
         );
      }
   }

   private static double[] animatedTrapBounds(sg.RenderEffectSettings settings, Vec3 position, float animationTime) {
      int size = Mth.clamp(settings.trapPreviewSize, 1, 16);
      double minX = size % 2 == 0
         ? Math.round(position.x) - size / 2
         : Mth.floor(position.x) - (size - 1) / 2;
      double minZ = size % 2 == 0
         ? Math.round(position.z) - size / 2
         : Mth.floor(position.z) - (size - 1) / 2;
      double minY = Mth.floor(position.y);
      sg.AnimatedBoundingBox animatedBounds = trapBounds;
      double maxX = minX + size;
      double maxY = minY + size;
      double maxZ = minZ + size;
      Objects.requireNonNull(settings);
      return animatedBounds.update(
         minX, minY, minZ, maxX, maxY, maxZ, animationTime, TRAP_SMOOTHING
      );
   }

   private static float disorientBaseY(Vec3 cameraPosition, double[] center) {
      return (float)(center[1] - cameraPosition.y()) - DISORIENT_BASE_Y_OFFSET;
   }

   private static sg.CombatAbilityPreviewRenderer.Plate animatedPlate(
      sg.RenderEffectSettings settings,
      LocalPlayer player,
      Vec3 position,
      float partialTick,
      float animationTime
   ) {
      Objects.requireNonNull(settings);
      int width = Math.max(1, 7);
      int halfWidth = width / 2;
      Objects.requireNonNull(settings);
      int height = Math.max(1, 7);
      int blockX = Mth.floor(position.x);
      int blockY = Mth.floor(position.y);
      int blockZ = Mth.floor(position.z);
      Objects.requireNonNull(settings);
      float smoothing = PLATE_SMOOTHING;
      float pitch = player.getViewXRot(partialTick);
      sharedPlate.count = 1;
      sharedPlate.stepX = 0;
      sharedPlate.stepZ = 0;
      if (!(pitch < UPWARD_PLATE_PITCH_THRESHOLD) && !(pitch > DOWNWARD_PLATE_PITCH_THRESHOLD)) {
         double minY = blockY - 1;
         double maxY = minY + height;
         float yawOctantFloat = player.getViewYRot(partialTick) / YAW_OCTANT_DEGREES;
         int yawOctant = Math.round(yawOctantFloat);
         if (Math.floorMod(yawOctant, 2) != 0) {
            float yawRadians = yawOctant * YAW_OCTANT_ANGLE_SCALE * DEGREES_TO_RADIANS;
            float sinYaw = Mth.sin(yawRadians);
            float cosYaw = Mth.cos(yawRadians);
            sharedPlate.count = width;
            sharedPlate.stepX = cosYaw > 0.0F ? 1 : -1;
            sharedPlate.stepZ = sinYaw > 0.0F ? 1 : -1;
            Objects.requireNonNull(settings);
            int diagonalDistance = Math.max(0, 2);
            int startX = blockX
               + (-sinYaw > 0.0F ? diagonalDistance : -diagonalDistance)
               - sharedPlate.stepX * halfWidth;
            int startZ = blockZ
               + (cosYaw > 0.0F ? diagonalDistance : -diagonalDistance)
               - sharedPlate.stepZ * halfWidth;
            return sharedPlate.update(
               startX,
               minY,
               startZ,
               startX + 1,
               maxY,
               startZ + 1,
               animationTime,
               smoothing
            );
         } else {
            Direction direction = player.getDirection();
            Objects.requireNonNull(settings);
            int cardinalDistance = Math.max(0, 2);
            int centerX = blockX + direction.getStepX() * cardinalDistance;
            int centerZ = blockZ + direction.getStepZ() * cardinalDistance;
            return direction.getAxis() == Direction.Axis.X
               ? sharedPlate.update(
                  centerX,
                  minY,
                  centerZ - halfWidth,
                  centerX + 1,
                  maxY,
                  centerZ + halfWidth + 1,
                  animationTime,
                  smoothing
               )
               : sharedPlate.update(
                  centerX - halfWidth,
                  minY,
                  centerZ,
                  centerX + halfWidth + 1,
                  maxY,
                  centerZ + 1,
                  animationTime,
                  smoothing
               );
         }
      } else {
         double horizontalPlateY = pitch < 0.0F
            ? blockY + height - 2
            : blockY - 2;
         return sharedPlate.update(
            blockX - halfWidth,
            horizontalPlateY,
            blockZ - halfWidth,
            blockX + halfWidth + 1,
            horizontalPlateY + 1.0,
            blockZ + halfWidth + 1,
            animationTime,
            smoothing
         );
      }
   }

   private static void appendDisorientOutline(
      BufferBuilder buffer,
      sg.RenderEffectSettings settings,
      Vec3 cameraPosition,
      double[] center,
      float opacity,
      float dashPhase,
      float pixelScale
   ) {
      Objects.requireNonNull(settings);
      float radius = Math.max(1.0F, OUTLINE_RING_RADIUS);
      float minY = disorientBaseY(cameraPosition, center);
      float minHeight = MIN_OUTLINE_RING_HEIGHT;
      Objects.requireNonNull(settings);
      float maxY = minY + Math.max(minHeight, OUTLINE_RING_HEIGHT);
      float centerX = (float)(center[0] - cameraPosition.x());
      float centerZ = (float)(center[2] - cameraPosition.z());
      int color = sg.WorldOverlayGeometry.withAlpha(settings.disorientPreviewColor, opacity * OUTLINE_RING_OPACITY_SCALE);
      float circumference = OUTLINE_CIRCUMFERENCE_ANGLE * radius;
      int segmentCount = Math.max(8, Math.round(circumference / Math.max(MIN_OUTLINE_SEGMENT_LENGTH, radius * OUTLINE_SEGMENT_RADIUS_FRACTION)));
      float phase = sg.WorldOverlayGeometry.fractionalPart(dashPhase * segmentCount / circumference);

      for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
         float startAngle = OUTLINE_START_ANGLE_SCALE * (segmentIndex + phase) / segmentCount;
         float endAngle = OUTLINE_END_ANGLE_SCALE
            * (segmentIndex + phase + OUTLINE_SEGMENT_VISIBLE_FRACTION)
            / segmentCount;
         appendRingSegment(
            buffer,
            centerX,
            centerZ,
            radius,
            minY,
            startAngle,
            endAngle,
            1.0F,
            2.0F,
            pixelScale,
            color
         );
         appendRingSegment(
            buffer,
            centerX,
            centerZ,
            radius,
            maxY,
            startAngle,
            endAngle,
            TOP_OUTLINE_NORMAL_Y,
            2.0F,
            pixelScale,
            color
         );
      }
   }

   private static void renderPreviews(
      sg.RenderEffectSettings settings,
      LocalPlayer player,
      Vec3 cameraPosition,
      Vec3 playerPosition,
      float opacity,
      float dashPhase,
      float animationTime,
      float partialTick,
      boolean throughWalls,
      boolean renderTrap,
      boolean renderDisorient,
      boolean renderPlate
   ) {
      float pixelScale = sg.WorldOverlayGeometry.worldUnitsPerPixel();
      if (renderDisorient) {
         double[] center = animatedDisorientCenter(settings, playerPosition, animationTime);
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
         appendDisorientFill(
            buffer,
            settings,
            cameraPosition,
            center,
            opacity,
            pixelScale
         );
         appendDisorientOutline(
            buffer,
            settings,
            cameraPosition,
            center,
            opacity,
            dashPhase,
            pixelScale
         );
         MeshData mesh = buffer.build();
         if (mesh != null) {
            (throughWalls ? RenderType.abilityPreviewThroughWalls() : RenderType.abilityPreview()).draw(mesh);
         }
      }

      if (sg.PlayerPoseEffectRenderer.canUseInstancing()) {
         if (renderTrap) {
            renderBoundsShader(
               cameraPosition,
               settings.trapPreviewColor,
               opacity,
               dashPhase,
               pixelScale,
               throughWalls,
               animatedTrapBounds(settings, playerPosition, animationTime),
               null
            );
         }

         if (renderPlate) {
            renderBoundsShader(
               cameraPosition,
               settings.platePreviewColor,
               opacity,
               dashPhase,
               pixelScale,
               throughWalls,
               null,
               animatedPlate(settings, player, playerPosition, partialTick, animationTime)
            );
         }
      }
   }

   private static double[] animatedDisorientCenter(sg.RenderEffectSettings settings, Vec3 position, float animationTime) {
      double x = Mth.floor(position.x) + DISORIENT_BLOCK_CENTER_X;
      double y = Mth.floor(position.y);
      double z = Mth.floor(position.z) + DISORIENT_BLOCK_CENTER_Z;
      sg.AnimatedBoundingBox animatedCenter = disorientCenter;
      Objects.requireNonNull(settings);
      return animatedCenter.update(
         x,
         y,
         z,
         x,
         y,
         z,
         animationTime,
         DISORIENT_SMOOTHING
      );
   }

   private static void renderBoundsShader(
      Vec3 cameraPosition,
      int color,
      float opacity,
      float dashPhase,
      float pixelScale,
      boolean throughWalls,
      double[] trap,
      sg.CombatAbilityPreviewRenderer.Plate plate
   ) {
      FloatBuffer boundsBuffer = sg.PlayerPoseEffectRenderer.beginInstances();
      int count = 0;
      int capacity = sg.PlayerPoseEffectRenderer.remainingInstanceCapacity();
      if (trap != null && count < capacity) {
         appendBoundsToShader(boundsBuffer, trap, cameraPosition);
         count++;
      }

      if (plate != null) {
         for (int plateIndex = 0;
            plateIndex < plate.count && count < capacity;
            plateIndex++
         ) {
            appendBoundsToShader(boundsBuffer, plate.boundsAt(plateIndex), cameraPosition);
            count++;
         }
      }

      if (count != 0) {
         boundsBuffer.flip();
         sg.PlayerPoseEffectRenderer.drawInstancePasses(
            count,
            dashPhase,
            pixelScale,
            color,
            opacity * SHADER_FILL_OPACITY_SCALE,
            opacity * SHADER_EDGE_OPACITY_SCALE,
            opacity,
            throughWalls,
            !throughWalls
         );
      }
   }

   private static void appendRingSegment(
      BufferBuilder buffer,
      float centerX,
      float centerZ,
      float radius,
      float y,
      float startAngle,
      float endAngle,
      float normalY,
      float glowWidth,
      float pixelScale,
      int color
   ) {
      float sinStart = Mth.sin(startAngle);
      float cosStart = Mth.cos(startAngle);
      float chordX = (Mth.sin(endAngle) - sinStart) * radius;
      float chordZ = (Mth.cos(endAngle) - cosStart) * radius;
      float chordLength = Mth.sqrt(
         chordX * chordX + chordZ * chordZ
      );
      if (!(chordLength < MIN_RING_CHORD_LENGTH)) {
         float midAngle = (startAngle + endAngle) * ANGLE_MIDPOINT_SCALE;
         sg.WorldOverlayGeometry.strip()
            .setFrame(
               centerX + sinStart * radius,
               y,
               centerZ + cosStart * radius,
               chordX / chordLength,
               0.0F,
               chordZ / chordLength,
               0.0F,
               normalY,
               0.0F,
               -Mth.sin(midAngle),
               0.0F,
               -Mth.cos(midAngle)
            );
         sg.WorldOverlayGeometry.appendGlowingEdge(buffer, 0.0F, chordLength, glowWidth, pixelScale, color);
      }
   }

   public static void render(Camera camera, long worldTicks, float partialTick) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.abilityPreviewEnabled) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            sg.SpecialCombatItem mainHandItem = sg.SpecialCombatItem.fromStack(player.getMainHandItem());
            sg.SpecialCombatItem offhandItem = sg.SpecialCombatItem.fromStack(player.getOffhandItem());
            boolean renderTrap = mainHandItem == sg.SpecialCombatItem.TRAP || offhandItem == sg.SpecialCombatItem.TRAP;
            boolean renderDisorient = settings.disorientPreviewEnabled
               && (mainHandItem == sg.SpecialCombatItem.DISORIENT || offhandItem == sg.SpecialCombatItem.DISORIENT);
            boolean renderPlate = settings.platePreviewEnabled
               && (mainHandItem == sg.SpecialCombatItem.PLATE || offhandItem == sg.SpecialCombatItem.PLATE);
            if (!renderTrap) {
               trapBounds.reset();
            }

            if (!renderDisorient) {
               disorientCenter.reset();
            }

            if (!renderPlate) {
               plateBounds.reset();
            }

            float opacity = Mth.clamp(settings.abilityPreviewOpacity, 0.0F, 1.0F);
            if ((renderTrap || renderDisorient || renderPlate) && !(opacity <= MIN_VISIBLE_OPACITY)
               )
             {
               Vec3 cameraPosition = camera.getPosition();
               Vec3 playerPosition = Mth.lerp(
                  partialTick, player.oldPosition(), player.position()
               );
               float animationTime = ((float)(worldTicks % ANIMATION_CYCLE_TICKS) + partialTick) * TICK_SECONDS;
               Objects.requireNonNull(settings);
               float dashPhase = animationTime * DASH_ANIMATION_SPEED;
               if (settings.abilityPreviewThroughWalls) {
                  renderPreviews(
                     settings,
                     player,
                     cameraPosition,
                     playerPosition,
                     opacity * THROUGH_WALL_OPACITY_SCALE,
                     dashPhase,
                     animationTime,
                     partialTick,
                     true,
                     renderTrap,
                     renderDisorient,
                     renderPlate
                  );
               }

               renderPreviews(
                  settings,
                  player,
                  cameraPosition,
                  playerPosition,
                  opacity,
                  dashPhase,
                  animationTime,
                  partialTick,
                  false,
                  renderTrap,
                  renderDisorient,
                  renderPlate
               );
            }
         }
      }
   }

   private static void appendBoundsToShader(FloatBuffer buffer, double[] bounds, Vec3 cameraPosition) {
      sg.PlayerPoseEffectRenderer.appendAxisAlignedInstance(
         buffer,
         (float)(bounds[0] - cameraPosition.x()) - SHADER_MIN_X_PADDING,
         (float)(bounds[1] - cameraPosition.y()) - SHADER_MIN_Y_PADDING,
         (float)(bounds[2] - cameraPosition.z()) - SHADER_MIN_Z_PADDING,
         (float)(bounds[3] - bounds[0]) + SHADER_WIDTH_PADDING,
         (float)(bounds[4] - bounds[1]) + SHADER_HEIGHT_PADDING,
         (float)(bounds[5] - bounds[2]) + SHADER_DEPTH_PADDING,
         true,
         1.0F
      );
   }

   private static final class Plate {
      private final double[] scratchBounds = new double[6];
      private double[] animatedBounds;
      private int count;
      private int stepX;
      private int stepZ;

      double[] boundsAt(int index) {
         double offsetX = this.stepX * index;
         double offsetZ = this.stepZ * index;
         this.scratchBounds[0] = this.animatedBounds[0] + offsetX;
         this.scratchBounds[1] = this.animatedBounds[1];
         this.scratchBounds[2] = this.animatedBounds[2] + offsetZ;
         this.scratchBounds[3] = this.animatedBounds[3] + offsetX;
         this.scratchBounds[4] = this.animatedBounds[4];
         this.scratchBounds[5] = this.animatedBounds[5] + offsetZ;
         return this.scratchBounds;
      }

      sg.CombatAbilityPreviewRenderer.Plate update(
         double minX,
         double minY,
         double minZ,
         double maxX,
         double maxY,
         double maxZ,
         float animationTime,
         float smoothing
      ) {
         this.animatedBounds = sg.CombatAbilityPreviewRenderer.plateBounds
            .update(
               minX,
               minY,
               minZ,
               maxX,
               maxY,
               maxZ,
               animationTime,
               smoothing
            );
         return this;
      }
   }
}
