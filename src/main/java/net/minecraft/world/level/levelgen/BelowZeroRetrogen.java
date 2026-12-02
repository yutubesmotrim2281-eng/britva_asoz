package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.BitSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class BelowZeroRetrogen {
   private static final BitSet EMPTY = new BitSet(0);
   private static final Codec<BitSet> BITSET_CODEC = Codec.LONG_STREAM
      .xmap(
         arg0_mb71734784d787c48 -> BitSet.valueOf(arg0_mb71734784d787c48.toArray()),
         arg0_mfcb665d251c48663 -> LongStream.of(arg0_mfcb665d251c48663.toLongArray())
      );
   private static final Codec<ChunkStatus> NON_EMPTY_CHUNK_STATUS = BuiltInRegistries.CHUNK_STATUS
      .byNameCodec()
      .comapFlatMap(
         arg0_ma819e3f9ef5d1ee9 -> arg0_ma819e3f9ef5d1ee9 == ChunkStatus.EMPTY
            ? DataResult.error(() -> "target_status cannot be empty")
            : DataResult.success((ChunkStatus)arg0_ma819e3f9ef5d1ee9),
         Function.identity()
      );
   public static final Codec<BelowZeroRetrogen> CODEC = RecordCodecBuilder.create(
      arg0_m8e5b6e3a31d9fa60 -> arg0_m8e5b6e3a31d9fa60.group(
            NON_EMPTY_CHUNK_STATUS.fieldOf("target_status").forGetter(BelowZeroRetrogen::targetStatus),
            BITSET_CODEC.lenientOptionalFieldOf("missing_bedrock")
               .forGetter(
                  arg0_me03748321f5c8f20 -> arg0_me03748321f5c8f20.missingBedrock.isEmpty()
                     ? Optional.empty()
                     : Optional.of(arg0_me03748321f5c8f20.missingBedrock)
               )
         )
         .apply(arg0_m8e5b6e3a31d9fa60, BelowZeroRetrogen::new)
   );
   private static final Set<ResourceKey<Biome>> RETAINED_RETROGEN_BIOMES = Set.of(Biomes.LUSH_CAVES, Biomes.DRIPSTONE_CAVES, Biomes.DEEP_DARK);
   public static final LevelHeightAccessor UPGRADE_HEIGHT_ACCESSOR = new LevelHeightAccessor() {
      @Override
      public int getHeight() {
         return 64;
      }

      @Override
      public int getMinY() {
         return -64;
      }
   };
   private final ChunkStatus targetStatus;
   private final BitSet missingBedrock;

   public ChunkStatus targetStatus() {
      return this.targetStatus;
   }

   public boolean hasBedrockHole(int arg0_md606b3fa0ad8a2d8, int arg1_md606b3fa0ad8a2d8) {
      return this.missingBedrock.get((arg1_md606b3fa0ad8a2d8 & 15) * 16 + (arg0_md606b3fa0ad8a2d8 & 15));
   }

   @Nullable
   public static BelowZeroRetrogen read(CompoundTag arg0_m7c221c737f54efc9) {
      ChunkStatus local1_1_m7c221c737f54efc9 = ChunkStatus.byName(arg0_m7c221c737f54efc9.getString("target_status"));
      return local1_1_m7c221c737f54efc9 == ChunkStatus.EMPTY
         ? null
         : new BelowZeroRetrogen(local1_1_m7c221c737f54efc9, Optional.of(BitSet.valueOf(arg0_m7c221c737f54efc9.getLongArray("missing_bedrock"))));
   }

   public void applyBedrockMask(ProtoChunk arg0_me46291ca0346e78f) {
      LevelHeightAccessor local2_1_me46291ca0346e78f = arg0_me46291ca0346e78f.getHeightAccessorForGeneration();
      int local3_2_me46291ca0346e78f = local2_1_me46291ca0346e78f.getMinY();
      int local4_3_me46291ca0346e78f = local2_1_me46291ca0346e78f.getMaxY();

      for (int local5_4_me46291ca0346e78f = 0; local5_4_me46291ca0346e78f < 16; local5_4_me46291ca0346e78f++) {
         for (int local6_5_me46291ca0346e78f = 0; local6_5_me46291ca0346e78f < 16; local6_5_me46291ca0346e78f++) {
            if (this.hasBedrockHole(local5_4_me46291ca0346e78f, local6_5_me46291ca0346e78f)) {
               BlockPos.betweenClosed(
                     local5_4_me46291ca0346e78f,
                     local3_2_me46291ca0346e78f,
                     local6_5_me46291ca0346e78f,
                     local5_4_me46291ca0346e78f,
                     local4_3_me46291ca0346e78f,
                     local6_5_me46291ca0346e78f
                  )
                  .forEach(arg1_m11492f697add8f46 -> arg0_me46291ca0346e78f.setBlockState(arg1_m11492f697add8f46, Blocks.AIR.defaultBlockState(), false));
            }
         }
      }
   }

   public static BiomeResolver getBiomeResolver(BiomeResolver arg0_m1607c55e9c2f35e3, ChunkAccess arg1_m1607c55e9c2f35e3) {
      if (!arg1_m1607c55e9c2f35e3.isUpgrading()) {
         return arg0_m1607c55e9c2f35e3;
      }

      Predicate<ResourceKey<Biome>> local2_2_m1607c55e9c2f35e3 = RETAINED_RETROGEN_BIOMES::contains;
      return (arg3_mdb3ff679361d9929, arg4_mdb3ff679361d9929, arg5_mdb3ff679361d9929, arg6_mdb3ff679361d9929) -> {
         Holder<Biome> local7_1_mdb3ff679361d9929 = arg0_m1607c55e9c2f35e3.getNoiseBiome(
            arg3_mdb3ff679361d9929, arg4_mdb3ff679361d9929, arg5_mdb3ff679361d9929, arg6_mdb3ff679361d9929
         );
         return local7_1_mdb3ff679361d9929.is(local2_2_m1607c55e9c2f35e3)
            ? local7_1_mdb3ff679361d9929
            : arg1_m1607c55e9c2f35e3.getNoiseBiome(arg3_mdb3ff679361d9929, 0, arg5_mdb3ff679361d9929);
      };
   }

   public boolean hasBedrockHoles() {
      return !this.missingBedrock.isEmpty();
   }

   public static void replaceOldBedrock(ProtoChunk arg0_m49ee3b5feaac8ecb) {
      int local1_1_m49ee3b5feaac8ecb = 4;
      BlockPos.betweenClosed(0, 0, 0, 15, 4, 15).forEach(arg1_mc26a2368f3af38dc -> {
         if (arg0_m49ee3b5feaac8ecb.getBlockState(arg1_mc26a2368f3af38dc).is(Blocks.BEDROCK)) {
            arg0_m49ee3b5feaac8ecb.setBlockState(arg1_mc26a2368f3af38dc, Blocks.DEEPSLATE.defaultBlockState(), false);
         }
      });
   }

   private BelowZeroRetrogen(ChunkStatus arg0_m9570d3c785d163a2, Optional<BitSet> arg1_m9570d3c785d163a2) {
      this.targetStatus = arg0_m9570d3c785d163a2;
      this.missingBedrock = arg1_m9570d3c785d163a2.orElse(EMPTY);
   }
}
