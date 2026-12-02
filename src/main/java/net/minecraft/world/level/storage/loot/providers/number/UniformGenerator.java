package net.minecraft.world.level.storage.loot.providers.number;

import com.google.common.collect.Sets;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;

public record UniformGenerator(NumberProvider min, NumberProvider max) implements NumberProvider {
   public static final MapCodec<UniformGenerator> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8e89a1182d2a8f69 -> arg0_m8e89a1182d2a8f69.group(
            NumberProviders.CODEC.fieldOf("min").forGetter(UniformGenerator::min), NumberProviders.CODEC.fieldOf("max").forGetter(UniformGenerator::max)
         )
         .apply(arg0_m8e89a1182d2a8f69, UniformGenerator::new)
   );

   @Override
   public float getFloat(LootContext arg0_m5eb635b6cbf30616) {
      return Mth.nextFloat(arg0_m5eb635b6cbf30616.getRandom(), this.min.getFloat(arg0_m5eb635b6cbf30616), this.max.getFloat(arg0_m5eb635b6cbf30616));
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Sets.union(this.min.getReferencedContextParams(), this.max.getReferencedContextParams());
   }

   @Override
   public LootNumberProviderType getType() {
      return NumberProviders.UNIFORM;
   }

   public static UniformGenerator between(float arg0_m31cce9ded211295f, float arg1_m31cce9ded211295f) {
      return new UniformGenerator(ConstantValue.exactly(arg0_m31cce9ded211295f), ConstantValue.exactly(arg1_m31cce9ded211295f));
   }

   @Override
   public int getInt(LootContext arg0_md223eaf06a02c8c2) {
      return Mth.nextInt(arg0_md223eaf06a02c8c2.getRandom(), this.min.getInt(arg0_md223eaf06a02c8c2), this.max.getInt(arg0_md223eaf06a02c8c2));
   }
}
