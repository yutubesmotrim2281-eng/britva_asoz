package net.minecraft.world.level.levelgen.placement;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

public class PlacementContext extends WorldGenerationContext {
   private final WorldGenLevel level;
   private final ChunkGenerator generator;
   private final Optional<PlacedFeature> topFeature;

   public int getHeight(Heightmap.Types arg0_m36cc2295428e21ec, int arg1_m36cc2295428e21ec, int arg2_m36cc2295428e21ec) {
      return this.level.getHeight(arg0_m36cc2295428e21ec, arg1_m36cc2295428e21ec, arg2_m36cc2295428e21ec);
   }

   public WorldGenLevel getLevel() {
      return this.level;
   }

   public CarvingMask getCarvingMask(ChunkPos arg0_m8ea0240804e0d4b6) {
      return ((ProtoChunk)this.level.getChunk(arg0_m8ea0240804e0d4b6.x, arg0_m8ea0240804e0d4b6.z)).getOrCreateCarvingMask();
   }

   public ChunkGenerator generator() {
      return this.generator;
   }

   public BlockState getBlockState(BlockPos arg0_m8a90bc557efb1831) {
      return this.level.getBlockState(arg0_m8a90bc557efb1831);
   }

   public Optional<PlacedFeature> topFeature() {
      return this.topFeature;
   }

   public PlacementContext(WorldGenLevel arg0_m15654952ed1f432b, ChunkGenerator arg1_m15654952ed1f432b, Optional<PlacedFeature> arg2_m15654952ed1f432b) {
      super(arg1_m15654952ed1f432b, arg0_m15654952ed1f432b);
      this.level = arg0_m15654952ed1f432b;
      this.generator = arg1_m15654952ed1f432b;
      this.topFeature = arg2_m15654952ed1f432b;
   }

   public int getMinY() {
      return this.level.getMinY();
   }
}
