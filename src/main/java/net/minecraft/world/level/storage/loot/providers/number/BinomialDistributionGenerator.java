package net.minecraft.world.level.storage.loot.providers.number;

import com.google.common.collect.Sets;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;

public record BinomialDistributionGenerator(NumberProvider n, NumberProvider p) implements NumberProvider {
   public static final MapCodec<BinomialDistributionGenerator> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m607b890027e4e62f -> arg0_m607b890027e4e62f.group(
            NumberProviders.CODEC.fieldOf("n").forGetter(BinomialDistributionGenerator::n),
            NumberProviders.CODEC.fieldOf("p").forGetter(BinomialDistributionGenerator::p)
         )
         .apply(arg0_m607b890027e4e62f, BinomialDistributionGenerator::new)
   );

   @Override
   public float getFloat(LootContext arg0_mf39096bcdef4b7ce) {
      return this.getInt(arg0_mf39096bcdef4b7ce);
   }

   public static BinomialDistributionGenerator binomial(int arg0_m0af8b20708521d62, float arg1_m0af8b20708521d62) {
      return new BinomialDistributionGenerator(ConstantValue.exactly(arg0_m0af8b20708521d62), ConstantValue.exactly(arg1_m0af8b20708521d62));
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Sets.union(this.n.getReferencedContextParams(), this.p.getReferencedContextParams());
   }

   @Override
   public int getInt(LootContext arg0_maf2911aef806c023) {
      int local2_1_maf2911aef806c023 = this.n.getInt(arg0_maf2911aef806c023);
      float local3_2_maf2911aef806c023 = this.p.getFloat(arg0_maf2911aef806c023);
      RandomSource local4_3_maf2911aef806c023 = arg0_maf2911aef806c023.getRandom();
      int local5_4_maf2911aef806c023 = 0;

      for (int local6_5_maf2911aef806c023 = 0; local6_5_maf2911aef806c023 < local2_1_maf2911aef806c023; local6_5_maf2911aef806c023++) {
         if (local4_3_maf2911aef806c023.nextFloat() < local3_2_maf2911aef806c023) {
            local5_4_maf2911aef806c023++;
         }
      }

      return local5_4_maf2911aef806c023;
   }

   @Override
   public LootNumberProviderType getType() {
      return NumberProviders.BINOMIAL;
   }
}
