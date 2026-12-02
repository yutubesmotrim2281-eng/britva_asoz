package net.minecraft.client.renderer.chunk;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
class RenderChunk {
   private final Map<BlockPos, BlockEntity> blockEntities;
   @Nullable
   private final List<PalettedContainer<BlockState>> sections;
   private final boolean debug;
   private final LevelChunk wrapped;

   public BlockState getBlockState(BlockPos arg0_m218733d0364e0403) {
      int local2_1_m218733d0364e0403 = arg0_m218733d0364e0403.getX();
      int local3_2_m218733d0364e0403 = arg0_m218733d0364e0403.getY();
      int local4_3_m218733d0364e0403 = arg0_m218733d0364e0403.getZ();
      if (this.debug) {
         BlockState local5_4_m218733d0364e0403 = null;
         if (local3_2_m218733d0364e0403 == 60) {
            local5_4_m218733d0364e0403 = Blocks.BARRIER.defaultBlockState();
         }

         if (local3_2_m218733d0364e0403 == 70) {
            local5_4_m218733d0364e0403 = DebugLevelSource.getBlockStateFor(local2_1_m218733d0364e0403, local4_3_m218733d0364e0403);
         }

         return local5_4_m218733d0364e0403 == null ? Blocks.AIR.defaultBlockState() : local5_4_m218733d0364e0403;
      } else {
         if (this.sections == null) {
            return Blocks.AIR.defaultBlockState();
         }

         try {
            int local5_11_m218733d0364e0403 = this.wrapped.getSectionIndex(local3_2_m218733d0364e0403);
            if (local5_11_m218733d0364e0403 >= 0 && local5_11_m218733d0364e0403 < this.sections.size()) {
               PalettedContainer<BlockState> local6_12_m218733d0364e0403 = this.sections.get(local5_11_m218733d0364e0403);
               if (local6_12_m218733d0364e0403 != null) {
                  return local6_12_m218733d0364e0403.get(local2_1_m218733d0364e0403 & 15, local3_2_m218733d0364e0403 & 15, local4_3_m218733d0364e0403 & 15);
               }
            }

            return Blocks.AIR.defaultBlockState();
         } catch (Throwable local5_17_m218733d0364e0403) {
            CrashReport local6_18_m218733d0364e0403 = CrashReport.forThrowable(local5_17_m218733d0364e0403, "Getting block state");
            CrashReportCategory local7_19_m218733d0364e0403 = local6_18_m218733d0364e0403.addCategory("Block being got");
            local7_19_m218733d0364e0403.setDetail(
               "Location",
               () -> CrashReportCategory.formatLocation(this.wrapped, local2_1_m218733d0364e0403, local3_2_m218733d0364e0403, local4_3_m218733d0364e0403)
            );
            throw new ReportedException(local6_18_m218733d0364e0403);
         }
      }
   }

   @Nullable
   public BlockEntity getBlockEntity(BlockPos arg0_m11e69ad43249dd51) {
      return this.blockEntities.get(arg0_m11e69ad43249dd51);
   }

   RenderChunk(LevelChunk arg0_m407b6ddc3027a059) {
      this.wrapped = arg0_m407b6ddc3027a059;
      this.debug = arg0_m407b6ddc3027a059.getLevel().isDebug();
      this.blockEntities = ImmutableMap.copyOf(arg0_m407b6ddc3027a059.getBlockEntities());
      if (arg0_m407b6ddc3027a059 instanceof EmptyLevelChunk) {
         this.sections = null;
      } else {
         LevelChunkSection[] local2_2_m407b6ddc3027a059 = arg0_m407b6ddc3027a059.getSections();
         this.sections = new ArrayList<>(local2_2_m407b6ddc3027a059.length);

         for (LevelChunkSection local6_4_m407b6ddc3027a059 : local2_2_m407b6ddc3027a059) {
            this.sections.add(local6_4_m407b6ddc3027a059.hasOnlyAir() ? null : local6_4_m407b6ddc3027a059.getStates().copy());
         }
      }
   }
}
