package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BulkSectionAccess implements AutoCloseable {
   private final LevelAccessor level;
   private final Long2ObjectMap<LevelChunkSection> acquiredSections = new Long2ObjectOpenHashMap<>();
   @Nullable
   private LevelChunkSection lastSection;
   private long lastSectionKey;

   @Nullable
   public LevelChunkSection getSection(BlockPos arg0_m26acd58b6d9f5a1b) {
      int local2_1_m26acd58b6d9f5a1b = this.level.getSectionIndex(arg0_m26acd58b6d9f5a1b.getY());
      if (local2_1_m26acd58b6d9f5a1b >= 0 && local2_1_m26acd58b6d9f5a1b < this.level.getSectionsCount()) {
         long local3_2_m26acd58b6d9f5a1b = SectionPos.asLong(arg0_m26acd58b6d9f5a1b);
         if (this.lastSection == null || this.lastSectionKey != local3_2_m26acd58b6d9f5a1b) {
            this.lastSection = this.acquiredSections
               .computeIfAbsent(
                  local3_2_m26acd58b6d9f5a1b,
                  arg2_mce28702f1780c5c6 -> {
                     ChunkAccess local5_1_mce28702f1780c5c6 = this.level
                        .getChunk(SectionPos.blockToSectionCoord(arg0_m26acd58b6d9f5a1b.getX()), SectionPos.blockToSectionCoord(arg0_m26acd58b6d9f5a1b.getZ()));
                     LevelChunkSection local6_2_mce28702f1780c5c6 = local5_1_mce28702f1780c5c6.getSection(local2_1_m26acd58b6d9f5a1b);
                     local6_2_mce28702f1780c5c6.acquire();
                     return local6_2_mce28702f1780c5c6;
                  }
               );
            this.lastSectionKey = local3_2_m26acd58b6d9f5a1b;
         }

         return this.lastSection;
      } else {
         return null;
      }
   }

   public BlockState getBlockState(BlockPos arg0_m22024ec870c5b442) {
      LevelChunkSection local2_1_m22024ec870c5b442 = this.getSection(arg0_m22024ec870c5b442);
      if (local2_1_m22024ec870c5b442 == null) {
         return Blocks.AIR.defaultBlockState();
      }

      int local3_3_m22024ec870c5b442 = SectionPos.sectionRelative(arg0_m22024ec870c5b442.getX());
      int local4_4_m22024ec870c5b442 = SectionPos.sectionRelative(arg0_m22024ec870c5b442.getY());
      int local5_5_m22024ec870c5b442 = SectionPos.sectionRelative(arg0_m22024ec870c5b442.getZ());
      return local2_1_m22024ec870c5b442.getBlockState(local3_3_m22024ec870c5b442, local4_4_m22024ec870c5b442, local5_5_m22024ec870c5b442);
   }

   public BulkSectionAccess(LevelAccessor arg0_mc1991a0bb5262efd) {
      this.level = arg0_mc1991a0bb5262efd;
   }

   @Override
   public void close() {
      for (LevelChunkSection local2_2_m428af6048984a353 : this.acquiredSections.values()) {
         local2_2_m428af6048984a353.release();
      }
   }
}
