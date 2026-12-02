package net.minecraft.client.renderer.chunk;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderChunkRegion implements BlockAndTintGetter {
   public static final int RADIUS = 1;
   public static final int SIZE = 3;
   private final int minChunkX;
   private final int minChunkZ;
   protected final RenderChunk[] chunks;
   protected final Level level;

   private RenderChunk getChunk(int arg0_m24dfbeaf90900560, int arg1_m24dfbeaf90900560) {
      return this.chunks[index(this.minChunkX, this.minChunkZ, arg0_m24dfbeaf90900560, arg1_m24dfbeaf90900560)];
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_mc16bd5959e428a65) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_mc16bd5959e428a65.getX()), SectionPos.blockToSectionCoord(arg0_mc16bd5959e428a65.getZ()))
         .getBlockState(arg0_mc16bd5959e428a65)
         .getFluidState();
   }

   public static int index(int arg0_m9c4c2aeb76390edb, int arg1_m9c4c2aeb76390edb, int arg2_m9c4c2aeb76390edb, int arg3_m9c4c2aeb76390edb) {
      return arg2_m9c4c2aeb76390edb - arg0_m9c4c2aeb76390edb + (arg3_m9c4c2aeb76390edb - arg1_m9c4c2aeb76390edb) * 3;
   }

   RenderChunkRegion(Level arg0_m8864c72702826548, int arg1_m8864c72702826548, int arg2_m8864c72702826548, RenderChunk[] arg3_m8864c72702826548) {
      this.level = arg0_m8864c72702826548;
      this.minChunkX = arg1_m8864c72702826548;
      this.minChunkZ = arg2_m8864c72702826548;
      this.chunks = arg3_m8864c72702826548;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_mba923939f63f634c) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_mba923939f63f634c.getX()), SectionPos.blockToSectionCoord(arg0_mba923939f63f634c.getZ()))
         .getBlockState(arg0_mba923939f63f634c);
   }

   @Override
   public LevelLightEngine getLightEngine() {
      return this.level.getLightEngine();
   }

   @Override
   public int getMinY() {
      return this.level.getMinY();
   }

   @Override
   public float getShade(Direction arg0_m52ef6ee677c39bdf, boolean arg1_m52ef6ee677c39bdf) {
      return this.level.getShade(arg0_m52ef6ee677c39bdf, arg1_m52ef6ee677c39bdf);
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m4d361e067548b91d) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_m4d361e067548b91d.getX()), SectionPos.blockToSectionCoord(arg0_m4d361e067548b91d.getZ()))
         .getBlockEntity(arg0_m4d361e067548b91d);
   }

   @Override
   public int getHeight() {
      return this.level.getHeight();
   }

   @Override
   public int getBlockTint(BlockPos arg0_m4cba3148f1a33e31, ColorResolver arg1_m4cba3148f1a33e31) {
      return this.level.getBlockTint(arg0_m4cba3148f1a33e31, arg1_m4cba3148f1a33e31);
   }
}
