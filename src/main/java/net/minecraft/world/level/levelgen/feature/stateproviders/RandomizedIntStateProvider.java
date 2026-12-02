package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class RandomizedIntStateProvider extends BlockStateProvider {
   public static final MapCodec<RandomizedIntStateProvider> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8de6e4b1fe1ebc88 -> arg0_m8de6e4b1fe1ebc88.group(
            BlockStateProvider.CODEC.fieldOf("source").forGetter(arg0_m6c2bd5e0e17fe83e -> arg0_m6c2bd5e0e17fe83e.source),
            Codec.STRING.fieldOf("property").forGetter(arg0_mf0cbc4d33e6a1f33 -> arg0_mf0cbc4d33e6a1f33.propertyName),
            IntProvider.CODEC.fieldOf("values").forGetter(arg0_mbfb6b1182c18c4e3 -> arg0_mbfb6b1182c18c4e3.values)
         )
         .apply(arg0_m8de6e4b1fe1ebc88, RandomizedIntStateProvider::new)
   );
   private final BlockStateProvider source;
   private final String propertyName;
   @Nullable
   private IntegerProperty property;
   private final IntProvider values;

   @Nullable
   private static IntegerProperty findProperty(BlockState arg0_m5c9b24117fe36bce, String arg1_m5c9b24117fe36bce) {
      Collection<Property<?>> local2_1_m5c9b24117fe36bce = arg0_m5c9b24117fe36bce.getProperties();
      Optional<IntegerProperty> local3_2_m5c9b24117fe36bce = local2_1_m5c9b24117fe36bce.stream()
         .filter(arg1_mfccba06e38608acf -> arg1_mfccba06e38608acf.getName().equals(arg1_m5c9b24117fe36bce))
         .filter(arg0_mcc6bae1ad7ae2c8d -> arg0_mcc6bae1ad7ae2c8d instanceof IntegerProperty)
         .map(arg0_ma0a9e67386658a81 -> (IntegerProperty)arg0_ma0a9e67386658a81)
         .findAny();
      return local3_2_m5c9b24117fe36bce.orElse(null);
   }

   public RandomizedIntStateProvider(BlockStateProvider arg0_mee5a17c3d470991d, String arg1_mee5a17c3d470991d, IntProvider arg2_mee5a17c3d470991d) {
      this.source = arg0_mee5a17c3d470991d;
      this.propertyName = arg1_mee5a17c3d470991d;
      this.values = arg2_mee5a17c3d470991d;
   }

   public RandomizedIntStateProvider(BlockStateProvider arg0_m49a59f25dcdcda4f, IntegerProperty arg1_m49a59f25dcdcda4f, IntProvider arg2_m49a59f25dcdcda4f) {
      this.source = arg0_m49a59f25dcdcda4f;
      this.property = arg1_m49a59f25dcdcda4f;
      this.propertyName = arg1_m49a59f25dcdcda4f.getName();
      this.values = arg2_m49a59f25dcdcda4f;
      Collection<Integer> local4_1_m49a59f25dcdcda4f = arg1_m49a59f25dcdcda4f.getPossibleValues();

      for (int local5_2_m49a59f25dcdcda4f = arg2_m49a59f25dcdcda4f.getMinValue();
         local5_2_m49a59f25dcdcda4f <= arg2_m49a59f25dcdcda4f.getMaxValue();
         local5_2_m49a59f25dcdcda4f++
      ) {
         if (!local4_1_m49a59f25dcdcda4f.contains(local5_2_m49a59f25dcdcda4f)) {
            throw new IllegalArgumentException("Property value out of range: " + arg1_m49a59f25dcdcda4f.getName() + ": " + local5_2_m49a59f25dcdcda4f);
         }
      }
   }

   @Override
   public BlockState getState(RandomSource arg0_m18500ffe465c3c32, BlockPos arg1_m18500ffe465c3c32) {
      BlockState local3_1_m18500ffe465c3c32 = this.source.getState(arg0_m18500ffe465c3c32, arg1_m18500ffe465c3c32);
      if (this.property == null || !local3_1_m18500ffe465c3c32.hasProperty(this.property)) {
         IntegerProperty local4_3_m18500ffe465c3c32 = findProperty(local3_1_m18500ffe465c3c32, this.propertyName);
         if (local4_3_m18500ffe465c3c32 == null) {
            return local3_1_m18500ffe465c3c32;
         }

         this.property = local4_3_m18500ffe465c3c32;
      }

      return local3_1_m18500ffe465c3c32.setValue(this.property, this.values.sample(arg0_m18500ffe465c3c32));
   }

   @Override
   protected BlockStateProviderType<?> type() {
      return BlockStateProviderType.RANDOMIZED_INT_STATE_PROVIDER;
   }
}
