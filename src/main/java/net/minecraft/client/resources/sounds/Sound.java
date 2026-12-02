package net.minecraft.client.resources.sounds;

import javax.annotation.Nullable;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.Weighted;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.SampledFloat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Sound implements Weighted<Sound> {
   public static final FileToIdConverter SOUND_LISTER = new FileToIdConverter("sounds", ".ogg");
   private final ResourceLocation location;
   private final SampledFloat volume;
   private final SampledFloat pitch;
   private final int weight;
   private final Sound.Type type;
   private final boolean stream;
   private final boolean preload;
   private final int attenuationDistance;

   @Override
   public int getWeight() {
      return this.weight;
   }

   public ResourceLocation getLocation() {
      return this.location;
   }

   @Override
   public void preloadIfRequired(SoundEngine arg0_ma4467d0741d57c98) {
      if (this.preload) {
         arg0_ma4467d0741d57c98.requestPreload(this);
      }
   }

   public SampledFloat getVolume() {
      return this.volume;
   }

   public SampledFloat getPitch() {
      return this.pitch;
   }

   public int getAttenuationDistance() {
      return this.attenuationDistance;
   }

   public boolean shouldStream() {
      return this.stream;
   }

   @Override
   public String toString() {
      return "Sound[" + this.location + "]";
   }

   public ResourceLocation getPath() {
      return SOUND_LISTER.idToFile(this.location);
   }

   public Sound getSound(RandomSource arg0_mf370bc971d7b080c) {
      return this;
   }

   public boolean shouldPreload() {
      return this.preload;
   }

   public Sound(
      ResourceLocation arg0_m1c38e7a8da4f21f1,
      SampledFloat arg1_m1c38e7a8da4f21f1,
      SampledFloat arg2_m1c38e7a8da4f21f1,
      int arg3_m1c38e7a8da4f21f1,
      Sound.Type arg4_m1c38e7a8da4f21f1,
      boolean arg5_m1c38e7a8da4f21f1,
      boolean arg6_m1c38e7a8da4f21f1,
      int arg7_m1c38e7a8da4f21f1
   ) {
      this.location = arg0_m1c38e7a8da4f21f1;
      this.volume = arg1_m1c38e7a8da4f21f1;
      this.pitch = arg2_m1c38e7a8da4f21f1;
      this.weight = arg3_m1c38e7a8da4f21f1;
      this.type = arg4_m1c38e7a8da4f21f1;
      this.stream = arg5_m1c38e7a8da4f21f1;
      this.preload = arg6_m1c38e7a8da4f21f1;
      this.attenuationDistance = arg7_m1c38e7a8da4f21f1;
   }

   public Sound.Type getType() {
      return this.type;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Type {
      FILE("file"),
      SOUND_EVENT("event");

      private final String name;

      Type(String var3) {
         this.name = var3;
      }

      @Nullable
      public static Sound.Type getByName(String var0) {
         for (Sound.Type var4 : values()) {
            if (var4.name.equals(var0)) {
               return var4;
            }
         }

         return null;
      }
   }
}
