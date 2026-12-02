package net.minecraft.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;

public class RandomSequence {
   public static final Codec<RandomSequence> CODEC = RecordCodecBuilder.create(
      arg0_m07f35c61e439d5fd -> arg0_m07f35c61e439d5fd.group(
            XoroshiroRandomSource.CODEC.fieldOf("source").forGetter(arg0_m1c19ab5fa100358a -> arg0_m1c19ab5fa100358a.source)
         )
         .apply(arg0_m07f35c61e439d5fd, RandomSequence::new)
   );
   private final XoroshiroRandomSource source;

   public RandomSequence(XoroshiroRandomSource arg0_m7c74cf6910de140f) {
      this.source = arg0_m7c74cf6910de140f;
   }

   public RandomSequence(long arg0_mf2723b294b49d03c, Optional<ResourceLocation> arg1_mf2723b294b49d03c) {
      this(createSequence(arg0_mf2723b294b49d03c, arg1_mf2723b294b49d03c));
   }

   private static XoroshiroRandomSource createSequence(long arg0_m14ecf8fdb9ca743f, Optional<ResourceLocation> arg1_m14ecf8fdb9ca743f) {
      RandomSupport.Seed128bit local3_1_m14ecf8fdb9ca743f = RandomSupport.upgradeSeedTo128bitUnmixed(arg0_m14ecf8fdb9ca743f);
      if (arg1_m14ecf8fdb9ca743f.isPresent()) {
         local3_1_m14ecf8fdb9ca743f = local3_1_m14ecf8fdb9ca743f.xor(seedForKey(arg1_m14ecf8fdb9ca743f.get()));
      }

      return new XoroshiroRandomSource(local3_1_m14ecf8fdb9ca743f.mixed());
   }

   public static RandomSupport.Seed128bit seedForKey(ResourceLocation arg0_me50a5815d7b51f75) {
      return RandomSupport.seedFromHashOf(arg0_me50a5815d7b51f75.toString());
   }

   public RandomSource random() {
      return this.source;
   }

   public RandomSequence(long arg0_m56677ad9557fad79, ResourceLocation arg1_m56677ad9557fad79) {
      this(createSequence(arg0_m56677ad9557fad79, Optional.of(arg1_m56677ad9557fad79)));
   }
}
