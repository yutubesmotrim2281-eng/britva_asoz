package britva.client.module.impl.player;

import britva.client.api.MinecraftAccess;
import britva.client.render.ColorUtils;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;
import sg.ShaderGuiDrawing;

final class VBSuckerDebugRenderer {
   private final VBSucker module;
   private List<Vec3> pathPoints = List.of();
   private List<VBSuckerDebugRenderer.BoxSnap> boxSnapshots = List.of();
   private List<VBSuckerDebugRenderer.NameSnap> nameSnapshots = List.of();
   private List<BlockPos> patrolPoints = List.of();
   private List<String> hudLines = List.of();
   private Vec3 patrolCenter;
   private int activePatrolIndex = -1;
   private boolean patrolling;
   private Matrix4f projection;
   private Vec3 cameraPosition = Vec3.ZERO;
   private final Quaternionf inverseCameraRotation = new Quaternionf();
   private float screenWidth = 1.0F;
   private float screenHeight = 1.0F;
   private static final double BOX_INFLATION = 0.05;
   private static final String CURRENT_TARGET_SUFFIX = " NOW";
   private static final String NEXT_TARGET_SUFFIX = " NEXT";
   private static final float PATH_ALPHA_SCALE = 255.0F;
   private static final double PATROL_BOX_MIN_X_OFFSET = 0.25;
   private static final double PATROL_BOX_MIN_Z_OFFSET = 0.25;
   private static final double PATROL_BOX_MAX_X_OFFSET = 0.75;
   private static final double PATROL_BOX_HEIGHT = 0.5;
   private static final double PATROL_BOX_MAX_Z_OFFSET = 0.75;
   private static final double PATROL_CIRCLE_Y_OFFSET = 0.08;
   private static final double FULL_CIRCLE_RADIANS = Math.PI * 2;
   private static final float NAME_FONT_SIZE = 7.0F;
   private static final float NAME_PADDING = 4.0F;
   private static final float ITEM_ICON_SIZE = 12.0F;
   private static final float ITEM_NAME_GAP = 4.0F;
   private static final float NAME_PANEL_RADIUS = 3.0F;
   private static final float HUD_FONT_SIZE = 7.0F;
   private static final float HUD_PADDING = 6.0F;
   private static final float HUD_X = 7.0F;
   private static final float HUD_Y = 32.0F;
   private static final float HUD_PANEL_RADIUS = 3.0F;
   private static final String NO_CURRENT_TARGET_TEXT = "Current: none";
   private static final float MIN_CLIP_W = 0.05F;
   private static final float SCREEN_X_SCALE = 0.5F;
   private static final float SCREEN_Y_SCALE = 0.5F;

   void clear() {
      this.pathPoints = List.of();
      this.boxSnapshots = List.of();
      this.nameSnapshots = List.of();
      this.patrolPoints = List.of();
      this.hudLines = List.of();
      this.patrolCenter = null;
      this.activePatrolIndex = -1;
      this.patrolling = false;
      this.projection = null;
   }

   private void emitLine(
      BufferBuilder buffer,
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      float[] color
   ) {
      buffer.addVertex((float)startX, (float)startY, (float)startZ)
         .setColor(color[0], color[1], color[2], color[3]);
      buffer.addVertex((float)endX, (float)endY, (float)endZ)
         .setColor(color[0], color[1], color[2], color[3]);
   }

   void captureCamera(Matrix4f projection) {
      if (projection != null && MinecraftAccess.mc.gameRenderer != null) {
         this.projection = new Matrix4f(projection);
         Camera camera = MinecraftAccess.mc.gameRenderer.getMainCamera();
         this.cameraPosition = camera.getPosition();
         this.inverseCameraRotation.set(camera.rotation()).conjugate();
      }
   }

   VBSuckerDebugRenderer(VBSucker module) {
      this.module = module;
   }

   List<String> getHudLines() {
      return this.hudLines;
   }

   List<String> buildHudLines(List<VBSuckerTargetPlanner.TargetEntry> targets) {
      String routeState = this.module.getPathingController().getStatusText();
      VBSuckerTargetPlanner.TargetEntry currentTarget = targets != null && !targets.isEmpty()
         ? targets.get(0)
         : null;
      List<String> lines = new ArrayList<>();
      lines.add("Saker [" + routeState + "]");
      lines.add(
         "Targets: " + (targets == null ? 0 : targets.size()) + "  Range: " + this.module.getSearchRadius().getValue()
      );
      lines.add(currentTarget == null ? NO_CURRENT_TARGET_TEXT : "Current: " + currentTarget.getQueueName());
      if (targets != null) {
         for (int index = 0; index < Math.min(4, targets.size()); index++) {
            lines.add(
               "#" + (index + 1) + ": " + targets.get(index).getQueueName()
            );
         }
      }

      return lines;
   }

