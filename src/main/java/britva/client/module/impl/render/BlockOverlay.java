package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.render.ColorUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.MenuWorldManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

public class BlockOverlay extends Module {
   private final Animation visibilityAnimation = new Animation();
   private final Animation shapeAnimation = new Animation();
   private List<AABB> fromBoxes = new ArrayList<>();
   private List<AABB> toBoxes = new ArrayList<>();
   private boolean hasTarget = false;
   private boolean initialized = false;
   private BlockPos targetPosition = null;
   private static final String MODULE_NAME = "BlockOverlay";
   private static final String MODULE_DESCRIPTION = "Показывает блок на который вы навелись";
   private static final double MIN_VISIBLE_PROGRESS = 0.01;
   private static final double BASE_BOX_SCALE = 0.85;
   private static final double VISIBILITY_BOX_SCALE = 0.15;
   private static final float RED_NORMALIZER = 255.0F;
   private static final float GREEN_NORMALIZER = 255.0F;
   private static final float BLUE_NORMALIZER = 255.0F;
   private static final double INTERPOLATED_CENTER_X_SCALE = 0.5;
   private static final double INTERPOLATED_CENTER_Y_SCALE = 0.5;
   private static final double INTERPOLATED_CENTER_Z_SCALE = 0.5;
   private static final double EMPTY_BOX_MIN_X = 0.5;
   private static final double EMPTY_BOX_MIN_Y = 0.5;
   private static final double EMPTY_BOX_MIN_Z = 0.5;
   private static final double EMPTY_BOX_MAX_X = 0.5;
   private static final double EMPTY_BOX_MAX_Y = 0.5;
   private static final double EMPTY_BOX_MAX_Z = 0.5;
   private static final double COLLAPSED_CENTER_X_SCALE = 0.5;
   private static final double COLLAPSED_CENTER_Y_SCALE = 0.5;
   private static final double COLLAPSED_CENTER_Z_SCALE = 0.5;
   private static final double TRANSITION_DURATION = 0.75;
   private static final String GRASS_OPTION = "Трава";

   private AABB getBoxOrCollapsed(List<AABB> boxes, List<AABB> otherBoxes, int index) {
      if (index < boxes.size()) {
         return boxes.get(index);
      }

      AABB otherBox = index < otherBoxes.size()
         ? otherBoxes.get(index)
         : (otherBoxes.isEmpty() ? new AABB(EMPTY_BOX_MIN_X, EMPTY_BOX_MIN_Y, EMPTY_BOX_MIN_Z, EMPTY_BOX_MAX_X, EMPTY_BOX_MAX_Y, EMPTY_BOX_MAX_Z) : otherBoxes.get(otherBoxes.size() - 1));
      double centerX = (otherBox.minX + otherBox.maxX) * COLLAPSED_CENTER_X_SCALE;
      double centerY = (otherBox.minY + otherBox.maxY) * COLLAPSED_CENTER_Y_SCALE;
      double centerZ = (otherBox.minZ + otherBox.maxZ) * COLLAPSED_CENTER_Z_SCALE;
      return new AABB(
         centerX,
         centerY,
         centerZ,
         centerX,
         centerY,
         centerZ
      );
   }

   private void emitLine(
      BufferBuilder buffer,
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      buffer.addVertex((float)startX, (float)startY, (float)startZ)
         .setColor(red, green, blue, alpha);
      buffer.addVertex((float)endX, (float)endY, (float)endZ)
         .setColor(red, green, blue, alpha);
   }

   private void clearTarget(double duration) {
      if (this.hasTarget) {
         this.visibilityAnimation.animate(0.0, duration, Easings.EXPO_OUT);
      }

      this.hasTarget = false;
      this.targetPosition = null;
   }

