package net.minecraft.client.resources.metadata.animation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.ExtraCodecs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public record AnimationMetadataSection(
   Optional<List<AnimationFrame>> frames, Optional<Integer> frameWidth, Optional<Integer> frameHeight, int defaultFrameTime, boolean interpolatedFrames
) {
   public static final Codec<AnimationMetadataSection> CODEC = RecordCodecBuilder.create(
      arg0_m6cbe757767ee4d13 -> arg0_m6cbe757767ee4d13.group(
            AnimationFrame.CODEC.listOf().optionalFieldOf("frames").forGetter(AnimationMetadataSection::frames),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("width").forGetter(AnimationMetadataSection::frameWidth),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("height").forGetter(AnimationMetadataSection::frameHeight),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("frametime", 1).forGetter(AnimationMetadataSection::defaultFrameTime),
            Codec.BOOL.optionalFieldOf("interpolate", false).forGetter(AnimationMetadataSection::interpolatedFrames)
         )
         .apply(arg0_m6cbe757767ee4d13, AnimationMetadataSection::new)
   );
   public static final MetadataSectionType<AnimationMetadataSection> TYPE = new MetadataSectionType<>("animation", CODEC);

   public FrameSize calculateFrameSize(int arg0_m9544f1579626b19b, int arg1_m9544f1579626b19b) {
      if (this.frameWidth.isPresent()) {
         return this.frameHeight.isPresent()
            ? new FrameSize(this.frameWidth.get(), this.frameHeight.get())
            : new FrameSize(this.frameWidth.get(), arg1_m9544f1579626b19b);
      }

      if (this.frameHeight.isPresent()) {
         return new FrameSize(arg0_m9544f1579626b19b, this.frameHeight.get());
      }

      int local3_5_m9544f1579626b19b = Math.min(arg0_m9544f1579626b19b, arg1_m9544f1579626b19b);
      return new FrameSize(local3_5_m9544f1579626b19b, local3_5_m9544f1579626b19b);
   }
}
