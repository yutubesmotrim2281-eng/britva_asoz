package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.phys.Vec3;

public record PlaySoundEffect(Holder<SoundEvent> soundEvent, FloatProvider volume, FloatProvider pitch) implements EnchantmentEntityEffect {
   public static final MapCodec<PlaySoundEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m413a122b3a2fbc5a -> arg0_m413a122b3a2fbc5a.group(
            SoundEvent.CODEC.fieldOf("sound").forGetter(PlaySoundEffect::soundEvent),
            FloatProvider.codec(1.0E-5F, 10.0F).fieldOf("volume").forGetter(PlaySoundEffect::volume),
            FloatProvider.codec(1.0E-5F, 2.0F).fieldOf("pitch").forGetter(PlaySoundEffect::pitch)
         )
         .apply(arg0_m413a122b3a2fbc5a, PlaySoundEffect::new)
   );

   @Override
   public void apply(
      ServerLevel arg0_m01d28a1fd1a19670,
      int arg1_m01d28a1fd1a19670,
      EnchantedItemInUse arg2_m01d28a1fd1a19670,
      Entity arg3_m01d28a1fd1a19670,
      Vec3 arg4_m01d28a1fd1a19670
   ) {
      RandomSource local6_1_m01d28a1fd1a19670 = arg3_m01d28a1fd1a19670.getRandom();
      if (!arg3_m01d28a1fd1a19670.isSilent()) {
         arg0_m01d28a1fd1a19670.playSound(
            null,
            arg4_m01d28a1fd1a19670.x(),
            arg4_m01d28a1fd1a19670.y(),
            arg4_m01d28a1fd1a19670.z(),
            this.soundEvent,
            arg3_m01d28a1fd1a19670.getSoundSource(),
            this.volume.sample(local6_1_m01d28a1fd1a19670),
            this.pitch.sample(local6_1_m01d28a1fd1a19670)
         );
      }
   }

   @Override
   public MapCodec<PlaySoundEffect> codec() {
      return CODEC;
   }
}
