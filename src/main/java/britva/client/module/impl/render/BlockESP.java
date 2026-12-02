package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;

public class BlockESP extends Module {
   public MultiSelectSetting blockTypes;
   public SliderSetting regionRadius;
   private final List<BlockPos> regionBlocks;
   private long lastRegionScanMillis;
   private List<BlockESP.Marked> markedBlocks;
   private long lastBlockEntityScanMillis;
   private int cacheRevision;
   private static final long чЫ = 50L;
   private VertexBuffer vertexBuffer;
   private BlockPos geometryOrigin;
   private long lastGeometryBuildMillis;
   private int builtSelectionMask;
   private int builtCacheRevision;
   private boolean geometryEmpty;
   private static final int CHEST_COLOR = new Color(255, 121, 121).getRGB();
   private static final int ENDER_CHEST_COLOR = new Color(148, 53, 236).getRGB();
   private static final int SHULKER_COLOR = new Color(108, 63, 241).getRGB();
   private static final int SPAWNER_COLOR = new Color(255, 255, 255).getRGB();
   private static final int BARREL_COLOR = new Color(108, 53, 53).getRGB();
   private static final int Ьц = 0;
   private static final int Ьа = 1;
   private static final int Ьо = 2;
   private static final int Ье = 3;
   private static final int Ьи = 4;
   private static final String MODULE_NAME = "BlockESP";
   private static final String MODULE_DESCRIPTION = "ЕСП для блоков";
   private static final String BLOCK_TYPES_LABEL = "Блоки";
   private static final String CHEST_OPTION = "Сундук";
   private static final String ENDER_CHEST_OPTION = "Эндер сундук";
   private static final String SHULKER_OPTION = "Шалкер";
   private static final String SPAWNER_OPTION = "Спавнер";
   private static final String BARREL_OPTION = "Бочка";
   private static final String REGION_OPTION = "Приваты";
   private static final String REGION_RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_REGION_RADIUS = 32.0F;
   private static final float MIN_REGION_RADIUS = 10.0F;
   private static final float MAX_REGION_RADIUS = 32.0F;
   private static final String REGION_RADIUS_DESCRIPTION = "Приваты";
   private static final float REGION_COLOR_PERIOD_MILLIS = 3000.0F;
   private static final double HUE_REFLECTION_THRESHOLD = 0.5;
   private static final float HUE_REFLECTION_BASE = 0.5F;
   private static final float HUE_REFLECTION_OFFSET = 0.5F;
   private static final float HUE_OFFSET = 0.5F;
   private static final float HUE_SATURATION = 0.5F;
   private static final String RENDER_CHEST_OPTION = "Сундук";
   private static final String RENDER_ENDER_CHEST_OPTION = "Эндер сундук";
   private static final String RENDER_SHULKER_OPTION = "Шалкер";
   private static final String RENDER_SPAWNER_OPTION = "Спавнер";
   private static final String RENDER_BARREL_OPTION = "Бочка";
   private static final String RENDER_REGION_OPTION = "Приваты";
   private static final float LINE_WIDTH = 1.5F;
   private static final long REGION_GEOMETRY_INTERVAL_MILLIS = 50L;
   private static final float RED_NORMALIZER = 255.0F;
   private static final float GREEN_NORMALIZER = 255.0F;
   private static final float BLUE_NORMALIZER = 255.0F;
   private static final float ALPHA_NORMALIZER = 255.0F;
   private static final String CHEST_CHECK_OPTION = "Сундук";
   private static final String ENDER_CHEST_CHECK_OPTION = "Эндер сундук";
   private static final String SHULKER_CHECK_OPTION = "Шалкер";
   private static final String SPAWNER_CHECK_OPTION = "Спавнер";
   private static final String BARREL_CHECK_OPTION = "Бочка";
   private static final long BLOCK_ENTITY_SCAN_INTERVAL_MILLIS = 300L;
   private static final long REGION_SCAN_INTERVAL_MILLIS = 500L;
   private static final String RADIUS_VISIBILITY_OPTION = "Приваты";

   private static boolean isBlockTypeSelected(
      int type,
      boolean chests,
      boolean enderChests,
      boolean shulkers,
      boolean spawners,
      boolean barrels
   ) {
      return switch (type) {
         case 0 -> chests;
         case 1 -> enderChests;
         case 2 -> shulkers;
         case 3 -> spawners;
         default -> barrels;
      };
   }

   private void emitBlockBox(BufferBuilder buffer, BlockPos position, int color) {
      double x = position.getX() - this.geometryOrigin.getX();
      double y = position.getY() - this.geometryOrigin.getY();
      double z = position.getZ() - this.geometryOrigin.getZ();
      float red = (color >> 16 & 0xFF) / RED_NORMALIZER;
      float green = (color >> 8 & 0xFF) / GREEN_NORMALIZER;
      float blue = (color & 0xFF) / BLUE_NORMALIZER;
      float alpha = (color >> 24 & 0xFF) / ALPHA_NORMALIZER;
      this.emitBoxEdges(
         buffer,
         x,
         y,
         z,
         x + 1.0,
         y + 1.0,
         z + 1.0,
         red,
         green,
         blue,
         alpha
      );
   }