   private List<AABB> interpolateBoxes(double progress) {
      int boxCount = Math.max(this.fromBoxes.size(), this.toBoxes.size());
      List<AABB> boxes = new ArrayList<>();

      for (int index = 0; index < boxCount; index++) {
         AABB fromBox = this.getBoxOrCollapsed(this.fromBoxes, this.toBoxes, index);
         AABB toBox = this.getBoxOrCollapsed(this.toBoxes, this.fromBoxes, index);
         boxes.add(
            new AABB(
               fromBox.minX + (toBox.minX - fromBox.minX) * progress,
               fromBox.minY + (toBox.minY - fromBox.minY) * progress,
               fromBox.minZ + (toBox.minZ - fromBox.minZ) * progress,
               fromBox.maxX + (toBox.maxX - fromBox.maxX) * progress,
               fromBox.maxY + (toBox.maxY - fromBox.maxY) * progress,
               fromBox.maxZ + (toBox.maxZ - fromBox.maxZ) * progress
            )
         );
      }

      return boxes;
   }

   private void updateTarget() {
      double duration = TRANSITION_DURATION;
      HitResult hitResult = mc.hitResult;
      boolean hitBlock = hitResult != null && hitResult.getType() == HitResult.Type.BLOCK;
      if (hitBlock) {
         BlockPos position = ((BlockHitResult)hitResult).getBlockPos();
         BlockState state = mc.level.getBlockState(position);
         if (state.isAir() || this.shouldHideGrass(state)) {
            this.clearTarget(duration);
            return;
         }

         if (this.hasTarget && position.equals(this.targetPosition)) {
            return;
         }

         List<AABB> boxes = this.getBlockBoxes(state, position);
         if (!this.initialized) {
            this.fromBoxes = boxes;
            this.toBoxes = boxes;
            this.shapeAnimation.setValue(1.0);
            this.initialized = true;
         } else {
            this.fromBoxes = this.interpolateBoxes(this.shapeAnimation.getValue());
            this.toBoxes = boxes;
            this.shapeAnimation.setValue(0.0);
            this.shapeAnimation.animate(1.0, duration, Easings.EXPO_OUT);
         }

         this.targetPosition = position.immutable();
         if (!this.hasTarget) {
            this.visibilityAnimation.animate(1.0, duration, Easings.EXPO_OUT);
         }

         this.hasTarget = true;
      } else {
         this.clearTarget(duration);
      }
   }

