package britva.client.module.impl.render;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import sg.LazyValue;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

public class XrayBypass extends Module {
   public static sg.LazyValue<XrayBypass> INSTANCE = sg.LazyValue.of(() -> Module.getModule(XrayBypass.class));
   private static final float floatValue6 = 250.0F;
   private static final int Й西 = 32;
   private static final long Бш = 1000L;
   private static final long Бж = 2000L;
   private static final double чй = 36.0;
   private static final long БI = 600000L;
   private static final Map<Object, XrayBypass.Store> storesBySession = new WeakHashMap<>();
   private static final boolean ЬМ = false;
   private static long lastDiscoveryMessageMillis;
   private static int suppressedDiscoveryCount;
   private static final String MODULE_NAME = "XrayBypass";
   private static final String MODULE_DESCRIPTION = "Хрей";
   private static final long MINED_ORE_SUPPRESSION_MILLIS = 600000L;
   private static final long DISCOVERY_MESSAGE_INTERVAL_MILLIS = 1000L;
   private static final long CACHE_UPDATE_INTERVAL_MILLIS = 1000L;
   private static final long EXPOSURE_CHECK_INTERVAL_MILLIS = 2000L;
   private static final double MIN_PRUNE_DISTANCE_SQUARED = 36.0;
   private static final long HIDDEN_ORE_SUPPRESSION_MILLIS = 30000L;
   private static final float FADE_DURATION_MILLIS = 250.0F;
   private static final float LINE_WIDTH = 1.5F;
   private static final float SMOOTHSTEP_BASE = 3.0F;
   private static final float MIN_BOX_SCALE = 0.3F;
   private static final float VISIBLE_BOX_SCALE = 0.7F;
   private static final double CENTER_X_OFFSET = 0.5;
   private static final double CENTER_Y_OFFSET = 0.5;
   private static final double CENTER_Z_OFFSET = 0.5;
   private static final double HALF_BOX_SIZE = 0.5;

   private static boolean isSuppressed(XrayBypass.Store store, BlockPos position) {
      Long expiryMillis = store.suppressedUntilMillis.get(position);
      if (expiryMillis == null) {
         return false;
      } else if (System.currentTimeMillis() > expiryMillis) {
         store.suppressedUntilMillis.remove(position);
         return false;
      } else {
         return true;
      }
   }

   private static void ensureOreBox(BlockPos position) {
      if (!getOreBoxes().containsKey(position)) {
         getOreBoxes().put(position, new XrayBypass.OreBox(position));
      }
   }

   public static void forceRescan() {
      getStore().scanMillis = 0L;
   }

