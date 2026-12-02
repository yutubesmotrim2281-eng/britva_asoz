package britva.client.module.impl.player;

import britva.client.event.Subscribe;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.event.impl.MouseBindEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.SmoothRotationHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import sg.WorldLineQuads;
import com.mojang.blaze3d.vertex.BufferUploader;

public class EndHelper extends Module {
   public BooleanSetting highlightPots;
   KeybindSetting breakPotKeybind;
   public BooleanSetting highlightBrushableBlocks;
   public SliderSetting searchRadius;
   public SliderSetting brushableBlockCount;
   private boolean breakRequested;
   private final List<BlockPos> potPositions;
   private final List<BlockPos> brushablePositions;
   private BlockPos targetPot;
   private long lastScanMillis;
   private static final String MODULE_NAME = "EndHelper";
   private static final String DESCRIPTION = "Помогает искать в эндер мире ";
   private static final String POTS_LABEL = "Вазы";
   private static final String BREAK_POT_KEYBIND_LABEL = "Ломать вазу";
   private static final String BRUSHABLE_BLOCKS_LABEL = "Песок";
   private static final String SEARCH_RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_SEARCH_RADIUS = 32.0F;
   private static final float MIN_SEARCH_RADIUS = 10.0F;
   private static final float MAX_SEARCH_RADIUS = 128.0F;
   private static final String BRUSHABLE_BLOCK_COUNT_LABEL = "Кол-во песка";
   private static final float MAX_BRUSHABLE_BLOCK_COUNT = 3.0F;
   private static final double MAX_BREAK_DISTANCE_SQUARED = 16.0;
   private static final double YAW_OFFSET = 90.0;
   private static final float MAX_ROTATION_ERROR = 3.0F;
   private static final double OUTLINE_WIDTH = 1.5;
   private static final long SCAN_INTERVAL_MILLIS = 500L;
   private static final double INITIAL_NEAREST_DISTANCE = Double.MAX_VALUE;

   private void aimAndBreakTargetPot() {
      if (this.targetPot == null) {
         this.breakRequested = false;
      } else {
         BlockPos targetPos = this.targetPot;
         Vec3 targetCenter = Vec3.atCenterOf(targetPos);
         Vec3 eyePosition = mc.player.getEyePosition();
         if (eyePosition.distanceToSqr(targetCenter) > MAX_BREAK_DISTANCE_SQUARED) {
            this.breakRequested = false;
         } else {
            double deltaX = targetCenter.x - eyePosition.x;
            double deltaY = targetCenter.y - eyePosition.y;
            double deltaZ = targetCenter.z - eyePosition.z;
            double horizontalDistance = Math.sqrt(
               deltaX * deltaX + deltaZ * deltaZ
            );
            float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - YAW_OFFSET);
            float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
            Rotation targetRotation = new Rotation(targetYaw, targetPitch);
            SmoothRotationHandler.aim(targetRotation, 1.0F, 1.0F, 5, 10);
            if (new Rotation(mc.player).angularDistance(targetRotation) <= MAX_ROTATION_ERROR) {
               Direction face = this.faceTowardEye(eyePosition, targetPos);
               mc.gameMode.startDestroyBlock(targetPos, face);
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.breakRequested = false;
            }
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (this.breakRequested) {
         if (mc.level != null && mc.player != null && mc.gameMode != null) {
            this.refreshBlockPositions();
            this.aimAndBreakTargetPot();
         } else {
            this.breakRequested = false;
         }
      }
   }

   public EndHelper() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
      this.highlightPots = new BooleanSetting(POTS_LABEL, true);
      this.breakPotKeybind = new KeybindSetting(BREAK_POT_KEYBIND_LABEL, "", -1);
      this.highlightBrushableBlocks = new BooleanSetting(BRUSHABLE_BLOCKS_LABEL, true);
      this.searchRadius = new SliderSetting(SEARCH_RADIUS_LABEL, DEFAULT_SEARCH_RADIUS, MIN_SEARCH_RADIUS, MAX_SEARCH_RADIUS, 1.0F, true);
      this.brushableBlockCount = new SliderSetting(BRUSHABLE_BLOCK_COUNT_LABEL, 1.0F, 1.0F, MAX_BRUSHABLE_BLOCK_COUNT, 1.0F, true).visibleWhen(() -> this.highlightBrushableBlocks.getValue());
      this.breakRequested = false;
      this.potPositions = new ArrayList<>();
      this.brushablePositions = new ArrayList<>();
      this.targetPot = null;
      this.lastScanMillis = 0L;
      this.addSettings(this.highlightPots, this.breakPotKeybind, this.highlightBrushableBlocks, this.searchRadius, this.brushableBlockCount);
   }

   @Subscribe
   public void onKeyboardBind(KeyboardBindEvent event) {
      if (event.getAction() == 1 && this.breakPotKeybind.getValue() == event.getKey()) {
         this.breakRequested = true;
      }
   }