   private void emitBoxEdges(BufferBuilder buffer, AABB box, Vec3 cameraPosition, float[] color) {
      double minX = box.minX - cameraPosition.x;
      double minY = box.minY - cameraPosition.y;
      double minZ = box.minZ - cameraPosition.z;
      double maxX = box.maxX - cameraPosition.x;
      double maxY = box.maxY - cameraPosition.y;
      double maxZ = box.maxZ - cameraPosition.z;
      this.emitLine(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         maxZ,
         minX,
         minY,
         maxZ,
         color
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         maxZ,
         minX,
         minY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ,
         color
      );
      this.emitLine(
         buffer,
         minX,
         maxY,
         maxZ,
         minX,
         maxY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         minZ,
         minX,
         maxY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ,
         color
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         color
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         maxZ,
         minX,
         maxY,
         maxZ,
         color
      );
   }

   private void renderName(VBSuckerDebugRenderer.NameSnap name, Vec3 screenPosition, GuiGraphics graphics) {
      FontRenderer font = Fonts.SUS_MEDIUM.get(NAME_FONT_SIZE);
      float padding = NAME_PADDING;
      float iconSize = ITEM_ICON_SIZE;
      float itemNameGap = ITEM_NAME_GAP;
      float labelWidth = font.stringWidth(name.label());
      float lineHeight = font.fontSize();
      float panelWidth = labelWidth
         + padding * 2.0F
         + iconSize
         + itemNameGap;
      float panelHeight = Math.max(iconSize, lineHeight) + padding * 2.0F;
      float panelX = (float)screenPosition.x - panelWidth / 2.0F;
      float panelY = (float)screenPosition.y - panelHeight;
      sg.ShaderGuiDrawing.Rounded.draw(
         panelX,
         panelY,
         panelWidth,
         panelHeight,
         NAME_PANEL_RADIUS,
         ColorUtils.argb(22, 22, 22, 145)
      );
      sg.ShaderGuiDrawing.ItemTexture.draw(
         graphics,
         name.stack(),
         panelX + padding,
         panelY + (panelHeight - iconSize) / 2.0F,
         iconSize,
         ColorUtils.argb(255, 255, 255, 255)
      );
      font.drawString(
         name.label(),
         panelX + padding + iconSize + itemNameGap,
         panelY + (panelHeight - lineHeight) / 2.0F,
         name.color()
      );
   }

   private Vec3 project(double x, double y, double z) {
      if (this.projection == null) {
         return null;
      }

      Vector3f cameraVector = new Vector3f(
         (float)(x - this.cameraPosition.x), (float)(y - this.cameraPosition.y), (float)(z - this.cameraPosition.z)
      );
      this.inverseCameraRotation.transform(cameraVector);
      Vector4f clipVector = this.projection.transform(new Vector4f(cameraVector, 1.0F));
      float nearClipW = MIN_CLIP_W;
      if (clipVector.w <= nearClipW) {
         return null;
      }

      float screenX = (clipVector.x / clipVector.w + 1.0F) * SCREEN_X_SCALE * this.screenWidth;
      float screenY = (1.0F - clipVector.y / clipVector.w) * SCREEN_Y_SCALE * this.screenHeight;
      return new Vec3(screenX, screenY, clipVector.z / clipVector.w);
   }