   public XrayBypass() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.setGlobalEventListener(true);
   }

   public static Map<BlockPos, XrayBypass.OreBox> getOreBoxes() {
      return getStore().oreBoxes;
   }

   private static XrayBypass.Store getStore() {
      Object sessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
      synchronized (storesBySession) {
         return storesBySession.computeIfAbsent(sessionKey, missingSessionKey -> new XrayBypass.Store());
      }
   }

   public static void suppressOre(BlockPos position, long durationMillis) {
      if (position != null) {
         BlockPos immutablePosition = position.immutable();
         XrayBypass.Store store = getStore();
         store.suppressedUntilMillis.put(immutablePosition, System.currentTimeMillis() + durationMillis);
         store.packetOres.remove(immutablePosition);
         store.exposedOres.remove(immutablePosition);
         store.oreBoxes.remove(immutablePosition);
      }
   }

   private static void announceDiscovery(BlockPos position) {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - lastDiscoveryMessageMillis < DISCOVERY_MESSAGE_INTERVAL_MILLIS) {
         suppressedDiscoveryCount++;
      } else {
         lastDiscoveryMessageMillis = nowMillis;
         String suppressedSuffix = suppressedDiscoveryCount > 0 ? " (и ещё " + suppressedDiscoveryCount + ")" : "";
         suppressedDiscoveryCount = 0;
         ClientChat.send(
            "Нашёл обломок на координатах "
               + position.getX()
               + " "
               + position.getY()
               + " "
               + position.getZ()
               + suppressedSuffix
         );
      }
   }

   private static void pruneOres() {
      if (mc.level != null) {
         XrayBypass.Store store = getStore();
         if (!store.suppressedUntilMillis.isEmpty()) {
            store.suppressedUntilMillis.entrySet().removeIf(suppression -> System.currentTimeMillis() > suppression.getValue());
            if (!store.suppressedUntilMillis.isEmpty()) {
               store.packetOres.removeIf(store.suppressedUntilMillis::containsKey);
               store.exposedOres.removeIf(store.suppressedUntilMillis::containsKey);
               store.oreBoxes.keySet().removeIf(store.suppressedUntilMillis::containsKey);
            }
         }

         store.packetOres.removeIf(position -> !isAncientDebris(position));
         store.exposedOres.removeIf(position -> !isAncientDebris(position));
         long nowMillis = System.currentTimeMillis();
         if (mc.player != null && nowMillis - store.exposureCheckMillis >= EXPOSURE_CHECK_INTERVAL_MILLIS) {
            store.exposureCheckMillis = nowMillis;
            BlockPos playerPosition = mc.player.blockPosition();
            List<BlockPos> toSuppress = new ArrayList<>();

            for (BlockPos exposedPosition : store.exposedOres) {
               if (playerPosition.distSqr(exposedPosition) > MIN_PRUNE_DISTANCE_SQUARED && findOpenDirection(exposedPosition) == null) {
                  toSuppress.add(exposedPosition);
               }
            }

            for (BlockPos position : toSuppress) {
               suppressOre(position, HIDDEN_ORE_SUPPRESSION_MILLIS);
            }
         }

         if (BotSessionManager.getInstance().isContextSwapped()) {
            store.oreBoxes
               .keySet()
               .removeIf(
                  position -> !store.packetOres.contains(position)
                     && !store.exposedOres.contains(position)
               );
         }
      }
   }

   public static boolean isOreSuppressed(BlockPos position) {
      return position != null && isSuppressed(getStore(), position);
   }

   private void emitBoxEdges(
      BufferBuilder buffer,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      float[] color
   ) {
      float red = color[0];
      float green = color[1];
      float blue = color[2];
      float alpha = color[3];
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

   private static boolean isAncientDebris(BlockPos position) {
      return mc.level != null && mc.level.getBlockState(position).getBlock() == Blocks.ANCIENT_DEBRIS;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         long nowMillis = System.currentTimeMillis();
         updateOreCache();
         if (!getOreBoxes().isEmpty()) {
            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            List<XrayBypass.OreBox> visibleBoxes = new ArrayList<>();
            Iterator<Entry<BlockPos, XrayBypass.OreBox>> iterator = getOreBoxes().entrySet().iterator();

            while (iterator.hasNext()) {
               XrayBypass.OreBox box = iterator.next().getValue();
               boolean tracked = getStore().packetOres.contains(box.position)
                  || getStore().exposedOres.contains(box.position);
               box.visible = tracked;
               float deltaProgress = (float)(nowMillis - box.updateMillis) / FADE_DURATION_MILLIS;
               box.updateMillis = nowMillis;
               if (box.visible) {
                  box.visibilityProgress = Math.min(1.0F, box.visibilityProgress + deltaProgress);
               } else {
                  box.visibilityProgress = Math.max(0.0F, box.visibilityProgress - deltaProgress);
               }

               if (!box.visible && box.visibilityProgress <= 0.0F) {
                  iterator.remove();
               } else {
                  visibleBoxes.add(box);
               }
            }

            if (!visibleBoxes.isEmpty()) {
               int themeColor = ColorUtils.getThemeColor();
               float[] color = ColorUtils.toRgba(themeColor);
               color[3] = 1.0F;
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.disableDepthTest();
               RenderSystem.lineWidth(LINE_WIDTH);
               RenderSystem.setShader(CoreShaders.POSITION_COLOR);
               Tesselator tesselator = Tesselator.getInstance();
               BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

               for (XrayBypass.OreBox visibleBox : visibleBoxes) {
                  float progress = visibleBox.visibilityProgress;
                  float easedProgress = progress
                     * progress
                     * (SMOOTHSTEP_BASE - 2.0F * progress);
                  float scale = MIN_BOX_SCALE + VISIBLE_BOX_SCALE * easedProgress;
                  float alpha = color[3] * easedProgress;
                  double centerX = visibleBox.position.getX() + CENTER_X_OFFSET - cameraPosition.x;
                  double centerY = visibleBox.position.getY() + CENTER_Y_OFFSET - cameraPosition.y;
                  double centerZ = visibleBox.position.getZ() + CENTER_Z_OFFSET - cameraPosition.z;
                  double halfSize = HALF_BOX_SIZE * scale;
                  double minX = centerX - halfSize;
                  double minY = centerY - halfSize;
                  double minZ = centerZ - halfSize;
                  double maxX = centerX + halfSize;
                  double maxY = centerY + halfSize;
                  double maxZ = centerZ + halfSize;
                  this.emitBoxEdges(
                     buffer,
                     minX,
                     minY,
                     minZ,
                     maxX,
                     maxY,
                     maxZ,
                     new float[]{color[0], color[1], color[2], alpha}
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

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof ClientboundBlockUpdatePacket blockUpdate
         && blockUpdate.getBlockState().getBlock().equals(Blocks.ANCIENT_DEBRIS)) {
         BlockPos position = blockUpdate.getPos().immutable();
         BotSessionManager.getInstance().executeInCurrentSessionContext(() -> {
            if (!BotSessionManager.getInstance().isContextSwapped()) {
               announceDiscovery(position);
            }

            this.trackPacketOre(position);
         });
      }

      if (event.getPacket() instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
         List<BlockPos> positions = new ArrayList<>();
         sectionUpdate.runUpdates((position, state) -> {
            if (state.getBlock().equals(Blocks.ANCIENT_DEBRIS)) {
               positions.add(position.immutable());
            }
         });
         if (!positions.isEmpty()) {
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> positions.forEach(this::trackPacketOre));
         }
      }
   }

   private static Direction findOpenDirection(BlockPos position) {
      if (mc.level == null) {
         return null;
      }

      for (Direction direction : Direction.values()) {
         if (isOpenBlock(mc.level.getBlockState(position.relative(direction)))
            && isOpenBlock(mc.level.getBlockState(position.relative(direction, 2)))
            && isOpenBlock(mc.level.getBlockState(position.relative(direction, 3)))) {
            return direction;
         }
      }

      return null;
   }

   public static void suppressMinedOre(BlockPos position) {
      suppressOre(position, MINED_ORE_SUPPRESSION_MILLIS);
   }

   private void trackPacketOre(BlockPos position) {
      XrayBypass.Store store = getStore();
      if (!isSuppressed(store, position)) {
         store.packetOres.add(position);
         ensureOreBox(position);
      }
   }

   private static boolean isOpenBlock(BlockState state) {
      return state.isAir() || state.getBlock() == Blocks.LAVA;
   }

   public static void updateOreCache() {
      if (mc.level != null && mc.player != null) {
         XrayBypass.Store store = getStore();
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - store.scanMillis >= CACHE_UPDATE_INTERVAL_MILLIS) {
            store.scanMillis = nowMillis;
            pruneOres();
            scanExposedOres();
         }
      }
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

   private static void scanExposedOres() {
      if (mc.level != null && mc.player != null) {
         if (mc.level.dimension() == Level.NETHER) {
            BlockPos playerPosition = mc.player.blockPosition();
            BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();
            ClientChunkCache chunkCache = mc.level.getChunkSource();

            for (int offsetX = -32; offsetX <= 32; offsetX++) {
               int x = playerPosition.getX() + offsetX;

               for (int offsetZ = -32; offsetZ <= 32; offsetZ++) {
                  int z = playerPosition.getZ() + offsetZ;
                  if (chunkCache.hasChunk(x >> 4, z >> 4)) {
                     for (int offsetY = -32; offsetY <= 32; offsetY++) {
                        position.set(
                           x, playerPosition.getY() + offsetY, z
                        );
                        if (mc.level.getBlockState(position).getBlock() == Blocks.ANCIENT_DEBRIS) {
                           BlockPos orePosition = position.immutable();
                           if (!getStore().packetOres.contains(orePosition)
                              && !getStore().exposedOres.contains(orePosition)
                              && !isSuppressed(getStore(), orePosition)) {
                              Direction openDirection = findOpenDirection(orePosition);
                              if (openDirection != null) {
                                 getStore().exposedOres.add(orePosition);
                                 ensureOreBox(orePosition);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class OreBox {
      final BlockPos position;
      float visibilityProgress = 0.0F;
      boolean visible = true;
      long updateMillis = System.currentTimeMillis();

      OreBox(BlockPos position) {
         this.position = position;
      }
   }

   private static final class Store {
      final Set<BlockPos> packetOres = new LinkedHashSet<>();
      final Set<BlockPos> exposedOres = new LinkedHashSet<>();
      final Map<BlockPos, XrayBypass.OreBox> oreBoxes = new LinkedHashMap<>();
      long scanMillis;
      long exposureCheckMillis;
      final Map<BlockPos, Long> suppressedUntilMillis = new HashMap<>();
   }
}
