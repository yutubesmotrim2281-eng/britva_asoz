package net.minecraft.sounds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;

public record SoundEvent(ResourceLocation location, Optional<Float> fixedRange) {
   public static final Codec<SoundEvent> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_mc66482c225b28879 -> arg0_mc66482c225b28879.group(
            ResourceLocation.CODEC.fieldOf("sound_id").forGetter(SoundEvent::location),
            Codec.FLOAT.lenientOptionalFieldOf("range").forGetter(SoundEvent::fixedRange)
         )
         .apply(arg0_mc66482c225b28879, SoundEvent::create)
   );
   public static final Codec<Holder<SoundEvent>> CODEC = RegistryFileCodec.create(Registries.SOUND_EVENT, DIRECT_CODEC);
   public static final StreamCodec<ByteBuf, SoundEvent> DIRECT_STREAM_CODEC = StreamCodec.composite(
      ResourceLocation.STREAM_CODEC, SoundEvent::location, ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional), SoundEvent::fixedRange, SoundEvent::create
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<SoundEvent>> STREAM_CODEC = ByteBufCodecs.holder(Registries.SOUND_EVENT, DIRECT_STREAM_CODEC);

   public static SoundEvent createFixedRangeEvent(ResourceLocation arg0_mc9432cb181321c46, float arg1_mc9432cb181321c46) {
      return new SoundEvent(arg0_mc9432cb181321c46, Optional.of(arg1_mc9432cb181321c46));
   }

   public float getRange(float arg0_md2aa10049e58957d) {
      return this.fixedRange.orElse(arg0_md2aa10049e58957d > 1.0F ? 16.0F * arg0_md2aa10049e58957d : 16.0F);
   }

   private static SoundEvent create(ResourceLocation arg0_m08f75ac63e361560, Optional<Float> arg1_m08f75ac63e361560) {
      return arg1_m08f75ac63e361560.<SoundEvent>map(arg1_m40a642aa0edfc18f -> createFixedRangeEvent(arg0_m08f75ac63e361560, arg1_m40a642aa0edfc18f))
         .orElseGet(() -> createVariableRangeEvent(arg0_m08f75ac63e361560));
   }

   public static SoundEvent createVariableRangeEvent(ResourceLocation arg0_m462111cc2db6a364) {
      return new SoundEvent(arg0_m462111cc2db6a364, Optional.empty());
   }
}
