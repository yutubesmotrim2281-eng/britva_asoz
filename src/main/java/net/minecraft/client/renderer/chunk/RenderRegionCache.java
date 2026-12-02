package net.minecraft.client.renderer.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderRegionCache {
   private final Long2ObjectMap<RenderRegionCache.ChunkInfo> chunkInfoCache = new Long2ObjectOpenHashMap<>();

   private RenderRegionCache.ChunkInfo getChunkInfo(Level arg0_me79b8566a3abe351, int arg1_me79b8566a3abe351, int arg2_me79b8566a3abe351) {
      return this.chunkInfoCache
         .computeIfAbsent(
            ChunkPos.asLong(arg1_me79b8566a3abe351, arg2_me79b8566a3abe351),
            arg1_m33af740e25836617 -> new RenderRegionCache.ChunkInfo(
               arg0_me79b8566a3abe351.getChunk(ChunkPos.getX(arg1_m33af740e25836617), ChunkPos.getZ(arg1_m33af740e25836617))
            )
         );
   }

   @Nullable
   public RenderChunkRegion createRegion(Level arg0_md34e78c478a80a52, SectionPos arg1_md34e78c478a80a52) {
      RenderRegionCache.ChunkInfo local3_1_md34e78c478a80a52 = this.getChunkInfo(arg0_md34e78c478a80a52, arg1_md34e78c478a80a52.x(), arg1_md34e78c478a80a52.z());
      if (local3_1_md34e78c478a80a52.chunk().isSectionEmpty(arg1_md34e78c478a80a52.y())) {
         return null;
      }

      int local4_3_md34e78c478a80a52 = arg1_md34e78c478a80a52.x() - 1;
      int local5_4_md34e78c478a80a52 = arg1_md34e78c478a80a52.z() - 1;
      int local6_5_md34e78c478a80a52 = arg1_md34e78c478a80a52.x() + 1;
      int local7_6_md34e78c478a80a52 = arg1_md34e78c478a80a52.z() + 1;
      RenderChunk[] local8_7_md34e78c478a80a52 = new RenderChunk[9];

      for (int local9_8_md34e78c478a80a52 = local5_4_md34e78c478a80a52; local9_8_md34e78c478a80a52 <= local7_6_md34e78c478a80a52; local9_8_md34e78c478a80a52++) {
         for (int local10_9_md34e78c478a80a52 = local4_3_md34e78c478a80a52;
            local10_9_md34e78c478a80a52 <= local6_5_md34e78c478a80a52;
            local10_9_md34e78c478a80a52++
         ) {
            int local11_10_md34e78c478a80a52 = RenderChunkRegion.index(
               local4_3_md34e78c478a80a52, local5_4_md34e78c478a80a52, local10_9_md34e78c478a80a52, local9_8_md34e78c478a80a52
            );
            RenderRegionCache.ChunkInfo local12_13_md34e78c478a80a52 = local10_9_md34e78c478a80a52 == arg1_md34e78c478a80a52.x()
                  && local9_8_md34e78c478a80a52 == arg1_md34e78c478a80a52.z()
               ? local3_1_md34e78c478a80a52
               : this.getChunkInfo(arg0_md34e78c478a80a52, local10_9_md34e78c478a80a52, local9_8_md34e78c478a80a52);
            local8_7_md34e78c478a80a52[local11_10_md34e78c478a80a52] = local12_13_md34e78c478a80a52.renderChunk();
         }
      }

      return new RenderChunkRegion(arg0_md34e78c478a80a52, local4_3_md34e78c478a80a52, local5_4_md34e78c478a80a52, local8_7_md34e78c478a80a52);
   }

   @OnlyIn(Dist.CLIENT)
   static final class ChunkInfo {
      private final LevelChunk chunk;
      @Nullable
      private RenderChunk renderChunk;

      public LevelChunk chunk() {
         return this.chunk;
      }

      public RenderChunk renderChunk() {
         if (this.renderChunk == null) {
            this.renderChunk = new RenderChunk(this.chunk);
         }

         return this.renderChunk;
      }

      ChunkInfo(LevelChunk var1) {
         this.chunk = var1;
      }
   }
}
