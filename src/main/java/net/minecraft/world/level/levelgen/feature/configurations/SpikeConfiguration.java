package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;

public class SpikeConfiguration implements FeatureConfiguration {
   public static final Codec<SpikeConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m17da7d879687421b -> arg0_m17da7d879687421b.group(
            Codec.BOOL.fieldOf("crystal_invulnerable").orElse(false).forGetter(arg0_mb5620650d0f90b1c -> arg0_mb5620650d0f90b1c.crystalInvulnerable),
            SpikeFeature.EndSpike.CODEC.listOf().fieldOf("spikes").forGetter(arg0_m69a5651f4665ecee -> arg0_m69a5651f4665ecee.spikes),
            BlockPos.CODEC
               .optionalFieldOf("crystal_beam_target")
               .forGetter(arg0_m2db90f806dfa79d9 -> Optional.ofNullable(arg0_m2db90f806dfa79d9.crystalBeamTarget))
         )
         .apply(arg0_m17da7d879687421b, SpikeConfiguration::new)
   );
   private final boolean crystalInvulnerable;
   private final List<SpikeFeature.EndSpike> spikes;
   @Nullable
   private final BlockPos crystalBeamTarget;

   public List<SpikeFeature.EndSpike> getSpikes() {
      return this.spikes;
   }

   @Nullable
   public BlockPos getCrystalBeamTarget() {
      return this.crystalBeamTarget;
   }

   public boolean isCrystalInvulnerable() {
      return this.crystalInvulnerable;
   }

   public SpikeConfiguration(boolean arg0_mf0c47c2457acdb55, List<SpikeFeature.EndSpike> arg1_mf0c47c2457acdb55, @Nullable BlockPos arg2_mf0c47c2457acdb55) {
      this(arg0_mf0c47c2457acdb55, arg1_mf0c47c2457acdb55, Optional.ofNullable(arg2_mf0c47c2457acdb55));
   }

   private SpikeConfiguration(boolean arg0_mce82aced8e763c6d, List<SpikeFeature.EndSpike> arg1_mce82aced8e763c6d, Optional<BlockPos> arg2_mce82aced8e763c6d) {
      this.crystalInvulnerable = arg0_mce82aced8e763c6d;
      this.spikes = arg1_mce82aced8e763c6d;
      this.crystalBeamTarget = arg2_mce82aced8e763c6d.orElse(null);
   }
}
