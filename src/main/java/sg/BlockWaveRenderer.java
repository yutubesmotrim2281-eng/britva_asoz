package sg;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class BlockWaveRenderer {
   private static final float DEFAULT_WAVE_BAND_WIDTH = 1.1F;
   private static final long OUTLINE_PHASE_TICK_PERIOD = 24000L;
   private static final float TICKS_TO_SECONDS = 0.05F;
   private static final float OUTLINE_PHASE_SPEED = 0.9F;
   private static final float INSTANCE_ALPHA_CUTOFF = 0.01F;
   private static final float INSTANCE_FILL_ALPHA = 0.35F;
   private static final float INSTANCE_OUTLINE_ALPHA = 0.6F;
   private static final float FILL_ALPHA_CUTOFF = 0.01F;
   private static final float FILL_ALPHA_FACTOR = 0.35F;
   private static final float OUTLINE_ALPHA_CUTOFF = 0.01F;
   private static final float OUTLINE_SECONDARY_ALPHA_FACTOR = 0.6F;
   private static final float WAVE_BAND_WIDTH = 1.1F;

   private static float waveWeight(float blockDistance, float waveRadius) {
      return Mth.clamp(1.0F - Math.abs(blockDistance - waveRadius) / WAVE_BAND_WIDTH, 0.0F, 1.0F);
   }

   static boolean appendFilledBoxes(
      BufferBuilder buffer,
      List<sg.BlockHitWaveState.Wave> waves,
      Vec3 cameraPosition,
      float pixelScale,
      float opacity,
      long worldTicks,
      float partialTick
   ) {
      boolean hasGeometry = false;

      for (sg.BlockHitWaveState.Wave wave : waves) {
         float progress = wave.progress(worldTicks, partialTick);
         float radius = wave.radius(progress);
         float fadeAlpha = (1.0F - progress) * opacity;

         for (int blockIndex = 0; blockIndex < wave.blockCount(); blockIndex++) {
            float blockAlpha = waveWeight(wave.distance(blockIndex), radius)
               * fadeAlpha;
            if (!(blockAlpha <= FILL_ALPHA_CUTOFF)) {
               sg.WorldOverlayGeometry.appendBoxFill(
                  buffer,
                  wave.positionComponent(blockIndex, 0) - (float)cameraPosition.x(),
                  wave.positionComponent(blockIndex, 1) - (float)cameraPosition.y(),
                  wave.positionComponent(blockIndex, 2) - (float)cameraPosition.z(),
                  wave.sizeComponent(blockIndex, 0),
                  0.0F,
                  0.0F,
                  0.0F,
                  wave.sizeComponent(blockIndex, 1),
                  0.0F,
                  0.0F,
                  0.0F,
                  wave.sizeComponent(blockIndex, 2),
                  sg.WorldOverlayGeometry.withAlpha(wave.color(), blockAlpha * FILL_ALPHA_FACTOR),
                  pixelScale
               );
               hasGeometry = true;
            }
         }
      }

      return hasGeometry;
   }

   public static void render(Camera camera, long worldTicks, float partialTick) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.criticalEffectEnabled) {
         List<sg.BlockHitWaveState.Wave> waves = sg.BlockHitWaveState.activeWaves(worldTicks);
         if (!waves.isEmpty()) {
            Vec3 cameraPosition = camera.getPosition();
            float pixelScale = sg.WorldOverlayGeometry.worldUnitsPerPixel();
            float phaseSeconds = ((float)(worldTicks % OUTLINE_PHASE_TICK_PERIOD) + partialTick) * TICKS_TO_SECONDS;
            Objects.requireNonNull(settings);
            float outlinePhase = phaseSeconds * OUTLINE_PHASE_SPEED;
            float opacity = Mth.clamp(settings.criticalEffectBrightness, 0.0F, 1.0F);
            if (sg.PlayerPoseEffectRenderer.canUseInstancing()) {
               renderInstances(
                  waves,
                  cameraPosition,
                  pixelScale,
                  opacity,
                  worldTicks,
                  partialTick
               );
            } else {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
               boolean hasFills = appendFilledBoxes(
                  buffer,
                  waves,
                  cameraPosition,
                  pixelScale,
                  opacity,
                  worldTicks,
                  partialTick
               );
               boolean hasOutlines = appendOutlines(
                  buffer,
                  waves,
                  cameraPosition,
                  pixelScale,
                  outlinePhase,
                  opacity,
                  worldTicks,
                  partialTick
               );
               MeshData mesh = buffer.build();
               if (mesh != null) {
                  if (!hasFills && !hasOutlines) {
                     mesh.close();
                  } else {
                     RenderType.abilityPreview().draw(mesh);
                  }
               }
            }
         }
      }
   }

   static boolean appendOutlines(
      BufferBuilder buffer,
      List<sg.BlockHitWaveState.Wave> waves,
      Vec3 cameraPosition,
      float pixelScale,
      float outlinePhase,
      float opacity,
      long worldTicks,
      float partialTick
   ) {
      boolean hasGeometry = false;

      for (sg.BlockHitWaveState.Wave wave : waves) {
         float progress = wave.progress(worldTicks, partialTick);
         float radius = wave.radius(progress);
         float fadeAlpha = (1.0F - progress) * opacity;
         int color = wave.color();

         for (int blockIndex = 0; blockIndex < wave.blockCount(); blockIndex++) {
            float blockAlpha = waveWeight(wave.distance(blockIndex), radius)
               * fadeAlpha;
            if (!(blockAlpha <= OUTLINE_ALPHA_CUTOFF)) {
               sg.WorldOverlayGeometry.appendBoxOutline(
                  buffer,
                  wave.positionComponent(blockIndex, 0) - (float)cameraPosition.x(),
                  wave.positionComponent(blockIndex, 1) - (float)cameraPosition.y(),
                  wave.positionComponent(blockIndex, 2) - (float)cameraPosition.z(),
                  wave.sizeComponent(blockIndex, 0),
                  0.0F,
                  0.0F,
                  0.0F,
                  wave.sizeComponent(blockIndex, 1),
                  0.0F,
                  0.0F,
                  0.0F,
                  wave.sizeComponent(blockIndex, 2),
                  sg.WorldOverlayGeometry.withAlpha(color, blockAlpha * OUTLINE_SECONDARY_ALPHA_FACTOR),
                  sg.WorldOverlayGeometry.withAlpha(color, blockAlpha),
                  outlinePhase,
                  pixelScale,
                  false
               );
               hasGeometry = true;
            }
         }
      }

      return hasGeometry;
   }

   private static void renderInstances(
      List<sg.BlockHitWaveState.Wave> waves,
      Vec3 cameraPosition,
      float pixelScale,
      float opacity,
      long worldTicks,
      float partialTick
   ) {
      for (sg.BlockHitWaveState.Wave wave : waves) {
         float progress = wave.progress(worldTicks, partialTick);
         float radius = wave.radius(progress);
         float fadeAlpha = (1.0F - progress) * opacity;
         FloatBuffer instances = sg.PlayerPoseEffectRenderer.beginInstances();
         int instanceCount = 0;
         int instanceCapacity = sg.PlayerPoseEffectRenderer.remainingInstanceCapacity();

         for (int blockIndex = 0;
            blockIndex < wave.blockCount() && instanceCount < instanceCapacity;
            blockIndex++
         ) {
            float blockAlpha = waveWeight(wave.distance(blockIndex), radius)
               * fadeAlpha;
            if (!(blockAlpha <= INSTANCE_ALPHA_CUTOFF)) {
               sg.PlayerPoseEffectRenderer.appendAxisAlignedInstance(
                  instances,
                  wave.positionComponent(blockIndex, 0) - (float)cameraPosition.x(),
                  wave.positionComponent(blockIndex, 1) - (float)cameraPosition.y(),
                  wave.positionComponent(blockIndex, 2) - (float)cameraPosition.z(),
                  wave.sizeComponent(blockIndex, 0),
                  wave.sizeComponent(blockIndex, 1),
                  wave.sizeComponent(blockIndex, 2),
                  false,
                  blockAlpha
               );
               instanceCount++;
            }
         }

         if (instanceCount != 0) {
            instances.flip();
            sg.PlayerPoseEffectRenderer.drawInstances(
               instanceCount, 0.0F, pixelScale, wave.color(), INSTANCE_FILL_ALPHA, INSTANCE_OUTLINE_ALPHA, 1.0F, false
            );
         }
      }
   }
}
