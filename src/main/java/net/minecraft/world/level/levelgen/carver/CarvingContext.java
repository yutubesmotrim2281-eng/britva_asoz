package net.minecraft.world.level.levelgen.carver;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.WorldGenerationContext;

public class CarvingContext extends WorldGenerationContext {
   private final RegistryAccess registryAccess;
   private final NoiseChunk noiseChunk;
   private final RandomState randomState;
   private final SurfaceRules.RuleSource surfaceRule;

   @Deprecated
   public RegistryAccess registryAccess() {
      return this.registryAccess;
   }

   public CarvingContext(
      NoiseBasedChunkGenerator arg0_meb2179a942fb5965,
      RegistryAccess arg1_meb2179a942fb5965,
      LevelHeightAccessor arg2_meb2179a942fb5965,
      NoiseChunk arg3_meb2179a942fb5965,
      RandomState arg4_meb2179a942fb5965,
      SurfaceRules.RuleSource arg5_meb2179a942fb5965
   ) {
      super(arg0_meb2179a942fb5965, arg2_meb2179a942fb5965);
      this.registryAccess = arg1_meb2179a942fb5965;
      this.noiseChunk = arg3_meb2179a942fb5965;
      this.randomState = arg4_meb2179a942fb5965;
      this.surfaceRule = arg5_meb2179a942fb5965;
   }

   @Deprecated
   public Optional<BlockState> topMaterial(
      Function<BlockPos, Holder<Biome>> arg0_m03d92e2650be67cf,
      ChunkAccess arg1_m03d92e2650be67cf,
      BlockPos arg2_m03d92e2650be67cf,
      boolean arg3_m03d92e2650be67cf
   ) {
      return this.randomState
         .surfaceSystem()
         .topMaterial(this.surfaceRule, this, arg0_m03d92e2650be67cf, arg1_m03d92e2650be67cf, this.noiseChunk, arg2_m03d92e2650be67cf, arg3_m03d92e2650be67cf);
   }

   public RandomState randomState() {
      return this.randomState;
   }
}
