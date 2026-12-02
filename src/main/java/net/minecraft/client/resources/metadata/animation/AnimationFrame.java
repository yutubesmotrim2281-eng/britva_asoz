package net.minecraft.client.resources.metadata.animation;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record AnimationFrame(int index, Optional<Integer> time) {
   public static final Codec<AnimationFrame> FULL_CODEC = RecordCodecBuilder.create(
      arg0_m882a74dc558fa8f1 -> arg0_m882a74dc558fa8f1.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("index").forGetter(AnimationFrame::index),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("time").forGetter(AnimationFrame::time)
         )
         .apply(arg0_m882a74dc558fa8f1, AnimationFrame::new)
   );
   public static final Codec<AnimationFrame> CODEC = Codec.either(ExtraCodecs.NON_NEGATIVE_INT, FULL_CODEC)
      .xmap(
         arg0_me9a86aefeb0d797b -> arg0_me9a86aefeb0d797b.map(AnimationFrame::new, arg0_m4bf5a37f60aeb258 -> (AnimationFrame)arg0_m4bf5a37f60aeb258),
         arg0_m95b4fa4269551653 -> arg0_m95b4fa4269551653.time.isPresent() ? Either.right(arg0_m95b4fa4269551653) : Either.left(arg0_m95b4fa4269551653.index)
      );

   public AnimationFrame(int arg0_maec6697e8e7cc3d4) {
      this(arg0_maec6697e8e7cc3d4, Optional.empty());
   }

   public int timeOr(int arg0_m80abd13dc0ea5726) {
      return this.time.orElse(arg0_m80abd13dc0ea5726);
   }
}
