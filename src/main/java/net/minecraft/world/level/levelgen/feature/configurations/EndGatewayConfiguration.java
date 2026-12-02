package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;

public class EndGatewayConfiguration implements FeatureConfiguration {
   public static final Codec<EndGatewayConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_mb393265bcafe1336 -> arg0_mb393265bcafe1336.group(
            BlockPos.CODEC.optionalFieldOf("exit").forGetter(arg0_m11b1db6acd8bc1ec -> arg0_m11b1db6acd8bc1ec.exit),
            Codec.BOOL.fieldOf("exact").forGetter(arg0_m7891f24e676bf5e5 -> arg0_m7891f24e676bf5e5.exact)
         )
         .apply(arg0_mb393265bcafe1336, EndGatewayConfiguration::new)
   );
   private final Optional<BlockPos> exit;
   private final boolean exact;

   public boolean isExitExact() {
      return this.exact;
   }

   public Optional<BlockPos> getExit() {
      return this.exit;
   }

   public static EndGatewayConfiguration knownExit(BlockPos arg0_m427c46ba3874efe2, boolean arg1_m427c46ba3874efe2) {
      return new EndGatewayConfiguration(Optional.of(arg0_m427c46ba3874efe2), arg1_m427c46ba3874efe2);
   }

   private EndGatewayConfiguration(Optional<BlockPos> arg0_ma7482a1949c04d62, boolean arg1_ma7482a1949c04d62) {
      this.exit = arg0_ma7482a1949c04d62;
      this.exact = arg1_ma7482a1949c04d62;
   }

   public static EndGatewayConfiguration delayedExitSearch() {
      return new EndGatewayConfiguration(Optional.empty(), false);
   }
}