   private void emitBoxEdges(
      BufferBuilder buffer,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      this.emitLine(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         maxZ,
         minX,
         minY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         maxZ,
         minX,
         minY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         minX,
         maxY,
         maxZ,
         minX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         minZ,
         minX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      this.emitLine(
         buffer,
         minX,
         minY,
         maxZ,
         minX,
         maxY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
   }

   private boolean shouldHideGrass(BlockState state) {
      BetterMinecraft module = BetterMinecraft.INSTANCE.get();
      return module != null && module.isEnabled() && BetterMinecraft.enhancementOptions.isSelected(GRASS_OPTION)
         ? state.getBlock() == Blocks.TALL_GRASS
            || state.getBlock() == Blocks.SHORT_GRASS
            || state.getBlock() == Blocks.FERN
            || state.getBlock() == Blocks.LARGE_FERN
            || state.getBlock() == Blocks.SEAGRASS
            || state.getBlock() == Blocks.TALL_SEAGRASS
            || state.is(BlockTags.FLOWERS) && !state.is(BlockTags.LEAVES)
            || state.is(BlockTags.SMALL_FLOWERS)
         : false;
   }

   public BlockOverlay() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.addSettings();
   }

   private List<AABB> getBlockBoxes(BlockState state, BlockPos position) {
      List<AABB> boxes = new ArrayList<>();
      VoxelShape shape = state.getShape(mc.level, position);
      double offsetX = position.getX();
      double offsetY = position.getY();
      double offsetZ = position.getZ();
      if (shape.isEmpty()) {
         boxes.add(
            new AABB(
               offsetX,
               offsetY,
               offsetZ,
               offsetX + 1.0,
               offsetY + 1.0,
               offsetZ + 1.0
            )
         );
      } else {
         shape.forAllBoxes(
            (minX, minY, minZ, maxX, maxY, maxZ) -> boxes.add(
               new AABB(
                  offsetX + minX,
                  offsetY + minY,
                  offsetZ + minZ,
                  offsetX + maxX,
                  offsetY + maxY,
                  offsetZ + maxZ
               )
            )
         );
      }

      return boxes;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         if (!sg.MenuWorldManager.isRenderingMenuWorld()) {
            this.updateTarget();
            this.visibilityAnimation.update();
            this.shapeAnimation.update();
            double visibility = this.visibilityAnimation.getValue();
            if (!(visibility < MIN_VISIBLE_PROGRESS) && this.initialized && !this.toBoxes.isEmpty()) {
               double shapeProgress = this.shapeAnimation.getValue();
               double boxScale = BASE_BOX_SCALE + VISIBILITY_BOX_SCALE * visibility;
               Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
               int color = ColorUtils.getThemeColor();
               float red = ColorUtils.red(color) / RED_NORMALIZER;
               float green = ColorUtils.green(color) / GREEN_NORMALIZER;
               float blue = ColorUtils.blue(color) / BLUE_NORMALIZER;
               float alpha = (float)visibility;
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableDepthTest();
               RenderSystem.lineWidth(1.0F);
               RenderSystem.setShader(CoreShaders.POSITION_COLOR);
               Tesselator tesselator = Tesselator.getInstance();
               BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
               int boxCount = Math.max(this.fromBoxes.size(), this.toBoxes.size());

               for (int index = 0; index < boxCount; index++) {
                  AABB fromBox = this.getBoxOrCollapsed(this.fromBoxes, this.toBoxes, index);
                  AABB toBox = this.getBoxOrCollapsed(this.toBoxes, this.fromBoxes, index);
                  double minX = fromBox.minX
                     + (toBox.minX - fromBox.minX) * shapeProgress;
                  double minY = fromBox.minY
                     + (toBox.minY - fromBox.minY) * shapeProgress;
                  double minZ = fromBox.minZ
                     + (toBox.minZ - fromBox.minZ) * shapeProgress;
                  double maxX = fromBox.maxX
                     + (toBox.maxX - fromBox.maxX) * shapeProgress;
                  double maxY = fromBox.maxY
                     + (toBox.maxY - fromBox.maxY) * shapeProgress;
                  double maxZ = fromBox.maxZ
                     + (toBox.maxZ - fromBox.maxZ) * shapeProgress;
                  double centerX = (minX + maxX) * INTERPOLATED_CENTER_X_SCALE;
                  double centerY = (minY + maxY) * INTERPOLATED_CENTER_Y_SCALE;
                  double centerZ = (minZ + maxZ) * INTERPOLATED_CENTER_Z_SCALE;
                  double renderMinX = centerX
                     + (minX - centerX) * boxScale
                     - cameraPosition.x;
                  double renderMinY = centerY
                     + (minY - centerY) * boxScale
                     - cameraPosition.y;
                  double renderMinZ = centerZ
                     + (minZ - centerZ) * boxScale
                     - cameraPosition.z;
                  double renderMaxX = centerX
                     + (maxX - centerX) * boxScale
                     - cameraPosition.x;
                  double renderMaxY = centerY
                     + (maxY - centerY) * boxScale
                     - cameraPosition.y;
                  double renderMaxZ = centerZ
                     + (maxZ - centerZ) * boxScale
                     - cameraPosition.z;
                  this.emitBoxEdges(
                     buffer,
                     renderMinX,
                     renderMinY,
                     renderMinZ,
                     renderMaxX,
                     renderMaxY,
                     renderMaxZ,
                     red,
                     green,
                     blue,
                     alpha
                  );
               }

               com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
               RenderSystem.enableDepthTest();
               RenderSystem.disableBlend();
               RenderSystem.lineWidth(1.0F);
            }
         }
      }
   }
}