   void updateSnapshots(List<VBSuckerTargetPlanner.TargetEntry> targets) {
      List<VBSuckerTargetPlanner.TargetEntry> orderedTargets = this.prioritizeCurrentTarget(targets);
      double pathYOffset = this.module.getVbSettings().rendering().pathYOffset();
      double nameYOffset = this.module.getVbSettings().rendering().nameYOffset();
      List<Vec3> pathPoints = new ArrayList<>();
      List<VBSuckerDebugRenderer.BoxSnap> boxes = new ArrayList<>();
      List<VBSuckerDebugRenderer.NameSnap> names = new ArrayList<>();
      int targetIndex = 0;

      for (VBSuckerTargetPlanner.TargetEntry target : orderedTargets) {
         if (target.entity() != null && target.entity().isAlive()) {
            pathPoints.add(target.exactPos().add(0.0, pathYOffset, 0.0));
            int boxColor = targetIndex == 0
               ? ColorUtils.argb(45, 255, 120, 220)
               : (targetIndex == 1 ? ColorUtils.argb(255, 195, 65, 220) : ColorUtils.argb(255, 130, 75, 180));
            boxes.add(
               new VBSuckerDebugRenderer.BoxSnap(target.entity().getBoundingBox().inflate(BOX_INFLATION), boxColor)
            );
            String label = "#"
               + (targetIndex + 1)
               + (targetIndex == 0 ? CURRENT_TARGET_SUFFIX : NEXT_TARGET_SUFFIX)
               + ": "
               + target.getQueueName();
            int nameColor = targetIndex == 0
               ? ColorUtils.argb(95, 255, 155, 255)
               : (targetIndex == 1 ? ColorUtils.argb(255, 225, 130, 255) : ColorUtils.argb(255, 255, 255, 255));
            names.add(
               new VBSuckerDebugRenderer.NameSnap(
                  target.exactPos().add(0.0, nameYOffset, 0.0),
                  label,
                  target.entity().getItem().copy(),
                  nameColor
               )
            );
            targetIndex++;
         }
      }

      this.pathPoints = pathPoints;
      this.boxSnapshots = boxes;
      this.nameSnapshots = names;
      this.hudLines = this.buildHudLines(targets);
      this.patrolPoints = new ArrayList<>(this.module.getTargetPlanner().patrolPoints());
      this.patrolCenter = this.module.getTargetPlanner().patrolCenter();
      this.patrolling = this.module.getPathingController().isStandbyGoto();
      this.activePatrolIndex = this.module.getPathingController().getStandbyPathHighlightIndex();
   }

   void renderOverlay(GuiGraphics graphics) {
      if (graphics != null && this.projection != null) {
         this.screenWidth = MinecraftAccess.mc.getWindow().getGuiScaledWidth();
         this.screenHeight = MinecraftAccess.mc.getWindow().getGuiScaledHeight();
         boolean renderNames = this.module.getRenderNames().getValue() && !this.nameSnapshots.isEmpty();
         if (renderNames || this.module.getRenderHud().getValue()) {
            if (renderNames) {
               this.nameSnapshots.forEach(name -> {
                  Vec3 screenPosition = this.project(name.pos().x, name.pos().y, name.pos().z);
                  if (screenPosition != null) {
                     this.renderName(name, screenPosition, graphics);
                  }
               });
            }
         }
      }
   }

   private void emitPatrolCircle(BufferBuilder buffer, Vec3 center, double radius, Vec3 cameraPosition) {
      int minSegments = 48;
      int fullCircleDegrees = 360;
      int minAngularStep = 6;
      int segments = Math.max(
         minSegments, fullCircleDegrees / Math.max(minAngularStep, this.module.getPatrolPointSpacing().getValue().intValue() / 2)
      );
      float[] color = ColorUtils.toRgba(ColorUtils.argb(72, 184, 255, 230));
      double y = center.y + PATROL_CIRCLE_Y_OFFSET - cameraPosition.y;
      double previousX = center.x + radius - cameraPosition.x;
      double previousZ = center.z - cameraPosition.z;

      for (int segment = 1; segment <= segments; segment++) {
         double angle = FULL_CIRCLE_RADIANS * segment / segments;
         double x = center.x
            + Math.cos(angle) * radius
            - cameraPosition.x;
         double z = center.z
            + Math.sin(angle) * radius
            - cameraPosition.z;
         this.emitLine(
            buffer,
            previousX,
            y,
            previousZ,
            x,
            y,
            z,
            color
         );
         previousX = x;
         previousZ = z;
      }
   }