   private static int getBlockEntityType(BlockEntity blockEntity) {
      if (blockEntity instanceof ChestBlockEntity) {
         return 0;
      } else if (blockEntity instanceof EnderChestBlockEntity) {
         return 1;
      } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
         return 2;
      } else if (blockEntity instanceof SpawnerBlockEntity) {
         return 3;
      } else {
         return blockEntity instanceof BarrelBlockEntity ? 4 : -1;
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

   private void releaseGeometry() {
      if (this.vertexBuffer != null) {
         this.vertexBuffer.close();
         this.vertexBuffer = null;
      }

      this.geometryEmpty = true;
      this.builtSelectionMask = -1;
      this.builtCacheRevision = -1;
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.releaseGeometry();
   }

   private void scanRegionBlocks() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastRegionScanMillis >= REGION_SCAN_INTERVAL_MILLIS) {
         this.lastRegionScanMillis = nowMillis;
         this.regionBlocks.clear();
         int radius = this.regionRadius.getValue().intValue();
         BlockPos playerPosition = mc.player.blockPosition();
         BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();

         for (int offsetX = -radius;
            offsetX <= radius;
            offsetX++
         ) {
            for (int offsetY = -radius;
               offsetY <= radius;
               offsetY++
            ) {
               for (int offsetZ = -radius;
                  offsetZ <= radius;
                  offsetZ++
               ) {
                  position.set(
                     playerPosition.getX() + offsetX,
                     playerPosition.getY() + offsetY,
                     playerPosition.getZ() + offsetZ
                  );
                  Block block = mc.level.getBlockState(position).getBlock();
                  if (block == Blocks.DIAMOND_ORE
                     || block == Blocks.EMERALD_ORE
                     || block == Blocks.DIAMOND_BLOCK
                     || block == Blocks.EMERALD_BLOCK
                     || block == Blocks.GOLD_BLOCK
                     || block == Blocks.IRON_BLOCK
                     || block == Blocks.CHAIN_COMMAND_BLOCK) {
                     this.regionBlocks.add(position.immutable());
                  }
               }
            }
         }

         this.cacheRevision++;
      }
   }

   public static int regionColor(int y, int referenceY) {
      float periodMillis = REGION_COLOR_PERIOD_MILLIS;
      float hue = (float)(
         System.currentTimeMillis() % (int)periodMillis + (referenceY - y) * 9
      );

      while (hue > periodMillis) {
         hue -= periodMillis;
      }

      hue /= periodMillis;
      if (hue > HUE_REFLECTION_THRESHOLD) {
         hue = HUE_REFLECTION_BASE - (hue - HUE_REFLECTION_OFFSET);
      }

      hue += HUE_OFFSET;
      return Color.HSBtoRGB(hue, HUE_SATURATION, 1.0F);
   }

   private static int getBlockTypeColor(int type) {
      return switch (type) {
         case 0 -> CHEST_COLOR;
         case 1 -> ENDER_CHEST_COLOR;
         case 2 -> SHULKER_COLOR;
         case 3 -> SPAWNER_COLOR;
         default -> BARREL_COLOR;
      };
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

   private boolean hasSelectedBlockEntityTypes() {
      return this.blockTypes.isSelected(CHEST_CHECK_OPTION)
         || this.blockTypes.isSelected(ENDER_CHEST_CHECK_OPTION)
         || this.blockTypes.isSelected(SHULKER_CHECK_OPTION)
         || this.blockTypes.isSelected(SPAWNER_CHECK_OPTION)
         || this.blockTypes.isSelected(BARREL_CHECK_OPTION);
   }

   public BlockESP() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.blockTypes = new MultiSelectSetting(BLOCK_TYPES_LABEL, CHEST_OPTION, ENDER_CHEST_OPTION, SHULKER_OPTION, SPAWNER_OPTION, BARREL_OPTION, REGION_OPTION);
      this.regionRadius = new SliderSetting(REGION_RADIUS_LABEL, DEFAULT_REGION_RADIUS, MIN_REGION_RADIUS, MAX_REGION_RADIUS, 1.0F, true)
         .visibleWhen(() -> this.blockTypes.isSelected(RADIUS_VISIBILITY_OPTION))
         .withDescription(REGION_RADIUS_DESCRIPTION);
      this.regionBlocks = new ArrayList<>();
      this.lastRegionScanMillis = 0L;
      this.markedBlocks = new ArrayList<>();
      this.lastBlockEntityScanMillis = 0L;
      this.geometryOrigin = BlockPos.ZERO;
      this.builtSelectionMask = -1;
      this.builtCacheRevision = -1;
      this.geometryEmpty = true;
      this.addSettings(this.blockTypes, this.regionRadius);
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
         boolean chests = this.blockTypes.isSelected(RENDER_CHEST_OPTION);
         boolean enderChests = this.blockTypes.isSelected(RENDER_ENDER_CHEST_OPTION);
         boolean shulkers = this.blockTypes.isSelected(RENDER_SHULKER_OPTION);
         boolean spawners = this.blockTypes.isSelected(RENDER_SPAWNER_OPTION);
         boolean barrels = this.blockTypes.isSelected(RENDER_BARREL_OPTION);
         boolean regions = this.blockTypes.isSelected(RENDER_REGION_OPTION);
         boolean blockEntities = chests
            || enderChests
            || shulkers
            || spawners
            || barrels;
         if (blockEntities) {
            this.scanBlockEntities();
         }

         if (regions) {
            this.scanRegionBlocks();
         }

         this.updateGeometry(
            blockEntities,
            regions,
            chests,
            enderChests,
            shulkers,
            spawners,
            barrels
         );
         if (this.vertexBuffer != null && !this.geometryEmpty) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.lineWidth(LINE_WIDTH);
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix())
               .translate(
                  (float)(this.geometryOrigin.getX() - cameraPosition.x),
                  (float)(this.geometryOrigin.getY() - cameraPosition.y),
                  (float)(this.geometryOrigin.getZ() - cameraPosition.z)
               );
            this.vertexBuffer.bind();
            this.vertexBuffer.drawWithShader(modelView, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.lineWidth(1.0F);
         }
      }
   }

   private void scanBlockEntities() {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - this.lastBlockEntityScanMillis >= BLOCK_ENTITY_SCAN_INTERVAL_MILLIS) {
         this.lastBlockEntityScanMillis = nowMillis;
         List<BlockESP.Marked> markedBlocks = new ArrayList<>();
         if (mc.level != null && mc.player != null) {
            int chunkRadius = 8;
            int playerChunkX = mc.player.chunkPosition().x;
            int playerChunkZ = mc.player.chunkPosition().z;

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
                        int type = getBlockEntityType(blockEntity);
                        if (type >= 0) {
                           markedBlocks.add(
                              new BlockESP.Marked(blockEntity.getBlockPos(), getBlockTypeColor(type), type)
                           );
                        }
                     }
                  }
               }
            }

            this.markedBlocks = markedBlocks;
            this.cacheRevision++;
         } else {
            this.markedBlocks = markedBlocks;
         }
      }
   }

   private void updateGeometry(
      boolean renderBlockEntities,
      boolean renderRegions,
      boolean chests,
      boolean enderChests,
      boolean shulkers,
      boolean spawners,
      boolean barrels
   ) {
      int selectionMask = (chests ? 1 : 0)
         | (enderChests ? 2 : 0)
         | (shulkers ? 4 : 0)
         | (spawners ? 8 : 0)
         | (barrels ? 16 : 0)
         | (renderRegions ? 32 : 0);
      long nowMillis = System.currentTimeMillis();
      boolean rebuild = this.vertexBuffer == null
         || selectionMask != this.builtSelectionMask
         || this.cacheRevision != this.builtCacheRevision
         || renderRegions && nowMillis - this.lastGeometryBuildMillis >= REGION_GEOMETRY_INTERVAL_MILLIS;
      if (rebuild) {
         this.builtSelectionMask = selectionMask;
         this.builtCacheRevision = this.cacheRevision;
         this.lastGeometryBuildMillis = nowMillis;
         this.geometryOrigin = mc.player.blockPosition();
         Tesselator tesselator = Tesselator.getInstance();
         BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.DEBUG_LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
         if (renderBlockEntities) {
            for (BlockESP.Marked markedBlock : this.markedBlocks) {
               if (isBlockTypeSelected(
                  markedBlock.type(),
                  chests,
                  enderChests,
                  shulkers,
                  spawners,
                  barrels
               )) {
                  this.emitBlockBox(buffer, markedBlock.pos(), markedBlock.color());
               }
            }
         }

         if (renderRegions) {
            for (BlockPos regionPosition : this.regionBlocks) {
               this.emitBlockBox(buffer, regionPosition, regionColor(regionPosition.getY(), 64));
            }
         }

         MeshData mesh = buffer.build();
         this.geometryEmpty = mesh == null;
         if (!this.geometryEmpty) {
            if (this.vertexBuffer == null) {
               this.vertexBuffer = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
            }

            this.vertexBuffer.bind();
            this.vertexBuffer.upload(mesh);
            VertexBuffer.unbind();
         }
      }
   }

   private record Marked(BlockPos pos, int color, int type) {
   }
}