   private Direction faceTowardEye(Vec3 eyePosition, BlockPos blockPos) {
      Vec3 blockCenter = Vec3.atCenterOf(blockPos);
      double deltaX = eyePosition.x - blockCenter.x;
      double deltaY = eyePosition.y - blockCenter.y;
      double deltaZ = eyePosition.z - blockCenter.z;
      double absX = Math.abs(deltaX);
      double absY = Math.abs(deltaY);
      double absZ = Math.abs(deltaZ);
      if (absX >= absY && absX >= absZ) {
         return deltaX > 0.0 ? Direction.EAST : Direction.WEST;
      } else if (absY >= absZ) {
         return deltaY > 0.0 ? Direction.UP : Direction.DOWN;
      } else {
         return deltaZ > 0.0 ? Direction.SOUTH : Direction.NORTH;
      }
   }

   @Subscribe
   public void onMouseBind(MouseBindEvent event) {
      if (event.getAction() == 1 && this.breakPotKeybind.getValue() == event.getKey()) {
         this.breakRequested = true;
      }
   }

   private void refreshBlockPositions() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastScanMillis >= SCAN_INTERVAL_MILLIS) {
         this.lastScanMillis = nowMillis;
         this.potPositions.clear();
         this.brushablePositions.clear();
         int radius = this.searchRadius.getValue().intValue();
         int chunkRadius = Math.max(1, (radius >> 4) + 1);
         int playerChunkX = mc.player.chunkPosition().x;
         int playerChunkZ = mc.player.chunkPosition().z;
         BlockPos playerPos = mc.player.blockPosition();
         int radiusSquared = radius * radius;
         BlockPos nearestPot = null;
         double nearestDistanceSquared = INITIAL_NEAREST_DISTANCE;
         List<BlockPos> brushableCandidates = new ArrayList<>();

         for (int chunkX = playerChunkX - chunkRadius;
            chunkX <= playerChunkX + chunkRadius;
            chunkX++
         ) {
            for (int chunkZ = playerChunkZ - chunkRadius;
               chunkZ <= playerChunkZ + chunkRadius;
               chunkZ++
            ) {
               LevelChunk chunk = mc.level.getChunkSource().getChunkNow(chunkX, chunkZ);
               if (chunk != null) {
                  for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                     BlockPos blockPos = blockEntity.getBlockPos();
                     double distanceSquared = playerPos.distSqr(blockPos);
                     if (!(distanceSquared > radiusSquared)) {
                        if (this.highlightPots.getValue() && blockEntity instanceof DecoratedPotBlockEntity) {
                           this.potPositions.add(blockPos);
                           if (distanceSquared < nearestDistanceSquared) {
                              nearestDistanceSquared = distanceSquared;
                              nearestPot = blockPos;
                           }
                        } else if (this.highlightBrushableBlocks.getValue() && blockEntity instanceof BrushableBlockEntity) {
                           brushableCandidates.add(blockPos);
                        }
                     }
                  }
               }
            }
         }

         this.targetPot = nearestPot;
         if (!brushableCandidates.isEmpty()) {
            brushableCandidates.sort(Comparator.comparingDouble(playerPos::distSqr));
            int shownBrushableCount = Math.min(this.brushableBlockCount.getValue().intValue(), brushableCandidates.size());
            this.brushablePositions.addAll(brushableCandidates.subList(0, shownBrushableCount));
         }
      }
   }

   @Subscribe
   public void onPostWorldRender(RenderEvent.WorldRenderStageEvent.PostWorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         this.refreshBlockPositions();
         if (!this.potPositions.isEmpty() || !this.brushablePositions.isEmpty()) {
            float partialTick = event.getPartialTick();
            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            float[] potColor = ColorUtils.toRgba(new Color(210, 180, 140).getRGB());
            float[] brushableColor = ColorUtils.toRgba(new Color(255, 226, 122).getRGB());
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            BufferBuilder buffer = sg.WorldLineQuads.begin();
            double lineHalfWidth = sg.WorldLineQuads.screenWidthScale(OUTLINE_WIDTH);

            for (BlockPos potPos : this.potPositions) {
               double potX = potPos.getX() - cameraPosition.x;
               double potY = potPos.getY() - cameraPosition.y;
               double potZ = potPos.getZ() - cameraPosition.z;
               sg.WorldLineQuads.appendBoxOutline(
                  buffer,
                  potX,
                  potY,
                  potZ,
                  potX + 1.0,
                  potY + 1.0,
                  potZ + 1.0,
                  lineHalfWidth,
                  potColor
               );
            }

            for (BlockPos brushablePos : this.brushablePositions) {
               double brushableX = brushablePos.getX() - cameraPosition.x;
               double brushableY = brushablePos.getY() - cameraPosition.y;
               double brushableZ = brushablePos.getZ() - cameraPosition.z;
               sg.WorldLineQuads.appendBoxOutline(
                  buffer,
                  brushableX,
                  brushableY,
                  brushableZ,
                  brushableX + 1.0,
                  brushableY + 1.0,
                  brushableZ + 1.0,
                  lineHalfWidth,
                  brushableColor
               );
            }

            com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
         }
      }
   }
}
