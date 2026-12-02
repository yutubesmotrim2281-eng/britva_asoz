package net.minecraft.world.level;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PathNavigationRegion implements CollisionGetter {
   protected final int centerX;
   protected final int centerZ;
   protected final ChunkAccess[][] chunks;
   protected boolean allEmpty;
   protected final Level level;
   private final Supplier<Holder<Biome>> plains;

   @Override
   public List<VoxelShape> getEntityCollisions(@Nullable Entity arg0_m3730cfbdec9833af, AABB arg1_m3730cfbdec9833af) {
      return List.of();
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m41d62c8e1068bac5) {
      ChunkAccess local2_1_m41d62c8e1068bac5 = this.getChunk(arg0_m41d62c8e1068bac5);
      return local2_1_m41d62c8e1068bac5.getBlockEntity(arg0_m41d62c8e1068bac5);
   }

   private ChunkAccess getChunk(BlockPos arg0_mf16cdef59591788f) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_mf16cdef59591788f.getX()), SectionPos.blockToSectionCoord(arg0_mf16cdef59591788f.getZ()));
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m54f93d30c2ba9a63) {
      if (this.isOutsideBuildHeight(arg0_m54f93d30c2ba9a63)) {
         return Fluids.EMPTY.defaultFluidState();
      }

      ChunkAccess local2_2_m54f93d30c2ba9a63 = this.getChunk(arg0_m54f93d30c2ba9a63);
      return local2_2_m54f93d30c2ba9a63.getFluidState(arg0_m54f93d30c2ba9a63);
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_mb7fa14d83d959672) {
      if (this.isOutsideBuildHeight(arg0_mb7fa14d83d959672)) {
         return Blocks.AIR.defaultBlockState();
      }

      ChunkAccess local2_2_mb7fa14d83d959672 = this.getChunk(arg0_mb7fa14d83d959672);
      return local2_2_mb7fa14d83d959672.getBlockState(arg0_mb7fa14d83d959672);
   }

   private ChunkAccess getChunk(int arg0_m7556bd3af255bafe, int arg1_m7556bd3af255bafe) {
      int local3_1_m7556bd3af255bafe = arg0_m7556bd3af255bafe - this.centerX;
      int local4_2_m7556bd3af255bafe = arg1_m7556bd3af255bafe - this.centerZ;
      if (local3_1_m7556bd3af255bafe >= 0
         && local3_1_m7556bd3af255bafe < this.chunks.length
         && local4_2_m7556bd3af255bafe >= 0
         && local4_2_m7556bd3af255bafe < this.chunks[local3_1_m7556bd3af255bafe].length) {
         ChunkAccess local5_3_m7556bd3af255bafe = this.chunks[local3_1_m7556bd3af255bafe][local4_2_m7556bd3af255bafe];
         return local5_3_m7556bd3af255bafe != null
            ? local5_3_m7556bd3af255bafe
            : new EmptyLevelChunk(this.level, new ChunkPos(arg0_m7556bd3af255bafe, arg1_m7556bd3af255bafe), this.plains.get());
      } else {
         return new EmptyLevelChunk(this.level, new ChunkPos(arg0_m7556bd3af255bafe, arg1_m7556bd3af255bafe), this.plains.get());
      }
   }

   @Override
   public int getHeight() {
      return this.level.getHeight();
   }

   public PathNavigationRegion(Level arg0_mdac9138f7fe83248, BlockPos arg1_mdac9138f7fe83248, BlockPos arg2_mdac9138f7fe83248) {
      this.level = arg0_mdac9138f7fe83248;
      this.plains = Suppliers.memoize(() -> arg0_mdac9138f7fe83248.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS));
      this.centerX = SectionPos.blockToSectionCoord(arg1_mdac9138f7fe83248.getX());
      this.centerZ = SectionPos.blockToSectionCoord(arg1_mdac9138f7fe83248.getZ());
      int local4_1_mdac9138f7fe83248 = SectionPos.blockToSectionCoord(arg2_mdac9138f7fe83248.getX());
      int local5_2_mdac9138f7fe83248 = SectionPos.blockToSectionCoord(arg2_mdac9138f7fe83248.getZ());
      this.chunks = new ChunkAccess[local4_1_mdac9138f7fe83248 - this.centerX + 1][local5_2_mdac9138f7fe83248 - this.centerZ + 1];
      ChunkSource local6_3_mdac9138f7fe83248 = arg0_mdac9138f7fe83248.getChunkSource();
      this.allEmpty = true;

      for (int local7_4_mdac9138f7fe83248 = this.centerX; local7_4_mdac9138f7fe83248 <= local4_1_mdac9138f7fe83248; local7_4_mdac9138f7fe83248++) {
         for (int local8_5_mdac9138f7fe83248 = this.centerZ; local8_5_mdac9138f7fe83248 <= local5_2_mdac9138f7fe83248; local8_5_mdac9138f7fe83248++) {
            this.chunks[local7_4_mdac9138f7fe83248 - this.centerX][local8_5_mdac9138f7fe83248 - this.centerZ] = local6_3_mdac9138f7fe83248.getChunkNow(
               local7_4_mdac9138f7fe83248, local8_5_mdac9138f7fe83248
            );
         }
      }

      for (int local7_8_mdac9138f7fe83248 = SectionPos.blockToSectionCoord(arg1_mdac9138f7fe83248.getX());
         local7_8_mdac9138f7fe83248 <= SectionPos.blockToSectionCoord(arg2_mdac9138f7fe83248.getX());
         local7_8_mdac9138f7fe83248++
      ) {
         for (int local8_9_mdac9138f7fe83248 = SectionPos.blockToSectionCoord(arg1_mdac9138f7fe83248.getZ());
            local8_9_mdac9138f7fe83248 <= SectionPos.blockToSectionCoord(arg2_mdac9138f7fe83248.getZ());
            local8_9_mdac9138f7fe83248++
         ) {
            ChunkAccess local9_10_mdac9138f7fe83248 = this.chunks[local7_8_mdac9138f7fe83248 - this.centerX][local8_9_mdac9138f7fe83248 - this.centerZ];
            if (local9_10_mdac9138f7fe83248 != null && !local9_10_mdac9138f7fe83248.isYSpaceEmpty(arg1_mdac9138f7fe83248.getY(), arg2_mdac9138f7fe83248.getY())
               )
             {
               this.allEmpty = false;
               return;
            }
         }
      }
   }

   @Override
   public BlockGetter getChunkForCollisions(int arg0_mdd03c238547080cb, int arg1_mdd03c238547080cb) {
      return this.getChunk(arg0_mdd03c238547080cb, arg1_mdd03c238547080cb);
   }

   @Override
   public WorldBorder getWorldBorder() {
      return this.level.getWorldBorder();
   }

   @Override
   public int getMinY() {
      return this.level.getMinY();
   }
}
