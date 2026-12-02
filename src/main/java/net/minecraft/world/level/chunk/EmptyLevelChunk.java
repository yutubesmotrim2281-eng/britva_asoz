package net.minecraft.world.level.chunk;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class EmptyLevelChunk extends LevelChunk {
   private final Holder<Biome> biome;

   @Override
   public void addAndRegisterBlockEntity(BlockEntity arg0_mbab54cce4f70506f) {
   }

   public EmptyLevelChunk(Level arg0_m929158ba81db8d48, ChunkPos arg1_m929158ba81db8d48, Holder<Biome> arg2_m929158ba81db8d48) {
      super(arg0_m929158ba81db8d48, arg1_m929158ba81db8d48);
      this.biome = arg2_m929158ba81db8d48;
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_mf527771ffa5621f9, LevelChunk.EntityCreationType arg1_mf527771ffa5621f9) {
      return null;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m12da71733b5ef55b) {
      return Blocks.VOID_AIR.defaultBlockState();
   }

   @Override
   public void setBlockEntity(BlockEntity arg0_mc7abdae6ba12686d) {
   }

   @Override
   public boolean isSectionEmpty(int arg0_mc6f3b0dcfc710463) {
      return true;
   }

   @Override
   public boolean isYSpaceEmpty(int arg0_mbba30d6bf7c1b3a4, int arg1_mbba30d6bf7c1b3a4) {
      return true;
   }

   @Override
   public void removeBlockEntity(BlockPos arg0_m55f7d4baa944e508) {
   }

   @Override
   public Holder<Biome> getNoiseBiome(int arg0_m04890434aaf5c183, int arg1_m04890434aaf5c183, int arg2_m04890434aaf5c183) {
      return this.biome;
   }

   @Override
   public int getLightEmission(BlockPos arg0_m0b8f7b4d109fa2d2) {
      return 0;
   }

   @Nullable
   @Override
   public BlockState setBlockState(BlockPos arg0_mabffaf14cf6979db, BlockState arg1_mabffaf14cf6979db, boolean arg2_mabffaf14cf6979db) {
      return null;
   }

   @Override
   public boolean isEmpty() {
      return true;
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m5e15666b898cc0ff) {
      return Fluids.EMPTY.defaultFluidState();
   }

   @Override
   public FullChunkStatus getFullStatus() {
      return FullChunkStatus.FULL;
   }
}