   void renderWorld() {
      if (this.module.getRenderBoxes().getValue() && MinecraftAccess.mc.player != null && MinecraftAccess.mc.level != null) {
         boolean renderPath = this.pathPoints.size() >= 2;
         Vec3 patrolCenter = this.patrolCenter;
         List<BlockPos> patrolPoints = this.patrolPoints;
         boolean renderPatrol = this.patrolling && patrolCenter != null && !patrolPoints.isEmpty();
         if (renderPath || !this.boxSnapshots.isEmpty() || renderPatrol) {
            Vec3 cameraPosition = MinecraftAccess.mc.gameRenderer.getMainCamera().getPosition();
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
            if (renderPath) {
               float[] pathColor = ColorUtils.toRgba(
                  ColorUtils.argb(95, 255, 155, Math.round(PATH_ALPHA_SCALE * this.module.getVbSettings().rendering().alpha()))
               );

               for (int pathIndex = 1; pathIndex < this.pathPoints.size(); pathIndex++) {
                  Vec3 startPoint = this.pathPoints.get(pathIndex - 1);
                  Vec3 endPoint = this.pathPoints.get(pathIndex);
                  this.emitLine(
                     buffer,
                     startPoint.x - cameraPosition.x,
                     startPoint.y - cameraPosition.y,
                     startPoint.z - cameraPosition.z,
                     endPoint.x - cameraPosition.x,
                     endPoint.y - cameraPosition.y,
                     endPoint.z - cameraPosition.z,
                     pathColor
                  );
               }
            }

            for (VBSuckerDebugRenderer.BoxSnap box : this.boxSnapshots) {
               this.emitBoxEdges(
                  buffer,
                  box.box(),
                  cameraPosition,
                  ColorUtils.toRgba(box.color())
               );
            }

            if (renderPatrol) {
               this.emitPatrolCircle(buffer, patrolCenter, this.module.getPatrolRadius(), cameraPosition);

               for (int patrolIndex = 0; patrolIndex < patrolPoints.size(); patrolIndex++) {
                  BlockPos patrolPoint = patrolPoints.get(patrolIndex);
                  float[] patrolColor = ColorUtils.toRgba(
                     patrolIndex == this.activePatrolIndex ? ColorUtils.argb(70, 255, 120, 240) : ColorUtils.argb(80, 180, 255, 220)
                  );
                  this.emitBoxEdges(
                     buffer,
                     new AABB(
                        patrolPoint.getX() + PATROL_BOX_MIN_X_OFFSET,
                        patrolPoint.getY(),
                        patrolPoint.getZ() + PATROL_BOX_MIN_Z_OFFSET,
                        patrolPoint.getX() + PATROL_BOX_MAX_X_OFFSET,
                        patrolPoint.getY() + PATROL_BOX_HEIGHT,
                        patrolPoint.getZ() + PATROL_BOX_MAX_Z_OFFSET
                     ),
                     cameraPosition,
                     patrolColor
                  );
               }
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
         }
      }
   }

   private List<VBSuckerTargetPlanner.TargetEntry> prioritizeCurrentTarget(List<VBSuckerTargetPlanner.TargetEntry> targets) {
      if (targets != null && !targets.isEmpty()) {
         Integer currentEntityId = this.module.getPathingController().getCurrentTargetId();
         if (currentEntityId == null) {
            return targets;
         }

         int currentIndex = -1;

         for (int index = 0; index < targets.size(); index++) {
            VBSuckerTargetPlanner.TargetEntry target = targets.get(index);
            if (target != null
               && target.entity() != null
               && target.entity().getId() == currentEntityId) {
               currentIndex = index;
               break;
            }
         }

         if (currentIndex <= 0) {
            return targets;
         }

         List<VBSuckerTargetPlanner.TargetEntry> orderedTargets = new ArrayList<>(targets.size());
         orderedTargets.add(targets.get(currentIndex));

         for (int remainingIndex = 0; remainingIndex < targets.size(); remainingIndex++) {
            if (remainingIndex != currentIndex) {
               orderedTargets.add(targets.get(remainingIndex));
            }
         }

         return orderedTargets;
      } else {
         return targets;
      }
   }

   private void renderHud(List<String> lines, GuiGraphics graphics) {
      FontRenderer font = Fonts.SUS_MEDIUM.get(HUD_FONT_SIZE);
      float padding = HUD_PADDING;
      float lineHeight = font.fontSize() + 2.0F;
      float maxWidth = 0.0F;

      for (String line : lines) {
         maxWidth = Math.max(maxWidth, font.stringWidth(line));
      }

      float x = HUD_X;
      float y = HUD_Y;
      float panelHeight = lineHeight * lines.size() + padding * 2.0F;
      sg.ShaderGuiDrawing.Rounded.draw(
         x,
         y,
         maxWidth + padding * 2.0F,
         panelHeight,
         HUD_PANEL_RADIUS,
         ColorUtils.argb(15, 15, 15, 140)
      );

      for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
         font.drawString(
            lines.get(lineIndex),
            x + padding,
            y + padding + lineHeight * lineIndex,
            lineIndex == 0
               ? ColorUtils.argb(95, 255, 155, 255)
               : (lineIndex <= 2 ? ColorUtils.argb(220, 220, 220, 255) : ColorUtils.argb(170, 205, 255, 255))
         );
      }
   }

   private record BoxSnap(AABB box, int color) {
   }

   private record NameSnap(Vec3 pos, String label, ItemStack stack, int color) {
   }
}
